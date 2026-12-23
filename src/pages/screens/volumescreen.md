---
layout: ../../layouts/Doc.astro
title: "VolumeScreen"
order: 10
---

# VolumeScreen

The volume as Punkt shows it: only the number, 77 and centred, never a slider.

<div class="shots">
  <img src="../img/volume.png" alt="The number 4 big and centred" width="320" height="240">
</div>

```java
VolumeScreen volume = VolumeScreen.over(activity);   // after setContentView

volume.showBrief(level);   // with grey bands, gone 2 s after the last call
volume.showPage(level);    // a page that stays until hide()
```

It only draws. Changing the volume, choosing the stream and the confirming tone are up to the app.
`VolumeScreen.draw(…)` draws the same in an app's own view.
