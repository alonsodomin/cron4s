---
title: "Doobie"
---

The [`doobie`](https://tpolecat.github.io/doobie/) module adds support for reading and writing `CronExpr` to a database via JDBC. Since JDBC is a JVM-only concept this module can not be used with non-JVM targets. To use it, add the corresponding dependency to your project in SBT:

```scala
libraryDependencies ++= Seq(
  "com.github.alonsodomin.cron4s" %% "cron4s-doobie" % "@CRON4S_VERSION@",

  "org.tpolecat" %% "doobie-core" % "@DOOBIE_VERSION@"
)
```

And now you will need some imports:

```scala mdoc:silent
import cron4s.CronExpr
import cron4s.doobie.given
import doobie.*
import doobie.implicits.*
```

Now define a case class that represents your database data (and which should contain a cron expression):

```scala mdoc
case class MeetingId(value: Long)
case class RecurringMeeting(subject: String, description: String, frequency: CronExpr)
```

With this, you now are capable of writing read and write queries for that given data structure:

```scala mdoc
def loadAllMeetings = {
  sql"select subject, description, frequency from meetings"
    .query[RecurringMeeting]
    .to[List]
}

def updateMeetingFrequency(meetingId: MeetingId, freq: CronExpr) = {
  sql"update meetings set frequency = $freq where meetingId = ${meetingId.value}"
    .update
    .run
}
```

For more information, go to [Doobie's User Guide](https://tpolecat.github.io/doobie/docs/01-Introduction.html).