---
layout: ../../layouts/Doc.astro
title: "Fonts"
order: 4
---

# Fonts

`Fonts.get(context)` returns Noto Sans. On the MP02 it is the system font; elsewhere it is loaded from the app's
assets, so the app must link `ui/assets` (`aapt2 link … -A ui/assets`).

The field below is set in the library's `noto_sans_display.ttf`, at the sizes of `Metrics`, in MP02 pixels. Click a
line to try your own text.

<div class="font-sample">
  <p style="font-size:77px" contenteditable="plaintext-only" spellcheck="false">7:30</p><span>77 · <code>BIG_TEXT</code></span>
  <p style="font-size:40px" contenteditable="plaintext-only" spellcheck="false">Anna Berger</p><span>40 · <code>FOCUS_TEXT</code>, the selected line</span>
  <p style="font-size:24px" class="dim" contenteditable="plaintext-only" spellcheck="false">Jonas Weber · 19:56</p><span>24 · <code>ROW_TEXT</code>, every other line</span>
  <p style="font-size:16px" contenteditable="plaintext-only" spellcheck="false">Today at 19:56</p><span>16 · labels and headers</span>
  <p style="font-size:15px" class="dim" contenteditable="plaintext-only" spellcheck="false">Natural Earth · RainViewer</p><span>15 · <code>FOOTER_TEXT</code></span>
</div>
