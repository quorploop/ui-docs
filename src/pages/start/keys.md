---
layout: ../../layouts/Doc.astro
title: "Keys"
order: 3
---

# Keys

With a listener set, `RowList` and every screen handle up/down, OK, Back and digits themselves, and leave all other
keys to the activity. Without a listener, call `handleKey(event)` from your own `onKeyDown`.

Lists and screens ignore an OK that began before the page changed and the repeats of a held Back, so one press acts
once and Back goes exactly one level. Apps that read keys themselves use `OkGuard` and `Keys.isRepeatedBack` for the
same. See [Basics](../basics/keys.html).
