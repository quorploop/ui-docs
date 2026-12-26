---
layout: ../../layouts/Doc.astro
title: "Theme"
order: 2
---

# Theme

Read-only colours. `Theme.reload(context)` refreshes them; `Mp02.apply` and the library's views do that.

| | Method | Colour |
|---|---|---|
| <span class="swatch" style="background:#000e00"></span> | `background()` | Green-black `#000e00` (Punkt) or black, chosen system-wide. |
| <span class="swatch" style="background:#fff"></span> | `foreground()` | White: the selected line and all primary text. |
| <span class="swatch" style="background:#ffffff81"></span> | `dim()` | White at 50 % (`#81ffffff`): the other lines. |
| <span class="swatch" style="background:#ffffff40"></span> | `faint()` | White at 25 % (`#40ffffff`): hairlines, hints, empty parts of glyphs. |
| <span class="swatch" style="background:#ef9f27"></span> | `accent()` | The signal colour: state dot and pulse only, never text or areas. White when none is chosen. |
| <span class="swatch" style="background:#343434"></span> | `questionBackground()` | Punkt's grey `#343434` behind a confirmation. |
| <span class="swatch" style="background:#989898"></span> | `inactiveDigit()` | The fields of a time entry that are not selected, `#989898`. |
| <span class="swatch" style="background:#000"></span> | `clockBackground()` | Black on the MP02, the window background elsewhere. |

Dim and faint are white over the background, so they keep their contrast on both backgrounds:

<div class="theme-samples">
  <figure class="theme-sample" style="--sample-bg:#000e00;--sample-accent:#ef9f27">
    <div class="ts-screen">
      <p class="ts-label">Today at 19:56</p>
      <p class="ts-selected">Anna Berger</p>
      <p class="ts-row"><span class="ts-dot"></span>Jonas Weber</p>
      <p class="ts-row">Lea Schulz</p>
      <p class="ts-rule"></p>
      <p class="ts-row ts-faint">No more calls</p>
    </div>
    <figcaption>Green-black, amber accent</figcaption>
  </figure>
  <figure class="theme-sample" style="--sample-bg:#000;--sample-accent:#85b7eb">
    <div class="ts-screen">
      <p class="ts-label">Today at 19:56</p>
      <p class="ts-selected">Anna Berger</p>
      <p class="ts-row"><span class="ts-dot"></span>Jonas Weber</p>
      <p class="ts-row">Lea Schulz</p>
      <p class="ts-rule"></p>
      <p class="ts-row ts-faint">No more calls</p>
    </div>
    <figcaption>Black, blue accent</figcaption>
  </figure>
</div>

## Settings

The choice is stored in `Settings.Global`. `Theme.KEY_BACKGROUND` holds the background, and `Theme.KEY_ACCENT` holds
an index into `accents()`.

| | Key | Value | |
|---|---|---|---|
| <span class="swatch" style="background:#000e00"></span> | `KEY_BACKGROUND` | 0 | Green-black `#000e00`, `Theme.GREEN_BLACK` (Punkt's). |
| <span class="swatch" style="background:#000"></span> | | 1 | Black `#000000`, `Theme.BLACK`, as in Punkt's clock pages. |
| <span class="swatch" style="background:#fff"></span> | `KEY_ACCENT` | 0 | None: white `#ffffff`. |
| <span class="swatch" style="background:#ef9f27"></span> | | 1 | Amber `#ef9f27`. |
| <span class="swatch" style="background:#97c459"></span> | | 2 | Green `#97c459`. |
| <span class="swatch" style="background:#85b7eb"></span> | | 3 | Blue `#85b7eb`. |
