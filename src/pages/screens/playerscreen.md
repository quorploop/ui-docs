---
layout: ../../layouts/Doc.astro
title: "PlayerScreen"
order: 11
---

# PlayerScreen

"Now playing" of an audio player, such as for soundscapes, audiobooks or podcasts. It has a white line for what plays
from, the title on the anchor line and an optional dot scale under it. Below are grey lines: the time, with the state
dot while it plays, and an optional timer line.

<div class="shots">
  <img src="../img/player.png" alt="Now playing: The Magic Mountain over Chapter 3, a dot scale, the time with the state dot, Stops after chapter 4" width="320" height="240">
</div>

```java
PlayerScreen s = new PlayerScreen(context);
s.setListener(new PlayerScreen.Listener() {
    @Override public void onToggle(PlayerScreen x) { player.toggle(); }
    @Override public void onVolume(PlayerScreen x, int d) { x.showVolume(audio.adjust(d)); }
    @Override public void onSeek(PlayerScreen x, int d) { player.seekBy(d * 30_000); }
    @Override public boolean onBack(PlayerScreen x) { showList(); return true; }
});

s.show(PlayerScreen.Shown.of("Chapter 3")
    .source("The Hobbit")
    .progress(4, 10)                     // the place in the chapter, or the sleep timer left
    .time("12:40 of 45:00")
    .timerLine("Stops after chapter 4")
    .playing(true)
    .build());
```

`show` redraws only when what is shown changes, so the app can call it every second. `Shown` is immutable and built
like a `Row`. `progress(value, max)` with max 0 leaves out the scale.

| Key | |
|---|---|
| OK | Play or pause (`onToggle`, the only method the listener must have). |
| Up, down, volume keys | Louder, softer (`onVolume`, +1 or −1). |
| 4, 6 | Back, forward (`onSeek`). |
| 1, 3 | Previous, next item (`onSkip`). |
| 0 | Stop (`onStop`). |
| Back | `onBack`; return true if handled. |

`showVolume(level)` draws Punkt's volume number over the screen, as [VolumeScreen](volumescreen.html) does, gone two
seconds after the last call. `hideVolume()` removes it at once.

The screen only draws and reads the keys. Playing, the sleep timer, the volume itself and the wording stay with the
app.

## The list

The player's list of chapters or sounds is a [RowList](../lists/rowlist.html). `Row.Builder.dot()` marks the item that
plays with the state dot: left of the text when unselected, in front of the second line when selected. A
[value row](../lists/value-rows.html) on top can set the sleep timer. OK on an item opens this screen; Back here returns
to the list.

<div class="shots">
  <img src="../img/playlist.png" alt="A list of chapters: Chapter 3 selected, with the state dot in front of its time line" width="320" height="240">
</div>

```java
rows.add(Row.value("Sleep timer", Values.choices(0, "Off", "This chapter", "2 chapters")).build());
rows.add(Row.of("Chapter 3").sub("45 min").dot().build());
```

The gallery's "Player: audiobook" and "Player: soundscape" show both screens. The audiobook's sleep timer counts
chapters; the soundscape's counts minutes.
