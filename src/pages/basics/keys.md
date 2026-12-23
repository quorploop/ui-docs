---
layout: ../../layouts/Doc.astro
title: "Keys"
order: 8
---

# Keys

`RowList` and the screens already apply these rules. Apps that read keys themselves use them directly.

```java
final OkGuard guard = new OkGuard();

void showNextPage() {
    // …
    guard.pageChanged();
}

@Override public boolean onKeyDown(int code, KeyEvent e) {
    if (guard.isStale(e)) return true;          // an OK pressed on the old page, or a held OK
    if (Keys.isRepeatedBack(e)) return true;    // a held Back
    int d = Keys.digit(code);                   // 0–9, or -1
    // …
}
```
