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

package cron4s.expr

import cron4s.CronField

/**
  * Created by alonsodomin on 28/12/2016.
  */
private[cron4s] trait NodeConversions:
  given each2Field[F <: CronField]: Conversion[EachNode[F], FieldNode[F]] =
    (node: EachNode[F]) => new FieldNode(node)

  given const2Field[F <: CronField]: Conversion[ConstNode[F], FieldNode[F]] =
    (node: ConstNode[F]) => new FieldNode(node)

  given between2Field[F <: CronField]: Conversion[BetweenNode[F], FieldNode[F]] =
    (node: BetweenNode[F]) => new FieldNode(node)

  given several2Field[F <: CronField]: Conversion[SeveralNode[F], FieldNode[F]] =
    (node: SeveralNode[F]) => new FieldNode(node)

  given every2Field[F <: CronField]: Conversion[EveryNode[F], FieldNode[F]] =
    (node: EveryNode[F]) => new FieldNode(node)

  given any2FieldWithAny[F <: CronField]: Conversion[AnyNode[F], FieldNodeWithAny[F]] =
    (node: AnyNode[F]) => new FieldNodeWithAny(node)

  given each2FieldWithAny[F <: CronField]: Conversion[EachNode[F], FieldNodeWithAny[F]] =
    (node: EachNode[F]) => new FieldNodeWithAny(node)

  given const2FieldWithAny[F <: CronField]: Conversion[ConstNode[F], FieldNodeWithAny[F]] =
    (node: ConstNode[F]) => new FieldNodeWithAny(node)

  given between2FieldWithAny[F <: CronField]: Conversion[BetweenNode[F], FieldNodeWithAny[F]] =
    (node: BetweenNode[F]) => new FieldNodeWithAny(node)

  given several2FieldWithAny[F <: CronField]: Conversion[SeveralNode[F], FieldNodeWithAny[F]] =
    (node: SeveralNode[F]) => new FieldNodeWithAny(node)

  given every2FieldWithAny[F <: CronField]: Conversion[EveryNode[F], FieldNodeWithAny[F]] =
    (node: EveryNode[F]) => new FieldNodeWithAny(node)

  given field2FieldWithAny[F <: CronField]: Conversion[FieldNode[F], FieldNodeWithAny[F]] =
    (node: FieldNode[F]) => new FieldNodeWithAny[F](node.raw)

  given const2Enumerable[F <: CronField]: Conversion[ConstNode[F], EnumerableNode[F]] =
    (node: ConstNode[F]) => new EnumerableNode(node)

  given between2Enumerable[F <: CronField]: Conversion[BetweenNode[F], EnumerableNode[F]] =
    (node: BetweenNode[F]) => new EnumerableNode(node)

  given each2Divisible[F <: CronField]: Conversion[EachNode[F], DivisibleNode[F]] =
    (node: EachNode[F]) => new DivisibleNode(node)

  given between2Divisible[F <: CronField]: Conversion[BetweenNode[F], DivisibleNode[F]] =
    (node: BetweenNode[F]) => new DivisibleNode(node)

  given several2Divisible[F <: CronField]: Conversion[SeveralNode[F], DivisibleNode[F]] =
    (node: SeveralNode[F]) => new DivisibleNode(node)

  given enumerable2Field[F <: CronField]: Conversion[EnumerableNode[F], FieldNode[F]] =
    (node: EnumerableNode[F]) => new FieldNode[F](node.raw)

  given divisible2Field[F <: CronField]: Conversion[DivisibleNode[F], FieldNode[F]] =
    (node: DivisibleNode[F]) => new FieldNode[F](node.raw)
end NodeConversions
