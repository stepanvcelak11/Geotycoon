# Topograf

Relaxační kreslená 3D idle/tycoon hra o zeměměřičích. Čisté HTML, CSS a JavaScript s vlastním WebGL 2 vykreslováním, bez knihoven, instalovatelná jako PWA a hratelná offline.

## Spuštění na počítači

Service Worker funguje jen přes `https://` nebo `http://localhost`, proto hru spusťte přes lokální server:

```bash
python3 -m http.server 8000     # ve Windows: py -m http.server 8000
# nebo: npx serve
```

Pak otevřete <http://localhost:8000>. Soubor `index.html` jde otevřít i dvojklikem, hra poběží, ale bez instalace a offline režimu.

## Hra v mobilu

Hru zveřejní GitHub Pages:

1. V repozitáři otevřete **Settings → Pages**.
2. V části *Build and deployment* nechte **Deploy from a branch**.
3. Vyberte větev `claude/eloquent-cori-i63mmp` a složku `/ (root)`, potom **Save**.
4. Za pár minut hra běží na <https://stepanvcelak11.github.io/Geotycoon/>.

Každá další změna nahraná do větve se na odkazu projeví sama.

- **Android (Chrome):** nabídka ⋮ → Přidat na plochu / Instalovat, nebo tlačítko v nastavení hry
- **iPhone (Safari):** Sdílet → Přidat na plochu
- **Počítač (Chrome, Edge):** ikona instalace v adresním řádku

## Soubory

| Soubor | Účel |
| --- | --- |
| `index.html` | celá hra (vzhled, logika, vykreslování) |
| `manifest.json` | název, barvy a ikony aplikace |
| `sw.js` | offline režim; při vydání nové verze zvyšte `VERZE` |
| `icons/` | ikony |
| `fonts/` | písma Baloo 2 a Nunito (licence OFL) |

## Ovládání

- **Myš:** tažení posouvá, kolečko přibližuje, tažení pravým tlačítkem otáčí
- **Dotyk:** jeden prst posouvá, dva prsty přibližují a otáčejí
- Klepnutí na šedý bod pomůže s měřením

## Jak hru rozšířit

- **Ceny a rychlosti:** objekty `METODY`, `STOPY` a `VYBAVENI` v sekci 1.
- **Nová zajímavost:** záznam v poli `FAKTA`.
- **Nová metoda měření:** záznam v `METODY`, třída s metodou `update(dt)` v sekci 5, řádek v `TRIDY` a vykreslení v `pripravSnimek()`.
- **Nová mapa:** objekt se stejným rozhraním jako `MAPA` (kopce, lesy, pole, řeka, cesta, mosty, domy).
- **Nový 3D model:** záznam v `MODELY` složený z hranolů, válců a koulí; do scény ho přidá funkce `D()`.
- **Prestiž:** `S.prestiz` už násobí cenu bodů a ukládá se. Chybí jen tlačítko, které postup vynuluje a násobič zvýší.

Pro ladění je v konzoli prohlížeče objekt `Topograf`, například `Topograf.stav.penize = 1e6`.
