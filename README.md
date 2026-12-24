# Topograf

Relaxační kreslená 3D idle/tycoon hra o zeměměřičích. Čisté HTML, CSS a JavaScript s vlastním WebGL 2 vykreslováním, bez knihoven, instalovatelná jako PWA a hratelná offline.

## O co jde

Po dědovi zbyl hráči starý atlas s patnácti bílými místy, od vesnice přes Josefov, Prahu a velkolom až po Island, kosmodrom nebo Kjóto. Každá dokončená zakázka vybarví kousek mapy. Hotová mapa se odevzdá, přibudou razítka a hráč si ze tří míst vybere, kam pojede dál.

- **Úkol vlevo nahoře** vždy říká, co dělat dál, a po klepnutí ukáže kam.
- **Devět metod:** totálka ve dvou (geodet a figurant), one-man totálka (geodet sám), nivelace, hledání sítí s georadarem, GNSS, měřicí loď se sonarem, laserový skener, dron a mobilní mapování autem.
- **Každá schopnost dělá něco jiného:** úroveň metody zvedá cenu a rychlost, dovednosti čety zrychlují přípravu, přidávají přesné body a nové zakázky, vybavení mění způsob práce (`DOVEDNOSTI`, `SPEC`, `VYBAVENI`, `KANCL`).
- **Spodní lišta** má čtyři záložky: Čety, Kancelář, Smlouvy a Atlas. Zelené tlačítko znamená, že na nákup máš; šedé se plní a ukazuje, za jak dlouho našetříš.
- **Metoda má jednu úroveň.** Každá zvedne cenu bodu o 12 % (cena roste 1,15× za úroveň) a každá pátá je milník: rychlejší měření, rychlejší chůze, nebo dvojnásobná cena.
- **Postup jako v praxi:** každá zakázka začíná dvěma body měřické sítě. Totálka pak stojí na jednom z nich, centruje, orientuje se na druhý a na konci orientaci zkontroluje. Nivelace krokuje stejně dlouhé záměry.
- **Denní doba:** den, zlatá hodina, soumrak a svítání (`DEN` = délka v sekundách); jen vzhled, na měření vliv nemá. Kancelář na mapě roste podle nakoupeného vybavení (`kresliKancelar`).
- **Vzhled čet:** obor mění oblečení (`OBLECENI`), úroveň přidává opasek, čelovku a zlatou helmu, dovednosti mění boty, přístroj a doplňky (`vzhled`, `ustroj`). Stejně vypadá i portrét v obchodě (`portret`).
- **Méně klikání:** čety s oborem se učí samy, přepínač „Učí se samy“ to zapne všem; „Vylepšovat samo“ (od úrovně 10) kupuje levné úrovně metod.
- **Další čety přicházejí s úrovní:** první četu oboru hráč najme, další se přidají samy na úrovních 5, 10, 20, 35 a 50 (`CETA_NA`, `narok`, `pridavejCety`), pokud se vejdou na mapu. Jejich nábor je v ceně úrovně.
- **Pracovní oblečení:** všichni v terénu nosí reflexní bundy a kalhoty (`OBLECENI`, `REF`), lidé z příhod civilní (`civil`).
- **Počasí a příhody:** déšť, mlha, vítr nebo vedro některým metodám pomůžou a jiným uškodí (`POCASI`). Drobné příhody v terénu (`PRIHODY`) vyřeší klepnutí a četa pak chvíli pracuje dvakrát rychleji. Co se u čety objeví (soused, zvíře, auto…), určuje `PRIHODA_V`, kreslí to `kresliPrihodu()`.
- **Čety** sbírají zkušenosti, učí se dovednosti a od 5. úrovně mají obor. Jezdí s hráčem na všechna místa.
- **Smlouvy na čas** a **káva** odměňují aktivní hru. Za dvojitou šibeniční je bedna, ve které může být lepší přístroj.
- **Zakázka na dny:** samostatný svět s jednou četou, který běží podle skutečných hodin, i když je hra zavřená (`DLOUHE`, `dlPlan`, `dlStav`). Přes den se měří, večer zálohují data, v noci se spí. Každá zakázka má rekognoskaci, síť, měření, výpočet, chybu k odhalení a doměření. Platí bednami se stroji. Ostrov má vlastní terén, vodu a stíny a kreslí se stejně jako hlavní mapa (`dlKrajina`, `dlVyska`, `dlScena`). Hlavní mapa bez hráče nevydělává.
- **Mapa se staví sama:** na začátku není žádná silnice. Pokládá ji finišer, zůstane tam a teprve po ní jezdí auto se skenerem a provoz (`S.cesta`). Zůstávají i domy a mezníky z hotových zakázek.
- **Odbočky a kruháče:** na hotové hlavní silnici staví finišer dál křižovatky, zatáčky a okružní křižovatky. Kudy povedou, spočítá `najdiVetve()` podle volného místa na mapě, hotové díly jsou v `S.vetve`. Trať je křivka (`bod(s)`, `vys(s)`), polohu na ní vrací `naTrati()`.
- **Bedny:** chodí po čtvrtinách mapy, za odevzdání, za velkou stavbu a za zakázku na dny. Otevírají se páčidlem v 3D scéně.
- **Sklad techniky:** skutečné přístroje padají z beden a zůstávají napořád. Koupit nejdou. Z každé zvláštní profese navíc zůstane jeden kousek výbavy.
- **Hlavní geodet:** na začátku hry se vybírá jeden člověk a jeho obor (`HRD_OBORY`). Je to četa 0 své metody, začíná s ním každá mapa a jeho úroveň roste do 40 (`HRD_MAX`, tituly v `TITULY`).
- **Přesnost:** každá zakázka má odchylku (`overPresnost`). Počítají se jen přesné zakázky, takže nepovedené začátky nevadí. Bronz je za hotovou mapu, stříbro a zlato za jejich počet (`MEDAILE`), a na mapy se dá vracet.
- **Moje město:** trvalá mapa (`S.mesto`, `STAVBY_M`, `PARCELY`). Povolení nosí hotové zakázky ze všech map, každá stavba projde vytyčením, stavbou a zaměřením a dává trvalý bonus. Kreslí se stejně jako zakázka na dny.
- **Zvláštní profese:** každá mapa má jednu četu, která jinde není (`MISTNI`, 15 map; budova, tunel, koleje a důl mají svou vlastní).
- **Razítka** se utrácejí v Kanceláři v části Výhody.
- Každé místo má vlastní terén, místní druh zakázky a pravidlo, které mění výhodnost metod.
- **Dron s pilotem:** pilot dron donese, zkontroluje, pustí, sleduje ho z ovladače, po přistání ho složí do kufru, posbírá terče a jde dál (`skladDronu`, `kufrDronu`).
- **Učení pohledem:** každá metoda pracuje podle skutečných kroků z terénu. U sledované čety karta ukazuje, co se právě dělá, proč, co je vidět na přístroji a živá čísla ze souřadnic.
- **Porada:** jednou na každé mapě jde každé metodě naklikat správný postup práce. Bez chyby vydělává na té mapě dvojnásob.

