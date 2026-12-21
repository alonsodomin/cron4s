---
title: "Circe"
---

The [`circe`](http://circe.io) extension adds the possibility of using `CronExpr` in JSON messages. To use it
just add the following to your dependencies:

```scala
libraryDependencies ++= Seq(
  "com.github.alonsodomin.cron4s" %% "cron4s-circe" % "@CRON4S_VERSION@",

  "io.circe" %% "circe-core" % "@CIRCE_VERSION@"
)
```

And add the correct import:

```scala mdoc:silent
import cron4s.*
import cron4s.circe.given
import io.circe.*
import io.circe.syntax.*
```

This should be enough to be able to encode and decode cron expressions as JSON with Circe:

```scala mdoc
val cron = Cron.unsafeParse("10-35 2,4,6 * ? * *")

val jsonCron = cron.asJson
jsonCron.as[CronExpr]
```