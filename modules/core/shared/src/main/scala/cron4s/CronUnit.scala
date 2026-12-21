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

import cats.{Eq, Show}
import cron4s.base.Enumerated

import scala.annotation.implicitNotFound

/**
  * A Cron Unit is the representation of valid values that are accepted
  * at a given Cron Field.
  *
  * @author Antonio Alonso Dominguez
  */
@implicitNotFound("Field ${F} is not supported on Cron expressions")
sealed trait CronUnit[+F <: CronField] extends Serializable:

  /**
    * @return the CronField for this unit
    */
  def field: F

  /**
    * Cron units have a range of valid values
    *
    * @return the range of valid values
    */
  def range: IndexedSeq[Int]

object CronUnit extends CronUnitInstances:
  @inline def apply[F <: CronField](using unit: CronUnit[F]): CronUnit[F] =
    unit

  final val All: List[CronUnit[? <: CronField]] =
    List(Seconds, Minutes, Hours, DaysOfMonth, Months, DaysOfWeek)

private[cron4s] trait CronUnits:
  import CronField.*

  // $COVERAGE-OFF$
  given [F <: CronField]: Eq[CronUnit[F]] =
    Eq.fromUniversalEquals[CronUnit[F]]

  given [F <: CronField]: Show[CronUnit[F]] =
    Show.fromToString[CronUnit[F]]
  // $COVERAGE-ON$

  private[cron4s] abstract class AbstractCronUnit[F <: CronField](
      val field: F,
      val min: Int,
      val max: Int
  ) extends CronUnit[F]:
    val range: IndexedSeq[Int] = min to max

  case object Seconds     extends AbstractCronUnit[Second](Second, 0, 59)
  case object Minutes     extends AbstractCronUnit[Minute](Minute, 0, 59)
  case object Hours       extends AbstractCronUnit[Hour](Hour, 0, 23)
  case object DaysOfMonth extends AbstractCronUnit[DayOfMonth](DayOfMonth, 1, 31)
  case object Months      extends AbstractCronUnit[Month](Month, 1, 12):
    val textValues = IndexedSeq(
      "jan",
      "feb",
      "mar",
      "apr",
      "may",
      "jun",
      "jul",
      "aug",
      "sep",
      "oct",
      "nov",
      "dec"
    )
  case object DaysOfWeek extends AbstractCronUnit[DayOfWeek](DayOfWeek, 0, 6):
    val textValues = IndexedSeq("sun", "mon", "tue", "wed", "thu", "fri", "sat")

  given CronUnit[Second]     = Seconds
  given CronUnit[Minute]     = Minutes
  given CronUnit[Hour]       = Hours
  given CronUnit[DayOfMonth] = DaysOfMonth
  given CronUnit[Month]      = Months
  given CronUnit[DayOfWeek]  = DaysOfWeek
end CronUnits

private[cron4s] trait CronUnitInstances extends CronUnits:
  private def enumerated[F <: CronField](unit: CronUnit[F]): Enumerated[CronUnit[F]] =
    new Enumerated[CronUnit[F]]:
      override def range(fL: CronUnit[F]): IndexedSeq[Int] = unit.range

  given secondsInstance: Enumerated[CronUnit[CronField.Second]]         = enumerated(Seconds)
  given minutesInstance: Enumerated[CronUnit[CronField.Minute]]         = enumerated(Minutes)
  given hoursInstance: Enumerated[CronUnit[CronField.Hour]]             = enumerated(Hours)
  given daysOfMonthInstance: Enumerated[CronUnit[CronField.DayOfMonth]] = enumerated(
    DaysOfMonth
  )
  given monthsInstance: Enumerated[CronUnit[CronField.Month]]         = enumerated(Months)
  given daysOfWeekInstance: Enumerated[CronUnit[CronField.DayOfWeek]] = enumerated(
    DaysOfWeek
  )
