# cron4s – Agent guidance

## Build

- **SBT 2.1.4**, builds **Scala 3.10.1** on **JVM, JS, Native**
- `sbt test` runs all platforms; `sbt testJVM` / `testJS` / `testNative` for a single platform
- **Tests run sequentially** (`parallelExecution := false`)  
- **JVM tests forked** (`Test / fork := true`); `.jvmopts` sets `-Xms1G -Xmx6G`
- Coverage threshold: 90% stmt / 80% branch (fails if below)

## Validation pipeline

```
sbt lint            # scalafmtSbtCheck + scalafmtCheck + Test/scalafmtCheck
sbt validate        # lint -> test all platforms -> bench/compile -> binCompatCheck
sbt rebuild         # clean -> validate
sbt fmt             # scalafmtSbt + scalafmt + Test/scalafmt
```

`sbt validateJVM` also runs coverage (scoverage). `sbt binCompatCheck` runs MiMa.

## CI & publishing

- **CI workflow is hand-maintained** – edit `.github/workflows/ci.yml` directly. Jobs run inside a Nix shell: the build matrix selects a `jdk17`/`jdk21`/`jdk25` dev shell through `DEV_SHELL_NAME`, which `.envrc` forwards to the flake (`default` is an alias for `jdk25`).
- Publishing via `sbt-ci-release`: tags push to Maven Central, master commits → snapshots.

## Key module layout

| dir | module | platforms |
|---|---|---|
| `modules/core` | cron4s-core | JVM+JS+Native |
| `modules/parser` | cron4s-parser | JVM+JS+Native |
| `modules/parserc` | cron4s-parserc (parser combinators) | JVM+JS+Native |
| `modules/atto` | cron4s-atto (atto parsers) | JVM+JS |
| `modules/testkit` | cron4s-testkit | JVM+JS+Native |
| `modules/circe` | cron4s-circe | JVM+JS+Native |
| `modules/decline` | cron4s-decline | JVM+JS+Native |
| `modules/doobie` | cron4s-doobie | JVM only |
| `modules/joda` | cron4s-joda | JVM only |
| `modules/momentjs` | cron4s-momentjs | JS only |
| `bench/` | JMH benchmarks (via sbt-jmh) | JVM only |
| `tests/` | cross-tests | JVM+JS+Native |

## Style

- scalafmt 3.11.5, dialect `scala3` everywhere, `maxColumn = 100`, `style = defaultWithAlign`
- `-Werror` on by default (relaxed in console), plus `-Wunused:imports,locals,implicits,privates`
- Prefer context bounds (`[A: TC]`) over `using` clauses when the constraint is a single
  typeclass applied to a single type parameter. Use `using` for multi-parameter typeclasses,
  constraints on concrete types, and non-typeclass parameters.

## Benchmarks

```sh
sbt "bench/jmh:run -r 2 -i 10 -w 2 -wi 10 -f 1 -t 1 cron4s.bench.*Benchmark"
```

Also via `./runBench.sh [name]`.

## Docs site

```sh
sbt "docs/docusaurusCreateSite"
```

Requires Node.js and Yarn (provided by `nix develop`). Uses mdoc and Docusaurus.

## MiMA

Binary compatibility checked for published modules. Exclusions in `mima.sbt`. Run `sbt binCompatCheck` (aliased to `cron4sJVM/mimaReportBinaryIssues`).
