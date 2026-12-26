---
layout: ../../layouts/Doc.astro
title: "TextField"
order: 10
---

# TextField

An `EditText` in the Punkt style: white text, no underline, faint hint, line size. `large()` gives it the size of
the selected line, `mode("abc")` shows the input mode at its right end.

In lists, [text rows](../lists/text-rows.html) place a field on the selection themselves. Number keys typed before the
field is connected to the keyboard are handed to the keyboard instead of being typed as digits.

While replying to a message, a `QuoteBar` over the field shows the message replied to; see
[ChatThread](../screens/chatthread.html#replies).
