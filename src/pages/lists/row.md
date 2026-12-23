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
