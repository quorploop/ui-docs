---
layout: ../../layouts/Doc.astro
title: "Custom drawing"
order: 8
---

# Custom drawing

Subclass `RowList` and override `onDrawRow`. It is called after each row is drawn, with where the row stands.

```java
class Calls extends RowList {
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    Calls(Context c) { super(c); }

    @Override protected void onDrawRow(Canvas c, Row row, RowLayout at) {
        if (!at.selected || !isRecording(row)) return;
        Glyphs.stateDot(c, paint, at.textRight + 8 * k, at.baseline, at.textSize, k);
    }
}
```

`RowLayout` has `index`, `selected`, `top`, `bottom`, `baseline`, `textLeft`, `textRight` and `textSize`, in pixels.
It is only valid during the call; `rowLayout(i)` returns a copy at any time, and `rowsTop()` the top of the first
row.
