package cz.g18.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.data.MestaZdroj
import cz.g18.meteodenik.data.MeteoRepository
import cz.g18.meteodenik.data.Repozitare
import cz.g18.meteodenik.data.VysledekSite
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.model.MeteoZaznam
import cz.g18.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// mesto == null: město s tímto id neexistuje (např. bylo mezitím smazáno).
data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository: MeteoRepository = Repozitare.meteo

    // Argument navigace je součástí SavedStateHandle této destinace, takže přežije i smrt procesu.
    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId)))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nactiPocasi()
    }

    // Seznam už počasí stáhl, takže Repository vrátí hodnotu ze své cache
    // a v Network Inspectoru žádný další požadavek nepřibude.
    fun nactiPocasi(vynutit: Boolean = false) {
        val mesto = _uiState.value.mesto ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                when (val vysledek = repository.aktualniPocasi(mesto, vynutit)) {
                    is VysledekSite.Uspech -> _uiState.update { it.copy(pocasi = vysledek.data) }
                    is VysledekSite.Selhani -> _uiState.update { it.copy(chyba = vysledek.duvod) }
                }
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
