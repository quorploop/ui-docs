---
layout: ../../layouts/Doc.astro
title: "Glyphs"
order: 3
---

# Glyphs

Each glyph takes the paint's current colour, except the state dot and the pulse (accent) and empty parts (faint).
Every method restores the paint's style, stroke, colour and text size.

| Method | |
|---|---|
| `arrow(c, p, x, baseline, size, k, arrow)` | Call-log arrow: `Arrow.INCOMING`, `OUTGOING`, `MISSED`. |
| `turn(c, p, x, baseline, size, k, turn)` | Direction of a route step in a `size` square, see below. |
| `timer(c, p, x, baseline, size, twelfths, k)` | Timer of a disappearing message: a ring, filled clockwise for 0..12 twelfths. |
| `choice(c, p, left, centerY, choice, k)` | Selection circle, 16 wide: a ring (`Choice.OFF`) or filled (`ON`). |
| `count(c, p, x, baseline, n, k)` | Count in a circle for a list line, at most 99. |
| `idleCount(c, p, x, baseline, h, n, k)` | Count in a circle on the idle screen. |
| `badge(c, p, cx, cy, diameter, text, textSize, k)` | Outlined circle with a short text. |
| `stateDot(c, p, x, baseline, size, k)` | Accent dot left of a line of text. |
| `dot(c, p, cx, cy, r, color)` | A plain filled dot. |
| `pulse(c, p, x, y, k)` | The working sign. Redraw every 50 ms. |
| `bell(c, p, x, baseline, h)` | Bell in front of the alarm time. |
| `dots(c, p, x, centerY, value, max, r, spacing)` | Dot scale. Large: r 4.5, spacing 15; in lines: r 3, spacing 9. |
| `pageDots(c, p, x, centerY, active, max, r, spacing)` | Like `dots`, only one dot lit. |
| `battery(…)`, `signal(…)`, `wifi(…)` | Status icons, right-aligned. |

`choiceWidth(k)`, `countWidth(k)` and `dotsWidth(max, r, spacing)` give the widths for layout.

## Turn

`de.quorploop.mp02.ui.Turn` is the direction of a step on a route: `STRAIGHT`, `LEFT`, `RIGHT`, `SLIGHT_LEFT`,
`SLIGHT_RIGHT`, `SHARP_LEFT`, `SHARP_RIGHT`, `U_TURN`, `ROUNDABOUT`, `START` and `DESTINATION`. `Glyphs.turn` draws a
stroke from the standpoint at the bottom into the new direction, with a head at its end. `START` is a dot (here I am)
and `DESTINATION` a ring, as on the map. Rows show it with `Row.Builder.turn`, and the map's footer with
`MapView.Footer`.
