---
layout: ../../layouts/Doc.astro
title: "Texts"
order: 5
---

# Texts

Shared code reads its texts from the app's resources, under keys starting with `common_`. If a key is missing, a
built-in German or English text is used.

```java
String s = Texts.get(context, "common_idle_date_pattern", "dd MMM");
String t = Texts.pick("Gespeichert", "Saved");   // for the few texts that are not resources
```
