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
(ported from `Glyphs.java`). `public/fonts/` holds the library's Noto Sans Display for the Fonts and Theme examples.

⌘K (Ctrl K) searches all pages. The index, `search.js`, is built from the pages by `src/pages/search.js.ts`; a result
opens `page.html?hl=…#section` and highlights the matches in that section (Esc clears them).