## Jazyky

Hra je **anglicky**, čeština je druhý jazyk (Nastavení → Language / Jazyk). Uložená hra je společná.

- `cs.html` je **zdroj**. Všechny úpravy patří sem.
- `index.html` je anglická verze a **vyrábí se**: `node preklad/sestav.js`. Ručně ji neupravuj, změny by se ztratily.
- `preklad/en.json` je slovník „český text“ → „anglický text“. Když přibude nový text, skript vypíše „bez překladu“ a nic nezapíše, dokud překlad nedoplníš.
- `preklad/upravy-en.js` řeší místa, kde nestačí slovník: měna, desetinná tečka, množná čísla.
- Skript potřebuje Node.js a balíček `acorn` (`npm i -g acorn`).

## Google Play

Složka `android/` je obal pro Android, `google-play/` má texty, obrázky a návod krok za krokem. Zásady ochrany soukromí jsou v `soukromi.html`.

## Spuštění na počítači

Service Worker funguje jen přes `https://` nebo `http://localhost`, proto hru spusť přes lokální server:

```bash
python3 -m http.server 8000     # ve Windows: py -m http.server 8000
# nebo: npx serve
```

Pak otevři <http://localhost:8000>. Soubor `index.html` jde otevřít i dvojklikem, hra poběží, ale bez instalace a offline režimu.

