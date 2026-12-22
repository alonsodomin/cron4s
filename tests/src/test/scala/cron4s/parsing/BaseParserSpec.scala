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
import cron4s.expr.*
import cron4s.testkit.Cron4sPropSpec
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks

abstract class BaseParserSpec
    extends Cron4sPropSpec,
      ScalaCheckDrivenPropertyChecks,
      InputGenerators:

  protected def verifyParsed[F <: CronField, N <: Node[F]](parser: P[N], input: String)(
      verify: N => Boolean
  ): Boolean =
    parser.parse(input).fold(_ => false, (_, result) => verify(result))

  // Utility methods to help with type inference

  def verifyConst[F <: CronField](parser: P[ConstNode[F]], input: String)(
      verify: ConstNode[F] => Boolean
  ): Boolean =
    verifyParsed(parser, input)(verify)

  def verifyEach[F <: CronField](parser: P[EachNode[F]], input: String): Boolean =
    verifyParsed(parser, input)(_ => true)

  def verifyAny[F <: CronField](parser: P[AnyNode[F]], input: String): Boolean =
    verifyParsed(parser, input)(_ => true)

  def verifyBetween[F <: CronField](parser: P[BetweenNode[F]], input: String)(
      verify: BetweenNode[F] => Boolean
  ): Boolean =
    verifyParsed(parser, input)(verify)

  def verifySeveral[F <: CronField, A](
      parser: P[SeveralNode[F]],
      input: String,
      expected: List[Either[String, (A, A)]]
  )(
      verify: (ConstNode[F], String) => Boolean
  ): Boolean =
    verifyParsed(parser, input) { expr =>
      if expr.values.toList.size == expected.size then
        val matches = expr.values.toList.zip(expected).map {
          case (part, Left(value)) if part.isInstanceOf[ConstNode[F]] =>
            verify(part.asInstanceOf[ConstNode[F]], value)
          case (part, Right((start, end))) if part.isInstanceOf[BetweenNode[F]] =>
            val node = part.asInstanceOf[BetweenNode[F]]
            verify(node.begin, start.toString) && verify(node.end, end.toString)
          case _ => false
        }

        !matches.contains(false)
      else false
    }
end BaseParserSpec
