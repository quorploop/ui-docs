---
layout: ../../layouts/Doc.astro
title: "Draw"
order: 2
---

# Draw

Whole elements. The caller paints the background.

| Method | |
|---|---|
| `centered(c, p, w, h, k, text, color)` | Text alone and centred, at most two lines of 24: `foreground()` for a message, `dim()` for an empty list. |
| `statusLine(c, view, p, k, text, dot)` | The state line over the anchor line ("Incoming call"), with the accent dot in front if `dot`. |
| `footer(c, view, p, k, left, right)` | A small text on each side of the bottom edge. Redraws at the full minute. |
| `pulseBottom(c, p, view, k)` | The pulse at the bottom centre; redraws the view every 50 ms. |
