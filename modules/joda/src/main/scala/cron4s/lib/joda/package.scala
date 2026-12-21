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

package cron4s.lib

import cats.{Eq, Show}
import cron4s.datetime.IsDateTime
import org.joda.time.{DateTime, LocalDate, LocalDateTime, LocalTime}

/**
  * Created by alonsodomin on 11/12/2016.
  */
package object joda:
  given Eq[DateTime]  = Eq.fromUniversalEquals[DateTime]
  given Eq[LocalDate] =
    Eq.fromUniversalEquals[LocalDate]
  given Eq[LocalTime] =
    Eq.fromUniversalEquals[LocalTime]
  given Eq[LocalDateTime] =
    Eq.fromUniversalEquals[LocalDateTime]

  given Show[DateTime]      = Show.fromToString
  given Show[LocalDate]     = Show.fromToString
  given Show[LocalTime]     = Show.fromToString
  given Show[LocalDateTime] = Show.fromToString

  given IsDateTime[DateTime] =
    new JodaDateTimeInstance
  given IsDateTime[LocalDate] =
    new JodaLocalDateInstance
  given IsDateTime[LocalTime] =
    new JodaLocalTimeInstance
  given IsDateTime[LocalDateTime] =
    new JodaLocalDateTimeInstance
