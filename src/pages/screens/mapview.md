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
| Arrows | Move by a quarter screen. |
| 1, 3 | Zoom out, in. |
| 5 | Show all places. |
| 7, 9 | Previous, next place. |
| OK | Open the selected place (`onOpen`). |

Other keys are left to the app. `setZoomRange(min, max, fitMax)` limits the zoom; `center(lat, lon, zoom)` and
`select(i, zoom)` move the map from code.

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

`Viewport` has `zoom`, `width`, `height`, `originX`, `originY` (the world pixel at the top left) and `k`.
`MapView.Mercator` has the projection as plain arithmetic.

## Base map

`tools/karte.py` makes the asset from Natural Earth (1:50 m, public domain). It is about 1 MB, so it lives in the app
that needs it.

```sh
python3 -I tools/karte.py <folder with the .geojson files> assets/karte.bin
```

It expects `ne_50m_land`, `ne_50m_lakes`, `ne_50m_admin_0_boundary_lines_land` and
`ne_50m_rivers_lake_centerlines` from the `geojson/` folder of `nvkelso/natural-earth-vector`.
