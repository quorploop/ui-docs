---
layout: ../../layouts/Doc.astro
title: "DigitEntry"
order: 6
---

# DigitEntry

A time or duration entered field by field, as Punkt's "New alarm" and timer.

<div class="shots">
  <img src="../img/digits.png" alt="07:30 with hours selected, labels hours and minutes" width="320" height="240">
</div>

```java
DigitEntry d = new DigitEntry(context);
d.setListener(new DigitEntry.Listener() {
    @Override public void onDone(DigitEntry e, int[] v) { setAlarm(v[0], v[1]); }
    @Override public void onCancel(DigitEntry e) { close(); }
});
// start values, maxima, labels
d.start(new int[]{7, 30}, new int[]{23, 59}, new String[]{"h", "min"});
```

Digits fill the selected field, two per field. Up/down change it by one, wrapping. OK moves to the next field and
confirms on the last; Back moves to the previous field and cancels on the first. The state machine is
`DigitEntry.Model`, usable without a view.
