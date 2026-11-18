package cz.g18.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import cz.g18.meteodenik.data.MestaZdroj
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// mesto == null: město s tímto id neexistuje (např. bylo mezitím smazáno).
data class DetailUiState(val mesto: Mesto? = null)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Argument navigace je součástí SavedStateHandle této destinace, takže přežije i smrt procesu.
    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    }
}
