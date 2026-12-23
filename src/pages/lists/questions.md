---
layout: ../../layouts/Doc.astro
title: "Questions"
order: 7
---

# Questions

A confirmation as Punkt asks it: grey background, the question small over the selection, "No" first and large,
"Yes" below. OK calls the chosen answer, Back calls `onNo`. Either callback may be null.

<div class="shots">
  <img src="../img/question.png" alt="The question “Delete all messages?” with No selected and Yes below" width="320" height="240">
</div>

```java
list.ask(new Question("Delete all?", () -> delete(), () -> list.show(previous)));
list.ask(new Question("Leave group?", "Stay", "Leave", onLeave, null));   // own answers
```

The answers default to "No" / "Yes", or "Nein" / "Ja" on a German phone.