## Hra v mobilu

Hru zveřejní GitHub Pages:

1. V repozitáři otevři **Settings → Pages**.
2. V části *Build and deployment* nech **Deploy from a branch**.
3. Vyber větev `claude/eloquent-cori-i63mmp` a složku `/ (root)`, potom **Save**.
4. Za pár minut hra běží na <https://stepanvcelak11.github.io/Geotycoon/>.

Každá další změna nahraná do větve se na odkazu projeví sama.

- **Android (Chrome):** nabídka ⋮ → Přidat na plochu / Instalovat, nebo tlačítko v nastavení hry
- **iPhone (Safari):** Sdílet → Přidat na plochu
- **Počítač (Chrome, Edge):** ikona instalace v adresním řádku

## Soubory

| Soubor | Účel |
| --- | --- |
| `cs.html` | celá hra česky, zdroj pro všechny úpravy |
| `index.html` | anglická verze, vyrábí ji `preklad/sestav.js` |
| `preklad/` | slovník a skript pro angličtinu |
| `android/` | aplikace pro Google Play |
| `google-play/` | podklady a návod pro obchod |
| `soukromi.html` | zásady ochrany soukromí |
| `manifest.json` | název, barvy a ikony aplikace |
| `sw.js` | offline režim; při vydání nové verze zvyš `VERZE` |
| `icons/` | ikony |
| `fonts/` | písma Baloo 2 a Nunito (licence OFL) |

## Ovládání

