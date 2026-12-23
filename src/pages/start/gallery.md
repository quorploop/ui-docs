---
layout: ../../layouts/Doc.astro
title: "Gallery"
order: 4
---

# Gallery

The app in `demo/` shows every component. Up and down choose a component, OK opens it or triggers its action, Back
returns.

```sh
./build.sh && adb install -r build/mp02-ui-demo.apk
```

`./build.sh` needs JDK 17+ and `sdk/` with `platforms/android-27` and `build-tools` (or `ANDROID_SDK`).

To see the MP02 layout on another phone or an emulator, create the file `/data/local/tmp/mp02_satz`:

```sh
adb shell touch /data/local/tmp/mp02_satz
```
