---
layout: ../../layouts/Doc.astro
title: "Rules"
order: 1
description: "Text sizes, left edges, the anchor line, colours and font for an app’s own views."
---

# Rules

- Two text sizes: `Metrics.FOCUS_TEXT` (40) for the selected line, `Metrics.ROW_TEXT` (24) for the rest.
- Two left edges: `Metrics.FOCUS_X` (5) and `Metrics.ROW_X` (30).
- What matters stands on the anchor line: `Metrics.anchorBaseline(view, k)`.
- `Theme.foreground()` for primary text, `dim()` for the rest, `faint()` for hairlines and empty parts.
- `Theme.accent()` only for state: the state dot and the pulse. Never for text or areas.
- The pulse instead of "Loading …".
- Font: `Fonts.get(context)`.
