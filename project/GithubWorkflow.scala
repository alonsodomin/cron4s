import sbtghactions.GenerativePlugin.autoImport._

object GithubWorkflow {
  val DefaultJVM = JavaSpec(JavaSpec.Distribution.Temurin, "25")

  val IsJvm    = "matrix.platform == 'jvm'"
  val IsJs     = "matrix.platform == 'js'"
  val IsNative = "matrix.platform == 'native'"

  def settings =
    Seq(
      githubWorkflowJavaVersions := Seq(
        JavaSpec(JavaSpec.Distribution.Temurin, "17"),
        JavaSpec(JavaSpec.Distribution.Temurin, "21"),
        DefaultJVM
      ),
      githubWorkflowTargetBranches := Seq("master"),
      githubWorkflowTargetTags ++= Seq("v*"),
      githubWorkflowPublishTargetBranches := Seq(
        RefPredicate.StartsWith(Ref.Tag("v")),
        RefPredicate.Equals(Ref.Branch("master"))
      ),
      githubWorkflowPublish := Seq(
        WorkflowStep.Sbt(
          List("ci-release"),
          name = Some("Publish library"),
          env = Map(
            "PGP_PASSPHRASE"    -> "${{ secrets.PGP_PASSPHRASE }}",
            "PGP_SECRET"        -> "${{ secrets.PGP_SECRET }}",
            "SONATYPE_PASSWORD" -> "${{ secrets.SONATYPE_PASSWORD }}",
            "SONATYPE_USERNAME" -> "${{ secrets.SONATYPE_USERNAME }}"
          )
        )
      ),
      githubWorkflowBuildMatrixAdditions += "platform" -> List("jvm", "js", "native"),
      githubWorkflowBuildMatrixExclusions ++=
        githubWorkflowJavaVersions.value.filterNot(Set(DefaultJVM)).flatMap { java =>
          Seq(
            MatrixExclude(Map("platform" -> "js", "java" -> java.render)),
            MatrixExclude(Map("platform" -> "native", "java" -> java.render))
          )
        },
      githubWorkflowArtifactUpload := false,
      githubWorkflowAddedJobs += WorkflowJob(
        id = "docs",
        name = "Publish Docs",
        steps = githubWorkflowJobSetup.value.toList ++ Seq(
          WorkflowStep.Use(
            UseRef.Public("actions", "setup-node", "v4"),
            params = Map(
              "node-version"          -> "24",
              "cache"                 -> "yarn",
              "cache-dependency-path" -> "website/yarn.lock"
            ),
            name = Some("Setup Node.js")
          ),
          WorkflowStep.Run(
            List("corepack enable"),
            name = Some("Enable Corepack")
          ),
          WorkflowStep.Sbt(
            List("docs/docusaurusCreateSite"),
            name = Some("Build docs")
          ),
          WorkflowStep.Use(
            UseRef.Public("peaceiris", "actions-gh-pages", "v4"),
            params = Map(
              "github_token" -> "${{ secrets.GITHUB_TOKEN }}",
              "publish_dir"  -> "./website/build"
            ),
            name = Some("Publish docs")
          )
        ),
        cond = Some("github.event_name == 'push' && startsWith(github.ref, 'refs/tags/')"),
        permissions = Some(
          Permissions.Specify(Map(PermissionScope.Contents -> PermissionValue.Write))
        ),
        scalas = List(githubWorkflowScalaVersions.value.head),
        javas = List(DefaultJVM),
        needs = List("build")
      ),
      githubWorkflowBuild := Seq(
        WorkflowStep.Sbt(
          List("lint"),
          name = Some("Lint source code")
        ),
        WorkflowStep
          .Sbt(List("validateJS"), name = Some("Validate JavaScript"), cond = Some(IsJs)),
        WorkflowStep.Sbt(
          List("validateJVM", "validateBench"),
          name = Some("Validate JVM"),
          cond = Some(IsJvm)
        ),
        WorkflowStep.Sbt(
          List("validateNative"),
          name = Some("Validate Native"),
          cond = Some(IsNative)
        ),
        WorkflowStep.Sbt(
          List("validateDocs"),
          name = Some("Validate documentation examples"),
          cond = Some(IsJvm)
        ),
        WorkflowStep.Sbt(
          List("clean", "binCompatCheck"),
          name = Some("Binary compatibility ${{ matrix.scala }}"),
          cond = Some(IsJvm)
        )
      )
    )

}
