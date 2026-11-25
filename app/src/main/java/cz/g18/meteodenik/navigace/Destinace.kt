package cz.g18.meteodenik.navigace

import kotlinx.serialization.Serializable   // ne java.io.Serializable

// Destinace jsou typy: špatný nebo chybějící argument se nepřeloží.
@Serializable
data object Seznam

@Serializable
data class Detail(val mestoId: Int)        // předává se id, ne celý objekt Mesto
