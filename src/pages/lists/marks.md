---
layout: ../../layouts/Doc.astro
title: "Marks"
order: 4
---

# Marks

Marks stand at the right end of a row, laid out from the right edge in the order given: the last one is rightmost.

| Mark | Shown | |
|---|---|---|
| `Mark.text("19:56")` | unselected rows | A short grey value. |
| `Mark.count(3)` | all rows | Unread count in a circle, at most 99. |
| `Mark.letter("D")` | all rows | One letter in a circle, e.g. a draft. |
| `Mark.dots(4, 10)` | unselected rows | A dot scale. |
| `Mark.choice(Choice.ON)` | all rows | Selection circle, as in Punkt's recipient picker. |
| `Mark.colorDot(argb)` | all rows | A colour sample, right after the text. |

<div class="shots">
  <img src="../img/badges.png" alt="Rows with an unread count, a draft letter and times" width="320" height="240">
  <img src="../img/colors.png" alt="Colour dots and selection circles" width="320" height="240">
  <img src="../img/dots.png" alt="Rows with dot scales" width="320" height="240">
</div>

Toggling a selection circle on OK:

```java
@Override public void onActivate(RowList l, Row row, int i) {
    l.replaceRow(i, row.toBuilder().choice(row.choice().toggled()).build());
}
```
