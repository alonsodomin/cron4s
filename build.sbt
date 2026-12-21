import com.typesafe.tools.mima.core._
import com.typesafe.tools.mima.plugin.MimaPlugin.mimaDefaultSettings
import microsites._
import sbt.librarymanagement.DependencyResolution
import sbt.librarymanagement.DependencyResolutionInterface
import sbt.librarymanagement.ModuleDescriptor
import sbt.librarymanagement.ModuleDescriptorConfiguration
import sbt.librarymanagement.UnresolvedWarningConfiguration
import sbt.librarymanagement.UpdateConfiguration
import sbtcrossproject.CrossPlugin.autoImport.{crossProject, CrossType}

import scala.xml.transform.{RewriteRule, RuleTransformer}

lazy val consoleImports =
  settingKey[Seq[String]]("Base imports in the console")

// =================================================================================
// Settings
// =================================================================================

Global / onChangedBuildSource := ReloadOnSourceChanges

inThisBuild(
  Seq(
    organization     := "com.github.alonsodomin.cron4s",
    organizationName := "Antonio Alonso Dominguez",
    description      := "CRON expression parser for Scala",
    startYear        := Some(2017),
    scalaVersion     := "3.10.1",
    homepage         := Some(url("https://github.com/alonsodomin/cron4s")),
    licenses += ("Apache-2.0", url("https://www.apache.org/licenses/LICENSE-2.0.txt")),
    scmInfo := Some(
      ScmInfo(
        url("https://github.com/alonsodomin/cron4s"),
        "scm:git:git@github.com:alonsodomin/cron4s.git"
      )
    ),
    developers ++= List(
      Developer(
        "alonsodomin",
        "A. Alonso Dominguez",
        "work@alonsodomin.me",
        url("https://github.com/alonsodomin")
      ),
      Developer(
        "i110416",
        "110416",
        "contact.110416@gmail.com",
        url("https://github.com/i10416")
      )
    ),
    libraryDependencySchemes += "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always,
    versionScheme                                        := Some("semver-spec")
  ) ++ GithubWorkflow.settings
)

