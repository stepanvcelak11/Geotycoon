# Topograf na Google Play: návod pro AI na počítači

Pracuj shora dolů a každý krok ověř. Komunikuj česky. Texty jsou v `texty-en.md` a `texty-cs.md`, odpovědi do formulářů ve `formulare.md`, obrázky ve složce `obrazky/`.

## Co musí udělat člověk

AI se u těchto kroků zastaví a počká:

1. přihlášení k účtu Google a dvoufázové ověření,
2. ověření totožnosti, telefonu nebo zařízení s Androidem, pokud ho Play Console ještě chce (registrace a platba 25 USD už jsou hotové, účet existuje),
3. schválení podmínek a prohlášení v Play Console,
4. pozvání aspoň 12 testerů a jejich souhlas, pokud se na účet vztahuje povinný test (viz krok 6),
5. poslední potvrzení při odeslání do ostrého vydání.

**Bezpečnost:** soubory `android/topograf.jks` a `android/klic.properties` nikam nenahrávej, nevypisuj do chatu ani neukládej do gitu. Repozitář je veřejný.

## 1. Příprava počítače

1. Nainstaluj Git, Android Studio (přinese i Android SDK) a JDK 17 nebo novější.
2. V Android Studiu otevři **SDK Manager** a nainstaluj **Android SDK Platform 36**.
3. Projekt je ve složce `projekt` vedle tohoto balíčku. Když ji nemáš, stáhni ho:
   ```
   git clone -b claude/eloquent-cori-i63mmp https://github.com/stepanvcelak11/Geotycoon.git
   ```

## 2. Podpisový klíč (jen jednou)

Ve složce `android`:

- Windows: `powershell -ExecutionPolicy Bypass -File vytvor-klic.ps1`
- macOS, Linux: `sh vytvor-klic.sh`

Vzniknou `topograf.jks` a `klic.properties`. Majitel si je **zálohuje mimo počítač**, třeba na flash disk. Když skript nenajde `keytool`, je ve složce Android Studia `jbr/bin`.

## 3. Sestavení

Otevři složku `android` v Android Studiu a počkej na synchronizaci. Pak v terminálu:

- Windows: `gradlew.bat bundleRelease assembleDebug`
- macOS, Linux: `sh gradlew bundleRelease assembleDebug`

Výsledek pro obchod: `android/app/build/outputs/bundle/release/app-release.aab`
Zkušební verze: `android/app/build/outputs/apk/debug/app-debug.apk`

Chyba „SDK location not found“: vytvoř `android/local.properties` s řádkem `sdk.dir=cesta k SDK`. Chyba „zůstaly cizí značky“: doplň název do `nazvy-en.properties` nebo `nazvy-cs.properties`.

## 4. Vyzkoušení na telefonu

Tenhle krok **nevynechávej**. Testeři z uzavřeného testu na svých zařízeních žádný pád nenahlásili, každá nová verze se ale musí vyzkoušet znovu.

`adb install -r app/build/outputs/apk/debug/app-debug.apk`, potom zkontroluj:

- [ ] hra naběhne anglicky a jde hrát v režimu letadlo
- [ ] Settings → Language / Jazyk přepne do češtiny a zpátky, postup zůstane
- [ ] nová hra: průvodce projde všech 6 kroků a jde přeskočit
- [ ] Settings → Help, Rate (otevře Google Play) a Share (nabídne aplikace)
- [ ] tlačítko Zpět zavírá okna, a když žádné není, hra se schová
- [ ] po zavření a otevření je postup uložený
- [ ] hudba po schování hry ztichne
- [ ] klepnutí na zelené tlačítko jemně zavibruje a v Settings → Vibration jde vibrace vypnout
- [ ] při sledování čety zapni film (ikona kamery), klepni na foťák a pošli si fotku
- [ ] Settings → Larger text zvětší písmo v nabídkách a nic se neořízne
- [ ] u hotové mapy „Share the map with friends“ otevře výběr aplikací s obrázkem
- [ ] horní lišta ani okna nejsou pod výřezem kamery
- [ ] otočení na šířku a tablet: nic není mimo obrazovku ani pod výřezem

