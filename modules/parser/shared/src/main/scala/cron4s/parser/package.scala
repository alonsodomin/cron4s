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

import cats.data.NonEmptyList

package parser {
  trait Parser {
    def parse(input: String): Either[Error, CronExpr]
  }

  sealed trait CronUnit
  object CronUnit {
    sealed trait Second extends CronUnit
    case object Second  extends Second

    sealed trait Minute extends CronUnit
    case object Minute  extends Minute

    sealed trait Hour extends CronUnit
    case object Hour  extends Hour

    sealed trait DayOfMonth extends CronUnit
    case object DayOfMonth  extends DayOfMonth

    sealed trait Month extends CronUnit
    case object Month  extends Month

    sealed trait DayOfWeek extends CronUnit
    case object DayOfWeek  extends DayOfWeek

    final val All: List[CronUnit] =
      List(Second, Minute, Hour, DayOfMonth, Month, DayOfWeek)
  }

  final case class CronExpr(
      seconds: Node.NodeWithoutAny,
      minutes: Node.NodeWithoutAny,
      hours: Node.NodeWithoutAny,
      daysOfMonth: Node,
      months: Node.NodeWithoutAny,
      daysOfWeek: Node
  )

}
