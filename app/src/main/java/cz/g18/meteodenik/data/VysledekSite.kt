package cz.g18.meteodenik.data

// Výsledek síťového volání: buď data, nebo důvod, proč nepřišla.
// sealed -> when nad ním nepotřebuje else a kompilátor hlídá všechny varianty.
sealed interface VysledekSite<out T> {
    data class Uspech<out T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>   // Nothing -> funguje pro každé T
}

// Důvody pojmenované podle situace uživatele, ne podle výjimky.
// Datová vrstva nezná texty (R.string), UI nezná výjimky.
enum class DuvodSelhani {
    BEZ_PRIPOJENI,       // telefon není na síti nebo neprošlo DNS
    SERVER_NEODPOVIDA,   // spojení stojí, odpověď nepřišla v limitu
    PRILIS_MNOHO_DOTAZU, // 429 – překročený limit API
    CHYBA_POZADAVKU,     // 4xx – chyba na naší straně, opakování nepomůže
    CHYBA_SERVERU,       // 5xx – chyba na jejich straně, opakování může pomoct
    NEPLATNA_ODPOVED,    // přišlo něco jiného než očekávaný JSON
    JINA_CHYBA_SITE      // ostatní IOException
}
