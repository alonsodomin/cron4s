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

package cron4s.syntax

import cron4s.datetime.{DateTimeNode, IsDateTime}
import cron4s.CronField

private[syntax] class DateTimeNodeOps[E[_ <: CronField], F <: CronField](
    self: E[F],
    tc: DateTimeNode[E, F]
):
  def matchesIn[DateTime: IsDateTime](dt: DateTime): Boolean =
    tc.matchesIn(self, summon[IsDateTime[DateTime]])(dt)

  def nextIn[DateTime: IsDateTime](dateTime: DateTime): Option[DateTime] =
    tc.nextIn(self, summon[IsDateTime[DateTime]])(dateTime)

  def prevIn[DateTime: IsDateTime](dateTime: DateTime): Option[DateTime] =
    tc.prevIn(self, summon[IsDateTime[DateTime]])(dateTime)

  def stepIn[DateTime: IsDateTime](dateTime: DateTime, step: Int): Option[DateTime] =
    tc.stepIn(self, summon[IsDateTime[DateTime]])(dateTime, step)

private[syntax] trait DateTimeNodeSyntax:
  given [E[_ <: CronField], F <: CronField](using
      tc0: DateTimeNode[E, F]
  ): Conversion[E[F], DateTimeNodeOps[E, F]] =
    (target: E[F]) => new DateTimeNodeOps[E, F](target, tc0)

object node extends DateTimeNodeSyntax
