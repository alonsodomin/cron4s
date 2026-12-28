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

package cron4s.lib.javatime

import cron4s.{*, given}
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import java.time.temporal.{ChronoField, ChronoUnit}
import java.time.LocalDateTime

/**
  * Created by alonsodomin on 24/02/2017.
  */
class JavaTimeCronDateTimeRegressionSpec extends AnyFlatSpec, Matchers:
  "Cron" should "not advance to the next day" in {
    val from = LocalDateTime.parse("2017-02-18T16:39:42.541")

    val cron = Cron.unsafeParse("* */10 * * * ?")
    val next = cron.next(from).get

    from.until(next, ChronoUnit.SECONDS) <= 600 shouldBe true
  }

  "Cron" should "reset the milli seconds field" in {
    val from = LocalDateTime.parse("2017-02-18T16:39:42.541")

    val cron = Cron.unsafeParse("* */10 * * * ?")
    val next = cron.next(from).get

    next.getLong(ChronoField.MILLI_OF_SECOND) shouldBe 0
  }

  it should "reset previous time * fields" in {
    val from = LocalDateTime.parse("2017-02-18T16:39:42.541")

    val cron = Cron.unsafeParse("* */10 * * * ?")
    val next = cron.next(from).get

    from.until(next, ChronoUnit.SECONDS) shouldBe 17L
  }

  // https://github.com/alonsodomin/cron4s/issues/59
  "Cron with day of week" should "yield a date in the future" in {
    val cron = Cron.unsafeParse("0 0 0 ? * 1-3")

    for dayOfMonth <- 1 to 30 do
      val from = LocalDateTime.of(2017, 3, dayOfMonth, 2, 0, 0)
      cron.next(from).forall(_.isAfter(from)) shouldBe true
  }

  // https://github.com/alonsodomin/cron4s/issues/753
  "Cron with day of month 31" should "skip months without a 31st" in {
    val cron = Cron.unsafeParse("0 30 1 31 * ?")

    cron.next(LocalDateTime.of(2019, 3, 31, 1, 30, 0)) shouldBe Some(
      LocalDateTime.of(2019, 5, 31, 1, 30, 0)
    )
    cron.prev(LocalDateTime.of(2019, 5, 31, 1, 30, 0)) shouldBe Some(
      LocalDateTime.of(2019, 3, 31, 1, 30, 0)
    )
  }

  // https://github.com/alonsodomin/cron4s/issues/158
  "Cron going backwards" should "not skip months with less than 31 days" in {
    val daily = Cron.unsafeParse("0 0 0 * * ?")

    daily.prev(LocalDateTime.of(2019, 3, 1, 0, 0, 0)) shouldBe Some(
      LocalDateTime.of(2019, 2, 28, 0, 0, 0)
    )
    daily.prev(LocalDateTime.of(2020, 3, 1, 0, 0, 0)) shouldBe Some(
      LocalDateTime.of(2020, 2, 29, 0, 0, 0)
    )
    daily.prev(LocalDateTime.of(2019, 5, 1, 0, 0, 0)) shouldBe Some(
      LocalDateTime.of(2019, 4, 30, 0, 0, 0)
    )

    val february = Cron.unsafeParse("0 0 0 10-31 2 ?")
    february.prev(LocalDateTime.of(2019, 6, 15, 0, 0, 0)) shouldBe Some(
      LocalDateTime.of(2019, 2, 28, 0, 0, 0)
    )
  }
end JavaTimeCronDateTimeRegressionSpec
