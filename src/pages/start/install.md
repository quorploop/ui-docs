---
layout: ../../layouts/Doc.astro
title: "Install"
order: 1
---

# Install

The library is plain source code, without a Gradle module. Add it as a git submodule, pinned to a release tag, and
compile it together with your app:

```sh
git submodule add https://git.brokenpipes.de/mp02/ui.git ui
git -C ui checkout v2.0.0
javac … -d build/classes $(find src ui/src build/gen -name '*.java')
aapt2 link … -A ui/assets …                # the font
```

In CI, check out with `submodules: true`. To work on the library and an app together, point the app's build at a
checkout: `MP02_UI=../mp02-ui ./build.sh`.
