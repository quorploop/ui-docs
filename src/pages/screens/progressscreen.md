---
layout: ../../layouts/Doc.astro
title: "ProgressScreen"
order: 5
---

# ProgressScreen

Progress or a level as a row of dots on the anchor line, a white line above it, a grey line below. While the work
runs, the pulse breathes at the bottom.

<div class="shots">
  <img src="../img/progress.png" alt="Syncing calendar: a row of dots, the count of events below" width="320" height="240">
</div>

```java
ProgressScreen p = new ProgressScreen(context);
p.show("Syncing calendar", 4, 10, "12 of 30", true);   // title, value, max, caption, working
```

`setScale(scale)` draws something else instead of the dots, such as a waveform:

```java
p.setScale((canvas, paint, left, right, centerY, k) -> {
    // draw between left and right, centred on centerY
});
```

For time and volume use `BigNumber` and `VolumeScreen`.
