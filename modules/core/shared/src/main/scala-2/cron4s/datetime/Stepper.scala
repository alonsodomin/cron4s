/*
 * Copyright 2017 Antonio Alonso Dominguez
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cron4s.datetime

import cats.syntax.either._

import cron4s._
import cron4s.base.{Direction, Step}
import cron4s.expr._

import shapeless._

import scala.annotation.tailrec

private[datetime] final class Stepper[DateTime](DT: IsDateTime[DateTime]) {
  private type ResetPrevFn = DateTime => Option[DateTime]
  private type StepST      = Option[(ResetPrevFn, DateTime, Step)]

  private val identityReset: ResetPrevFn = Some(_)

  // https://github.com/alonsodomin/cron4s/issues/753
  // A stepped month may not be able to hold the already fixed day-of-month (April has no
  // 31st), so the search moves on to the following months. Satisfiable combinations recur
  // within eight years at the most (the 2096 -> 2104 leap days) and every retry advances at
  // least one month.
  private final val MaxMonthSearch = 96

  private[this] def stepNode[N[_ <: CronField], F <: CronField](stepState: StepST, node: N[F])(
      implicit expr: FieldExpr[N, F]
  ): StepST = {
    def attemptSet(
        dt: DateTime,
        step: Step,
        newValue: Int,
        carryOver: Int
    ): Option[(DateTime, Int)] =
      DT.set(dt, node.unit.field, newValue)
        .map(_ -> carryOver)
        .recover {
          case InvalidFieldValue(_, _) =>
            val newCarryOver = step.direction match {
              case Direction.Forward => Math.max(carryOver, step.direction.sign)
              case Direction.Backwards =>
                Math.min(carryOver, step.direction.sign)
            }
            dt -> newCarryOver
        }
        .toOption

    stepState.flatMap {
      case (resetPrevious, from, step) =>
        def resetThis: DateTime => Option[DateTime] = {
          def setTo(dt: DateTime, value: Int): Option[DateTime] =
            DT.set(dt, node.unit.field, value).toOption

          // https://github.com/alonsodomin/cron4s/issues/158
          // Going backwards, the last day of the expression may not exist in the month (February
          // has no 31st), so take the last one that does.
          def resetValue(dt: DateTime): Option[DateTime] =
            step.direction match {
              case Direction.Forward => setTo(dt, node.min)
              case Direction.Backwards =>
                node.range.reverseIterator.map(setTo(dt, _)).collectFirst { case Some(res) => res }
            }

          resetPrevious.andThen(_.flatMap(resetValue))
        }

        DT.get(from, node.unit.field).toOption.flatMap { currentValue =>
          node.step(currentValue, step) match {
            case Some((newValue, carryOver)) =>
              // Attempt to set a new value in the field and reset previous fields
              attemptSet(from, step, newValue, carryOver)
                .flatMap { case (dt, co) => resetPrevious(dt).map(_ -> co) }
                .map {
                  case (dt, co) =>
                    (resetThis, dt, step.copy(amount = Math.abs(co)))
                }

            case None =>
              Some((resetThis, from, step.copy(amount = 0)))
          }
        }
    }
  }

  private[this] def stepOverMonth(prev: StepST, expr: MonthsNode): StepST = {
    prev.flatMap {
      case (resetPrevious, from, step) =>
        val direction = step.direction
        val sign      = direction.sign
        val unitStep  = step.copy(amount = 1)

        def candidate(month: Int, yearOffset: Int): Option[DateTime] =
          DT.set(from, expr.unit.field, month)
            .toOption
            .flatMap(dt => DT.plus(dt, yearOffset * 12 * sign, DateTimeUnit.Months))
            .flatMap(resetPrevious)

        DT.get(from, expr.unit.field).toOption.flatMap { currentMonth =>
          expr.step(currentMonth, step) match {
            case None => Some((identityReset, from, step.copy(amount = 0)))
            case Some((month, carry)) =>
              @tailrec
              def search(month: Int, yearOffset: Int, skipped: Int): Option[DateTime] =
                candidate(month, yearOffset) match {
                  case found @ Some(_) => found
                  case None if skipped < MaxMonthSearch =>
                    expr.step(month, unitStep) match {
                      case Some((next, nextCarry)) =>
                        search(next, yearOffset + Math.abs(nextCarry), skipped + 1)
                      case None => None
                    }
                  case None => None
                }

              search(month, Math.abs(carry), 0)
                .map(dt => (identityReset, dt, step.copy(amount = 0)))
          }
        }
    }
  }

  private[this] def stepOverDayOfWeek(prev: StepST, expr: DaysOfWeekNode): StepST =
    for {
      (_, dt, s @ Step(carryOver, dir)) <- stepNode(prev, expr)
      newDateTime                       <- DT.plus(dt, carryOver * dir.sign, DateTimeUnit.Weeks)
    } yield (identityReset, newDateTime, s.copy(amount = 0))

  object stepPerNode extends Poly2 {
    implicit def caseSeconds: Case.Aux[StepST, SecondsNode, StepST] =
      at[StepST, SecondsNode]((step, node) => stepNode(step, node))
    implicit def caseMinutes: Case.Aux[StepST, MinutesNode, StepST] =
      at[StepST, MinutesNode]((step, node) => stepNode(step, node))
    implicit def caseHours: Case.Aux[StepST, HoursNode, StepST] =
      at[StepST, HoursNode]((step, node) => stepNode(step, node))
    implicit def caseDaysOfMonth: Case.Aux[StepST, DaysOfMonthNode, StepST] =
      at[StepST, DaysOfMonthNode]((step, node) => stepNode(step, node))
    implicit def caseMonths: Case.Aux[StepST, MonthsNode, StepST] =
      at[StepST, MonthsNode](stepOverMonth)
    implicit def caseDaysOfWeek: Case.Aux[StepST, DaysOfWeekNode, StepST] =
      at[StepST, DaysOfWeekNode](stepOverDayOfWeek)
  }

  object foldInternalExpr extends Poly2 {
    implicit def caseFullExpr: Case.Aux[StepST, CronExpr, Option[(ResetPrevFn, DateTime, Step)]] =
      at[StepST, CronExpr] { (stepSt, expr) =>
        val dateWithoutDOW = expr.datePart.raw.take(2)
        val daysOfWeekNode = expr.datePart.raw.select[DaysOfWeekNode]

        for {
          st @ (resetTime, _, _) <-
            expr.timePart.raw
              .foldLeft(stepSt)(stepPerNode)
          (_, dt, step) <- dateWithoutDOW.foldLeft(Some(st): StepST)(stepPerNode)
          result        <- stepOverDayOfWeek(Some((resetTime, dt, step)), daysOfWeekNode)
        } yield result
      }
    implicit def caseDateExpr
        : Case.Aux[StepST, DateCronExpr, Option[(DateTime => Option[DateTime], DateTime, Step)]] =
      at[StepST, DateCronExpr]((stepSt, expr) => expr.raw.foldLeft(stepSt)(stepPerNode))
    implicit def caseTimeExpr
        : Case.Aux[StepST, TimeCronExpr, Option[(DateTime => Option[DateTime], DateTime, Step)]] =
      at[StepST, TimeCronExpr]((stepSt, expr) => expr.raw.foldLeft(stepSt)(stepPerNode))

  }

  def run(cron: AnyCron, from: DateTime, step: Step): Option[DateTime] = {
    def initial(dt: DateTime): StepST =
      Some((identityReset, dt, step.copy(amount = 1)))

    @tailrec
    def go(stepSt: StepST, iteration: Int): StepST =
      if (iteration == step.amount) stepSt
      else
        cron.foldLeft(stepSt)(foldInternalExpr) match {
          case Some((_, dt, _)) =>
            go(initial(dt), iteration + 1)

          case None => None
        }

    go(initial(from), 0).map(_._2)
  }
}
