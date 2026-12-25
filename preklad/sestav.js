#!/usr/bin/env node
/* Ze zdroje v češtině (cs.html) sestaví anglickou verzi hry (index.html).
   node preklad/sestav.js        sestaví, vypíše chybějící texty a skončí chybou, když něco nesedí
   Slovník je v en.json (český text: anglický text), zvláštní místa v upravy-en.js.
   Zápis {0}, {1} ve slovníku jsou vložené hodnoty; v angličtině můžou mít jiné pořadí nebo chybět. */
'use strict';
const fs = require('fs'), path = require('path'), koren = path.join(__dirname, '..');
let ac; for (const p of ['acorn', '/opt/node-tools/node_modules/acorn', path.join(koren, 'node_modules/acorn')]) try { ac = require(p); break; } catch (e) { }
if (!ac) { console.error('Chybí knihovna acorn: npm install --no-save acorn'); process.exit(1); }
const slovnik = JSON.parse(fs.readFileSync(path.join(__dirname, 'en.json'), 'utf8')), upravy = require('./upravy-en.js');
let zdroj = fs.readFileSync(path.join(koren, 'cs.html'), 'utf8'); const chyby = [], pouzite = new Set();
for (const [k, v] of Object.entries(slovnik)) for (const q of v.match(/\{\d+\}/g) || []) if (!k.includes(q)) chyby.push(`${q} není v českém textu: ${k.slice(0, 90)}`);
const HACKY = /[ěščřžýáíéúůťďňĚŠČŘŽÝÁÍÉÚŮŤĎŇ]/, JMENA = /Křovák|Příbram|Vojtěch|Kronštadt|Lišov|Budějovic|Třebová|Olšavka|Čeština|Bradáč|Vyšehrad|Jørn|Hluboká/;

for (const [a, b, n] of upravy) { const k = zdroj.split(a).length - 1; if (n === null ? !k && !/GEODET/.test(a) : k !== n) chyby.push(`úprava nalezena ${k}× místo ${n ?? 'aspoň 1'}×: ${a.slice(0, 90)}`); zdroj = zdroj.split(a).join(b); }

