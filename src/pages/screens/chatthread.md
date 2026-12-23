---
layout: ../../layouts/Doc.astro
title: "ChatThread"
order: 8
---

# ChatThread

A conversation as bubbles: received on the left, sent on the right, a small header above each.

<div class="shots">
  <img src="../img/chat.png" alt="A received bubble on the left and a sent bubble on the right" width="320" height="240">
</div>

```java
List<ChatThread.Bubble> b = new ArrayList<>();
b.add(new ChatThread.Bubble("Are you coming tonight?", "Anna · 19:10", false, messageId));
b.add(new ChatThread.Bubble("Yes, at eight.", "Me · 19:12", true, null));

ChatThread t = new ChatThread(context);
t.setListener(new ChatThread.Listener() {
    @Override public void onEnd(ChatThread x) { openReplyField(); }
    @Override public void onOpen(ChatThread x, ChatThread.Bubble m) { showDetails(m.tag); }
});
t.show("Anna Berger", b, -1);   // -1: start at the newest
```

Up/down go message by message; a bubble taller than the screen is read page by page. Keys 2 and 8 jump to the first
and the newest message. Down after the newest calls `onEnd`.
