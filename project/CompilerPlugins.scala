import sbt._
import Keys._

object CompilerPlugins {
  val kindProjector = compilerPlugin(
    "org.typelevel" % "kind-projector" % "0.13.4" cross CrossVersion.full
  )
  val betterMonadicFor = compilerPlugin(
    "com.olegpy" %% "better-monadic-for" % "0.3.1"
  )

  lazy val All = Def.settings(
    libraryDependencies ++= {
      CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((2, 13)) => Seq(betterMonadicFor, kindProjector)
        case _             => Nil
      }
    }
  )
}
