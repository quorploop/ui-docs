// The search index: one entry per heading (h1–h3) of every page, as a plain script (window.DOCS_INDEX),
// so it loads from disk too, where fetch() of a JSON file is refused.
import { tops, sections } from '../site';

const topFiles = import.meta.glob('./*.md', { eager: true }) as Record<string, any>;

const entities: Record<string, string> = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'", nbsp: ' ' };
const decode = (s: string) =>
  s.replace(/&(#x[0-9a-f]+|#\d+|\w+);/gi, (m, e) =>
    e[0] === '#'
      ? String.fromCodePoint(e[1].toLowerCase() === 'x' ? parseInt(e.slice(2), 16) : parseInt(e.slice(1), 10))
      : entities[e.toLowerCase()] ?? m);
const text = (html: string) => decode(html.replace(/<[^>]*>/g, ' ')).replace(/\s+/g, ' ').trim();

export async function GET() {
  // Reading order: each top page, then its section pages.
  const pages = [];
  for (const t of tops) {
    pages.push({ href: t.href, top: null, md: topFiles['./' + t.href.replace(/\.html$/, '.md')] });
    for (const s of await sections(t.folder)) pages.push({ href: s.href, top: t.title, md: s.md });
  }
  const entries = [];
  for (const { href, top, md } of pages) {
    const html: string = await md.compiledContent();
    // Split before every h1–h3; the part before the first heading has none.
    for (const part of html.split(/(?=<h[1-3][\s>])/)) {
      const m = part.match(/^<h([1-3])[^>]*\bid="([^"]*)"[^>]*>([\s\S]*?)<\/h\1>/);
      if (!m) continue;
      entries.push({
        top,
        page: md.frontmatter.title,
        href,
        id: decode(m[2]),
        level: Number(m[1]),
        heading: text(m[3]),
        text: text(part.slice(m[0].length)),
      });
    }
  }
  return new Response('window.DOCS_INDEX = ' + JSON.stringify(entries) + ';\n', {
    headers: { 'Content-Type': 'text/javascript; charset=utf-8' },
  });
}
