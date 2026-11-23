package cz.g18.meteodenik.model

// Město, které uživatel sleduje. Teplota už tady není –
// přichází ze sítě jako MeteoZaznam (lekce 11).
data class Mesto(
    val id: Int,
    val nazev: String,
    val sirka: Double,     // bez souřadnic se API zeptat nelze
    val delka: Double
)