val commonSettings = Def.settings(
  scalacOptions ++= Seq(
    "-encoding",
    "UTF-8",
    "-feature",
    "-unchecked",
    "-deprecation",
    "-explaintypes",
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
  apiURL                         := Some(url("https://alonsodomin.github.io/cron4s/api/")),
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
  Global / scalaJSStage := FastOptStage,
  scalaJSLinkerConfig   := scalaJSLinkerConfig.value.withModuleKind(ModuleKind.CommonJSModule),
  jsEnv                 := new org.scalajs.jsenv.nodejs.NodeJSEnv()
)

lazy val consoleSettings = Seq(
  consoleImports ++= Seq("java.time._", "cron4s.lib.javatime._")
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

lazy val docsMappingsAPIDir =
  settingKey[String]("Name of subdirectory in site target directory for api docs")

lazy val docSettings = Seq(
  micrositeName                          := "Cron4s",
  micrositeDescription                   := "Scala CRON Parser",
  micrositeHighlightTheme                := "atom-one-light",
  micrositeAuthor                        := "Antonio Alonso Dominguez",
  micrositeGithubOwner                   := "alonsodomin",
  micrositeGithubRepo                    := "cron4s",
  micrositeGitterChannel                 := true,
  micrositeUrl                           := "https://www.alonsodomin.me",
  micrositeBaseUrl                       := "/cron4s",
  micrositeHomepage                      := "https://www.alonsodomin.me/cron4s/",
  micrositeDocumentationUrl              := "/cron4s/api/cron4s/index.html",
  micrositeDocumentationLabelDescription := "API Documentation",
  micrositeExtraMdFiles                  := Map(
    file("CHANGELOG.md") -> ExtraMdFileConfig(
      "changelog.md",
      "page",
      Map(
        "title"    -> "Change Log",
        "section"  -> "changelog",
        "position" -> "3"
      )
    )
  ),
  micrositePushSiteWith := {
    if (githubIsWorkflowBuild.value) GitHub4s else GHPagesPlugin
  },
  micrositeGithubToken := sys.env.get("GITHUB_TOKEN"),
  micrositeConfigYaml  := ConfigYml(
    yamlCustomProperties = Map(
      "cron4sVersion"      -> version.value,
      "circeVersion"       -> Dependencies.version.circe,
      "doobieVersion"      -> Dependencies.version.doobie,
      "declineVersion"     -> Dependencies.version.decline,
      "jodaTimeVersion"    -> Dependencies.version.jodaTime,
      "jodaConvertVersion" -> Dependencies.version.jodaConvert,
      "momenttzVersion"    -> Dependencies.version.momenttz,
      "momentjsVersion"    -> Dependencies.version.momentjs
    )
  ),
  mdocIn             := sourceDirectory.value / "main" / "mdoc",
  Test / fork        := true,
  docsMappingsAPIDir := "api",
  addMappingsToSiteDir(
    ScalaUnidoc / packageDoc / mappings,
    docsMappingsAPIDir
  ),
  ghpagesNoJekyll                            := false,
  git.remoteRepo                             := "https://github.com/alonsodomin/cron4s.git",
  ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
    core.jvm,
    circe.jvm,
    decline.jvm,
    doobie,
    joda,
    momentjs,
    testkit.jvm
  ),
  ScalaUnidoc / unidoc / scalacOptions ++= Seq(
    "-Xfatal-warnings",
    "-doc-source-url",
    scmInfo.value.get.browseUrl + "/tree/master€{FILE_PATH}.scala",
    "-sourcepath",
    (LocalRootProject / baseDirectory).value.getAbsolutePath,
    "-groups",
    "-diagrams"
  )
)

// =================================================================================
// Top level modules
// =================================================================================

lazy val cron4s = (project in file("."))
  .settings(commonSettings)
  .settings(noPublishSettings)
  .aggregate(cron4sJS, cron4sJVM, cron4sNative, docs, bench)

lazy val cron4sJS = (project in file(".js"))
  .settings(
    name       := "js",
    moduleName := "cron4s-js"
  )
  .settings(commonSettings: _*)
  .settings(commonJsSettings: _*)
  .settings(noPublishSettings)
  .enablePlugins(ScalaJSPlugin)
  .aggregate(core.js, momentjs, circe.js, decline.js, testkit.js, tests.js)
  .dependsOn(
    core.js,
    momentjs,
    circe.js,
    decline.js,
    testkit.js,
    tests.js % Test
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
    core.jvm,
    joda,
    doobie,
    circe.jvm,
    decline.jvm,
    testkit.jvm,
    tests.jvm
  )
  .dependsOn(
    core.jvm,
    joda,
    doobie,
    circe.jvm,
    decline.jvm,
    testkit.jvm,
    tests.jvm % Test
  )

lazy val cron4sNative = (project in file(".native"))
  .settings(
    name       := "native",
    moduleName := "cron4s-native"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .aggregate(
    core.native,
    circe.native,
    decline.native,
    testkit.native,
    tests.native
  )
  .dependsOn(
    core.native,
    circe.native,
    decline.native,
    testkit.native,
    tests.native % Test
  )

lazy val docs = project
  .enablePlugins(MicrositesPlugin, ScalaUnidocPlugin, GhpagesPlugin)
  .settings(
    moduleName := "cron4s-docs"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .settings(docSettings)
  .dependsOn(core.jvm, joda, doobie, circe.jvm, decline.jvm, testkit.jvm)

// =================================================================================
// Main modules
// =================================================================================

lazy val core = (crossProject(JSPlatform, JVMPlatform, NativePlatform) in file("modules/core"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "core",
    moduleName := "cron4s-core"
  )
  .settings(commonSettings)
  .settings(publishSettings)
  .settings(Dependencies.core)
  .jsSettings(commonJsSettings)
  .jsSettings(Dependencies.coreJS)
  .jvmSettings(commonJvmSettings)
  .jvmSettings(consoleSettings)
  .jvmSettings(Dependencies.coreJVM)
  .jvmSettings(mimaSettings("core"))
  .nativeSettings(Dependencies.coreNative)

lazy val testkit =
  (crossProject(JSPlatform, JVMPlatform, NativePlatform) in file("modules/testkit"))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "testkit",
      moduleName := "cron4s-testkit"
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.testkit)
    .jsSettings(commonJsSettings)
    .jvmSettings(commonJvmSettings)
    .jvmSettings(consoleSettings)
    .jvmSettings(Dependencies.coreJVM)
    .jvmSettings(mimaSettings("testkit"))
    .nativeSettings(Dependencies.coreNative)
    .dependsOn(core)

lazy val tests = (crossProject(JSPlatform, JVMPlatform, NativePlatform) in file("tests"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin)
  .settings(
    name       := "tests",
    moduleName := "cron4s-tests"
  )
  .settings(commonSettings)
  .settings(noPublishSettings)
  .jsSettings(commonJsSettings)
  .jsSettings(Dependencies.testsJS)
  .jvmSettings(commonJvmSettings)
  .jvmSettings(Dependencies.testsJVM)
  .dependsOn(testkit % Test)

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
  .dependsOn(core.jvm)

// =================================================================================
// DateTime library extensions
// =================================================================================

lazy val joda = (project in file("modules/joda"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "joda",
    moduleName := "cron4s-joda",
    consoleImports ++= Seq("org.joda.time._", "cron4s.lib.joda._")
  )
  .settings(commonSettings)
  .settings(commonJvmSettings)
  .settings(publishSettings)
  .settings(Dependencies.joda)
  .settings(mimaSettings("joda"))
  .dependsOn(core.jvm, testkit.jvm % Test)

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
    momentjsEnv := {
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
  .dependsOn(core.js, testkit.js % Test)

// =================================================================================
// Extension modules
// =================================================================================

lazy val circe =
  (crossProject(JSPlatform, JVMPlatform, NativePlatform).crossType(CrossType.Pure) in file(
    "modules/circe"
  ))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "circe",
      moduleName := "cron4s-circe",
      consoleImports ++= Seq("cron4s.circe._", "io.circe._", "io.circe.syntax._")
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.circe)
    .settings(mimaSettings("circe"))
    .jvmSettings(commonJvmSettings)
    .jvmSettings(Dependencies.coreJVM)
    .jsSettings(commonJsSettings)
    .nativeSettings(Dependencies.coreNative)
    .dependsOn(core, testkit % Test)

lazy val decline =
  (crossProject(JSPlatform, JVMPlatform, NativePlatform).crossType(CrossType.Pure) in file(
    "modules/decline"
  ))
    .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
    .settings(
      name       := "decline",
      moduleName := "cron4s-decline",
      consoleImports ++= Seq("cron4s.decline._", "com.monovore.decline._")
    )
    .settings(commonSettings)
    .settings(publishSettings)
    .settings(Dependencies.decline)
    .settings(mimaSettings("decline"))
    .jvmSettings(commonJvmSettings)
    .jvmSettings(Dependencies.coreJVM)
    .jsSettings(commonJsSettings)
    .nativeSettings(Dependencies.coreNative)
    .dependsOn(core, testkit % Test)

lazy val doobie = (project in file("modules/doobie"))
  .enablePlugins(AutomateHeaderPlugin, ScalafmtPlugin, MimaPlugin)
  .settings(
    name       := "doobie",
    moduleName := "cron4s-doobie",
    consoleImports ++= Seq("cron4s.doobie._", "doobie._", "doobie.implicits._")
  )
  .settings(commonSettings)
  .settings(publishSettings)
  .settings(commonJvmSettings)
  .settings(mimaSettings("doobie"))
  .settings(Dependencies.doobie)
  .settings(Dependencies.coreJVM)
  .dependsOn(core.jvm, testkit.jvm % Test)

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
  "binCompatCheck"
)
addCompoundCommandAlias("rebuild")("clean", "validate")
