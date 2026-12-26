'use strict';

/* window.CFG comes from config.js, which tools/make_assets.py writes from family.json */
const $ = (s, r) => (r || document).querySelector(s), $$ = (s, r) => [...(r || document).querySelectorAll(s)];
const TV = window.TV || null;
const call = (f, ...a) => { try { return TV ? TV[f](...a) : null; } catch (e) { return null; } };
const read = (f, d) => { try { return JSON.parse(call(f)) || d; } catch (e) { return d; } };
const el = (tag, cls, txt) => { const e = document.createElement(tag); if (cls) e.className = cls; if (txt != null) e.textContent = txt; return e; };

const ICON = {
  wifi: 'M3 9.5a13 13 0 0 1 18 0M6.500 13a8 8 0 0 1 11 0M10 16.500a3 3 0 0 1 4 0M12 19.800v.1',
  sound: 'M4 10v4h3l5 4V6L7 10zM16 9a4 4 0 0 1 0 6M18.500 6.500a8 8 0 0 1 0 11',
  picture: 'M3 5h18v12H3zM9 21h6',
  bt: 'M7 7.500l10 9-5 4.500V3l5 4.500-10 9',
  moon: 'M19 14.500A8 8 0 0 1 9.500 5a8 8 0 1 0 9.500 9.500z',
  set: 'M4 7h9M19 7h1M4 17h1M11 17h9M13.500 7a2.500 2.500 0 1 0 5 0a2.500 2.500 0 1 0-5 0M5.500 17a2.500 2.500 0 1 0 5 0a2.500 2.500 0 1 0-5 0',
  hdmi: 'M7 3h10v7h1v5l-2 3v3H8v-3l-2-3v-5h1zM10 6v2M14 6v2',
  ant: 'M4 9h16v11H4zM8 4l4 5 4-5',
  link: 'M10 14a4 4 0 0 0 5.700 0l3.200-3.200a4 4 0 0 0-5.700-5.700L12 6.300M14 10a4 4 0 0 0-5.700 0l-3.200 3.200a4 4 0 0 0 5.700 5.700L12 17.700',
  plus: 'M12 5v14M5 12h14'
};
function row(h, icon, name, note, act) {
  const b = el('button', 'row'); b.style.height = h + 'px';
  b.innerHTML = `<svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="${ICON[icon]}"></path></svg>`;
  b.append(el('b', '', name), el('span', '', note || '')); b.onclick = act; return b;
}

/* ---- pages ---- */
document.title = CFG.title;
$$('[data-cfg]').forEach((e) => { e.textContent = CFG[e.dataset.cfg]; });
const PAGES = [['home', 'หน้าหลัก'], ['today', 'วันนี้'], ['football', 'บอล'], ['clips', 'คลิป'], ['album', 'รูปครอบครัว'], ['links', 'ลิงก์'], ['apps', 'แอป'], ['inputs', 'HDMI'], ['settings', 'ตั้งค่า']];
const BG = CFG.backgrounds;
const PACE = { home: 20000, saver: 15000 };
let page = '', bgi = 0, bgTimer = 0, front = 0, seq = 0, touched = Date.now();
function paint(name) {
  const imgs = [$('#bgA'), $('#bgB')], next = imgs[1 - front], my = ++seq;
  const done = () => { if (my !== seq) return; next.classList.add('on'); imgs[front].classList.remove('on'); front = 1 - front; };
  next.src = 'bg/' + name + '.jpg';
  (next.decode ? next.decode() : Promise.resolve()).then(done, done);
}
function show(p, focusTab) {
  page = p; bgi = 0; clearInterval(bgTimer);
  $$('.view').forEach((v) => v.classList.toggle('on', v.id === p));
  $('#tabs').style.display = p === 'saver' ? 'none' : '';
  $$('#nav button').forEach((b) => b.classList.toggle('on', b.dataset.go === p));
  paint(BG[p][0]);
  if (BG[p].length > 1) bgTimer = setInterval(() => {
    if (document.hidden) return;
    bgi = (bgi + 1) % BG[p].length; paint(BG[p][bgi]);
    if (p === 'saver') $('#sclock').style.transform = bgi % 2 ? 'translate(700px,-8px)' : 'none';
  }, PACE[p] || 14000);
  if (p === 'saver') { document.activeElement && document.activeElement.blur(); return; }
  const first = focusTab ? $(`#nav [data-go=${p}]`) : ($(`#${p} [data-first]`) || $(`#${p} button`) || $(`#nav [data-go=${p}]`));
  if (first) first.focus({ preventScroll: true });
}

