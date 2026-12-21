package cron4s
package parsing

import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks
import cron4s.testkit.Cron4sPropSpec
import cron4s.expr.*
import cats.parse.Parser as P

abstract class BaseParserSpec
    extends Cron4sPropSpec, ScalaCheckDrivenPropertyChecks, InputGenerators {

  protected def verifyParsed[F <: CronField, N <: Node[F]](parser: P[N], input: String)(
      verify: N => Boolean
  ): Boolean = {
    parser.parse(input).fold(_ => false, (_, result) => verify(result))
  }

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
      if (expr.values.toList.size == expected.size) {
        val matches = expr.values.toList.zip(expected).map {
          case (part, Left(value)) if part.isInstanceOf[ConstNode[F]] =>
            verify(part.asInstanceOf[ConstNode[F]], value)
          case (part, Right((start, end))) if part.isInstanceOf[BetweenNode[F]] =>
            val node = part.asInstanceOf[BetweenNode[F]]
            verify(node.begin, start.toString) && verify(node.end, end.toString)
          case _ => false
        }

        !matches.contains(false)
      } else false
    }

}
