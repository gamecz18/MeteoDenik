package cz.g18.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.g18.meteodenik.R
import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.model.MeteoZaznam
import cz.g18.meteodenik.model.StavPocasi
import cz.g18.meteodenik.ui.mesta.ChybovyRadek
import cz.g18.meteodenik.ui.popis
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stavová obálka. viewModel() uvnitř composable<Detail> vrátí ViewModel této destinace,
// jehož SavedStateHandle obsahuje argument mestoId.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZpet = onZpet,
        onZkusitZnovu = { viewModel.nactiPocasi(vynutit = true) },
        modifier = modifier
    )
}

// Čas měření ve formátu podle jazyka zařízení (cs: „23.11.26 13:00“, en: „11/23/26, 1:00 PM“).
private val formatCasu: DateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            val mesto = stav.mesto
            if (mesto == null) {
                // Město s tímto id neexistuje.
                Text(
                    text = stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.detail_mesto_nenalezeno),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.headlineMedium
                )
                if (stav.nacitaSe) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                }
                if (stav.chyba != null) {
                    ChybovyRadek(chyba = stav.chyba, onZkusitZnovu = onZkusitZnovu)
                }
                val pocasi = stav.pocasi
                if (pocasi != null) {
                    PocasiPodrobne(pocasi = pocasi)
                } else if (!stav.nacitaSe && stav.chyba == null) {
                    Text(
                        text = stringResource(R.string.teplota_chybi),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

@Composable
private fun PocasiPodrobne(pocasi: MeteoZaznam, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = 8.dp)) {
        Text(
            text = stringResource(R.string.mesto_pocasi, pocasi.teplotaC, stringResource(pocasi.stav.popis())),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = stringResource(R.string.detail_cas_mereni, pocasi.cas.format(formatCasu)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val ukazkoveMesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683)
private val ukazkovePocasi =
    MeteoZaznam(LocalDateTime.of(2026, 11, 23, 13, 0), 2.3, 61, 18.6, StavPocasi.ZATAZENO)

@Preview(name = "Detail, světlý", showBackground = true)
@Preview(name = "Detail, tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, pocasi = ukazkovePocasi),
            onZpet = {},
            onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail, chyba", showBackground = true)
@Composable
private fun DetailObsahChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, chyba = DuvodSelhani.SERVER_NEODPOVIDA),
            onZpet = {},
            onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail, město neexistuje", showBackground = true)
@Composable
private fun DetailObsahNenalezenoPreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(mesto = null), onZpet = {}, onZkusitZnovu = {})
    }
}