/** Přeloží jeden kousek textu, okolní mezery nechá být. V angličtině se procenta píšou bez mezery. */
const kousek = t => prelozKousek(t).replace(/([\d}])[ \u00a0]%(?![\w(])/g, '$1%');
function prelozKousek(t) {
  const s = t.trim(); if (!s) return t;
  if (Object.hasOwn(slovnik, s)) { pouzite.add(s); const i = t.indexOf(s); return t.slice(0, i) + slovnik[s] + t.slice(i + s.length); }
  if (/\{\d+\} z \{\d+\}/.test(s)) return t.replace(/(\{\d+\}) z (\{\d+\})/g, '$1 of $2');
  // desetinná čárka v samostatném čísle s jednotkou nebo znaménkem
  if (/^(?:[+−±σ]\s?)?\d+,\d+(?:\s?(?:m|mm|%|s|g|gon))?(?: = \d+,\d+ m)?$/.test(s) && /[+−±σm%sg]/.test(s)) return t.replace(/(\d),(\d)/g, '$1.$2');
  if (HACKY.test(s) && !JMENA.test(s) && !/uniform |gl_Position/.test(s)) chyby.push('bez překladu: ' + s.slice(0, 160).replace(/\n/g, ' '));
  return t;
}
/** Text s případnými značkami HTML: překládá se jen to mezi nimi a popisky v atributech. */
function preloz(t) {
  if (!/<[a-z\/!]/i.test(t)) return kousek(t);
  return t.split(/(<[^<>]*>)/).map(k => k[0] === '<' ? k.replace(/((?:aria-label|title|alt|placeholder)=")([^"]+)(")/g, (c, a, x, z) => a + kousek(x) + z) : kousek(k)).join('');
}
const bezp = s => s.replace(/<\/(script)/gi, '<\\/$1');

function skript(js) {
  const strom = ac.parse(js, { ecmaVersion: 'latest' });
  /** Vrátí úsek zdroje a..b s přeloženými řetězci uvnitř. */
  const uzly = []; (function w(n) { if (!n || typeof n.type !== 'string') return; if (n.type === 'Literal' && typeof n.value === 'string' || n.type === 'TemplateLiteral') { uzly.push(n); if (n.type === 'TemplateLiteral') { n.deti = n.expressions; } } for (const k in n) { if (k === 'deti') continue; const v = n[k]; if (Array.isArray(v)) v.forEach(x => x && w(x)); else if (v && typeof v === 'object' && v.type) w(v); } })(strom);
  uzly.sort((a, b) => a.start - b.start || b.end - a.end);
  function usek(a, b) { let o = '', p = a; for (const n of vrch(a, b)) { o += js.slice(p, n.start) + jeden(n); p = n.end; } return o + js.slice(p, b); }
  function vrch(a, b) { let lo = 0, hi = uzly.length; while (lo < hi) { const m = lo + hi >> 1; uzly[m].start < a ? lo = m + 1 : hi = m; } const r = []; let k = a; for (let i = lo; i < uzly.length && uzly[i].start < b; i++) { const n = uzly[i]; if (n.start >= k && n.end <= b) { r.push(n); k = n.end; } } return r; }
  function jeden(n) {
    if (n.type === 'Literal') { const q = preloz(n.value); return q === n.value ? js.slice(n.start, n.end) : bezp(JSON.stringify(q)); }
    const cely = n.quasis.map((q, k) => q.value.cooked + (k < n.expressions.length ? `{${k}}` : '')).join(''), q = preloz(cely), v = n.expressions.map(e => '${' + usek(e.start, e.end) + '}');
    if (q === cely) return '`' + n.quasis.map((x, k) => x.value.raw + (v[k] || '')).join('') + '`';
    return '`' + bezp(q.split(/(\{\d+\})/).map(c => { const m = /^\{(\d+)\}$/.exec(c); return m && v[m[1]] ? v[m[1]] : c.replace(/\\/g, '\\\\').replace(/`/g, '\\`').replace(/\$\{/g, '\\${'); }).join('')) + '`';
  }
  // dva různé české klíče se nesmějí přeložit stejně
  (function w(n) { if (!n || typeof n.type !== 'string') return; if (n.type === 'ObjectExpression') { const m = new Map(); for (const p of n.properties) if (p.key?.type === 'Literal' && typeof p.key.value === 'string') { const a = preloz(p.key.value); if (m.has(a) && m.get(a) !== p.key.value) chyby.push(`dva klíče stejně: ${m.get(a)} / ${p.key.value} → ${a}`); m.set(a, p.key.value); } } for (const k in n) { if (k === 'deti') continue; const v = n[k]; if (Array.isArray(v)) v.forEach(x => x && w(x)); else if (v && typeof v === 'object' && v.type) w(v); } })(strom);
  const o = usek(0, js.length); ac.parse(o, { ecmaVersion: 'latest' }); return o;
}
const i = zdroj.lastIndexOf('<script>') + 8, j = zdroj.lastIndexOf('</script>');
let hlava = zdroj.slice(0, i), pata = zdroj.slice(j);
const st = hlava.indexOf('<style>'), se = hlava.indexOf('</style>');
const html = t => t.split(/(<!--[\s\S]*?-->|<[^<>]*>)/).map(k => k.startsWith('<!--') ? k : k[0] === '<' ? k.replace(/((?:aria-label|title|alt|placeholder|content)=")([^"]+)(")/g, (c, a, x, z) => a + kousek(x) + z) : kousek(k)).join('');
hlava = html(hlava.slice(0, st)) + hlava.slice(st, se) + html(hlava.slice(se));
hlava = hlava.replace('<html lang="cs">', '<html lang="en">').replace('<meta charset="utf-8">', `<!-- Sestaveno z cs.html příkazem node preklad/sestav.js, neupravovat ručně. -->\n<meta charset="utf-8">\n<script>try { if (localStorage.getItem('topograf-jazyk') === 'cs') location.replace('cs.html' + location.hash); } catch (e) { }</script>`);
const ven = hlava + skript(zdroj.slice(i, j)) + pata;
const zbyle = Object.keys(slovnik).filter(k => !pouzite.has(k));
if (zbyle.length) console.log(`ve slovníku navíc (${zbyle.length}):`, zbyle.slice(0, 30).map(x => x.slice(0, 60)).join(' | '));
if (chyby.length) { console.error([...new Set(chyby)].join('\n')); process.exitCode = 1; }
if (!chyby.length || process.argv.includes('--presto')) { fs.writeFileSync(path.join(koren, 'index.html'), ven); console.log(`index.html: ${ven.length} znaků, ${pouzite.size} textů`); }
