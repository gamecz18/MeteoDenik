package cz.g18.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.g18.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

// Nemá Context, Activity ani Resources: přežije aktivitu a držel by ji v paměti.
class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // id vybraného města přežije i smrt procesu (SavedStateHandle), objekt Mesto se neukládá.
    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    private val jeDuplikat = MutableStateFlow(false)

    // Jediný veřejný stav, jen ke čtení. Typ výslovně, aby to nebyl MutableStateFlow.
    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, vybraneMestoId, jeDuplikat) { seznam, vybraneId, duplikat ->
            MestaUiState(mesta = seznam, vybraneMestoId = vybraneId, jeDuplikat = duplikat)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(mesta = MestaZdroj.mesta.value)
        )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    /**
     * Přidá město. Prázdný nebo mezerový vstup ignoruje (8.1), duplicitu bez ohledu
     * na velikost písmen odmítne a nastaví chybu (7.2).
     * @return true, když se město přidalo; UI pak vyprázdní pole.
     */
    fun pridejMesto(nazev: String): Boolean {
        val upraveny = nazev.trim()
        if (upraveny.isEmpty()) return false
        if (MestaZdroj.mesta.value.any { it.nazev.equals(upraveny, ignoreCase = true) }) {
            jeDuplikat.value = true
            return false
        }
        MestaZdroj.pridej(upraveny)
        jeDuplikat.value = false
        return true
    }

    // Uživatel začal měnit text, chyba duplicity už neplatí.
    fun zrusChybu() {
        jeDuplikat.value = false
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (vybraneMestoId.value == id) savedStateHandle[KLIC_VYBRANE_MESTO] = null
    }

    override fun onCleared() {
        super.onCleared()
        // Cvičení 8.1: při otočení se tento řádek v Logcatu (tag:Stav) objevit nesmí.
        Log.d("Stav", "MestaViewModel onCleared")
    }
}
