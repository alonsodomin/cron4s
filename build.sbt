import com.typesafe.tools.mima.core._
import com.typesafe.tools.mima.plugin.MimaPlugin.mimaDefaultSettings
import sbt.librarymanagement.DependencyResolution
import sbt.librarymanagement.DependencyResolutionInterface
import sbt.librarymanagement.License
import sbt.librarymanagement.ModuleDescriptor
import sbt.librarymanagement.ModuleDescriptorConfiguration
import sbt.librarymanagement.UnresolvedWarningConfiguration
import sbt.librarymanagement.UpdateConfiguration
import sbt.ProjectMatrixExtra.*

import scala.xml.transform.{RewriteRule, RuleTransformer}

import _root_.mdoc.{DocusaurusPlugin, MdocPlugin}

lazy val consoleImports =
  settingKey[Seq[String]]("Base imports in the console")

// =================================================================================
// Settings
// =================================================================================

val scala3 = "3.10.1"

organization     := "com.github.alonsodomin.cron4s"
organizationName := "Antonio Alonso Dominguez"
description      := "CRON expression parser for Scala"
startYear        := Some(2017)
homepage         := Some(uri("https://github.com/alonsodomin/cron4s"))
licenses += License("Apache-2.0", uri("https://www.apache.org/licenses/LICENSE-2.0.txt"))
scmInfo := Some(
  ScmInfo(
    uri("https://github.com/alonsodomin/cron4s"),
    "scm:git:git@github.com:alonsodomin/cron4s.git"
  )
)
developers ++= List(
  Developer(
    "alonsodomin",
    "A. Alonso Dominguez",
    "work@alonsodomin.me",
    uri("https://github.com/alonsodomin")
  ),
  Developer(
    "i110416",
    "110416",
    "contact.110416@gmail.com",
    uri("https://github.com/i10416")
  )
)
libraryDependencySchemes += "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always
versionScheme                                        := Some("semver-spec")
evictionErrorLevel                                   := Level.Warn

// sbt-github-actions reads ThisBuild / crossScalaVersions, which defaults to
// ThisBuild / scalaVersion, so the Scala version stays build-scoped.
inThisBuild(
  scalaVersion := scala3
)

// Workflow generation is global across the build, so it stays build-scoped.
inThisBuild(GithubWorkflow.settings)

val commonSettings = Def.settings(
  scalacOptions ++= Seq(
    "-encoding",
    "UTF-8",
    "-feature",
    "-unchecked",
    "-deprecation",
    "-explain",
    "-language:postfixOps",
    "-language:implicitConversions",
    "-language:higherKinds",
    "-language:existentials",
    "-Werror",
    "-Wunused:imports",
    "-Wunused:locals",
    "-Wunused:implicits",
    "-Wunused:privates"
  ),
  Compile / console / scalacOptions := scalacOptions.value.filterNot(
    Set("-Werror")
  ),
  Test / console / scalacOptions := (Compile / console / scalacOptions).value,
  apiURL                         := Some(uri("https://alonsodomin.github.io/cron4s/api/")),
  autoAPIMappings                := true,
  Test / parallelExecution       := false,
  consoleImports                 := Seq("cron4s.*"),
  console / initialCommands      := consoleImports.value
    .map(s => s"import $s")
    .mkString("\n") + "\n"
)

lazy val commonJvmSettings = Seq(
  Test / fork := true
)

lazy val commonJsSettings = Seq(
  scalaJSLinkerConfig := scalaJSLinkerConfig.value.withModuleKind(ModuleKind.CommonJSModule),
  jsEnv               := Def.uncached(new org.scalajs.jsenv.nodejs.NodeJSEnv())
)

lazy val consoleSettings = Seq(
  consoleImports ++= Seq("java.time.*", "cron4s.lib.javatime.*")
)

lazy val publishSettings = Seq(
  publishMavenStyle      := true,
  Test / publishArtifact := false,
  // don't include scoverage as a dependency in the pom
  // see issue #980
  // this code was copied from https://github.com/mongodb/mongo-spark
  pomPostProcess := { (node: xml.Node) =>
    new RuleTransformer(new RewriteRule {
      override def transform(node: xml.Node): Seq[xml.Node] =
        node match {
          case e: xml.Elem
              if e.label == "dependency" && e.child
                .exists(child => child.label == "groupId" && child.text == "org.scoverage") =>
            Nil
          case _ => Seq(node)
        }
    }).transform(node).head
  }
)

