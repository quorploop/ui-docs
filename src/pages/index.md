---
layout: ../layouts/Doc.astro
sections: start
title: mp02-ui
---

# mp02-ui

UI components for apps on the Punkt MP02 (320×240, keypad, Android 8.1), drawn the way Punkt draws them:

- two text sizes: 40 for the selected line, 24 for everything else
- two left edges: x 5 and x 30
- the selection on an anchor line 84 px from the top
- signal colours only for state

On other phones the same layout is letterboxed and scaled, with a small status strip in the margin.

<div class="shots">
  <img src="img/calls.png" alt="A call log: Anna Berger selected, large, with “Today at 19:56” above; Jonas, Lea and Paul below with times" width="320" height="240">
  <img src="img/idle.png" alt="The idle screen: clock, weekday and date, 3 missed calls, alarm at 6:30" width="320" height="240">
  <img src="img/event.png" alt="An alarm: Wake up, the time, Snooze selected, Turn off below" width="320" height="240">
</div>

The library is UI only: no contacts, apps, location or network code. Those stay in the apps.

All classes are in `de.quorploop.mp02.ui` and its subpackages `list` and `screen`.

<div data-after-toc></div>

## License

mp02-ui is free software under the [GNU General Public License v3](https://git.brokenpipes.de/mp02/ui/src/branch/main/LICENSE).
The font, Noto Sans Display, is under the SIL Open Font License; this site uses it too. The gallery's base map comes
from Natural Earth and is in the public domain.
