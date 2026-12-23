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

/**
  * Created by alonsodomin on 13/01/2016.
  */
class QuartzParserSpec extends BaseParserSpec:

  // --------------------------------------------------------------
  // Properties for the individual parsers
  // --------------------------------------------------------------
  import QuartzParser.*
  import CronUnit.*

  property("should be able to parse an asterisk as each") {
    forAll(cronUnit)(unit => verifyEach(each(using unit), "*"))
  }

  property("should be able to parse a question mark as any") {
    forAll(cronUnit)(unit => verifyAny(any(using unit), "?"))
  }

  property("should be able to parse seconds") {
    forAll(secondsOrMinutesGen)(x => verifyConst(second, x)(expr => expr.value == x.toInt))
  }

  property("should be able to parse minutes") {
    forAll(secondsOrMinutesGen)(x => verifyConst(minute, x)(expr => expr.value == x.toInt))
  }

  property("should be able to parse hours") {
    forAll(hoursGen)(x => verifyConst(hour, x)(expr => expr.value == x.toInt))
  }

  property("should be able to parse days of month") {
    forAll(daysOfMonthGen)(x => verifyConst(dayOfMonth, x)(expr => expr.value == x.toInt))
  }

  property("should be able to parse numeric months") {
    forAll(numericMonthsGen) { x =>
      verifyConst(month, x.toString)(expr => expr.value == x.toInt && expr.textValue.isEmpty)
    }
  }
  property("should be able to parse named months") {
    forAll(nameMonthsGen) { x =>
      verifyConst(month, x) { expr =>
        expr.textValue.contains(x) && expr.value == (Months.textValues.indexOf(x) + 1)
      }
    }
  }

  property("should be able to parse numeric days of week") {
    forAll(numericDaysOfWeekGen)(x => verifyConst(dayOfWeek, x)(_.value == x.toInt))
  }
  property("should be able to parse named days of week") {
    forAll(namedDaysOfWeekGen) { x =>
      verifyConst(dayOfWeek, x) { expr =>
        expr.textValue.contains(x) && expr.value == (DaysOfWeek.textValues.indexOf(x))
      }
    }
  }

  property("should be able to parse ranges in seconds") {
    forAll(secondsOrMinutesRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(second), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }

  property("should be able to parse ranges in minutes") {
    forAll(secondsOrMinutesRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(minute), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }

  property("should be able to parse ranges in hours") {
    forAll(hoursRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(hour), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }

  property("should be able to parse ranges in days of month") {
    forAll(daysOfMonthRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(dayOfMonth), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }

  property("should be able to parse ranges for numeric months") {
    forAll(numericMonthsRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(month), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }
  property("should be able to parse ranges for named months") {
    forAll(namedMonthsRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(month), input) { expr =>
          expr.begin.textValue.contains(start) && expr.end.textValue
            .contains(end)
        }
    }
  }

  property("should be able to parse ranges for numeric days of week") {
    forAll(numericDaysOfWeekRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(dayOfWeek), input) { expr =>
          expr.begin.value == start && expr.end.value == end
        }
    }
  }
  property("should be able to parse ranges for named days of week") {
    forAll(namedDaysOfWeekRangeGen) {
      case (input, (start, end)) =>
        verifyBetween(between(dayOfWeek), input) { expr =>
          expr.begin.textValue.contains(start) && expr.end.textValue
            .contains(end)
        }
    }
  }

  property("should be able to parse sequences of second expressions") {
    forAll(secondsOrMinutesSeqGen) {
      case (input, values) =>
        verifySeveral(several(second), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }

  property("should be able to parse sequences of minutes expressions") {
    forAll(secondsOrMinutesSeqGen) {
      case (input, values) =>
        verifySeveral(several(minute), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }

  property("should be able to parse sequences of hour expressions") {
    forAll(hoursSeqGen) {
      case (input, values) =>
        verifySeveral(several(hour), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }

  property("should be able to parse sequences of days of month expressions") {
    forAll(daysOfMonthSeqGen) {
      case (input, values) =>
        verifySeveral(several(dayOfMonth), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }

  property("should be able to parse sequences of numeric month expressions") {
    forAll(numericMonthsSeqGen) {
      case (input, values) =>
        verifySeveral(several(month), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }
  property("should be able to parse sequences of named month expressions") {
    forAll(namedMonthsSeqGen) {
      case (input, values) =>
        verifySeveral(several(month), input, values) { (expr, expected) =>
          expr.textValue.contains(expected)
        }
    }
  }

  property("should be able to parse sequences of numeric days of week expressions") {
    forAll(numericDaysOfWeekSeqGen) {
      case (input, values) =>
        verifySeveral(several(dayOfWeek), input, values) { (expr, expected) =>
          expr.value == expected.toInt
        }
    }
  }
  property("should be able to parse sequences of named days of week expressions") {
    forAll(namedDaysOfWeekSeqGen) {
      case (input, values) =>
        verifySeveral(several(dayOfWeek), input, values) { (expr, expected) =>
          expr.textValue.contains(expected)
        }
    }
  }

  property("should be able to parse a constant with a step as an every") {
    verifyParsed(every(minute), "15/5") { expr =>
      expr.freq == 5 && expr.base.toString == "15-59"
    }
  }

  property("should be able to parse a constant with a step in every unit") {
    verifyParsed(every(second), "30/10")(_.freq == 10)
    verifyParsed(every(hour), "20/2")(_.freq == 2)
    verifyParsed(every(dayOfMonth), "10/5")(_.freq == 5)
    verifyParsed(every(month), "3/3")(_.freq == 3)
    verifyParsed(every(dayOfWeek), "1/2")(_.freq == 2)
  }

  property("should be able to parse a named constant with a step") {
    verifyParsed(every(dayOfWeek), "MON/2")(_.base.toString == "mon-6")
    verifyParsed(every(month), "JAN/5")(_.base.toString == "jan-12")
  }

  property("should keep parsing ranges, lists and each before a step") {
    verifyParsed(every(minute), "15-23/5")(_.base.toString == "15-23")
    verifyParsed(every(minute), "1,2,3/5")(_.base.toString == "1,2,3")
    verifyParsed(every(minute), "*/5")(_ => true)
  }

  property("should reject invalid constant steps") {
    every(minute).parse("15/0").isLeft &&
    every(minute).parse("15/").isLeft &&
    every(minute).parse("70/5").isLeft
  }
end QuartzParserSpec