- **Myš:** tažení posouvá, kolečko přibližuje, tažení pravým tlačítkem otáčí
- **Dotyk:** jeden prst posouvá, dva prsty přibližují a otáčejí
- Klepnutí na šedý bod pomůže s měřením, klepnutí na četu otevře její kartu
- **Panel:** jde schovat tahem za úchyt nebo klepnutím na otevřenou záložku (telefon na výšku dolů, na šířku, tablet a počítač doprava)
- **Detailní režim:** četa, na kterou se díváš, pracuje pomaleji a předvede každý pohyb; ostatní jedou normálně (tabulky `DELKY` a `FAZE`, kreslení `pristrojDetail()`). Tažením se kolem ní obchází, dvěma prsty nebo kolečkem se přibližuje, křížek na kartě sledování ukončí
- Ostatní čety sledované četě uhýbají (`uvolniMisto()`), krok jde zopakovat, pozastavit nebo přeskočit.
- **Výkon:** v klidu na dotykových a slabších zařízeních 30 snímků za sekundu, s otevřeným oknem 15; pod panelem se nekreslí (`setriSnimky()`, `gl.scissor` v `kresli()`).
- **Vzdálené modely:** `zjednodus()` si z každého modelu sama vyrobí hrubší verzi pro dálku a pro stíny (hranice `DALKA`)
- **Hudba:** klidný podkres skládaný za běhu přes Web Audio, bez souborů; akordy a řídké tóny klavíru jsou v tabulce `DILY`, pořadí dílů ve `SKLADBA`, nálada podle mapy v `naladaHudby()`
- **Přístroj a postava:** velikosti drží `HLAVA_ST` a `MERITKO`, okulár musí vyjít do výšky očí; nohy stativu počítá podle svahu `nohaNaSvahu()`, druhou polohu dalekohledu `poloha2()`
- **Růst mapy:** stupně drží `OBLASTI` (zakázky, poloměr, místo pro čety), meze počítá `urciOblast()`, papír za hranicí kreslí shadery přes `uObl`
- **Tempo:** `TEMPO` zpomaluje čety a zároveň upravuje cenu bodu, zkušenosti i počet zakázek na mapu
- **Velká stavba:** jeden projekt na mapu v `S.stavba` ({svet, e = etapa, stavi, p}), etapy jsou v `ETAPY`; `ridStavbu()` střídá měření (obyčejná zakázka s `velka: true` na stále stejné síti) a práci stavbařů, místo hledá `najdiStaveniste()`, jáma je v `teren()` přes `jamaV()`, kreslí `kresliVelkou()`, přehled `otevriStavbu()`
- **Kancelář po měření:** spisy v `S.spisy` nosí `prinesSpis()` z hotových zakázek, druhy úkolů jsou v `SPISY` (každý má `hraj(o, r, q)`), okno otevírá `otevriSpis()`
- **Zvuky z terénu:** `hlidejTeren()` řídí vrstvy (vítr, déšť, stroj, dron) podle blízkosti kamery `slyset()`, zvuk ke kroku výkladu je v `ZVUK_KROKU`
- **Slovníček:** `SLOVNIK`, `sPojmy()` udělá odborná slova v textu klepací, seznam je v Deníku
- **Přístroje:** `PRISTROJE[metoda]` = skutečné stroje (základní a tři lepší) s parametry od výrobců, získaný stupeň v `S.pristroj` je trvalý. Přidává je `otevriBednu()`; když padnou peníze, příští bedna má jistě stroj (`S.bezStroje`). Tvary jsou v `TVAR_PRISTROJE[druh][vzhled]`, jméno modelu je `druh_kvalita~vzhled` a překládá ho `jmenoModelu()`. Sklad kreslí `otevriTechniku()`.
- **Dvojitá šibeniční:** smlouva s druhým úkolem v `navic`; za splnění je bedna (`S.bedny`, šance `BEDNA`, `otevriBednu()`)
- **Kancelář:** spisy v `S.spisy` zpracovávají geodeti sami (`zpracujSpisy`, postup `p`), okno `otevriKancl()` jejich práci přehrává podle `VEDE`; `otevriSpis()` je ruční verze pro hráče. Dům kreslí `kresliDumKancl()`: při přiblížení se zvedne střecha (`kancQ`). Zápisník do ní z terénu nosí posel (`poslove`, `nesSpisy()`), spis se zpracovává až po doručení. Kroky, které lepší přístroj mění, jsou v `JINAK`
- **Nádraží:** `vnitrek.typ = 'nadrazi'`, četa `TymKoleje`: hleda → jde → priprava → (jede → meri)× → podbij → kontrola; řezy v `rezy` nesou rozchod, posun a převýšení, podbíječka jede podle `ps`
- **Důl:** `vnitrek.typ = 'dul'`, řez okrajem ostrova (model `dulRez`), patra po 84 pod povrchem; četa `TymUvnitr` s vlastními cestami v `VNITREK.dul`, svisle ji vozí klec (`o.klec` = cílová výška). U okraje se pohled sám skloní (`nastavKameru`)
- **Finišer:** `TymFinis` (stavy hleda, jde, priprava, poklada, konec), kreslí ho `kresliFinis()`, auta stavbu objíždějí přes `objizdka()`; pět totálek: vedoucí dvojice, nachystaná dvojice vepředu a kontrolní vzadu (`kon`), každá strana má svého pomocníka v `pomoc` (`misto(x, b)`, −1 vlevo, 1 vpravo), dvojici, která právě navádí, vrací `vede`, řídicí box je model `box3d`
- **Nácvik („Vyzkoušej si to“):** stav drží `cv`, úkony čekají v `prace()` přes `cvPrace()`, ovládání určuje `UKONY`, otázky `ROZHODNUTI`, kreslí `kresliCvic()`, hodnotí `cvKonec()`
- **Měření uvnitř:** místo má `vnitrek` (`dum` nebo `tunel`), četa `TymUvnitr`, cesty a měřené body `VNITREK`; postavy uvnitř mají výšku `h` a kreslí se přes `sPatrem()`, patra nad sledovanou četou odklápí `kresliVnitrek()`
- **Kvíz:** ke každé metodě otázky v tabulce `KVIZ`; nové přidávej jen na konec, uložená hra si pamatuje pořadí
- **Slabší zařízení:** hra začne podle zařízení a při trhání sama ubírá rozlišení a stíny (tabulka `KVALITA`); ručně to jde v Nastavení přepínačem „Úsporná grafika“

