---
layout: ../../layouts/Doc.astro
title: "ChatThread"
order: 8
---

# ChatThread

A conversation as bubbles: received on the left, sent on the right, a small header above each.

<div class="shots">
  <img src="../img/chat.png" alt="Outlined bubbles: the end of a received one on the left; the selected sent one on the right quotes Mira Keller and has a timer after its header" width="320" height="240">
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

Every bubble is black with a white outline, `ChatThread.OUTLINE` (1.5) wide. The selected bubble's outline and text
are full white and the others dim. Sent and received bubbles differ only in their side. Up to 2.0 the bubbles were
filled.

## Disappearing messages

```java
new ChatThread.Bubble(text, "Anna · 19:10", false, id).timer(durationMs, expiresAtMs);
```

A timer after the header empties clockwise in twelve steps as the message's time runs out. `expiresAtMs` is a
`System.currentTimeMillis()` time; 0 means the timer has not started yet (for example, the message is unread), and the
icon is drawn full. The thread redraws itself while a timer is visible. `timerLeft`, `timerSteps` and `timerRedrawIn`
hold the arithmetic, and `Glyphs.timer` draws the icon.

## Replies

`Bubble.quote(author, text)` shows the message that a reply quotes at the top of its bubble: a bar, the author in 16
and up to two lines of the text in 20.

```java
new ChatThread.Bubble("Yes, at eight.", "Me · 19:12", true, null).quote("Anna", "Are you coming tonight?");
```

While the user writes a reply, a `QuoteBar` shows the same over the [text field](../basics/textfield.html). It is
hidden while empty, so the layout around the field only grows while there is a quote:

```java
QuoteBar q = new QuoteBar(context);
q.set("Anna", "Are you coming tonight?");   // shows it
q.clear();                                  // hides it again
```

<div class="shots">
  <img src="../img/reply.png" alt="A quote of Mira Keller over an empty reply field" width="320" height="240">
</div>

Both draw with [`Draw.quote`](../drawing/draw.html). The gallery's "Reply field" shows the bar.