/* ---- clock and football ---- */
const TH = { 'Arsenal': 'อาร์เซนอล', 'Aston Villa': 'แอสตัน วิลล่า', 'Bournemouth': 'บอร์นมัธ', 'Brentford': 'เบรนท์ฟอร์ด', 'Brighton': 'ไบรท์ตัน', 'Chelsea': 'เชลซี', 'Coventry': 'โคเวนทรี', 'Crystal Palace': 'คริสตัล พาเลซ', 'Everton': 'เอฟเวอร์ตัน', 'Fulham': 'ฟูแล่ม', 'Hull': 'ฮัลล์ ซิตี้', 'Ipswich': 'อิปสวิช', 'Leeds': 'ลีดส์', 'Liverpool': 'ลิเวอร์พูล', 'Man City': 'แมนฯ ซิตี้', 'Man Utd': 'แมนฯ ยูไนเต็ด', 'Newcastle': 'นิวคาสเซิล', "Nott'm Forest": 'ฟอเรสต์', 'Spurs': 'สเปอร์ส', 'Sunderland': 'ซันเดอร์แลนด์' };
const SAVED = { games: [['2026-12-26T17:30:00Z', 'ฮัลล์ ซิตี้ พบ ลิเวอร์พูล'], ['2026-12-30T20:15:00Z', 'แอสตัน วิลล่า พบ ลิเวอร์พูล'], ['2027-01-02T15:00:00Z', 'ลิเวอร์พูล พบ โคเวนทรี'], ['2027-01-05T20:15:00Z', 'ซันเดอร์แลนด์ พบ ลิเวอร์พูล']].map(([t, n]) => ({ t, n })), results: [{ r: 'ชนะ', o: 'สเปอร์ส', s: '2-1' }, { r: 'เสมอ', o: 'ลีดส์', s: '0-0' }, { r: 'แพ้', o: 'เชลซี', s: '0-3' }], rank: 'อันดับ 4 หลัง 16 นัด' };
let FB = SAVED;
function loadFB() {
  const all = read('football', null); if (!Array.isArray(all)) return;
  const L = 'Liverpool', nm = (t) => TH[t] || t, T = {}, games = [], done = [];
  for (const m of all) {
    const h = m.HomeTeam, a = m.AwayTeam, x = m.HomeTeamScore, y = m.AwayTeamScore, t = String(m.DateUtc).replace(' ', 'T'), played = Number.isFinite(x) && Number.isFinite(y);
    if (played) [[h, x, y], [a, y, x]].forEach(([k, f, g]) => { const r = T[k] || (T[k] = { k, p: 0, d: 0, f: 0, n: 0 }); r.n++; r.f += f; r.d += f - g; r.p += f > g ? 3 : f === g ? 1 : 0; });
    if (h !== L && a !== L) continue;
    if (!played) games.push({ t, n: nm(h) + ' พบ ' + nm(a) });
    else { const f = h === L ? x : y, g = h === L ? y : x; done.push({ t, r: f > g ? 'ชนะ' : f === g ? 'เสมอ' : 'แพ้', o: nm(h === L ? a : h), s: f + '-' + g }); }
  }
  if (!games.length && !done.length) return;
  done.sort((a, b) => a.t < b.t ? 1 : -1);
  const tab = Object.values(T).sort((a, b) => b.p - a.p || b.d - a.d || b.f - a.f), i = tab.findIndex((r) => r.k === L);
  FB = { games, results: done.slice(0, 3), rank: i < 0 ? '' : `อันดับ ${i + 1} หลัง ${tab[i].n} นัด` };
}
const p2 = (n) => String(n).padStart(2, '0');
const DAY = ['อาทิตย์', 'จันทร์', 'อังคาร', 'พุธ', 'พฤหัส', 'ศุกร์', 'เสาร์'], MON = ['ม.ค.', 'ก.พ.', 'มี.ค.', 'เม.ย.', 'พ.ค.', 'มิ.ย.', 'ก.ค.', 'ส.ค.', 'ก.ย.', 'ต.ค.', 'พ.ย.', 'ธ.ค.'], MONTH = ['มกราคม', 'กุมภาพันธ์', 'มีนาคม', 'เมษายน', 'พฤษภาคม', 'มิถุนายน', 'กรกฎาคม', 'สิงหาคม', 'กันยายน', 'ตุลาคม', 'พฤศจิกายน', 'ธันวาคม'];
const hm = (d) => p2(d.getHours()) + ':' + p2(d.getMinutes());
let shown = '';
function put(sel, t) { $$(sel).forEach((e) => { if (e.textContent !== t) e.textContent = t; }); }
function tick() {
  const d = new Date(), k = hm(d); if (k === shown) return; shown = k; today(d);
  const h = d.getHours();
  put('.time', k); put('.date', `วัน${DAY[d.getDay()]}ที่ ${d.getDate()} ${MONTH[d.getMonth()]}`);
  put('#greet', (h < 5 ? 'สวัสดียามค่ำคืน' : h < 12 ? 'สวัสดีตอนเช้า' : h < 16 ? 'สวัสดีตอนบ่าย' : h < 20 ? 'สวัสดีตอนเย็น' : 'สวัสดียามค่ำคืน') + ' ' + CFG.name);
  const now = +d, up = FB.games.map((g) => ({ ...g, at: new Date(g.t) })).filter((g) => +g.at + 7200000 > now).sort((a, b) => a.at - b.at), n = up[0];
  if (!n) { put('.mname', 'รอโปรแกรมใหม่'); put('.mwhen', 'ให้หลานช่วยอัปเดต'); put('.mleft', ''); }
  else {
    const m = Math.floor((n.at - now) / 60000);
    put('.mname', n.n); put('.mwhen', `${DAY[n.at.getDay()]} ${n.at.getDate()} ${MON[n.at.getMonth()]} ${hm(n.at)} น.`);
    put('.mleft', m <= 0 ? 'กำลังแข่ง' : m >= 1440 ? `อีก ${Math.floor(m / 1440)} วัน` : m >= 60 ? `อีก ${Math.floor(m / 60)} ชม. ${m % 60} นาที` : `อีก ${m} นาที`);
  }
  const box = $('#later'); box.textContent = '';
  up.slice(1, 4).forEach((g) => { const r = el('div', 'line'); r.append(el('span', '', g.n), el('b', '', `${g.at.getDate()} ${MON[g.at.getMonth()]} ${hm(g.at)}`)); r.lastChild.style.fontWeight = 400; box.append(r); });
}

