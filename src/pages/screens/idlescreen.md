---
layout: ../../layouts/Doc.astro
title: "IdleScreen"
order: 3
---

# IdleScreen

Punkt's home screen: a big clock, weekday and date, and up to three grey lines below. The clock runs by itself.

<div class="shots">
  <img src="../img/idle.png" alt="Clock, weekday and date, 3 missed calls, alarm at 6:30" width="320" height="240">
</div>

```java
IdleScreen idle = new IdleScreen(context);
idle.setLines(Arrays.asList(
    IdleScreen.Line.count(3, "Missed calls"),
    IdleScreen.Line.alarm("6:30"),
    IdleScreen.Line.of("No network").withDot()));
```

When the lines depend on the app's state, override `lines()` and call `invalidate()`. The date pattern comes from
the app's string `common_idle_date_pattern`. On other phones, call `Mp02.hideFrameClock(true)` while the idle
screen is shown.
