---
layout: ../../layouts/Doc.astro
title: "RowList"
order: 1
---

# RowList

```java
RowList list = new RowList(context);
list.setListener(listener);
list.show(page);                              // no animation
list.show(page, RowList.Transition.FORWARD);  // slides in from the right
list.show(page, RowList.Transition.BACK);     // slides in from the left
```

Showing a page replaces everything of the last one: rows, selection, title, separator, an open question, a value
being adjusted.

| Method | |
|---|---|
| `page()` | The page as shown, with the current selection. |
| `selected()`, `current()`, `size()`, `row(i)` | The selection and the rows. |
| `select(i)`, `move(d)` | Change the selection. Inert rows are skipped. |
| `replaceRow(i, row)` | Change one row; the selection stays. |
| `ask(question)` | A confirmation, see [Questions](questions.html). |
| `status(text)` | A message alone and centred on the list for 4 s. Null clears it. |
| `busy(on)` | The pulse at the bottom centre, for a running task. |
| `handleKey(event)` | For activities that pass keys themselves. |

<div class="shots">
  <img src="../img/status.png" alt="The message “Saved” centred on the list" width="320" height="240">
  <img src="../img/busy.png" alt="A list with the pulse at the bottom" width="320" height="240">
</div>

## Listener

Only `onActivate` is required.

```java
public interface Listener {
    // OK on a row
    void onActivate(RowList list, Row row, int index);
    // Back; return true if handled, false lets the activity close
    default boolean onBack(RowList list) { return false; }
    // the selection moved
    default void onSelect(RowList list, Row row, int index) { }
    // a value row changed
    default void onValueChanged(RowList list, Row row) { }
    // typed digits were not a valid value
    default void onInvalidInput(RowList list, Row row) { }
}
```

With a listener set, the focused list handles up/down, OK, Back and digits itself. Without one, call
`list.handleKey(event)` from the activity's `onKeyDown`.