/* ---- today: weather, dust, holy days, lottery ---- */
const HOLY = '2027-01-01 01-07 01-15 01-22 01-30 02-06 02-14 02-21 03-01 03-07 03-15 03-22 03-30 04-06 04-14 04-21 04-29 05-05 05-13 05-20 05-28 06-04 06-12 06-19 06-27 07-03 07-11 07-18 07-26 08-02 08-10 08-17 08-25 08-31 09-08 09-15 09-23 09-30 10-08 10-15 10-23 10-29 11-06 11-13 11-21 11-28 12-06 12-13 12-21 12-27'.split(' ').map((x) => x.length > 5 ? x : '2027-' + x);
const FEAST = { '2027-02-21': 'มาฆบูชา', '2027-05-20': 'วิสาขบูชา', '2027-07-18': 'อาสาฬหบูชา', '2027-10-15': 'ออกพรรษา' };
const ymd = (d) => d.getFullYear() + '-' + p2(d.getMonth() + 1) + '-' + p2(d.getDate());
const SKY = (c) => c === 0 ? 'ฟ้าใส' : c <= 2 ? 'มีเมฆบ้าง' : c === 3 ? 'เมฆมาก' : c <= 48 ? 'มีหมอก' : c <= 57 ? 'ฝนปรอย' : c <= 67 || (c >= 80 && c <= 82) ? 'ฝนตก' : c >= 95 ? 'ฝนฟ้าคะนอง' : 'อากาศแปรปรวน';
const DUST = (v) => v <= 15 ? ['ฝุ่นน้อยมาก', 'ออกไปเดินเล่นได้สบาย'] : v <= 25 ? ['ฝุ่นน้อย', 'ออกไปเดินเล่นได้'] : v <= 37.5 ? ['ฝุ่นปานกลาง', 'ถ้าอยู่ข้างนอกนาน ใส่หน้ากากด้วย'] : v <= 75 ? ['ฝุ่นเยอะ', 'อยู่ข้างนอกให้น้อยลง ใส่หน้ากากด้วย'] : ['ฝุ่นเยอะมาก', 'วันนี้อยู่ในบ้านดีกว่า'];
function lines(box, list) { box.textContent = ''; list.forEach(([c, t, st]) => { const e = el('div', c, t); if (st) e.style.cssText = st; box.append(e); }); }
function today(d) {
  const key = ymd(d), W = read('weather', null), home = $('#wx'); home.textContent = '';
  let ok = false;
  try {
    if (W && d - W.at < 6 * 3600000) {
      const c = W.w.current, y = W.w.daily, i = y.time.indexOf(key), t = Math.round(c.temperature_2m), dust = Number.isFinite(W.pm) ? DUST(W.pm) : null, rain = i < 0 ? null : y.precipitation_probability_max[i];
      const wet = c.weather_code >= 51, soon = rain != null && rain >= 50;
      lines(home, [['', t + '°', 'font-size:46px;font-weight:700'], ['', wet ? SKY(c.weather_code) : soon ? 'ฝนน่าจะตก' : dust ? dust[0] : SKY(c.weather_code), 'font-size:24px;font-weight:600']]);
      put('#wplace', W.place);
      const out = [['big', t + '°'], ['say', SKY(c.weather_code) + (i < 0 ? '' : ` สูงสุด ${Math.round(y.temperature_2m_max[i])}° ต่ำสุด ${Math.round(y.temperature_2m_min[i])}°` + (rain == null ? '' : ` โอกาสฝน ${rain}%`))]];
      if (dust) out.push(['say', `${dust[0]} (PM2.5 ราว ${Math.round(W.pm)})`, 'font-weight:700'], ['say', dust[1]]);
      lines($('#wbody'), out); ok = true;
    }
  } catch (e) { home.textContent = ''; }
  if (!ok) { put('#wplace', 'อากาศวันนี้'); lines($('#wbody'), [['say', 'ยังไม่มีข้อมูล รอทีวีต่อเน็ตสักครู่']]); }

  const tm = new Date(d); tm.setDate(tm.getDate() + 1); const next = HOLY.filter((x) => x >= key).slice(0, 3);
  put('#holy', HOLY.includes(key) ? '  วันนี้วันพระ' : HOLY.includes(ymd(tm)) ? '  พรุ่งนี้วันพระ' : '');
  const say = (x) => { const a = x.split('-').map(Number), o = new Date(a[0], a[1] - 1, a[2]), n = Math.round((o - new Date(d.getFullYear(), d.getMonth(), d.getDate())) / 86400000); return [`วัน${DAY[o.getDay()]}ที่ ${a[2]} ${MONTH[a[1] - 1]}`, n === 0 ? 'วันนี้' : n === 1 ? 'พรุ่งนี้' : `อีก ${n} วัน`, FEAST[x]]; };
  const hb = $('#hbody'); hb.textContent = '';
  if (!next.length) lines(hb, [['say', 'ให้หลานช่วยอัปเดตปฏิทินปีใหม่']]);
  next.slice(0, 2).forEach((x) => { const [a, b, f] = say(x), r = el('div', 'line'); r.append(el('span', '', a + (f ? ' ' + f : '')), el('b', '', b)); hb.append(r); });

  const L = read('lottery', null), lb = $('#lbody'), nums = (k) => { try { return L.data[k].number.map((n) => String(n.value)).filter((n) => /^\d+$/.test(n)); } catch (e) { return []; } };
  const first = nums('first')[0];
  if (!first) { put('#ldate', ''); lines(lb, [['say', 'ยังไม่มีข้อมูล รอทีวีต่อเน็ตสักครู่']]); return; }
  const [ly, lm, ld] = L.date.split('-').map(Number); put('#ldate', `งวด ${ld} ${MONTH[lm - 1]} ${ly + 543}`);
  lines(lb, [['say', 'รางวัลที่ 1', 'margin-top:14px'], ['big', first, 'letter-spacing:.06em']]);
  const cell = (n, k) => { const e = el('div', '', n); e.append(el('b', '', nums(k).join('  ') || 'รอผล')); return e; };
  const r1 = el('div', 'num'), r2 = el('div', 'num'); r1.append(cell('เลขท้าย 2 ตัว', 'last2'), cell('เลขหน้า 3 ตัว', 'last3f')); r2.append(cell('เลขท้าย 3 ตัว', 'last3b'), cell('ข้างเคียงรางวัลที่ 1', 'near1')); lb.append(r1, r2, el('div', 'say', 'ตรวจกับใบจริงอีกครั้งก่อนไปขึ้นเงิน')); lb.lastChild.style.cssText = 'font-size:24px;margin-top:18px';
}
function clips() {
  const g = $('#clipgrid'), V = read('videos', []); g.textContent = '';
  V.slice(0, 6).forEach((v) => { const b = el('button', 'k clip'), i = new Image(); i.alt = ''; i.src = 'yt/' + v.id; b.append(i, el('span', '', v.n)); b.onclick = () => { if (call('video', v.id) === false) say('เปิดคลิปไม่ได้', 'ลองเปิดแอป YouTube แทน', [['เปิด YouTube', () => open('com.google.android.youtube.tv')]]); }; g.append(b); });
  if (!V.length) { const e = el('div', 'say', 'ยังไม่มีคลิป รอทีวีต่อเน็ตสักครู่'); e.style.gridColumn = '1/4'; g.append(e); }
}