lazy val noPublishSettings = publishSettings ++ Seq(
  publish / skip       := true,
  publishArtifact      := false,
  mimaFailOnNoPrevious := false
)

lazy val coverageSettings = Seq(
  coverageMinimumStmtTotal   := 90,
  coverageMinimumBranchTotal := 80,
  coverageFailOnMinimum      := true,
  coverageHighlighting       := true,
  coverageExcludedPackages   := "cron4s\\.bench\\..*"
)

def mimaSettings(module: String): Seq[Setting[?]] =
  Seq(
    mimaPreviousArtifacts := previousStableVersion.value
      .map(organization.value %% s"cron4s-$module" % _)
      .toSet,
    // The 0.8.2 POMs of some modules depend on cron4s-parserc_3:0.8.2, which was never
    // published. MiMa only needs the previous artifact's own jar, so tolerate the gap.
    mimaDependencyResolution := {
      val resolution = dependencyResolution.value
      val lenient    = new DependencyResolutionInterface {
        override def moduleDescriptor(config: ModuleDescriptorConfiguration): ModuleDescriptor =
          resolution.moduleDescriptor(config)
        override def update(
            module: ModuleDescriptor,
            config: UpdateConfiguration,
            unresolved: UnresolvedWarningConfiguration,
            log: sbt.util.Logger
        ) =
          resolution.update(module, config.withMissingOk(true), unresolved, log)
      }
      DependencyResolution(lenient)
    }
  )

lazy val updateChangelog =
  taskKey[Unit]("Generate the changelog page from CHANGELOG.md")

lazy val docSettings = Seq(
  mdocVariables := Map(
    "CRON4S_VERSION"       -> version.value,
    "CIRCE_VERSION"        -> Dependencies.version.circe,
    "DOOBIE_VERSION"       -> Dependencies.version.doobie,
    "DECLINE_VERSION"      -> Dependencies.version.decline,
    "JODA_TIME_VERSION"    -> Dependencies.version.jodaTime,
    "JODA_CONVERT_VERSION" -> Dependencies.version.jodaConvert,
    "MOMENTTZ_VERSION"     -> Dependencies.version.momenttz,
    "MOMENTJS_VERSION"     -> Dependencies.version.momentjs
  ),
  Test / fork := true,
  ScalaUnidoc / unidoc / target := (LocalRootProject / baseDirectory).value / "website" / "static" / "api",
  cleanFiles += (ScalaUnidoc / unidoc / target).value,
  updateChangelog := {
    val src  = (LocalRootProject / baseDirectory).value / "CHANGELOG.md"
    val dest = mdocIn.value / "changelog.md"
    IO.write(dest, "---\ntitle: Changelog\nsidebar_position: 99\n---\n\n" + IO.read(src))
  },
  docusaurusCreateSite := docusaurusCreateSite
    .dependsOn(
      Compile / unidoc,
      updateChangelog
    )
    .value,
  ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
    coreJVM,
    circeJVM,
    declineJVM,
    doobie,
    joda,
    momentjs,
    testkitJVM
  ),
  ScalaUnidoc / unidoc / scalacOptions ++= Seq(
    "-Werror",
    "-doc-source-url",
    scmInfo.value.get.browseUrl.toString + "/tree/master€{FILE_PATH}.scala",
    "-sourcepath",
    (LocalRootProject / baseDirectory).value.getAbsolutePath,
    "-groups",
    "-diagrams"
  )
)

// =================================================================================
// Top level modules
// =================================================================================

lazy val cron4s = rootProject
  .settings(commonSettings)
  .settings(noPublishSettings)
  .aggregate(cron4sJS, cron4sJVM, cron4sNative, docs, bench)

lazy val cron4sJS = (project in file(".js"))
  .settings(
    name       := "js",
    moduleName := "cron4s-js"
  )
  .settings(commonSettings *)
  .settings(commonJsSettings *)
  .settings(noPublishSettings)
  .enablePlugins(ScalaJSPlugin)
  .aggregate(coreJS, momentjs, circeJS, declineJS, testkitJS, testsJS)
  .dependsOn(
    coreJS,
    momentjs,
    circeJS,
    declineJS,
    testkitJS,
    testsJS % Test
  )

