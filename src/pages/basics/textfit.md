---
layout: ../../layouts/Doc.astro
title: "TextFit"
order: 6
description: "Shortening and wrapping text to a width: ellipsis, two lines, all lines."
---

# TextFit

| Method | |
|---|---|
| `ellipsize(paint, s, width)` | Shortens `s` to fit, with `..` on the MP02 (as Punkt) and `…` elsewhere. |
| `twoLines(paint, s, width)` | At most two lines, split at a line break (`\n`) or else at a word end. The second line holds the rest. |
| `wrap(paint, s, width, out)` | All lines, keeping line breaks. |
