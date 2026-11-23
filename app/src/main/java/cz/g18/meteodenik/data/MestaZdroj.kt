package cz.g18.meteodenik.data

import cz.g18.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Seznam sledovaných měst v paměti, sdílený seznamem i detailem.
// Teploty tu od lekce 11 nejsou – dodává je MeteoRepository ze sítě.
// V lekci 12 seznam převezme Room.
object MestaZdroj {
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
            Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    // pridej(nazev) zmizelo: z pouhého názvu souřadnice nezjistíme
    // (přidávání přes geokódování je bonus 11.3).

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { mesto -> mesto.id == id } }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { mesto -> mesto.id == id }
}
