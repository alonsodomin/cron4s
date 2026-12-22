import org.scalajs.sbtplugin.ScalaJSPlugin.autoImport.scalaJSVersion
import sbt._
import sbtcrossproject.CrossPlugin.autoImport.{crossProject, CrossType, _}
import scalajscrossproject.ScalaJSCrossPlugin.autoImport._

import Keys._

object Dependencies {
  object version {
    object cats {
      val main  = "2.13.0"
      val parse = "1.1.0"
    }

    val discipline = "2.3.0"
    val decline    = "2.6.2"
    val circe      = "0.14.17"
    val doobie     = "0.13.4"

    val jodaTime    = "2.10.10"
    val jodaConvert = "3.0.1"

    val momentjs      = "0.10.11"
    val momenttz      = "0.5.31"
    val scalaJavaTime = "2.11.0"
    val scalacCompat  = "0.1.5"
  }

  lazy val core = Def.settings(
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-core"  % version.cats.main,
      "org.typelevel" %% "cats-parse" % version.cats.parse
    )
  )

  lazy val coreJS = Def.settings {
    libraryDependencies += "io.github.cquiroz" %% "scala-java-time" % version.scalaJavaTime
  }

  lazy val coreJVM = Def.settings {
    libraryDependencies += ("org.scala-js" %% "scalajs-stubs" % "1.1.0" % Provided)
      .platform(Platform.jvm)
  }

  lazy val coreNative = coreJS ++ coreJVM

  lazy val testkit = Def.settings {
    libraryDependencies ++= Seq(
      "org.typelevel"  %% "cats-laws"                % version.cats.main,
      "org.typelevel"  %% "cats-testkit"             % version.cats.main,
      "org.typelevel"  %% "discipline-scalatest"     % version.discipline,
      ("org.typelevel" %% "scalac-compat-annotation" % version.scalacCompat)
        .platform(Platform.jvm)
    )
  }

  lazy val testsJS = Def.settings {
    libraryDependencies += "io.github.cquiroz" %% "scala-java-time" % version.scalaJavaTime
  }

  lazy val testsJVM = Def.settings {
    libraryDependencies ++= Seq(
      "joda-time" % "joda-time"    % version.jodaTime,
      "org.joda"  % "joda-convert" % version.jodaConvert
    )
  }

  // Dependencies of extension libraries

  lazy val joda = Def.settings {
    libraryDependencies ++= Seq(
      "joda-time" % "joda-time"    % version.jodaTime,
      "org.joda"  % "joda-convert" % version.jodaConvert
    )
  }

  lazy val momentjs = Def.settings(
    libraryDependencies += ("ru.pavkin" %% "scala-js-momentjs" % version.momentjs)
      .cross(CrossVersion.for3Use2_13)
  )

  lazy val circe = Def.settings(
    libraryDependencies ++= Seq(
      "io.circe" %% "circe-core"    % version.circe,
      "io.circe" %% "circe-testing" % version.circe % Test
    )
  )

  lazy val decline = Def.settings(
    libraryDependencies += "com.monovore" %% "decline" % version.decline
  )

  lazy val doobie = Def.settings(
    libraryDependencies ++= Seq(
      "org.tpolecat" %% "doobie-core" % version.doobie,
      "org.tpolecat" %% "doobie-h2"   % version.doobie % Test
    )
  )
}
