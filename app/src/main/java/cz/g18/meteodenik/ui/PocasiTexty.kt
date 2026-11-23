package cz.g18.meteodenik.ui

import androidx.annotation.StringRes
import cz.g18.meteodenik.R
import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.model.StavPocasi

// Jediné místo, kde se z domény stává text pro uživatele.
// when bez else: když přibude nový důvod nebo stav, kompilátor ukáže, že tu chybí.

@StringRes
fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.chyba_bez_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.chyba_server_neodpovida
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.chyba_prilis_mnoho_dotazu
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.chyba_pozadavku
    DuvodSelhani.CHYBA_SERVERU -> R.string.chyba_serveru
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.chyba_neplatna_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.chyba_jina_site
}

@StringRes
fun StavPocasi.popis(): Int = when (this) {
    StavPocasi.JASNO -> R.string.pocasi_jasno
    StavPocasi.POLOJASNO -> R.string.pocasi_polojasno
    StavPocasi.ZATAZENO -> R.string.pocasi_zatazeno
    StavPocasi.MLHA -> R.string.pocasi_mlha
    StavPocasi.MRHOLENI -> R.string.pocasi_mrholeni
    StavPocasi.DEST -> R.string.pocasi_dest
    StavPocasi.SNEZENI -> R.string.pocasi_snezeni
    StavPocasi.PREHANKY -> R.string.pocasi_prehanky
    StavPocasi.BOURKA -> R.string.pocasi_bourka
    StavPocasi.NEZNAMY -> R.string.pocasi_nezname
}
