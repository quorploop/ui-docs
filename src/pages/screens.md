---
layout: ../layouts/Doc.astro
sections: screens
title: Screens
---

# Screens

`de.quorploop.mp02.ui.screen`. Full-screen views for what a list does not show. Each extends `Screen`, a `View`
that draws itself in the Punkt style.

```java
EventScreen s = new EventScreen(activity);
s.setListener(listener);
root.addView(s, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
s.requestFocus();
```

As with lists: with a listener set, the focused screen handles its own keys; otherwise call `handleKey(event)`. An
OK from before the screen appeared and the repeats of a held Back have no effect. `BigNumber`, `IdleScreen` and
`ProgressScreen` only draw; the app reads the keys.

For an own screen, extend `Screen`. It has the paint `p` with the font, the scale factor `k`, and helpers
`text(…)` and `centered(…)`.