Když něco nesedí, popiš to majiteli a do obchodu to zatím nenahrávej.

## 5. Účet a aplikace v Play Console

1. Účet vývojáře už existuje. Majitel se přihlásí na <https://play.google.com/console> a na úvodní stránce vyřídí případné výzvy k ověření.
2. **Create app**: název `Topograf: Surveying Idle Game`, jazyk English (United States), Game, Free.
3. **App content**: vyplň podle `formulare.md`.
4. **Store listing** (en-US): texty z `texty-en.md` a obrázky:
   - ikona `obrazky/ikona-512.png`
   - hlavní grafika `obrazky/uvodni-grafika-1024x500.png`
   - telefon `obrazky/telefon/1–8`
   - 7" tablet `obrazky/tablet-7/1–8`
   - 10" tablet `obrazky/tablet-10/1–8`
5. **Přidej překlad** Czech (cs-CZ): texty z `texty-cs.md`. Obrázky se převezmou z angličtiny.
6. Kategorie Simulation a kontaktní e-mail od majitele.

## 6. Testování

1. **Internal testing**: nahraj `app-release.aab`, přidej majitele jako testera a vyzkoušej instalaci z obchodu. Play App Signing nech zapnuté.
2. **Closed testing**: vytvoř verzi ze stejného souboru, země podle majitele, a přidej seznam testerů. Pošli jim odkaz pro přihlášení.
3. **Zjisti, jestli je test povinný.** Na stránce **Production** to Play Console napíše. Týká se osobních účtů založených po 13. listopadu 2023, u starších osobních a u firemních účtů pokračuj rovnou krokem 7. Když povinný je, musí být **aspoň 12 testerů přihlášených 14 dní v kuse**. Přizvi jich radši 15 až 20 a popros je, ať hru opravdu hrají. Zapisuj, co napsali a co se podle toho opravilo, Google se na to ptá.
4. Po 14 dnech **Apply for production** a odpověz podle skutečného průběhu testu.

Poznámky k verzi (en-US):
```
First release. Run a surveying company, watch your crews at work and map the world.
```
Poznámky k verzi (cs-CZ):
```
První vydání. Veď geodetickou firmu, sleduj čety při práci a zmapuj svět.
```

## 7. Ostré vydání

1. **Production → Create new release**, stejný AAB, všechny země.
2. Majitel zkontroluje souhrn a sám potvrdí odeslání.
3. Až bude hra venku, použij na Instagramu reels s koncem `out-now`. Do té doby jen `coming-soon`.

## Aktualizace po uzavřeném testu (verze 1.1, číslo 65)

Pořadí je důležité: změny mají být opravdu venku dřív, než se o nich napíše do žádosti.

1. Použij **původní** `topograf.jks` a `klic.properties` z první verze. Nový klíč nevytvářej, Google Play by soubor odmítl.
2. Sestav AAB podle kroku 3 a projdi krok 4 na telefonu. Když Play Console ohlásí, že číslo verze už existuje nebo je nižší než nahrané, zvyš `versionCode` v `android/app/build.gradle`.
3. **Closed testing → Create new release**, nahraj AAB a vlož poznámky k verzi níže. Test neukončuj a testery neodhlašuj.
4. **Store listing**: nové texty z `texty-en.md` a `texty-cs.md`.
5. Až bude verze u testerů dostupná, otevři **Apply for production**. Odpovědi připravuje majitel zvlášť, každou si přečte a potvrdí, že je pravdivá.
6. Po schválení pokračuj krokem 7.

Poznámky k verzi (en-US):
```
Based on tester feedback: a one-minute beginner's guide, Help with common questions, and Rate and Share buttons in Settings. Also new: crew photos, larger text, vibration and a faster start.
```
Poznámky k verzi (cs-CZ):
```
Podle připomínek testerů: minutový průvodce pro začátek, nápověda s častými otázkami a tlačítka Ohodnotit a Poslat v Nastavení. Nově také focení čet, větší písmo, vibrace a rychlejší start.
```

## Další verze

V `android/app/build.gradle` zvyš `versionCode` o 1 a uprav `versionName`. Úpravy hry patří do `cs.html`, pak `node preklad/sestav.js`, a znovu krok 3.
