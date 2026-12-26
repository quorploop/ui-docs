---
layout: ../../layouts/Doc.astro
title: "CodeScreen"
order: 7
---

# CodeScreen

A code to be scanned: the whole screen light, the code dark and as large as possible, in whole pixels per module.
With Android's colour inversion on, it is drawn inverted so the screen still shows dark on light.

<div class="shots">
  <img src="../img/code.png" alt="A QR code on a white screen with two page dots" width="320" height="240">
</div>

The library has no barcode encoder. Wrap your encoder's output in a `Matrix`, e.g. zxing's `BitMatrix`:

```java
CodeScreen.Matrix m = new CodeScreen.Matrix() {
    public int width() { return bits.getWidth(); }
    public int height() { return bits.getHeight(); }
    public boolean get(int x, int y) { return bits.get(x, y); }
};
CodeScreen s = new CodeScreen(context);
s.show(Arrays.asList(
    CodeScreen.Sheet.code(m, "ICE 1601"),
    CodeScreen.Sheet.info(photo, Arrays.asList("Anna Berger", "Seat 42"))));
```

| Sheet | |
|---|---|
| `Sheet.code(matrix, caption)` | A code from its modules. The caption is left out if it would make the code smaller. |
| `Sheet.image(bitmap, caption)` | A ready code image, enlarged in whole steps, turned into pure dark and light. An image larger than the screen is shrunk to fit, never cropped. |

A code that is a grid of modules stays sharpest as `Sheet.code(matrix)`. A shrunk image makes each pixel the majority
of the pixels it covers.
| `Sheet.info(picture, lines)` | A picture with lines of text under it. |

Several sheets are paged with up/down; page dots show where one is. `busy(text)` shows the pulse while waiting,
`error(text)` a short error instead of the code.