## Jak hru rozšířit

- **Ceny a rychlosti:** objekty `METODY` a `VYBAVENI` v sekci 1, milníky `MILNIK` a `popisMilniku`.
- **Stavba panelu:** přehled → podrobnosti. `listPrehled()` má řádek na obor s nákupem, `listMetoda()` části Vylepšení, Čety a Technika, `listCety()` části Dovednosti, Práce a Kariéra. Části přepíná `casti()`, vybraná je v `UI.cast`; vysvětlivky k rozbalení dělá `vic()`.
- **Nový nákup v panelu:** funkce `polozka()` (řádek) a `koupit()` (tlačítko s cenou).
- **Nová zajímavost:** záznam v poli `FAKTA`.
- **Výhled přes stromy:** funkce `vyhled()` a tabulka `CLONA`; stanovisko vybírá `mistoStanice()`.
- **Nová metoda měření:** záznam v `METODY`, třída s metodou `update(dt)` v sekci 5, řádek v `TRIDY` a vykreslení v `pripravSnimek()`.
- **Nové místo:** objekt v poli `SVETY` (řeka, cesta a jejich sklon `sikmo`, kopce, stupně `terasy`, voda `vody`, lesy, stavby, barvy, pravidlo `mod`, místní zakázka `mistni`). Památka je model v `POMNIKY`.
- **Nový úkol:** řádek v `ukolySveta()`.
- **Trvalé vylepšení:** záznam v `KANCL` a jeho použití přes `kancl('id')`.
- **Nový 3D model:** záznam v `MODELY` složený z hranolů, válců a koulí; do scény ho přidá funkce `D()`.

Pro ladění je v konzoli prohlížeče objekt `Topograf`, například `Topograf.stav.penize = 1e6`.
- **Tempo sledované čety:** délky úkonů jsou v `DELKY` a odpovídají terénu (rychlé úkony naplno, dlouhé zkrácené). Čtení výkladu práci nebrzdí (`ctiKrok`, `precteno`), skupiny rychlých kroků mají společný popis v `KARTY`.
- **Vlastní oko kamery:** `kamera.vl` přebije běžný pohled. `okoDalekohledu()` kouká skutečně nakresleným dalekohledem, `okoDronu()` kolmo dolů z dronu, režisér (`filmStart()`, `novyZaber()`, `pohniFilm()`) vybírá čety a střídá záběry. Úhel volí `volnyUhel()` podle toho, kam je člověk otočený (`G.lide`) a co stojí v cestě (`prekazejici()`); `hlidejZada()` kameru přesune, když se otočí zády. V okuláru se lidé nekreslí (`vOkularu()`).
- **Nikdo nestojí ve zdi ani v druhém:** domy mají skutečný půdorys (`pudorys()`, `zDomu()`), `mistoPostavy()` při kreslení postavu z domu vyvede a drží odstup od ostatních. Uhne ten, kdo jde; kdo drží výtyčku na bodě, zůstává.
- **Život v četě:** věty jsou v `HLASKY` (jen u sledované čety, vypínají se v nastavení), svačina, motýl nebo pes v `aktualizujChvilky()`; nic z toho práci nezdržuje. Zvuky přesně podle pohybu dělá `zvukyPrace()`.
- **Zvuky:** `RECEPTY` popisují, z čeho se zvuk skládá (`Nahravka`: rozkmit materiálu, šum, zrnka), `hraj()` přehraje náhodnou variantu s ozvěnou a stranou podle místa na mapě.
