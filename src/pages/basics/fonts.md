---
layout: ../../layouts/Doc.astro
title: "Fonts"
order: 4
---

# Fonts

`Fonts.get(context)` returns Noto Sans. On the MP02 it is the system font; elsewhere it is loaded from the app's
assets, so the app must link `ui/assets` (`aapt2 link … -A ui/assets`).