function results() {
  put('#rank', FB.rank || ''); $('#results').textContent = '';
  FB.results.slice(0, 3).forEach((g) => { const r = el('div', 'line'); r.append(el('i', g.r === 'ชนะ' ? 'w' : '', g.r), el('span', '', 'พบ ' + g.o), el('b', '', g.s)); $('#results').append(r); });
}

/* ---- apps ---- */
let APPS = [];
const byPkg = (p) => APPS.find((a) => a.pkg === p), mono = () => APPS.find((a) => /mono\s*max/i.test(a.label));
const open = (pkg) => { if (call('launch', pkg) === false) say('เปิดแอปนี้ไม่ได้', 'ลองเปิดใหม่อีกครั้ง หรือให้หลานช่วยดู'); };
function face(b, a) {
  b.textContent = a.label; b.setAttribute('aria-label', a.label);
  if (a.art) { const i = new Image(); i.alt = ''; if (a.art === 'icon') i.className = 'icon'; i.onload = () => { if (a.art !== 'icon') b.append(i); else { b.textContent = ''; b.append(i); } }; i.src = 'icon/' + a.pkg; }
}
function football() {
  const m = mono(); if (m) return open(m.pkg);
  const ais = byPkg('com.ais.mimo.aisplay.tv');
  say('ยังไม่มีแอป Monomax', 'บอลพรีเมียร์ลีกอยู่ใน Monomax ให้หลานช่วยลงแอปและสมัครก่อน', [['หาใน Play Store', () => call('store', 'monomax')], ...(ais ? [['เปิด AIS Play', () => open(ais.pkg)]] : [])]);
}
function dock() {
  const D = [['com.truedmp.idtv', 'ดูทีวี', 'TrueID TV'], ['mono', 'ดูบอล', 'Monomax'], ['com.google.android.youtube.tv', 'ยูทูบ', 'YouTube'], ['com.netflix.ninja', 'ดูหนัง', 'Netflix'], ['com.disney.disneyplus', 'ดิสนีย์', 'Disney+']];
  $('#dock').textContent = '';
  D.forEach(([pkg, th, name], i) => {
    const a = pkg === 'mono' ? mono() : byPkg(pkg), w = el('div'), b = el('button', 'k tile');
    w.style.cssText = 'display:flex;flex-direction:column;align-items:center;gap:10px';
    face(b, a || { label: name }); if (!i) b.dataset.first = 1;
    b.onclick = pkg === 'mono' ? football : a ? () => open(pkg) : () => say('ยังไม่มีแอป ' + name, 'ให้หลานช่วยลงแอปนี้ก่อน', [['หาใน Play Store', () => call('store', name)]]);
    const c = el('span', '', th); c.style.cssText = 'font-size:24px;font-weight:600;line-height:1.35'; w.append(b, c); $('#dock').append(w);
  });
}
function appgrid() {
  const g = $('#appgrid'); g.textContent = '';
  APPS.forEach((a) => { const b = el('button', 'k tile'); b.style.height = '96px'; face(b, a); b.onclick = () => open(a.pkg); g.append(b); });
  if (!APPS.length) g.append(el('div', '', 'ยังหาแอปไม่เจอ'));
}

