---
layout: ../../layouts/Doc.astro
title: "Message"
order: 9
---

# Message

A short message alone and centred on the screen, white, for three seconds. Use it instead of a toast.

```java
Message.show(activity, "Saved");
```

A new message replaces the one shown; `Message.hide(activity)` removes it at once.
