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

package cron4s
package parsing

import cats.parse.Parser as P
import cats.parse.Rfc5234.*
import cats.syntax.all.*
import cron4s.expr.*

import java.util.Locale

private[cron4s] object QuartzParser extends BaseParser:
  import CronField.*
  import CronUnit.*

  private val positiveNumber: P[Int] =
    val num = digit.map(_.asDigit)
    (num ~ num.?).map((left, maybeRight) => maybeRight.map(_ + (left * 10)).getOrElse(left))

  private val hyphen   = P.char('-')
  private val comma    = P.char(',')
  private val slash    = P.char('/')
  private val asterisk = P.char('*')
  private val question = P.char('?')
  private val blank    = sp

  private val literal: P[String]  = alpha.repUntil(hyphen | comma | slash | blank).string
  private val sexagesimal: P[Int] = positiveNumber.filter(x => (x >= 0) && (x < 60))

  // ----------------------------------------
  // Individual Expression Atoms
  // ----------------------------------------

  // Seconds
  val second: P[ConstNode[Second]] = sexagesimal.map(ConstNode(_))

  // Minutes
  val minute: P[ConstNode[Minute]] = sexagesimal.map(ConstNode(_))

  // Hours
  val hour: P[ConstNode[Hour]] =
    positiveNumber.filter(x => (x >= 0) && (x < 24)).map(ConstNode(_))

  // Days of Month
  val dayOfMonth: P[ConstNode[DayOfMonth]] =
    positiveNumber.filter(x => (x >= 1) && (x <= 31)).map(ConstNode(_))

  // Months
  private val numericMonth: P[ConstNode[Month]] =
    positiveNumber.filter(x => (x >= 0) && (x <= 12)).map(ConstNode(_))

  private val textualMonth: P[ConstNode[Month]] =
    literal.map(_.toLowerCase(Locale.US)).filter(Months.textValues.contains).map { value =>
      val index = Months.textValues.indexOf(value)
      ConstNode(index + 1, Some(value))
    }

  val month: P[ConstNode[Month]] = textualMonth | numericMonth

  // Days of Week
  private val numericDayOfWeek: P[ConstNode[DayOfWeek]] =
    positiveNumber.filter(x => (x >= 0) && (x <= 6)).map(ConstNode(_))

  private val textualDayOfWeek: P[ConstNode[DayOfWeek]] =
    literal.map(_.toLowerCase(Locale.US)).filter(DaysOfWeek.textValues.contains).map { value =>
      val index = DaysOfWeek.textValues.indexOf(value)
      ConstNode(index, Some(value))
    }

  val dayOfWeek: P[ConstNode[DayOfWeek]] = textualDayOfWeek | numericDayOfWeek

  // ----------------------------------------
  // Field-Based Expression Atoms
  // ----------------------------------------

  def each[F <: CronField: CronUnit]: P[EachNode[F]] =
    asterisk.as(EachNode[F])

  def any[F <: CronField: CronUnit]: P[AnyNode[F]] =
    question.as(AnyNode[F])

  def between[F <: CronField: CronUnit](base: P[ConstNode[F]]): P[BetweenNode[F]] =
    ((base <* hyphen) ~ base).backtrack.map((begin, `end`) => BetweenNode(begin, `end`))

  def several[F <: CronField: CronUnit](base: P[ConstNode[F]]): P[SeveralNode[F]] =
    def build(b: P[EnumerableNode[F]]) =
      b.repSep(2, comma)
        .map(_.toList)
        .collect:
          case first :: second :: tail => SeveralNode(first, second, tail*)

    build(
      (between[F](base): P[EnumerableNode[F]]) |
        base
    ).backtrack

  def every[F <: CronField: CronUnit](base: P[ConstNode[F]]): P[EveryNode[F]] =
    def build(b: P[DivisibleNode[F]]) =
      ((b <* slash) ~ positiveNumber.filter(_ > 0)).map: (exp, freq) =>
        EveryNode(exp, freq)

    def maxForBase = ConstNode(CronUnit[F].range.max)

    build(
      (several(base): P[DivisibleNode[F]]) |
        (between(base): P[DivisibleNode[F]]) |
        // https://github.com/alonsodomin/cron4s/issues/490
        // treat `base` as a divisible node between the given base and its unit's max
        (base.map(BetweenNode(_, maxForBase)): P[DivisibleNode[F]]) |
        each
    ).backtrack

  // ----------------------------------------
  // AST Parsing & Building
  // ----------------------------------------

  private def field[F <: CronField: CronUnit](base: P[ConstNode[F]]): P[FieldNode[F]] =
    (every(base): P[FieldNode[F]]) |
      (several(base): P[FieldNode[F]]) |
      (between(base): P[FieldNode[F]]) |
      (base: P[FieldNode[F]]) |
      each

  private def fieldWithAny[F <: CronField: CronUnit](
      base: P[ConstNode[F]]
  ): P[FieldNodeWithAny[F]] =
    (every(base): P[FieldNodeWithAny[F]]) |
      (several(base): P[FieldNodeWithAny[F]]) |
      (between(base): P[FieldNodeWithAny[F]]) |
      (base: P[FieldNodeWithAny[F]]) |
      (each: P[FieldNodeWithAny[F]]) |
      any

  private val cron: P[CronExpr] = for
    sec     <- field(second) <* blank
    min     <- field(minute) <* blank
    hour    <- field(hour) <* blank
    day     <- fieldWithAny(dayOfMonth) <* blank
    month   <- field(month) <* blank
    weekDay <- fieldWithAny(dayOfWeek)
  yield CronExpr(sec, min, hour, day, month, weekDay)

  override def parse(input: String): Either[Error, CronExpr] =
    cron.parseAll(input).leftMap(handleError(_, None))
end QuartzParser
