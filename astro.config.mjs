import { defineConfig } from 'astro/config';

// Plain files with relative links and inlined CSS: dist/ works under any path, also from disk.
// Code colours come from CSS variables (--astro-code-*), set in src/layouts/Doc.astro.
export default defineConfig({
  build: { format: 'file', inlineStylesheets: 'always' },
  markdown: { shikiConfig: { theme: 'css-variables' } },
});
