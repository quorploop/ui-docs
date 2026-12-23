---
layout: ../../layouts/Doc.astro
title: "EventScreen"
order: 2
---

# EventScreen

An alarm rings, a call comes in, the timer is done: what happened, what matters, the choices below.

<div class="shots">
  <img src="../img/event.png" alt="Wake up, the time, Snooze selected, Turn off below" width="320" height="240">
</div>

```java
EventScreen e = new EventScreen(context);
e.setListener(new EventScreen.Listener() {
    @Override public void onChoose(EventScreen s, int index) {
        if (index == 0) snooze(); else stop();
    }
});
e.show("Wake up", "07:30", "Snooze", "Turn off");   // the gentle choice first
```

On other phones the state line has an accent dot in front (`setDot(false)` hides it, `setArrow(Arrow.INCOMING)`
replaces it) and `setFooter(left, right)` adds a small text on each side of the bottom edge. `chosen()` is the
selected choice.