/* ---- photos ---- */
const PH = CFG.photos;
let vi = 0, back = null;
function view(i) { vi = (i + PH.length) % PH.length; $('#vimg').src = `photo/${PH[vi][0]}.jpg`; put('#vcap', PH[vi][1]); }
function closeViewer() { $('#viewer').classList.remove('on'); const b = $$('#photos button')[vi]; if (b) b.focus(); }

/* ---- small message box, always with a way out ---- */
function say(t, b, acts) {
  back = document.activeElement; put('#mt', t); put('#mb', b); const m = $('#ma'); m.textContent = '';
  [...(acts || []), ['ปิด', null]].forEach(([n, f]) => { const x = el('button', 'k pill', n); x.onclick = () => { hush(); if (f) f(); }; m.append(x); });
  $('#msg').classList.add('on'); $('button', m).focus();
}
function hush() { $('#msg').classList.remove('on'); if (back && back.isConnected) back.focus(); }

/* ---- remote ---- */
const scope = () => $('#msg').classList.contains('on') ? $('#msg') : $('#viewer').classList.contains('on') ? $('#viewer') : null;
function key(k) {
  touched = Date.now();
  if (page === 'saver') { show('home'); return true; }
  const s = scope();
  if (k === 'Back') {
    if (s && s.id === 'msg') { hush(); return true; }
    if (s) { closeViewer(); return true; }
    if (page !== 'home') { show('home'); return true; }
    return false;
  }
  const all = s ? $$('button', s) : [...$$('#nav button'), ...$$(`#${page} button`)], cur = document.activeElement;
  if (k === 'Enter') { if (all.includes(cur)) cur.click(); else if (all.length) (s ? all[0] : $(`#${page} button`) || all[0]).focus(); return true; }
  const d = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] }[k];
  if (!d) return false;
  if (!all.includes(cur)) { ($(`#${page} [data-first]`) || $(`#${page} button`) || all[0]).focus({ preventScroll: true }); return true; }
  const box = (e) => e.getBoundingClientRect(), a = box(cur), x = a.left + a.width / 2, y = a.top + a.height / 2;
  let best = null, score = Infinity;
  for (const e of all) {
    if (e === cur) continue;
    const b = box(e), ex = b.left + b.width / 2, ey = b.top + b.height / 2, along = (ex - x) * d[0] + (ey - y) * d[1];
    if (along < 4) continue;
    const side = d[0] ? Math.max(0, b.top - a.bottom, a.top - b.bottom) : Math.max(0, b.left - a.right, a.left - b.right);
    if (d[0] && side > 0) continue;
    const v = along + side * 4 + (d[0] ? Math.abs(ey - y) : Math.abs(ex - x)) * 0.6;
    if (v < score) { score = v; best = e; }
  }
  if (best && !s && best.closest('#nav') && !cur.closest('#nav')) best = $('#nav .on') || best;
  if (best) best.focus({ preventScroll: true });
  if (page === 'apps') scrollApps();
  return true;
}
function scrollApps() {
  const g = $('#appgrid'), c = document.activeElement; let y = 0;
  if (g.contains(c)) { const r = Math.floor([...g.children].indexOf(c) / 3), rows = Math.ceil(g.children.length / 3); y = Math.max(0, Math.min(r - 2, rows - 4)) * 116; }
  g.style.transform = `translateY(${-y}px)`;
}
window.key = key;
if (!TV) addEventListener('keydown', (e) => { const k = e.key === 'Escape' ? 'Back' : e.key; if (key(k)) e.preventDefault(); });

