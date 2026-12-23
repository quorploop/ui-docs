---
layout: ../../layouts/Doc.astro
title: "HeadsUp"
order: 4
---

# HeadsUp

Something arrives while an app is open. It takes the whole screen for 4 s; OK opens it.

<div class="shots">
  <img src="../img/headsup.png" alt="New message from Anna Berger: Running ten minutes late, start without me." width="320" height="240">
</div>

```java
HeadsUp h = new HeadsUp(context);
h.setListener(x -> openThread());
h.show("New message", 2, "Anna Berger", "Are you coming tonight?");
h.afterTimeout(() -> removeHeadsUp());
```

The count is shown in a circle from 2.
