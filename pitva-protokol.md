# Lekce 04: Dekompilační protokol

| Co jsem napsala | Generovaný člen (přesný podpis) | Řádků v Javě ručně |
|---|---|---|
| `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final String component1()`, `public final Zapis copy(String mesto, double teplota, String poznamka)`, `public static Zapis copy$default(Zapis var0, String var1, double var2, String var4, int var5, Object var6)`, `toString()`, `hashCode()`, `equals(Object other)`, gettery a konstruktor `Zapis(String, double, String, int, DefaultConstructorMarker)` | cca 90 |
| `object Prevody` | `public static final Prevody INSTANCE = new Prevody();`, `private Prevody()`, `public static final double ABSOLUTNI_NULA = -273.15;` | cca 10 |
| `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny)` ve třídě `PitvaKt` | cca 5 |
| `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(List zapisy, Function1 vyber)`, volání `vyber.invoke(...)` | cca 15 |
| `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final Object nactiPoZdrzeni(List zapisy, Continuation $completion)` + anonymní `ContinuationImpl` s poli `label`, `result`, `L$0` | cca 45 |

## Otázky

**1. Kolik metod má dekompilovaná třída Zapis a které nemají ve zdrojáku ani náznak?**
Třída má 11 metod (konstruktory nepočítám): 3 gettery `getMesto`, `getTeplota`, `getPoznamka`, dále `component1`, `component2`, `component3`, `copy`, `copy$default`, `toString`, `hashCode` a `equals`. Gettery mají ve zdrojáku aspoň náznak, protože vznikly z `val`. Zbylých 8 metod nemá ve zdrojáku nic, vygeneroval je kompilátor jen kvůli slovu `data`.

**2. Proč má Zapis konstruktor navíc s parametry int a DefaultConstructorMarker?**
Souvisí s výchozí hodnotou `poznamka: String = ""`. Java výchozí hodnoty parametrů nezná, proto kompilátor přidá syntetický konstruktor, kterému se předá bitová maska (`int`). Bit 4 v masce říká, že `poznamka` nebyla zadaná, a konstruktor do ní dosadí `""`. `DefaultConstructorMarker` je jen pomocný parametr, aby se podpis nepletl s běžným konstruktorem.

**3. Jaký je první parametr metody zaokrouhlenoNaDesetiny a co z toho plyne pro polymorfismus?**
Prvním parametrem je `double $this$zaokrouhlenoNaDesetiny`, tedy objekt, na kterém funkci voláme. Extension funkce je ve skutečnosti obyčejná statická metoda ve třídě `PitvaKt`, třída `Double` se nijak nemění. Statická metoda nemůže být virtuální, takže extension funkce není polymorfní: kterou funkci zavolat, rozhodne kompilátor podle deklarovaného typu už při překladu.

**4. Jaký typ má druhý parametr funkce prumer a co to prozrazuje?**
Parametr `vyber` má typ `Function1`, rozhraní ze standardní knihovny Kotlinu s jedinou metodou `invoke`. V dekompilátu se volá `vyber.invoke(var6)` a výsledek se přetypuje na `Number`. JVM tedy funkci jako hodnotu reprezentuje jako objekt implementující rozhraní `Function1` a lambda se předává jako instance tohoto rozhraní.

**5. Co se stalo s návratovým typem funkce nactiPoZdrzeni a proč se v ní objevil switch?**
Návratový typ se změnil z `List<Zapis>` na `Object` a přibyl parametr `Continuation $completion`. Funkce totiž může vrátit buď výsledek, nebo značku `COROUTINE_SUSPENDED`, když se uspí na `delay`. Kompilátor z ní udělal stavový automat: `switch` podle pole `label` určuje, odkud pokračovat po probuzení (case 0 je začátek, case 1 je návrat po `delay`), a `L$0` uchovává proměnnou `zapisy` přes uspání.