/* ---- data the phone or computer can refresh ---- */
function links() {
  const box = $('#linkrows'); box.textContent = '';
  (call('links') || 'ข่าวลิเวอร์พูล | https://www.liverpoolfc.com/').split(/\r?\n/).map((s) => s.replace(/^\uFEFF/, '').trim()).filter((s) => s && s[0] !== '#').map((s) => { const i = s.indexOf('|'); return [s.slice(0, i).trim(), s.slice(i + 1).trim()]; }).filter(([n, u]) => n && /^https?:\/\/[^\s]+$/i.test(u)).slice(0, 5).forEach(([n, u]) => {
    let host = u; try { host = new URL(u).hostname.replace(/^www\./, ''); } catch (e) { return; }
    box.append(row(78, 'link', n, host.length > 26 ? '' : host, () => call('web', u, n)));
  });
  box.append(row(78, 'plus', 'เพิ่มลิงก์', 'ให้หลานช่วยเพิ่ม', () => say('เพิ่มลิงก์', 'เปิดไฟล์ links.txt บนคอม พิมพ์ชื่อกับลิงก์ แล้วดับเบิลคลิก 6-update-links')));
}
function inputs() {
  const box = $('#inputrows'), L = read('inputs', []); box.textContent = '';
  L.forEach((x) => box.append(row(L.length > 5 ? 66 : 84, x.type === 'tuner' ? 'ant' : 'hdmi', x.label, '', () => { if (call('input', x.id) === false) say('สลับช่องไม่ได้', 'ใช้ปุ่ม Input บนรีโมตแทนได้'); })));
  if (!L.length) box.append(row(84, 'hdmi', 'เปิดรายการช่องของทีวี', '', () => { if (call('launch', 'com.vt.tv.tvcenter') === false) say('เปิดไม่ได้', 'ใช้ปุ่ม Input บนรีโมตแทนได้'); }));
}
function refresh() { APPS = read('apps', []); dock(); appgrid(); links(); inputs(); clips(); }
window.resume = (force) => {
  touched = Date.now(); loadFB(); results(); shown = ''; tick();
  const n = read('apps', []).map((a) => a.pkg).join(), old = APPS.map((a) => a.pkg).join();
  if (!force && n === old) return;
  const c = document.activeElement, lost = c && c.closest('#dock,#appgrid,#linkrows,#inputrows,#clipgrid'); refresh();
  if (lost && !scope()) show(page);
};
window.goHome = () => { $('#viewer').classList.remove('on'); $('#msg').classList.remove('on'); touched = Date.now(); show('home'); };

