resolvers += "Typesafe Repository" at "https://repo.typesafe.com/typesafe/releases/"

addSbtPlugin("org.scala-js"       % "sbt-scalajs"                   % "1.23.0")
addSbtPlugin("org.portable-scala" % "sbt-scalajs-crossproject"      % "1.4.0")
addSbtPlugin("org.portable-scala" % "sbt-scala-native-crossproject" % "1.4.0")
addSbtPlugin("org.scala-native"   % "sbt-scala-native"              % "0.5.14")
addSbtPlugin("org.scoverage"      % "sbt-scoverage"                 % "2.4.5")
addSbtPlugin("com.github.sbt"     % "sbt-jmh"                       % "0.4.9")
addSbtPlugin("com.47deg"          % "sbt-microsites"                % "1.4.4")
addSbtPlugin("com.github.sbt"     % "sbt-unidoc"                    % "0.6.1")
addSbtPlugin("com.typesafe"       % "sbt-mima-plugin"               % "1.2.1")
addSbtPlugin("com.github.sbt"     % "sbt-header"                    % "5.11.0")
addSbtPlugin("org.scalameta"      % "sbt-scalafmt"                  % "2.6.2")
addSbtPlugin("com.github.sbt"     % "sbt-ci-release"                % "1.12.1")
addSbtPlugin("ch.epfl.scala"      % "sbt-scalajs-bundler"           % "0.21.1")
addSbtPlugin("com.github.sbt"     % "sbt-github-actions"            % "0.33.0")
libraryDependencySchemes += "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always
