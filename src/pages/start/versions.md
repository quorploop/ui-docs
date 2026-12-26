---
layout: ../../layouts/Doc.astro
title: "Versions"
order: 5
---

# Versions

Releases follow semantic versioning. The public API is every public class and member in `de.quorploop.mp02.ui`,
`…ui.list` and `…ui.screen`; package-private classes can change in any release. Each release carries
`mp02-ui.jar`, `mp02-ui-sources.jar` and the gallery `mp02-ui-demo.apk`.

- [Changelog](https://git.brokenpipes.de/mp02/ui/src/branch/main/CHANGELOG.md)
- [Migrating from 1.x](https://git.brokenpipes.de/mp02/ui/src/branch/main/MIGRATION.md)

## 2.1

The current release, `v2.1.0`. It adds:

- [PlayerScreen](../screens/playerscreen.html), "Now playing" of an audio player, and `Row.Builder.dot()` for the row
  that plays.
- Guidance on [MapView](../screens/mapview.html): a turned or closer map, a centre off the middle, a panel at the
  bottom, a crosshair, `fitTo` and `Listener.onKey`.
- `Turn`, the direction of a route step, in [rows](../lists/row.html) and as a [glyph](../drawing/glyphs.html).
- Disappearing messages and quotes in [ChatThread](../screens/chatthread.html), and `QuoteBar` over a reply field.
- `Mark.signal`, a live value in the signal colour ([Marks](../lists/marks.html)).

Two changes can show up in an app that already uses 2.0:

- `ChatThread` bubbles are black with a white outline instead of filled.
- On `MapView`, 2, 4, 6 and 8 move the map and 5 centres on the user's position. An app that uses those keys on the
  map takes them in `Listener.onKey` first.

The fixes: a `\n` in a row's second line now starts a new line there (`TextFit.twoLines`), and
`CodeScreen.Sheet.image` shrinks an image larger than the screen instead of cropping it.
