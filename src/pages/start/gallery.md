---
layout: ../../layouts/Doc.astro
title: "Gallery"
order: 4
---

# Gallery

The app in `demo/` shows every component. Up and down choose a component, OK opens it or triggers its action, Back
returns.

It also runs right here: the same app, compiled to JavaScript and drawn by the library's own code. Click the phone,
then use the arrow keys, Enter for OK, Esc for Back and the digit keys, or press its keys.

<div class="phone" data-base="../"></div>
<script src="../gallery/phone.js"></script>

The browser stands in for the phone where it has to: there is no on-screen keyboard (your keyboard types into text
fields), and no battery, Wi-Fi or volume. `tools/gallery/build.sh` in this site's repository builds it from an
mp02-ui tag.

On the phone:

```sh
./build.sh && adb install -r build/mp02-ui-demo.apk
```

`./build.sh` needs JDK 17+ and `sdk/` with `platforms/android-27` and `build-tools` (or `ANDROID_SDK`).

To see the MP02 layout on another phone or an emulator, create the file `/data/local/tmp/mp02_satz`:

```sh
adb shell touch /data/local/tmp/mp02_satz
```