PAGES.forEach(([p, t]) => { const b = el('button', '', t); b.dataset.go = p; b.onclick = () => show(p); $('#nav').append(b); });
$('#match').onclick = () => show('football');
$('#watch').textContent = 'เปิด Monomax ดูบอลสด'; $('#watch').onclick = football;
PH.forEach(([f, c, pos], i) => { const b = el('button', 'ph'), im = new Image(); im.src = `photo/${f}.jpg`; im.alt = c; im.style.objectPosition = pos; b.append(im, el('span', '', c)); b.onclick = () => { view(i); $('#viewer').classList.add('on'); $('#vnext').focus(); }; $('#photos').append(b); });
$('#vprev').onclick = () => view(vi - 1); $('#vnext').onclick = () => view(vi + 1); $('#vclose').onclick = closeViewer;
[['wifi', 'Wi-Fi', 'เปลี่ยนเครือข่าย', 'wifi'], ['sound', 'เสียง', 'เมนูของทีวี', 'sound'], ['picture', 'ภาพ', 'เมนูของทีวี', 'display'], ['bt', 'บลูทูธ', 'ลำโพงหรือหูฟัง', 'bluetooth'], ['moon', 'พักหน้าจอ', 'รูปครอบครัว', ''], ['set', 'ตั้งค่าทั้งหมด', 'เมนูหลักของทีวี', 'all']].forEach(([i, n, s, a]) => $('#setrows').append(row(68, i, n, s, a ? () => call('settings', a) : () => show('saver'))));
loadFB(); results(); refresh(); tick(); setInterval(tick, 1000);
setInterval(() => { if (page !== 'saver' && !document.hidden && !scope() && Date.now() - touched > 300000) show('saver'); }, 10000);
show('home');
