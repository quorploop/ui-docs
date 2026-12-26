---
layout: ../../layouts/Doc.astro
title: "MapView"
order: 9
---

# MapView

A base map without lettering, places as dots with labels, a header on top and a source credit at the bottom.

<div class="shots">
  <img src="../img/map.png" alt="A map of central Europe with cities and a rain shower near Leipzig" width="320" height="240">
</div>

```java
MapView map = new MapView(context);
map.setBaseMap("karte.bin");                 // an asset of the app
map.setPlaces(Arrays.asList(
    new MapView.Place(51.34, 12.37, "Leipzig", null),
    new MapView.Place(52.52, 13.40, "Berlin", null)));
map.setHeader("13:00 · Leipzig 7°");
map.setCredit("Natural Earth");
map.showAll();
```

| Key | |
|---|---|
| 2, 4, 6, 8, arrows | Move by a quarter screen, in the screen's directions. |
| 1, 3 | Zoom out, in. |
| 5 | Centre (`recenter()`): on the user's position, else on the selected place, else show all places. |
| 7, 9 | Previous, next place. |
| OK | Open the selected place (`onOpen`). |

`Listener.onKey(map, event)` sees every key before the map does; return true to take it, for example 5 for an own
"to me". Other keys are left to the app. In 2.0, 5 always showed all places and 2, 4, 6 and 8 were free. An app that
uses them on the map now takes them in `onKey`, or in `handleKey` before `super`.

The map does not draw the user's position. The app draws it in a layer and gives it with `setPosition(lat, lon)`, so
that 5 can centre on it; NaN means unknown. `setZoomRange(min, max, fitMax)` limits the zoom; `center(lat, lon, zoom)`
and `select(i, zoom)` move the map from code. `fitTo(lats, lons, maxZoom)` shows a route or trail as large as possible
and keeps the selection.

## Guidance

While a route is followed, the map can turn, come closer and keep its centre off the middle:

```java
map.setBearing(heading);       // this direction at the top, degrees clockwise from north; 0 = north up
map.setLens(1.6f);             // drawn 1.6 times closer than the zoom (1..4), e.g. walking at the largest zoom
map.setFocus(0.5f, 0.66f);     // the centre in the lower third, to see more ahead
map.setFooter(new MapView.Footer(Turn.LEFT, "Turn left", "Karl-Liebknecht-Str.", "120 m"));
```

<div class="shots">
  <img src="../img/guidance.png" alt="A route on the map, north up, over the footer: a left-turn arrow, 120 m, Grimmaische Straße and 850 m" width="320" height="240">
  <img src="../img/heading.png" alt="The same route turned and drawn closer, the centre in the lower third" width="320" height="240">
  <img src="../img/crosshair.png" alt="A crosshair at the centre of the map and the header “To: OK takes this point”" width="320" height="240">
</div>

Place labels stay upright, and the keys still move the map in the screen's directions. The footer is a panel under a
hairline, `FOOTER_HEIGHT` (86) high. It has a line in 40 with the [`Turn`](../drawing/glyphs.html) glyph in front, a
grey line in 24, and a value at the right end of that line. Without the big line, the small one stands alone in white.
The map area shrinks above the panel and keeps its size while the panel is empty; the pulse moves into the panel.
`setFooter(null)` gives the map the whole view again.

`setCrosshair(true)` shows a crosshair at the centre, for choosing a point; read it with `centerLat()` and
`centerLon()`. The gallery's "Map: guidance" switches between the three states with OK.

## Layers

The library loads nothing from the network. Radar or other tiles stay in the app and are drawn in a `Layer`,
between the base map and the places:

```java
map.addLayer(new MapView.Layer() {
    @Override public void draw(Canvas c, MapView.Viewport v) {
        float x = v.x(lon), y = v.y(lat);   // view pixels of a position
        // …
    }
    @Override public boolean isLoading() { return tiles.pending(); }   // shows the pulse
});
```

`Viewport` has `zoom`, `width`, `height` (of the map area, above the footer), `originX`, `originY` (the world pixel at
the top left) and `k`.

Layers always draw north up, in the map's own frame: the view turns and scales that frame by the viewport's `bearing`
and `lens`, around `focusX`, `focusY`. Without either the frame is the view. `left`, `top`, `right` and `bottom` give
the visible part of the frame, which is larger than the view while turned. `visible(x, y, margin)` tests a point, and
`toScreen(points)` and `toFrame(points)` convert between frame and screen. Lines that should keep their width under
the lens divide it by `lens`.

`MapView.Mercator` has the projection as plain arithmetic; `Mercator.focusCentre(…)` gives the centre to set for an
off-centre focus.

## Base map

`tools/karte.py` makes the asset from Natural Earth (1:50 m, public domain). It is about 1 MB, so it lives in the app
that needs it.

```sh
python3 -I tools/karte.py <folder with the .geojson files> assets/karte.bin
```

It expects `ne_50m_land`, `ne_50m_lakes`, `ne_50m_admin_0_boundary_lines_land` and
`ne_50m_rivers_lake_centerlines` from the `geojson/` folder of `nvkelso/natural-earth-vector`.
