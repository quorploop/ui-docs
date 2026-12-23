---
layout: ../../layouts/Doc.astro
title: "BigNumber"
order: 1
---

# BigNumber

A big number as Punkt's stopwatch and timer: 77 and centred, a grey line below.

<div class="shots">
  <img src="../img/big.png" alt="A timer big and centred, “Pause” below with a dot" width="320" height="240">
</div>

```java
BigNumber n = new BigNumber(context);
n.show("4:59", "Pause", true);           // number, caption, state dot in front of the caption
n.show("1:23", ".45", "Pause", true);    // with a suffix in half size
```

The number gets smaller until it fits. `show` redraws only when something changed, so a subclass may call it from
`onDraw` for a running time.