lazy val cron4sJVM = (project in file(".jvm"))
  .settings(
    name       := "jvm",
    moduleName := "cron4s-jvm"
  )
  .settings(commonSettings)
  .settings(commonJvmSettings)
  .settings(consoleSettings)
  .settings(noPublishSettings)
  .aggregate(
    coreJVM,
    joda,
    doobie,
    circeJVM,
    declineJVM,
    testkitJVM,
    testsJVM
  )
  .dependsOn(
    coreJVM,
    joda,
    doobie,
    circeJVM,
    declineJVM,
    testkitJVM,
    testsJVM % Test
  )

lazy val cron4sNative = (project in file(".native"))
  .settings(
    name       := "native",
    moduleName := "cron4s-native"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .aggregate(
    coreNative,
    circeNative,
    declineNative,
    testkitNative,
    testsNative
  )
  .dependsOn(
    coreNative,
    circeNative,
    declineNative,
    testkitNative,
    testsNative % Test
  )

lazy val docs = project
  .in(file(".docs"))
  .enablePlugins(MdocPlugin, DocusaurusPlugin, ScalaUnidocPlugin)
  .settings(
    moduleName := "cron4s-docs"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .settings(docSettings)
  .dependsOn(coreJVM, joda, doobie, circeJVM, declineJVM, testkitJVM)

// =================================================================================
// Main modules
// =================================================================================

lazy val core = (projectMatrix in file("modules/core"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "core",
    moduleName := "cron4s-core"
  )
  .settings(commonSettings)
  .settings(publishSettings)
  .settings(Dependencies.core)
  .jvmPlatform(
    Seq(scala3),
    Def.settings(commonJvmSettings, consoleSettings, Dependencies.coreJVM, mimaSettings("core"))
  )
  .jsPlatform(Seq(scala3), Def.settings(commonJsSettings, Dependencies.coreJS))
  .nativePlatform(Seq(scala3), Def.settings(Dependencies.coreNative))

lazy val coreJVM    = core.jvm(scala3)
lazy val coreJS     = core.js(scala3)
lazy val coreNative = core.native(scala3)

lazy val testkit =
  (projectMatrix in file("modules/testkit"))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "testkit",
      moduleName := "cron4s-testkit"
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.testkit)
    .jvmPlatform(
      Seq(scala3),
      Def
        .settings(commonJvmSettings, consoleSettings, Dependencies.coreJVM, mimaSettings("testkit"))
    )
    .jsPlatform(Seq(scala3), Def.settings(commonJsSettings))
    .nativePlatform(Seq(scala3), Def.settings(Dependencies.coreNative))
    .dependsOn(core)

lazy val testkitJVM    = testkit.jvm(scala3)
lazy val testkitJS     = testkit.js(scala3)
lazy val testkitNative = testkit.native(scala3)

lazy val tests = (projectMatrix in file("tests"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin)
  .settings(
    name       := "tests",
    moduleName := "cron4s-tests"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .jvmPlatform(Seq(scala3), Def.settings(commonJvmSettings, Dependencies.testsJVM))
  .jsPlatform(Seq(scala3), Def.settings(commonJsSettings, Dependencies.testsJS))
  .nativePlatform(Seq(scala3))
  .dependsOn(testkit % Test)

lazy val testsJVM    = tests.jvm(scala3)
lazy val testsJS     = tests.js(scala3)
lazy val testsNative = tests.native(scala3)

lazy val bench = (project in file("bench"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin)
  .settings(
    name       := "bench",
    moduleName := "cron4s-bench"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .settings(commonJvmSettings)
  .enablePlugins(JmhPlugin)
  .dependsOn(coreJVM)

// =================================================================================
// DateTime library extensions
// =================================================================================

lazy val joda = (project in file("modules/joda"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "joda",
    moduleName := "cron4s-joda",
    consoleImports ++= Seq("org.joda.time.*", "cron4s.lib.joda.*")
  )
  .settings(commonSettings)
  .settings(commonJvmSettings)
  .settings(publishSettings)
  .settings(Dependencies.joda)
  .settings(mimaSettings("joda"))
  .dependsOn(coreJVM, testkitJVM % Test)

lazy val momentjsEnv =
  taskKey[org.scalajs.jsenv.JSEnv]("Node.js env with moment-timezone installed")

lazy val momentjs = (project in file("modules/momentjs"))
  .enablePlugins(AutomateHeaderPlugin, ScalaJSPlugin, ScalafmtPlugin)
  .settings(commonSettings)
  .settings(commonJsSettings)
  .settings(publishSettings)
  .settings(
    name        := "momentjs",
    moduleName  := "cron4s-momentjs",
    momentjsEnv := Def.uncached {
      val dir = (Test / crossTarget).value / "npm"
      val nm  = dir / "node_modules"
      if (!nm.exists()) {
        IO.createDirectory(dir)
        IO.write(
          dir / "package.json",
          s"""{"private":true,"dependencies":{"moment-timezone":"${Dependencies.version.momenttz}"}}"""
        )
        if (
          sys.process
            .Process(Seq("npm", "install", "--silent", "--no-audit", "--no-fund"), dir)
            .! != 0
        ) sys.error("npm install failed for momentjs tests")
      }
      new org.scalajs.jsenv.nodejs.NodeJSEnv(
        org.scalajs.jsenv.nodejs.NodeJSEnv
          .Config()
          .withEnv(Map("NODE_PATH" -> nm.getAbsolutePath))
      )
    },
    Test / jsEnv := momentjsEnv.value
  )
  .settings(Dependencies.momentjs)
  .dependsOn(coreJS, testkitJS % Test)

// =================================================================================
// Extension modules
// =================================================================================

lazy val circe =
  (projectMatrix in file("modules/circe"))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "circe",
      moduleName := "cron4s-circe",
      consoleImports ++= Seq("cron4s.circe.*", "io.circe.*", "io.circe.syntax.*")
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.circe)
    .settings(mimaSettings("circe"))
    .jvmPlatform(Seq(scala3), Def.settings(commonJvmSettings, Dependencies.coreJVM))
    .jsPlatform(Seq(scala3), Def.settings(commonJsSettings))
    .nativePlatform(Seq(scala3), Def.settings(Dependencies.coreNative))
    .dependsOn(core, testkit % Test)

lazy val circeJVM    = circe.jvm(scala3)
lazy val circeJS     = circe.js(scala3)
lazy val circeNative = circe.native(scala3)

lazy val decline =
  (projectMatrix in file("modules/decline"))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "decline",
      moduleName := "cron4s-decline",
      consoleImports ++= Seq("cron4s.decline.*", "com.monovore.decline.*")
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.decline)
    .settings(mimaSettings("decline"))
    .jvmPlatform(Seq(scala3), Def.settings(commonJvmSettings, Dependencies.coreJVM))
    .jsPlatform(Seq(scala3), Def.settings(commonJsSettings))
    .nativePlatform(Seq(scala3), Def.settings(Dependencies.coreNative))
    .dependsOn(core, testkit % Test)

lazy val declineJVM    = decline.jvm(scala3)
lazy val declineJS     = decline.js(scala3)
lazy val declineNative = decline.native(scala3)

lazy val doobie = (project in file("modules/doobie"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "doobie",
    moduleName := "cron4s-doobie",
    consoleImports ++= Seq("cron4s.doobie.*", "doobie.*", "doobie.implicits.*")
  )
  .settings(commonSettings)
  .settings(publishSettings)
  .settings(commonJvmSettings)
  .settings(mimaSettings("doobie"))
  .settings(Dependencies.doobie)
  .settings(Dependencies.coreJVM)
  .dependsOn(coreJVM, testkitJVM % Test)

// =================================================================================
// Utility command aliases
// =================================================================================

def addCompoundCommandAlias(alias: String)(subcommands: String*) =
  addCommandAlias(alias, subcommands.mkString(";"))

addCompoundCommandAlias("fmt")("scalafmtSbt", "scalafmt", "Test/scalafmt")
addCompoundCommandAlias("lint")("scalafmtSbtCheck", "scalafmtCheck", "Test/scalafmtCheck")
addCommandAlias("testJVM", "cron4sJVM/test")
addCommandAlias("testJS", "cron4sJS/test")
addCommandAlias("testNative", "cron4sNative/test")
addCommandAlias("binCompatCheck", "cron4sJVM/mimaReportBinaryIssues")
addCommandAlias("validateDocs", "docs/mdoc")
addCompoundCommandAlias("validateJVM")(
  "coverage",
  "testJVM",
  "coverageReport",
  "coverageAggregate"
)
addCommandAlias("validateJS", "testJS")
addCommandAlias("validateNative", "testNative")
addCommandAlias("validateBench", "bench/compile")
addCompoundCommandAlias("validate")(
  "lint",
  "validateJS",
  "validateJVM",
  "validateNative",
  "validateBench",
  "validateDocs",
  "binCompatCheck"
)
addCompoundCommandAlias("rebuild")("clean", "validate")
