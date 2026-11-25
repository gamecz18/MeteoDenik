package cz.g18.meteodenik.model

import java.time.LocalDateTime

// Doménový model jednoho měření. Záměrné rozdíly proti AktualneDto:
//  - kodPocasi: Int -> stav: StavPocasi   (číslo -> výčet, se kterým umí pracovat when)
//  - time: String   -> cas: LocalDateTime (text -> skutečné datum)
data class MeteoZaznam(
    val cas: LocalDateTime,
    val teplotaC: Double,
    val vlhkostProcent: Int,
    val rychlostVetruKmH: Double,
    val stav: StavPocasi
) {
    // Doménová logika patří sem, ne do UI ani do ViewModelu.
    val jePodNulou: Boolean get() = teplotaC < 0.0
    val jeVetrno: Boolean get() = rychlostVetruKmH >= 35.0
}

enum class StavPocasi {
    JASNO, POLOJASNO, ZATAZENO, MLHA, MRHOLENI,
    DEST, SNEZENI, PREHANKY, BOURKA, NEZNAMY
}
