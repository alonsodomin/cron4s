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

import cron4s.expr.NodeConversions
import cats.Functor
import cats.parse.Parser as CatsParser
import cats.syntax.all.*

private[parsing] abstract class BaseParser extends Parser, NodeConversions {

  protected final def handleError(err: CatsParser.Error, remaining: Option[String]): Error = {
    val rest = remaining.orElse(err.input.map(_.drop(err.failedAtOffset))).filter(_.nonEmpty)
    rest match {
      case Some(rest) =>
        ParseFailed(
          err.expected.toList.map(_.show).mkString(", "),
          err.failedAtOffset + 1,
          Some(rest.take(1))
        )
      case None => ExprTooShort
    }
  }

  protected given functorLift[F[_]: Functor, A, B](using
      conv: Conversion[A, B]
  ): Conversion[F[A], F[B]] =
    _.map(conv)

}
