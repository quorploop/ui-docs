---
layout: ../layouts/Doc.astro
sections: drawing
title: Drawing
---

# Drawing

For an app's own views, so they look like the views of the library. All glyphs are drawn in code, in MP02 points
times `k = Metrics.scale(context)`. Draw on the UI thread only.

# Example

```java
class Recording extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final float k;

    Recording(Context c) {
        super(c);
        k = Metrics.scale(c);
        p.setTypeface(Fonts.get(c));
    }

    @Override protected void onDraw(Canvas c) {
        c.drawColor(Theme.background());
        Draw.statusLine(c, this, p, k, "Recording", true);
        p.setTextSize(Metrics.FOCUS_TEXT * k);
        p.setColor(Theme.foreground());
        c.drawText("0:42", Metrics.FOCUS_X, Metrics.anchorBaseline(this, k), p);
        Draw.pulseBottom(c, p, this, k);
    }
}