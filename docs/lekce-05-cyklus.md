# Lekce 05: tabulka životního cyklu

| Scénář | Můj předpoklad | Skutečnost z Logcatu | Proč se to liší |
|---|---|---|---|
| 1. Start aplikace z ikony | onCrete | MainActivity  onCreate   (savedInstanceState = null) | steujné |
| 2. Rotace displeje | onCrete |   onPause onStop       D  MainActivity  onCreate  | lisíš se že jsem zapoměla dopsat tu pauzu a zničení aktivity |
| 3. Stisk Home | onPause | onPause  onStop  | liší že se aktivity a stopne  |
| 4. Návrat do aplikace | on resume | onRestart onStart onResume  |  liší se že jsem nedala on restart on start |
| 5. Stisk Zpět na MainActivity | on pause  | onPause onStop | aktivita se pauzla a stopnula |
| 6. adb shell am kill na pozadí + návrat | aplikace se ukončílní nasilně bez žádného přechodu |  | stejné |