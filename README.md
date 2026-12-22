# Topograf

Relaxační 2D idle/tycoon hra o zeměměřičích. Čisté HTML, CSS a JavaScript bez knihoven, instalovatelná jako PWA a hratelná offline.

## Spuštění na počítači

Service Worker funguje jen přes `https://` nebo `http://localhost`, proto hru spusťte přes lokální server:

```bash
python3 -m http.server 8000     # ve Windows: py -m http.server 8000
# nebo: npx serve
```

Pak otevřete <http://localhost:8000>. Soubor `index.html` jde otevřít i dvojklikem, hra poběží, ale bez instalace a offline režimu.

## Hra v mobilu

Mobil potřebuje adresu s `https`. Nejjednodušší je GitHub Pages: **Settings → Pages → Deploy from a branch**, vybrat větev a složku `/ (root)`. Hru zveřejní na adrese `https://<uživatel>.github.io/<repozitář>/`. Stránka je veřejná a u soukromého repozitáře vyžaduje placený tarif.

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

## Jak hru rozšířit

- **Ceny a rychlosti:** objekty `METODY`, `STOPY` a `VYBAVENI` v sekci 1.
- **Nová zajímavost:** záznam v poli `FAKTA`.
- **Nová metoda měření:** záznam v `METODY`, třída s metodou `update(dt)` v sekci 5, řádek v `TRIDY` a vykreslení v `kresli()`.
- **Nová mapa:** objekt se stejným rozhraním jako `MAPA` (kopce, lesy, řeka, cesta, mosty). Plochy polí jsou zatím přímo ve `vykresliPozadi()`.
- **Prestiž:** `S.prestiz` už násobí cenu bodů a ukládá se. Chybí jen tlačítko, které postup vynuluje a násobič zvýší.

Pro ladění je v konzoli prohlížeče objekt `Topograf`, například `Topograf.stav.penize = 1e6`.
