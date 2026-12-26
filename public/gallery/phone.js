// The web gallery: mp02-ui's gallery app, compiled to JavaScript (gallery.js, built by tools/gallery/build.sh), in a
// phone on the page. Put <div class="phone" data-base="../"></div> where it goes (data-base: path to the site root)
// and load this script. Keys go to the phone while it has the focus: arrows, Enter (OK), Esc or Backspace (Back),
// digits, letters in text fields. Classic script on purpose, so it also runs from disk.
(() => {
  const el = document.querySelector('.phone');
  if (!el) return;
  const base = el.dataset.base || '../';
  const dir = base + 'gallery/';
  const store = (() => { try { return window.localStorage; } catch (e) { return null; } })();
  const saved = (k, d) => { const v = store && store.getItem('mp02-' + k); return v === null || v === undefined ? d : v; };
  const save = (k, v) => { if (store) store.setItem('mp02-' + k, v); };

  // ---------------------------------------------------------------- the phone

  const KEYS = [   // [label, key name for gallery.js, grid area, title]
    ['Back', 'Back', 'back', 'Back (Esc or Backspace)'],
    ['▲', 'ArrowUp', 'up', 'Up (↑)'],
    ['◀', 'ArrowLeft', 'left', 'Left (←)'],
    ['OK', 'OK', 'ok', 'OK (Enter)'],
    ['▶', 'ArrowRight', 'right', 'Right (→)'],
    ['▼', 'ArrowDown', 'down', 'Down (↓)'],
  ];
  const DIGITS = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '0', '#'];
  const ACCENTS = [['none', '#ffffff'], ['amber', '#ef9f27'], ['green', '#97c459'], ['blue', '#85b7eb']];

  el.innerHTML = `
    <div class="phone-body" tabindex="0" aria-label="The gallery app of mp02-ui. Focus it and use the arrow keys, Enter, Esc and digits.">
      <canvas id="mp02-screen" width="320" height="240" aria-hidden="true"></canvas>
      <div class="phone-keys">
        <div class="phone-nav">${KEYS.map(([t, k, a, h]) => `<button type="button" tabindex="-1" data-key="${k}" style="grid-area:${a}" title="${h}">${t}</button>`).join('')}</div>
        <div class="phone-pad">${DIGITS.map((d) => `<button type="button" tabindex="-1" data-key="${d}" title="${d}">${d}</button>`).join('')}</div>
      </div>
      <p class="phone-status" role="status">Loading the gallery …</p>
    </div>
    <div class="phone-settings">
      <span>Accent <span class="phone-choice" data-setting="mp02_akzent">${ACCENTS.map(([n, c], i) =>
        `<button type="button" data-value="${i}" title="${n}" aria-label="${n}" style="--c:${c}"></button>`).join('')}</span></span>
      <span>Background <span class="phone-choice" data-setting="mp02_farbe">
        <button type="button" data-value="0" title="green-black" aria-label="green-black" style="--c:#000e00"></button><button
          type="button" data-value="1" title="black" aria-label="black" style="--c:#000"></button></span></span>
      <span>Language <span class="phone-choice phone-lang">
        <button type="button" data-lang="en">EN</button><button type="button" data-lang="de">DE</button></span></span>
    </div>`;

  const body = el.querySelector('.phone-body');
  const canvas = el.querySelector('canvas');
  const status = el.querySelector('.phone-status');

  // Pixels per point: the canvas's CSS width over 320, times the device pixel ratio (sharp text when zoomed too)
  window.mp02Scale = Math.max(2, Math.ceil((Math.max(canvas.getBoundingClientRect().width, 320) / 320) * (window.devicePixelRatio || 1)));
  window.mp02Language = saved('lang', (navigator.language || 'en').slice(0, 2) === 'de' ? 'de' : 'en');
  window.mp02Settings = { mp02_akzent: +saved('mp02_akzent', 1), mp02_farbe: +saved('mp02_farbe', 0) };

  // ---------------------------------------------------------------- keys

  const send = (key, down, repeat) => window.mp02 && window.mp02.key && window.mp02.key(key, down, !!repeat);
  const NAV = { ArrowUp: 1, ArrowDown: 1, ArrowLeft: 1, ArrowRight: 1, Enter: 1, Escape: 1, Backspace: 1, Delete: 1 };
  const used = (e) => !e.metaKey && !e.ctrlKey && !e.altKey && (NAV[e.key] || e.key.length === 1);
  body.addEventListener('keydown', (e) => { if (!used(e)) return; e.preventDefault(); send(e.key, true, e.repeat); });
  body.addEventListener('keyup', (e) => { if (!used(e)) return; e.preventDefault(); send(e.key, false); });
  body.addEventListener('blur', () => releaseAll());

  // On-screen keys: pressed while held, repeating like a phone key (arrows and Back)
  const held = new Map();
  const releaseAll = () => { for (const k of [...held.keys()]) release(k); };
  const press = (k) => {
    if (held.has(k)) return;
    send(k, true);
    const repeat = /^Arrow|^Back$/.test(k);
    held.set(k, repeat ? setTimeout(function again() { send(k, true, true); held.set(k, setTimeout(again, 50)); }, 400) : 0);
  };
  const release = (k) => { if (!held.has(k)) return; clearTimeout(held.get(k)); held.delete(k); send(k, false); };
  for (const b of el.querySelectorAll('.phone-keys button')) {
    const k = b.dataset.key;
    b.addEventListener('pointerdown', (e) => { e.preventDefault(); body.focus({ preventScroll: true }); b.setPointerCapture(e.pointerId); press(k); });
    b.addEventListener('pointerup', () => release(k));
    b.addEventListener('pointercancel', () => release(k));
    b.addEventListener('lostpointercapture', () => release(k));
  }
  canvas.addEventListener('pointerdown', () => body.focus({ preventScroll: true }));

  // ---------------------------------------------------------------- settings

  const mark = () => {
    for (const g of el.querySelectorAll('.phone-choice[data-setting]'))
      for (const b of g.children) b.setAttribute('aria-pressed', +b.dataset.value === window.mp02Settings[g.dataset.setting]);
    for (const b of el.querySelectorAll('.phone-lang button')) b.setAttribute('aria-pressed', b.dataset.lang === window.mp02Language);
  };
  for (const g of el.querySelectorAll('.phone-choice[data-setting]'))
    for (const b of g.children) b.addEventListener('click', () => {
      window.mp02Settings[g.dataset.setting] = +b.dataset.value;
      save(g.dataset.setting, b.dataset.value);
      mark();
      if (window.mp02 && window.mp02.applySettings) window.mp02.applySettings();
    });
  for (const b of el.querySelectorAll('.phone-lang button'))
    b.addEventListener('click', () => { if (b.dataset.lang !== window.mp02Language) { save('lang', b.dataset.lang); location.reload(); } });
  mark();

  // ---------------------------------------------------------------- start

  const fetchBytes = (url) => fetch(url).then((r) => { if (!r.ok) throw new Error(url + ': ' + r.status); return r.arrayBuffer(); });
  const font = new FontFace('mp02', `url(${base}fonts/noto_sans_display.ttf)`);
  const script = (src) => new Promise((ok, fail) => { const s = document.createElement('script'); s.src = src; s.onload = ok; s.onerror = () => fail(new Error(src)); document.head.appendChild(s); });

  Promise.all([font.load(), fetchBytes(base + 'fonts/noto_sans_display.ttf'), fetchBytes(dir + 'karte.bin'), script(dir + 'gallery.js')])
    .then(([face, ttf, map]) => {
      document.fonts.add(face);
      window.mp02Assets = { 'noto_sans_display.ttf': ttf, 'karte.bin': map };
      window.mp02 = { ready: () => { status.textContent = 'Click the screen, then use the arrow keys, Enter (OK), Esc (Back) and digits, or press the keys here.'; } };
      window.main([]);
    })
    .catch((e) => {
      status.textContent = location.protocol === 'file:'
        ? 'The gallery loads its files with fetch, which browsers do not allow from disk: run npm run dev or npm run preview.'
        : 'The gallery did not load: ' + e.message;
    });
})();
