#!/bin/bash
# Builds the web gallery in public/gallery/: mp02-ui's gallery app (demo/), unchanged, compiled to JavaScript with
# TeaVM against small stand-ins for the Android classes it uses (shim/), drawn on a canvas.
# Needs a JDK (17+), node, and the mp02-ui repository next to this one (or MP02_UI=path).
# Usage: tools/gallery/build.sh [ref]   (the mp02-ui tag or branch to build, v2.1.0 by default)
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/../.." && pwd)"
UI="${MP02_UI:-$ROOT/../mp02-ui}"
REF="${1:-v2.1.0}"
OUT="$ROOT/public/gallery"
CACHE="$HERE/.cache"
BUILD="$HERE/build"
TEAVM=0.14.1
MAVEN=https://repo1.maven.org/maven2

# TeaVM from Maven Central, checked against the published SHA-1, kept in .cache/
mkdir -p "$CACHE"
fetch() {   # fetch <group path> <artifact> <version> [classifier]
  local name="$2-$3${4:+-$4}.jar"
  if [ ! -f "$CACHE/$name" ]; then
    curl -sfL "$MAVEN/$1/$2/$3/$name" -o "$CACHE/$name.part"
    local want; want="$(curl -sfL "$MAVEN/$1/$2/$3/$name.sha1" | cut -c1-40)"
    [ "$(shasum -a 1 "$CACHE/$name.part" | cut -c1-40)" = "$want" ] || { echo "checksum mismatch: $name" >&2; rm -f "$CACHE/$name.part"; exit 1; }
    mv "$CACHE/$name.part" "$CACHE/$name"
  fi
  echo "$CACHE/$name"
}
TOOL="$(fetch org/teavm teavm-cli $TEAVM all)"   # TeaVM's compiler with everything it needs
LIB=()   # what TeaVM compiles the program with (the class library and the JavaScript interop)
for a in teavm-classlib teavm-jso teavm-jso-apis teavm-jso-impl teavm-interop teavm-platform teavm-core teavm-metaprogramming-impl teavm-metaprogramming-api; do
  LIB+=("$(fetch org/teavm $a $TEAVM)")
done

# mp02-ui at REF, without touching its working tree
rm -rf "$BUILD"
mkdir -p "$BUILD/ui" "$BUILD/classes"
git -C "$UI" archive "$REF" src demo assets | tar -x -C "$BUILD/ui"
node "$HERE/res.mjs" "$BUILD/ui" "$BUILD/gen"

JSO="${LIB[1]}:${LIB[2]}:${LIB[4]}"
javac --release 11 -encoding UTF-8 -nowarn -Xlint:-options -cp "$JSO" -d "$BUILD/classes" \
  $(find "$HERE/shim" "$BUILD/ui/src" "$BUILD/ui/demo/src" "$BUILD/gen" -name '*.java')

mkdir -p "$OUT"
java -cp "$TOOL" "$HERE/TeaVMBuild.java" "$OUT" de.quorploop.mp02.web.Main "$BUILD/classes" "${LIB[@]}"
cp "$BUILD/ui/demo/assets/karte.bin" "$OUT/"
# The page loads the site's copy of the font (public/fonts/): it must be the library's
cmp -s "$BUILD/ui/assets/noto_sans_display.ttf" "$ROOT/public/fonts/noto_sans_display.ttf" \
  || { cp "$BUILD/ui/assets/noto_sans_display.ttf" "$ROOT/public/fonts/"; echo "updated public/fonts/noto_sans_display.ttf"; }
echo "$(git -C "$UI" rev-parse --short "$REF^{commit}") ($REF)" > "$OUT/VERSION"
echo "OK $OUT (mp02-ui $REF)"
