---
layout: ../../layouts/Doc.astro
title: "Theme"
order: 2
---

# Theme

Read-only colours. `Theme.reload(context)` refreshes them; `Mp02.apply` and the library's views do that.

| Method | Colour |
|---|---|
| `background()` | Green-black `#000e00` (Punkt) or black, chosen system-wide. |
| `foreground()` | White: the selected line and all primary text. |
| `dim()` | White at 50 %: the other lines. |
| `faint()` | White at 25 %: hairlines, hints, empty parts of glyphs. |
| `accent()` | The signal colour: state dot and pulse only, never text or areas. White when none is chosen. |
| `questionBackground()` | Punkt's grey behind a confirmation. |
| `clockBackground()` | Black on the MP02, the window background elsewhere. |

The choice is stored in `Settings.Global`: `Theme.KEY_BACKGROUND` (0 green-black, 1 black) and `Theme.KEY_ACCENT`
(0 none, 1 amber, 2 green, 3 blue; see `accents()`).
