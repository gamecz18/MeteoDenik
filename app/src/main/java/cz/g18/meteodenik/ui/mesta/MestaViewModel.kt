package cz.g18.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.data.MestaZdroj
import cz.g18.meteodenik.data.MeteoRepository
import cz.g18.meteodenik.data.Repozitare
import cz.g18.meteodenik.data.VysledekSite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

// Nemá Context, Activity ani Resources: přežije aktivitu a držel by ji v paměti.
// Nezná Retrofit ani výjimky – jen MeteoRepository a VysledekSite.
class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Dočasně přes singleton, v lekci 12 ho dodá Hilt konstruktorem.
    private val repository: MeteoRepository = Repozitare.meteo

    // Stav držíme v MutableStateFlow, protože do něj zapisují výsledky ze sítě.
    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = vychoziMesta(),
            // id vybraného města přežije i smrt procesu (SavedStateHandle).
            vybraneMestoId = savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO)
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        obnov()
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
        _uiState.update { it.copy(vybraneMestoId = id) }
    }

    // vynutit = true: uživatel klepl na Obnovit / Zkusit znovu, cache Repository se obejde.
    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                var prvniChyba: DuvodSelhani? = null
                val doplnena = _uiState.value.mesta.map { radek ->
                    when (val vysledek = repository.aktualniPocasi(radek.mesto, vynutit)) {
                        is VysledekSite.Uspech -> radek.copy(pocasi = vysledek.data)
                        is VysledekSite.Selhani -> {
                            if (prvniChyba == null) prvniChyba = vysledek.duvod
                            radek   // už načtené počasí zůstává vidět
                        }
                    }
                }
                _uiState.update { it.copy(mesta = doplnena, chyba = prvniChyba) }
            } finally {
                // Proběhne vždy – i při zrušení korutiny, takže se indikátor netočí navěky.
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        _uiState.update { stav -> stav.copy(mesta = stav.mesta.filterNot { it.mesto.id == id }) }
        if (_uiState.value.vybraneMestoId == id) {
            savedStateHandle[KLIC_VYBRANE_MESTO] = null
            _uiState.update { it.copy(vybraneMestoId = null) }
        }
    }

    // Sledovaná města z MestaZdroj, zatím bez počasí.
    private fun vychoziMesta(): List<MestoSPocasim> =
        MestaZdroj.mesta.value.map { mesto -> MestoSPocasim(mesto) }

    override fun onCleared() {
        super.onCleared()
        // Cvičení 8.1: při otočení se tento řádek v Logcatu (tag:Stav) objevit nesmí.
        Log.d("Stav", "MestaViewModel onCleared")
    }
}
