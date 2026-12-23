---
layout: ../../layouts/Doc.astro
title: "Value rows"
order: 5
---

# Value rows

Unselected, a value row shows "Label value" in one line; selected, the label small above the value. OK starts
adjusting: up/down step the value, digits type it, OK or Back end it. `onValueChanged` reports each change.

<div class="shots">
  <img src="../img/values.png" alt="Settings rows: Bluetooth Off selected, Wi-Fi On above, Ringtone and Signal colour below" width="320" height="240">
  <img src="../img/form.png" alt="A form while Repeat is adjusted: Weekdays with an up/down arrow" width="320" height="240">
</div>

```java
Values.Choices repeat = Values.choices(1, "Once", "Daily", "Weekdays");
Values.TimeOfDay time = Values.timeOfDay(7 * 60 + 30, 5).twelveHour(!Times.is24Hour(context));
Values.DateValue date = Values.date(Calendar.getInstance(), 1);
Values.Range snooze = Values.range(10, 5, 30, 5).unit(" min");

list.show(Page.of(
    Row.value("Repeat", repeat).build(),
    Row.value("Time", time).build(),
    Row.value("Date", date).build(),
    Row.value("Snooze", snooze).build()).build());
```

The models are mutable. Read the values from them when the form is saved: `repeat.index()`, `time.minutes()`,
`date.day()`, `snooze.value()`.

| Model | Steps | Typing |
|---|---|---|
| `choices(index, labels…)` | Through the labels, stopping at the ends. | No |
| `range(value, min, max, step)` | By `step`. | The number |
| `timeOfDay(minutes, stepMinutes)` | By `stepMinutes`, wrapping at midnight. | HHMM ("7", "730", "0730") |
| `date(day, dayStep)` | By `dayStep` days. | DDMM, DDMMYY or DDMMYYYY |

## Own models

Implement `ValueModel`:

```java
public interface ValueModel {
    // the value as shown
    String text();
    // +1 up, -1 down
    void step(int direction);
    // a stand-in such as "none": drawn fainter
    default boolean isPlaceholder() { return false; }
    // false: OK activates the row instead
    default boolean isAdjustable() { return true; }
    // digits of a complete entry; 0 = no typing
    default int digits() { return 0; }
    // false: not a valid value, nothing changes
    default boolean enter(String digits) { return false; }
}
```
