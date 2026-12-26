// Draws the glyphs of mp02-ui (de.quorploop.mp02.ui.Glyphs, v2.1.0) as SVG files in public/img/glyphs/, for the
// Glyphs page. The geometry is ported from Glyphs.java and Turn.java line by line, in MP02 points with k = 1; the
// files are drawn at twice that size. A glyph that takes the paint's colour is drawn white; the fixed colours are as in
// Theme (dim, faint, and amber as the chosen accent).
// Usage: node tools/glyphs.mjs (again after a change to Glyphs.java)
import { mkdirSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const OUT = join(dirname(fileURLToPath(import.meta.url)), '..', 'public', 'img', 'glyphs');
const SCALE = 2;
const FG = '#fff', DIM = 'rgba(255,255,255,.506)', FAINT = 'rgba(255,255,255,.25)', ACCENT = '#ef9f27';
const n = (v) => +v.toFixed(2);

// One SVG: w x h points; body is the markup in points.
function svg(name, w, h, body, title) {
  const s = `<svg xmlns="http://www.w3.org/2000/svg" width="${n(w * SCALE)}" height="${n(h * SCALE)}" viewBox="0 0 ${n(w)} ${n(h)}">`
    + `<title>${title}</title>${body}</svg>\n`;
  writeFileSync(join(OUT, name + '.svg'), s);
}
const line = (x1, y1, x2, y2) => `<line x1="${n(x1)}" y1="${n(y1)}" x2="${n(x2)}" y2="${n(y2)}"/>`;
const circle = (cx, cy, r, attrs = '') => `<circle cx="${n(cx)}" cy="${n(cy)}" r="${n(r)}"${attrs}/>`;
const stroke = (color, width, inner, extra = '') =>
  `<g fill="none" stroke="${color}" stroke-width="${n(width)}" stroke-linecap="square" stroke-miterlimit="4"${extra}>${inner}</g>`;
const text = (x, y, size, s, color) =>
  `<text x="${n(x)}" y="${n(y)}" font-size="${n(size)}" fill="${color}" text-anchor="middle" font-family="Noto Sans Display, Noto Sans, sans-serif">${s}</text>`;

// ---------------------------------------------------------------- Glyphs.arrow
function arrow(x, baseline, size, kind) {
  const o = baseline - size, u = baseline - 1, r = x + size, h = size * 0.5;
  if (kind === 'IN') return line(x, o, r, u) + line(r, u, r - h, u) + line(r, u, r, u - h);
  if (kind === 'OUT') return line(x, u, r, o) + line(r, o, r - h, o) + line(r, o, r, o + h);
  const m = x + size * 0.45;
  return line(x, o + size * 0.25, m, u - size * 0.1) + line(m, u - size * 0.1, r, o)
    + line(r, o, r - h * 0.9, o) + line(r, o, r, o + h * 0.9);
}

// ---------------------------------------------------------------- Turn + Glyphs.turn
const TURN_LINES = {
  STRAIGHT: [0.5, 1, 0.5, 0.04], TURN: [0.8, 1, 0.8, 0.3, 0.06, 0.3],
  SLIGHT: [0.68, 1, 0.68, 0.56, 0.2, 0.08], SHARP: [0.76, 1, 0.76, 0.16, 0.2, 0.72],
  UTURN: [0.8, 1, 0.8, 0.14, 0.26, 0.14, 0.26, 0.82],
};
const turnLine = (k) => ({ LEFT: 'TURN', RIGHT: 'TURN', SLIGHT_LEFT: 'SLIGHT', SLIGHT_RIGHT: 'SLIGHT',
  SHARP_LEFT: 'SHARP', SHARP_RIGHT: 'SHARP', U_TURN: 'UTURN' })[k] || 'STRAIGHT';
const isRight = (k) => k === 'RIGHT' || k === 'SLIGHT_RIGHT' || k === 'SHARP_RIGHT';

function turn(x, baseline, s, kind, color) {
  const o = baseline - s, sw = Math.max(1.7, s * 0.1);
  if (kind === 'START') return circle(x + s / 2, baseline - s * 0.36, s * 0.26, ` fill="${color}"`);
  if (kind === 'DESTINATION') return stroke(color, sw, circle(x + s / 2, baseline - s * 0.36, s * 0.3));
  const f = TURN_LINES[turnLine(kind)], right = isRight(kind), pts = [];
  for (let i = 0; i < f.length / 2; i++) {
    const px = x + (right ? 1 - f[i * 2] : f[i * 2]) * s;
    let py = o + f[i * 2 + 1] * s;
    if (kind === 'ROUNDABOUT' && i === 0) py = o + 0.62 * s;   // the stroke starts at the circle
    pts.push([px, py]);
  }
  const [ax, ay] = pts[pts.length - 2], [bx, by] = pts[pts.length - 1];
  const a = Math.atan2(ay - by, ax - bx), l = s * 0.34;   // the head: two strokes back, 40 degrees aside
  let body = `<polyline points="${pts.map(([px, py]) => `${n(px)},${n(py)}`).join(' ')}"/>`;
  for (const i of [-1, 1]) body += line(bx, by, bx + Math.cos(a + i * 0.7) * l, by + Math.sin(a + i * 0.7) * l);
  if (kind === 'ROUNDABOUT') body += circle(x + s / 2, o + 0.8 * s, s * 0.18);
  return stroke(color, sw, body);
}

// ---------------------------------------------------------------- the others
function choice(left, cy, on, color) {
  const s = 16, cx = left + s / 2;
  return on ? circle(cx, cy, s / 2, ` fill="${color}"`) : stroke(color, 1.5, circle(cx, cy, s / 2 - 0.75));
}
function count(x, baseline, num, color) {
  const r = 10;
  return stroke(color, 1.4, circle(x + r, baseline - 8, r)) + text(x + r, baseline - 3, 14, String(Math.min(99, num)), color);
}
function idleCount(x, baseline, h, num, color) {
  const z = String(num), r = h * 0.42, my = baseline - h * 0.34, ts = 16 * (z.length > 1 ? 0.85 : 1);
  return stroke(color, 1.5, circle(x + r, my, r - 1)) + text(x + r, my + ts * 0.36, ts, z, color);
}
function badge(cx, cy, d, s, ts, color) {
  return stroke(color, 1.5, circle(cx, cy, d / 2 - 1)) + text(cx, cy + ts * 0.36, ts, s, color);
}
const stateDot = (x, baseline, size) => circle(x + 4.5, baseline - size * 0.27, 4.5, ` fill="${ACCENT}"`);
function pulse(x, y) {   // the 1.2 s breath of Glyphs.pulse: radius 2.5..4.5, alpha 70..255
  const anim = (attr, a, b) => `<animate attributeName="${attr}" values="${a};${b};${a}" dur="1.2s" repeatCount="indefinite" calcMode="spline" keySplines=".37 0 .63 1;.37 0 .63 1"/>`;
  return `<circle cx="${n(x)}" cy="${n(y)}" r="2.5" fill="${ACCENT}" fill-opacity=".27">${anim('r', 2.5, 4.5)}${anim('fill-opacity', 0.27, 1)}</circle>`;
}
function timer(x, baseline, size, twelfths, color) {
  const r = size / 2, cx = x + r, cy = baseline - r, g = 2.4, rr = r - g;
  let body = stroke(color, 1.2, circle(cx, cy, r - 0.6));
  if (twelfths >= 12) body += circle(cx, cy, rr, ` fill="${color}"`);
  else if (twelfths > 0) {
    const e = (-90 + 30 * twelfths) * Math.PI / 180;
    body += `<path fill="${color}" d="M${n(cx)} ${n(cy)}L${n(cx)} ${n(cy - rr)}A${n(rr)} ${n(rr)} 0 ${twelfths > 6 ? 1 : 0} 1 ${n(cx + rr * Math.cos(e))} ${n(cy + rr * Math.sin(e))}Z"/>`;
  }
  return body;
}
function bell(x, baseline, h, color) {
  const hh = h * 0.62, b = hh * 0.86, o = baseline - hh, mx = x + b / 2, P = (px, py) => `${n(px)} ${n(py)}`;
  const d = `M${P(mx - b * 0.08, o + hh * 0.08)}`
    + `C${P(mx - b * 0.34, o + hh * 0.12)} ${P(mx - b * 0.34, o + hh * 0.5)} ${P(mx - b * 0.38, o + hh * 0.66)}`
    + `L${P(mx - b * 0.5, o + hh * 0.8)}L${P(mx + b * 0.5, o + hh * 0.8)}L${P(mx + b * 0.38, o + hh * 0.66)}`
    + `C${P(mx + b * 0.34, o + hh * 0.5)} ${P(mx + b * 0.34, o + hh * 0.12)} ${P(mx + b * 0.08, o + hh * 0.08)}Z`;
  return `<g fill="${color}"><path d="${d}"/>${circle(mx, o + hh * 0.05, b * 0.08)}`
    + `<rect x="${n(mx - b * 0.14)}" y="${n(o + hh * 0.88)}" width="${n(b * 0.28)}" height="${n(hh * 0.12)}" rx="${n(b * 0.1)}"/></g>`;
}
function dots(x, cy, value, max, r, spacing, color, only = -1) {
  let s = '';
  for (let i = 0; i < max; i++) s += circle(x + r + i * spacing, cy, r, ` fill="${(only >= 0 ? i === only : i < value) ? color : FAINT}"`);
  return s;
}
const dotsWidth = (max, r, spacing) => (max - 1) * spacing + 2 * r;
function battery(right, baseline, h, percent) {
  const hh = h * 0.62, bb = hh * 2.1, l = right - bb, o = baseline - hh * 1.05, rr = hh / 3;
  const rect = (fill, clip = '') => `<rect x="${n(l)}" y="${n(o)}" width="${n(bb)}" height="${n(hh)}" rx="${n(rr)}" fill="${fill}"${clip}/>`;
  return rect(FAINT) + `<clipPath id="lvl"><rect x="${n(l)}" y="${n(o)}" width="${n(bb * percent / 100)}" height="${n(hh)}"/></clipPath>`
    + rect(DIM, ' clip-path="url(#lvl)"');
}
function signal(right, baseline, h, level) {
  const r = h * 0.17, spacing = r * 2.9, my = baseline - h * 0.36;
  let s = '';
  for (let i = 3; i >= 0; i--) s += circle(right - r - (3 - i) * spacing, my, r, ` fill="${i < level ? DIM : FAINT}"`);
  return s;
}
function wifi(right, baseline, h, level) {
  const s = h * 0.1, mx = right - h * 0.6, my = baseline - h * 0.05, cy = my - s * 0.6;
  let out = circle(mx, cy, s * 0.75, ` fill="${DIM}"`);
  for (let b = 1; b <= 2; b++) {
    const rad = b * h * 0.36, a0 = 225 * Math.PI / 180, a1 = 315 * Math.PI / 180;
    out += `<path fill="none" stroke="${b <= Math.min(2, level) ? DIM : FAINT}" stroke-width="${n(s)}" stroke-linecap="round" `
      + `d="M${n(mx + rad * Math.cos(a0))} ${n(cy + rad * Math.sin(a0))}A${n(rad)} ${n(rad)} 0 0 1 ${n(mx + rad * Math.cos(a1))} ${n(cy + rad * Math.sin(a1))}"/>`;
  }
  return out;
}

// ---------------------------------------------------------------- the files
mkdirSync(OUT, { recursive: true });
// Square glyphs all come out ICON px big: drawn in their own box of `box` points from 0, with padding in proportion,
// so that a 12-point arrow and a 28-point turn line up in the table (not to scale with each other).
const ICON = 48;
function square(name, box, body, title) {
  const pad = box * 0.15, v = box + 2 * pad;
  writeFileSync(join(OUT, name + '.svg'), `<svg xmlns="http://www.w3.org/2000/svg" width="${ICON}" height="${ICON}" viewBox="${n(-pad)} ${n(-pad)} ${n(v)} ${n(v)}">`
    + `<title>${title}</title>${body}</svg>\n`);
}
const P = 3;   // padding around the wide glyphs, in points
for (const k of ['IN', 'OUT', 'MISSED']) square('arrow-' + k.toLowerCase(), 12, stroke(FG, 1.7, arrow(0, 12, 12, k)), `Arrow.${k}`);
for (const k of ['STRAIGHT', 'LEFT', 'RIGHT', 'SLIGHT_LEFT', 'SLIGHT_RIGHT', 'SHARP_LEFT', 'SHARP_RIGHT', 'U_TURN', 'ROUNDABOUT', 'START', 'DESTINATION'])
  square('turn-' + k.toLowerCase().replace('_', '-'), 28, turn(0, 28, 28, k, FG), `Turn.${k}`);
for (const t of [12, 9, 6, 3, 0]) square('timer-' + t, 12, timer(0, 12, 12, t, FG), `Timer, ${t} of 12`);
square('choice-off', 16, choice(0, 8, false, FG), 'Choice.OFF');
square('choice-on', 16, choice(0, 8, true, FG), 'Choice.ON');
square('count', 20, count(0, 18, 3, FG), 'Count 3');
const IR = 24 * 0.42;   // the idle count's circle: radius h * 0.42 around baseline - h * 0.34
square('idle-count', 2 * IR, idleCount(0, IR + 24 * 0.34, 24, 3, FG), 'Idle count 3');
square('badge', 24, badge(12, 12, 24, 'D', 16, FG), 'Badge D');
square('state-dot', 9, stateDot(0, 4.5 + 24 * 0.27, 24), 'State dot');
square('dot', 10, circle(5, 5, 5, ' fill="#97c459"'), 'Dot');
square('pulse', 9, pulse(4.5, 4.5), 'Pulse');
const BH = 24 * 0.62, BW = BH * 0.86;   // the bell is a little narrower than high: centred in a square
square('bell', BH, bell((BH - BW) / 2, BH, 24, FG), 'Bell');
svg('dots', dotsWidth(10, 4.5, 15) + 2 * P, 9 + 2 * P, dots(P, 4.5 + P, 4, 10, 4.5, 15, FG), 'Dot scale, 4 of 10');
svg('dots-small', dotsWidth(10, 3, 9) + 2 * P, 6 + 2 * P, dots(P, 3 + P, 4, 10, 3, 9, FG), 'Dot scale in a row, 4 of 10');
svg('page-dots', dotsWidth(4, 3, 9) + 2 * P, 6 + 2 * P, dots(P, 3 + P, 0, 4, 3, 9, FG, 1), 'Page dots, 2 of 4');
const H = 20;   // status strip text height
svg('battery', H * 0.62 * 2.1 + 2 * P, H * 0.62 + 2 * P, battery(H * 0.62 * 2.1 + P, H * 0.62 * 1.05 + P, H, 70), 'Battery 70 %');
svg('signal', H * 0.17 * (2 + 3 * 2.9) + 2 * P, H * 0.34 + 2 * P, signal(H * 0.17 * (2 + 3 * 2.9) + P, H * 0.36 + H * 0.17 + P, H, 3), 'Signal 3 of 4');
svg('wifi', H * 1.1 + 2 * P, H * 0.92 + 2 * P, wifi(H * 1.15 + P, H * 0.88 + P, H, 2), 'Wi-Fi 2 of 3');   // arcs reach 0.51 h aside, 0.72 h up
console.log('wrote', OUT);
