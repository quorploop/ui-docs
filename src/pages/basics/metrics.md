---
layout: ../../layouts/Doc.astro
title: "Metrics"
order: 3
---

# Metrics

Measures in points of the MP02. Text sizes and vertical measures are multiplied by the font-scale factor
`k = Metrics.scale(context)` (the system font scale, clamped to 0.85–1.25). The left edges and `EDGE` are plain
pixels.

| Constant | Value | |
|---|---|---|
| `ANCHOR` | 84 | Top of the selected line. |
| `FOCUS_HEIGHT`, `FOCUS_TEXT`, `FOCUS_X` | 56, 40, 5 | The selected line. |
| `ROW_HEIGHT`, `ROW_TEXT`, `ROW_X` | 32, 24, 30 | Every other line. |
| `EDGE` | 6 | Right margin of text and marks. |
| `HEADER_ABOVE` | 47 | Baseline of the small line over the selection, above the anchor baseline. |
| `STATE_ABOVE` | 44 | Baseline of the state line of event screens. |
| `SUB_FIRST`, `SUB_SECOND` | 40, 72 | Baselines of the two lines under the selection. |
| `BIG_TEXT` | 77 | Big digits. |
| `BOTTOM_LINE` | 22 | Space at the bottom for the pulse. |
| `DESIGN_WIDTH` | 320 | Width all layouts are drawn for. |

For views of different heights, `anchorTop(height)` gives the top of the selected line (84 on the MP02, 116 at 427,
148 at 480), `anchorBaseline(view, k)` its baseline in pixels, and `shiftDown(view, k)` how far a screen laid out
from the top must move down to meet it (0 on the MP02).
