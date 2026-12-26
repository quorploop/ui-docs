# mp02-ui docs

Documentation site for [mp02-ui](https://git.brokenpipes.de/mp02/ui), built with Astro.

`npm install` and `npm run dev` to read it locally; `npm run build` writes plain HTML files to `dist/`,
with relative links, so they work under any path and straight from disk.

On GitHub, every push to `main` publishes the site to GitHub Pages (`.github/workflows/pages.yml`):
https://quorploop.github.io/ui-docs/

Every section is its own page, under a folder per top page: `src/pages/lists/rowlist.md` and so on (`start/` for
the start page's). The top pages (`src/pages/*.md`, listed in `src/site.ts`) only introduce and list their sections:
a section's frontmatter has its `order` and optionally a `description` for that list (otherwise its first sentences).
Previous and next on a section page follow the nav order.

The screenshots in `public/img/` come from the mp02-ui gallery: `./screenshots.sh` takes them again on a 320×240
emulator or phone with the gallery installed.
The glyph pictures in `public/img/glyphs/` are drawn by `node tools/glyphs.mjs` from the library's glyph geometry
(ported from `Glyphs.java`). `public/fonts/` holds the library's Noto Sans Display for the Fonts and Theme examples
and the web gallery.

The Gallery page runs the gallery app itself, in the browser (`public/gallery/`). `tools/gallery/build.sh [tag]`
builds it from the mp02-ui repository next to this one (or `MP02_UI=path`), v2.1.0 by default: the library and
`demo/` at that tag, unchanged, compiled to JavaScript with [TeaVM](https://teavm.org) (downloaded to
`tools/gallery/.cache/`). Instead of Android they run on small stand-ins in `tools/gallery/shim/`: View, Canvas,
Paint, KeyEvent and the rest of what mp02-ui uses, drawn on an HTML canvas. `tools/gallery/res.mjs` turns the
gallery's `strings.xml` into Java. `public/gallery/phone.js` puts the phone with its keys on the page. Needs a JDK
and node; the output (`gallery.js`, `karte.bin`) is committed, so the site builds without them. Build it again after
a new mp02-ui release, and check it against `public/img/`.

⌘K (Ctrl K) searches all pages. The index, `search.js`, is built from the pages by `src/pages/search.js.ts`; a result
opens `page.html?hl=…#section` and highlights the matches in that section (Esc clears them).
