package cz.g18.meteodenik.ui.mesta

import cz.g18.meteodenik.model.Mesto

// Všechno, co je na obrazovce seznamu vidět, v jedné neměnné třídě.
// Změna = nová instance přes copy(), nikdy přepis staré.
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false,     // poslední pokus o přidání narazil na stejný název (7.2)
    val nacitaSe: Boolean = false,       // zaplní se v lekci 11
    val chyba: Int? = null               // id textového zdroje, ne hotový text; lekce 11
)
