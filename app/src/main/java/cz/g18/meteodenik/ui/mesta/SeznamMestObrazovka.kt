package cz.g18.meteodenik.ui.mesta

import android.content.Intent
import android.content.res.Configuration
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.g18.meteodenik.R
import cz.g18.meteodenik.data.CsvExport
import cz.g18.meteodenik.data.DuvodSelhani
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.model.MeteoZaznam
import cz.g18.meteodenik.model.StavPocasi
import cz.g18.meteodenik.ui.popis
import cz.g18.meteodenik.ui.textProUzivatele
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------- Karta jednoho města ----------
@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    onKlik: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false                      // vybrané město dostane rámeček (lekce 08)
) {
    val mesto = radek.mesto
    val pocasi = radek.pocasi
    Card(
        onClick = onKlik,
        modifier = modifier.fillMaxWidth(),
        border = if (vybrane) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics { contentDescription = mesto.nazev },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    // např. „2,3 °C · zataženo“; desetinnou čárku dodá formát podle jazyka
                    text = if (pocasi != null) {
                        stringResource(R.string.mesto_pocasi, pocasi.teplotaC, stringResource(pocasi.stav.popis()))
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Karta neví, jak se maže: jen zavolá onSmazat. IconButton má cíl dotyku 48 dp.
            IconButton(onClick = onSmazat) {
                Icon(
                    painter = painterResource(R.drawable.ic_smazat),
                    contentDescription = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
                )
            }
        }
    }
}

// Pevná data jen pro náhledy; aplikace bere města přes ViewModel.
internal val ukazkovaMesta = listOf(
    MestoSPocasim(
        Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
        MeteoZaznam(LocalDateTime.of(2026, 11, 23, 13, 0), 2.3, 61, 18.6, StavPocasi.ZATAZENO)
    ),
    MestoSPocasim(
        Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
        MeteoZaznam(LocalDateTime.of(2026, 11, 23, 13, 0), 3.1, 70, 12.0, StavPocasi.POLOJASNO)
    ),
    MestoSPocasim(Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625))   // bez dat
)

// ---------- Řádek s chybou: text + akce (bezstavový) ----------
@Composable
fun ChybovyRadek(
    chyba: DuvodSelhani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(chyba.textProUzivatele()),   // nikdy e.message ani název výjimky
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = onZkusitZnovu) {
            Text(stringResource(R.string.akce_zkusit_znovu))
        }
    }
}

// ---------- Seznam měst ----------
@Composable
fun MestaSeznam(
    mesta: List<MestoSPocasim>,
    vybraneMestoId: Int?,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (mesta.isEmpty()) {
        Text(
            text = stringResource(R.string.mesta_prazdno),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 32.dp)
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { radek -> radek.mesto.id }
            ) { radek ->
                MestoKarta(
                    radek = radek,
                    vybrane = radek.mesto.id == vybraneMestoId,
                    onKlik = { onMestoKliknuto(radek.mesto.id) },
                    onSmazat = { onSmazatMesto(radek.mesto.id) }
                )
            }
        }
    }
}

// ---------- Stavová obálka: jediná zná ViewModel ----------
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = viewModel()          // ne konstruktorem, jinak rotaci nepřežije
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val titulekVolby = stringResource(R.string.export_csv_volba)

    SeznamMestObsah(
        stav = stav,
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)       // id do SavedStateHandle
            onMestoKliknuto(id)            // o navigaci rozhodne NavHost
        },
        // Gesto uživatele = vynucená obnova, cache Repository se obejde.
        onObnovit = { viewModel.obnov(vynutit = true) },
        onSmazatMesto = viewModel::smazMesto,
        // Cvičení 10.1: CSV se zapíše na IO, share sheet se otevře na hlavním vlákně.
        onExportovat = {
            val mesta = stav.mesta                   // snímek seznamu v okamžiku klepnutí
            scope.launch {
                val uri = withContext(Dispatchers.IO) { CsvExport.vytvorCsv(context, mesta) }
                context.startActivity(Intent.createChooser(CsvExport.sdilejIntent(uri), titulekVolby))
            }
        },
        modifier = modifier
    )
}

// ---------- Bezstavový obsah: stav dolů, události nahoru (jde do náhledu) ----------
@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar je v Material 3 stále experimentální
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onObnovit: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onExportovat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    IconButton(onClick = onExportovat, enabled = stav.mesta.isNotEmpty()) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sdilet),
                            contentDescription = stringResource(R.string.export_csv_popis)
                        )
                    }
                    TextButton(onClick = onObnovit, enabled = !stav.nacitaSe) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // (a) Načítání: lineární pruh nad seznamem, data pod ním zůstávají vidět.
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                Spacer(modifier = Modifier.height(4.dp))   // ať seznam při zmizení pruhu neposkočí
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // (c) Chyba: hláška + Zkusit znovu. Už načtená data se neschovávají.
                if (stav.chyba != null) {
                    ChybovyRadek(chyba = stav.chyba, onZkusitZnovu = onObnovit)
                }
                if (stav.mesta.isNotEmpty()) {
                    Text(
                        text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                // (b) Úspěch: karty s teplotou.
                MestaSeznam(
                    mesta = stav.mesta,
                    vybraneMestoId = stav.vybraneMestoId,
                    onMestoKliknuto = onMestoKliknuto,
                    onSmazatMesto = onSmazatMesto
                )
            }
        }
    }
}

// ---------- Náhledy ----------
@Preview(name = "Karta, světlá", showBackground = true)
@Preview(name = "Karta, tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(
            radek = ukazkovaMesta.first(),
            vybrane = true,
            onKlik = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Seznam, data", showBackground = true)
@Preview(name = "Seznam, tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, vybraneMestoId = 2),
            onMestoKliknuto = {},
            onObnovit = {},
            onSmazatMesto = {},
            onExportovat = {}
        )
    }
}

@Preview(name = "Seznam, načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta.map { it.copy(pocasi = null) }, nacitaSe = true),
            onMestoKliknuto = {},
            onObnovit = {},
            onSmazatMesto = {},
            onExportovat = {}
        )
    }
}

@Preview(name = "Seznam, chyba", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, chyba = DuvodSelhani.BEZ_PRIPOJENI),
            onMestoKliknuto = {},
            onObnovit = {},
            onSmazatMesto = {},
            onExportovat = {}
        )
    }
}

@Preview(name = "Seznam, prázdný", showBackground = true)
@Composable
private fun SeznamMestObsahPrazdnyPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = emptyList()),
            onMestoKliknuto = {},
            onObnovit = {},
            onSmazatMesto = {},
            onExportovat = {}
        )
    }
}
