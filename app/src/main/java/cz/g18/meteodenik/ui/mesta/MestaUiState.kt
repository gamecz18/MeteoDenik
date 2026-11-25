package cz.g18.meteodenik.ui.mesta

import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.model.MeteoZaznam

// Jeden řádek seznamu: město a jeho počasí, pokud už ho máme.
data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null      // null = pro toto město zatím nemáme data
)

// Všechno, co je na obrazovce seznamu vidět, v jedné neměnné třídě.
// Změna = nová instance přes copy(), nikdy přepis staré.
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null      // lekce 11: důvod selhání, text vybere až UI
)
