// The site's structure: the top pages, in nav order, and the section pages each one collects
// (src/pages/<folder>/*.md, ordered by their frontmatter `order`).
export const tops = [
  { href: 'index.html', title: 'mp02-ui', folder: 'start' },
  { href: 'basics.html', title: 'Basics', folder: 'basics' },
  { href: 'lists.html', title: 'Lists', folder: 'lists' },
  { href: 'screens.html', title: 'Screens', folder: 'screens' },
  { href: 'drawing.html', title: 'Drawing', folder: 'drawing' },
];

type Md = { frontmatter: Record<string, any>; compiledContent: () => string | Promise<string> };
// Lazy: section pages import the layout, which imports this, so an eager glob would be circular.
const sectionFiles = import.meta.glob('./pages/*/*.md') as Record<string, () => Promise<Md>>;

export type Section = { href: string; title: string; folder: string; md: Md };

export async function sections(folder: string): Promise<Section[]> {
  const found = await Promise.all(Object.entries(sectionFiles)
    .filter(([file]) => file.split('/')[2] === folder)
    .map(async ([file, load]) => {
      const md = await load();
      return { href: file.slice('./pages/'.length, -3) + '.html', title: md.frontmatter.title, folder, md };
    }));
  return found.sort((a, b) => (a.md.frontmatter.order ?? 0) - (b.md.frontmatter.order ?? 0));
}

// All section pages in reading order, for previous/next.
export const readingOrder = async (): Promise<Section[]> => (await Promise.all(tops.map((t) => sections(t.folder)))).flat();

// A page's path from the site root ('lists/rowlist.html'), from its URL in build ('/lists/rowlist.html')
// or in dev ('/lists/rowlist').
export function pathOf(pathname: string): string {
  const p = pathname.replace(/^\/+|\/+$/g, '');
  return !p ? 'index.html' : p.endsWith('.html') ? p : p + '.html';
}

// A section's summary for its collector: the first sentences of its first paragraph, at least `min` characters
// of text, as HTML without links (it goes inside one).
export function summary(html: string, min = 40): string {
  const p = html.match(/<p>([\s\S]*?)<\/p>/)?.[1] ?? '';
  let inTag = false, inCode = 0, chars = 0, end = p.length;
  for (let i = 0; i < p.length; i++) {
    const c = p[i];
    if (c === '<') {
      inTag = true;
      if (p.startsWith('<code', i)) inCode++;
      else if (p.startsWith('</code', i)) inCode--;
    } else if (c === '>') inTag = false;
    else if (!inTag) {
      chars++;
      if (c === '.' && !inCode && chars >= min && (i + 1 === p.length || /\s/.test(p[i + 1]))) { end = i + 1; break; }
    }
  }
  return p.slice(0, end).replace(/<\/?a\b[^>]*>/g, '');
}
