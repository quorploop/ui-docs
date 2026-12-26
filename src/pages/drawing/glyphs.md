---
layout: ../../layouts/Doc.astro
title: "Glyphs"
order: 3
---

# Glyphs

Each glyph takes the paint's current colour, except the state dot and the pulse (accent) and empty parts (faint).
Every method restores the paint's style, stroke, colour and text size. The square ones are all shown the same size, not
to scale with each other. They show the paint's colour as white (an unselected row draws its arrow dim, for example) and amber as the accent.

| | Method | |
|---|---|---|
| <span class="glyphs"><img src="../img/glyphs/arrow-in.svg" alt="In" width="36" height="36"> <img src="../img/glyphs/arrow-out.svg" alt="Out" width="36" height="36"> <img src="../img/glyphs/arrow-missed.svg" alt="Missed" width="36" height="36"></span> | `arrow(c, p, x, baseline, size, k, arrow)` | Call-log arrow: `Arrow.IN`, `OUT`, `MISSED`. |
| <span class="glyphs"><img src="../img/glyphs/turn-left.svg" alt="Left" width="36" height="36"></span> | `turn(c, p, x, baseline, size, k, turn)` | Direction of a route step in a `size` square, see [Turn](#turn). |
| <span class="glyphs"><img src="../img/glyphs/timer-12.svg" alt="Full" width="36" height="36"> <img src="../img/glyphs/timer-9.svg" alt="9 of 12" width="36" height="36"> <img src="../img/glyphs/timer-6.svg" alt="6 of 12" width="36" height="36"> <img src="../img/glyphs/timer-3.svg" alt="3 of 12" width="36" height="36"> <img src="../img/glyphs/timer-0.svg" alt="Empty" width="36" height="36"></span> | `timer(c, p, x, baseline, size, twelfths, k)` | Timer of a disappearing message: a ring, filled clockwise for 0..12 twelfths. |
| <span class="glyphs"><img src="../img/glyphs/choice-off.svg" alt="Off" width="36" height="36"> <img src="../img/glyphs/choice-on.svg" alt="On" width="36" height="36"></span> | `choice(c, p, left, centerY, choice, k)` | Selection circle, 16 wide: a ring (`Choice.OFF`) or filled (`ON`). |
| <span class="glyphs"><img src="../img/glyphs/count.svg" alt="3" width="36" height="36"></span> | `count(c, p, x, baseline, n, k)` | Count in a circle for a list line, at most 99. |
| <span class="glyphs"><img src="../img/glyphs/idle-count.svg" alt="3" width="36" height="36"></span> | `idleCount(c, p, x, baseline, h, n, k)` | Count in a circle on the idle screen. |
| <span class="glyphs"><img src="../img/glyphs/badge.svg" alt="D" width="36" height="36"></span> | `badge(c, p, cx, cy, diameter, text, textSize, k)` | Outlined circle with a short text. |
| <span class="glyphs"><img src="../img/glyphs/state-dot.svg" alt="Accent dot" width="36" height="36"></span> | `stateDot(c, p, x, baseline, size, k)` | Accent dot left of a line of text. |
| <span class="glyphs"><img src="../img/glyphs/dot.svg" alt="Green dot" width="36" height="36"></span> | `dot(c, p, cx, cy, r, color)` | A plain filled dot. |
| <span class="glyphs"><img src="../img/glyphs/pulse.svg" alt="Pulsing dot" width="36" height="36"></span> | `pulse(c, p, x, y, k)` | The working sign. Redraw every 50 ms. |
| <span class="glyphs"><img src="../img/glyphs/bell.svg" alt="Bell" width="36" height="36"></span> | `bell(c, p, x, baseline, h)` | Bell in front of the alarm time. |
| <span class="glyphs"><img src="../img/glyphs/dots.svg" alt="4 of 10, large" width="300" height="30"> <img src="../img/glyphs/dots-small.svg" alt="4 of 10, in a row" width="186" height="24"></span> | `dots(c, p, x, centerY, value, max, r, spacing)` | Dot scale. Large: r 4.5, spacing 15; in rows: r 3, spacing 9. |
| <span class="glyphs"><img src="../img/glyphs/page-dots.svg" alt="Page 2 of 4" width="78" height="24"></span> | `pageDots(c, p, x, centerY, active, max, r, spacing)` | Like `dots`, only one dot lit. |
| <span class="glyphs"><img src="../img/glyphs/battery.svg" alt="Battery" width="64" height="37"> <img src="../img/glyphs/signal.svg" alt="Signal" width="85" height="26"> <img src="../img/glyphs/wifi.svg" alt="Wi-Fi" width="56" height="49"></span> | `battery(…)`, `signal(…)`, `wifi(…)` | Status icons, right-aligned. |

`choiceWidth(k)`, `countWidth(k)` and `dotsWidth(max, r, spacing)` give the widths for layout.

## Turn

`de.quorploop.mp02.ui.Turn` is the direction of a step on a route. `Glyphs.turn` draws a stroke from the standpoint at
the bottom into the new direction, with a head at its end. `START` is a dot (here I am) and `DESTINATION` a ring, as on
the map. Rows show it with `Row.Builder.turn`, and the map's footer with `MapView.Footer`. Drawn 28 big, as in front of
a selected row:

<div class="glyph-grid">
  <figure><img src="../img/glyphs/turn-straight.svg" alt="STRAIGHT" width="72" height="72"><figcaption><code>STRAIGHT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-left.svg" alt="LEFT" width="72" height="72"><figcaption><code>LEFT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-right.svg" alt="RIGHT" width="72" height="72"><figcaption><code>RIGHT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-slight-left.svg" alt="SLIGHT_LEFT" width="72" height="72"><figcaption><code>SLIGHT_LEFT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-slight-right.svg" alt="SLIGHT_RIGHT" width="72" height="72"><figcaption><code>SLIGHT_RIGHT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-sharp-left.svg" alt="SHARP_LEFT" width="72" height="72"><figcaption><code>SHARP_LEFT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-sharp-right.svg" alt="SHARP_RIGHT" width="72" height="72"><figcaption><code>SHARP_RIGHT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-u-turn.svg" alt="U_TURN" width="72" height="72"><figcaption><code>U_TURN</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-roundabout.svg" alt="ROUNDABOUT" width="72" height="72"><figcaption><code>ROUNDABOUT</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-start.svg" alt="START" width="72" height="72"><figcaption><code>START</code></figcaption></figure>
  <figure><img src="../img/glyphs/turn-destination.svg" alt="DESTINATION" width="72" height="72"><figcaption><code>DESTINATION</code></figcaption></figure>
</div>

The pictures come from `tools/glyphs.mjs`, which draws the library's glyph geometry as SVG: `node tools/glyphs.mjs`
after a change to `Glyphs.java`.
