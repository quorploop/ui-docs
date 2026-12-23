---
layout: ../../layouts/Doc.astro
title: "Text rows"
order: 6
---

# Text rows

Selected, a text row has a text field on the selection. The list needs a `FrameLayout` as its parent for this.

<div class="shots">
  <img src="../img/text.png" alt="The text row “Add number” selected, with a cursor" width="320" height="240">
</div>

```java
// the hint in the empty field
Row.text(null, "Add number", InputType.TYPE_CLASS_PHONE).build();
// with a label, and the input mode at the right end
Row.text("Name", "Name", InputType.TYPE_CLASS_TEXT).mode("Abc").build();
```

`row.enteredText()` is what was typed, `row.text()` the text as shown. `entered(text)` fills it in advance. To use
your own field, place a `TextField` over the list and pass it to `list.setTextField(field)`.
