---
layout: ../../layouts/Doc.astro
title: "Row"
order: 3
---

# Row

Immutable. Change a row with `row.toBuilder()…build()` and `list.replaceRow(i, row)`.

| Factory | |
|---|---|
| `Row.plain(text)` | A menu line. |
| `Row.of(text)` | A builder for a line with more. |
| `Row.value(label, value)` | A setting with a fixed value. |
| `Row.value(label, model)` | A setting adjusted in the list. |
| `Row.text(label, hint, inputType)` | A text field when selected. |

| Builder | |
|---|---|
| `sub(text)` | Second text under the selected row, up to two lines; the rest scrolls. |
| `label(text)` | Small white line over the selected row ("Today at 19:56"). |
| `labelCount(n)` | Count in a circle after the label, shown from 2. |
| `arrow(Arrow)` | `INCOMING`, `OUTGOING` or `MISSED`, in front of the row. |
| `turn(Turn)` | The direction of a route step: in the margin when unselected, in front of the text when selected. |
| `dot()` | The state dot of the item that plays: left of the text, or in front of the second line when selected. |
| `mark(m)`, `marks(m…)` | Marks at the right end, see [Marks](marks.html). |
| `choice(Choice)` | Sets the selection circle. |
| `tag(object)` | Anything of the app, e.g. what the row stands for. |
| `inert()` | Not selectable; up/down skip it. |

```java
Row.of("Anna Berger")
    .arrow(Arrow.MISSED)
    .label("Today at 19:56")
    .mark(Mark.text("19:56"))
    .tag(contactId)
    .build();
```

A step of a route, as in the gallery's "Steps":

<div class="shots">
  <img src="../img/steps.png" alt="Route steps with turn arrows in the margin; Grimmaische Straße selected with a left-turn arrow in front" width="320" height="240">
</div>

```java
Row.of("Turn left into Karl-Liebknecht-Str.")
    .label("In 120 m")
    .turn(Turn.LEFT)
    .mark(Mark.text("120 m"))
    .build();
```

A `\n` in the `sub` text ends its first line there.
