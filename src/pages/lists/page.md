---
layout: ../../layouts/Doc.astro
title: "Page"
order: 2
---

# Page

Immutable. Build one with `Page.of(rows…)`, change one with `page.toBuilder()`.

```java
Page.of(rows)
    .select(2)
    .title("Settings")      // white, small, right over the selection
    .separator(2)           // hairline above row 2: commands on top, content below
    .empty("No messages")   // shown grey and centred while there are no rows
    .blackBackground()      // as Punkt's settings and clock pages
    .build();
```

`offset(points)` moves the whole list down; `background(argb)` sets an own colour.

<div class="shots">
  <img src="../img/title.png" alt="The menu title “Sort by” over the selected row" width="320" height="240">
  <img src="../img/separator.png" alt="A hairline between “New message” and the conversations" width="320" height="240">
</div>
