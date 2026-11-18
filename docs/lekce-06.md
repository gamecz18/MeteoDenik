# Lekce 06: oprávnění a externalizace zdrojů

## 6.1 Kompletní lokalizace obrazovky

- Žádný text rozhraní v Kotlinu, všechno přes `stringResource` / `pluralStringResource`.
- `<plurals name="pocet_zaznamu">` se čtyřmi českými tvary (one, few, many, other), použitý v titulku „Moje města: 3 záznamy“.
- Text se dvěma parametry: `poloha_souradnice` („Šířka %1$.4f°, délka %2$.4f°“).
- Překlad do angličtiny v `res/values-en/strings.xml` (stejné klíče jako ve výchozím `values`).
- `res/xml/locale_config.xml` (cs, en) a v manifestu `android:localeConfig`, aplikace je v Nastavení › Jazyky aplikací.

| Česky | Anglicky |
|---|---|
| ![cs](lekce-06/screenshots/6-1-cs.png) | ![en](lekce-06/screenshots/6-2-4-udeleno.png) |

## 6.2 Žádost o polohu se správným UX

Oprávnění `ACCESS_COARSE_LOCATION` (přibližná poloha stačí na určení města). Karta `ui/PolohaKarta.kt` rozlišuje čtyři stavy, aktuální stav ukazuje řádek „Stav karty“.

| Stav | Co uživatel vidí | Snímek |
|---|---|---|
| NEZNAMY | tlačítko Zjistit polohu, po klepnutí systémový dialog | ![](lekce-06/screenshots/6-2-1-neznamy.png) |
| ODMITNUTO | po prvním odmítnutí tlačítko, po klepnutí vlastní vysvětlení s tlačítkem Pokračovat | ![](lekce-06/screenshots/6-2-2-odmitnuto.png) ![](lekce-06/screenshots/6-2-2-vysvetleni.png) |
| ODMITNUTO_NATRVALO | text, že se systém už nezeptá, a tlačítko Otevřít nastavení (stránka této aplikace) | ![](lekce-06/screenshots/6-2-3-odmitnuto-natrvalo.png) |
| UDELENO | souřadnice z poslední známé polohy; když je `null`, text „Poloha zatím není známá“ a tlačítko pro nové načtení | ![](lekce-06/screenshots/6-2-4-udeleno.png) |

Poznámky k implementaci:

- Trvalé zamítnutí se pozná v callbacku spouštěče: odmítnuto a `shouldShowRequestPermissionRationale` vrací `false`.
- Po návratu z Nastavení callback nepřijde, proto se oprávnění znovu kontroluje při každém `ON_RESUME` (povolení i odebrání).
- Před čtením polohy je vždy `checkSelfPermission`, čtení je navíc v `try/catch (SecurityException)`.
- Na emulátoru je poloha výchozí poloha emulátoru, pokud se nenastaví `adb emu geo fix`.
