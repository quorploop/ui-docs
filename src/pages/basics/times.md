---
layout: ../../layouts/Doc.astro
title: "Times"
order: 7
---

# Times

Times of day as the phone is set: `07:30` or `7:30 AM`.

```java
Times.clock(context, 7, 30);           // "07:30" or "7:30 AM"
Times.pattern(context, "EEE HH:mm");   // "EEE h:mm a" with 12 hours
```
