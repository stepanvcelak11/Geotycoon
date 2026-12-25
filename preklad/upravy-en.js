// Místa, kde nestačí přeložit celý text: krátká slova, která jsou ve hře zároveň vnitřním názvem,
// zápis čísel a peněz, datum. Každá dvojice je [česky ve zdroji, anglicky, kolikrát se má najít].
module.exports = [
  // čísla a peníze
  [".replace('.', ',')", '', null],
  ["'cs-CZ'", "'en-US'", 2],
  ["'bld.'", "'Qa'", 1], ["'bil.'", "'T'", 1], ["'mld.'", "'B'", 1], ["'mil.'", "'M'", 1],
  ["fmt(n) + '\\u00a0Kč'", "'$' + fmt(n)", 1],
  ["localeCompare(b[1], 'cs')", "localeCompare(b[1], 'en')", 1],
  // mince v horní liště: místo K dolar
  ['M13 9.500v11M19 10.500l-5.500 5 5.500 5', 'M19.700 11.800c-1.300-1.900-7-2-7 .9 0 3 7.200 1.700 7.200 4.900 0 2.900-6 2.800-7.500.7M16.100 7.600v14.900', 1],
  // počítadlo u zvláštních čet: „patro 1 z 5“
  ["jednotka: 'patro'", "jednotka: 'level'", null], ["jednotka: 'bod'", "jednotka: 'point'", null], ["jednotka: 'odrazka'", "jednotka: 'reflector'", null], ["jednotka: 'stanice'", "jednotka: 'station'", null],
  // trojice pro počty
  ["'bod', 'body', 'bodů'", "'point', 'points', 'points'", null],
  ["'bedna', 'bedny', 'beden'", "'crate', 'crates', 'crates'", 1],
  ["'smlouvu', 'smlouvy', 'smluv'", "'contract', 'contracts', 'contracts'", 1],
  ["'kus', 'kusy', 'kusů'", "'piece', 'pieces', 'pieces'", 1],
  ["'chyba', 'chyby', 'chyb'", "'mistake', 'mistakes', 'mistakes'", 4],
  ["'krok', 'kroky', 'kroků'", "'step', 'steps', 'steps'", 3],
  ["'let', 'lety', 'letů'", "'flight', 'flights', 'flights'", 3],
  ["'stanovisko', 'stanoviska', 'stanovisek'", "'station', 'stations', 'stations'", 4],
  ["'sestava', 'sestavy', 'sestav'", "'setup', 'setups', 'setups'", 3],
  ["'kapitola', 'kapitoly', 'kapitol'", "'chapter', 'chapters', 'chapters'", 1],
  ["'kilometr', 'kilometry', 'kilometrů'", "'kilometer', 'kilometers', 'kilometers'", 1],
  ["'list', 'listy', 'listů'", "'sheet', 'sheets', 'sheets'", 2],
  ["'profil', 'profily', 'profilů'", "'profile', 'profiles', 'profiles'", 1],
  ["'pruh', 'pruhy', 'pruhů'", "'strip', 'strips', 'strips'", 1],
  ["'ulice', 'ulice', 'ulic'", "'street', 'streets', 'streets'", 2],
  ["'strana', 'strany', 'stran'", "'side', 'sides', 'sides'", 1],
  // jednotlivá slova
  ["z.urgent ? 'stihnuto' : 'hotovo'", "z.urgent ? 'in time' : 'done'", 1],
  ["hot || !E ? 'hotovo' :", "hot || !E ? 'done' :", 1],
  ["${hot ? 'hotovo' :", "${hot ? 'done' :", 1],
  ["'bod ' + ", "'point ' + ", 4], ["'hloubka ' + ", "'depth ' + ", 1], ["'vzad ' + ", "'back ' + ", 1], ["'orientace', smernik", "'orientation', smernik", 1],
  ["<span>natrvalo</span>", "<span>for good</span>", 1], ["×3' : 'silnice'", "×3' : 'road'", 1], ["nap('vzad'", "nap('back'", 1],
  ["'kotva', 'truhla'][", "'an anchor', 'a chest'][", 1],
  ["['plyn', '#ffd043'], ['voda', '#2f7df6'], ['kabely', '#ff8a3d']", "['gas', '#ffd043'], ['water', '#2f7df6'], ['cables', '#ff8a3d']", 1],
  ["? '1 krok' :", "? '1 step' :", 1],
  ["nap('sever'", "nap('north'", 1], ["nap('vlevo'", "nap('left'", 1], ["nap('vpravo'", "nap('right'", 1],
  ["nap('podlaha'", "nap('floor'", 1], ["nap('dny'", "nap('days'", 1],
  ["'svisle', true)", "'vertical', true)", 1],
  [".join(' a ')", ".join(' and ')", 3],
  ["'Kč').catch", "'$').catch", 1],
  // čas u zakázky na dny
  ["? 'dnes' :", "? 'today' :", 1],
  ["${[2, 3, 4, 12, 13, 14, 20, 21, 22, 23].includes(d.getHours()) ? 've' : 'v'}\\u00a0", 'at\\u00a0', 1],
  [".replace(/^(dnes|zítra)/, m => m === 'zítra' ? 'zítřka' : 'dneška').replace(/^v pondělí/, 'pondělí').replace(/^v úterý/, 'úterý').replace(/^ve středu/, 'středy').replace(/^ve čtvrtek/, 'čtvrtka').replace(/^v pátek/, 'pátku').replace(/^v sobotu/, 'soboty').replace(/^v neděli/, 'neděle').replace(/ ve?\\u00a0(\\d)/, ' $1')", ".replace(/^on /, '').replace(/ at\\u00a0(\\d)/, ' $1')", 1],
  // porovnání podle začátku názvu kroku a rod v češtině
  ['/^(Nasazení|Balení|Stativ a)/', '/^(Mounting|Packing|Tripod and)/', 1],
  [".replace(/(dům|Domov.*) je hotová/, '$1 je hotový').replace('Koleje je hotová', 'Koleje jsou hotové')", '', 1],
  // slovníček: podle čeho se pojem v textu pozná
  ["'GNSS|GPSk'", "'GNSS|GPS'", 1], ["'Hranol', 'hranol'", "'Prism', 'prism'", 1],
  ["'Stativ', 'stativ'", "'Tripod', 'tripod'", 1], ["'rozchod', 'Rozchod', 'rozchod'", "'rozchod', 'Gauge', 'gauge'", 1],
  ["Array.from('GEODET')", "Array.from('SURVEY')", null], ["[...'GEODET']", "[...'SURVEY']", null],
];
