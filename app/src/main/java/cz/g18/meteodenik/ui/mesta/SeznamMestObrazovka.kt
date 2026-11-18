package cz.g18.meteodenik.ui.mesta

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.g18.meteodenik.R
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme

// ---------- Karta jednoho města ----------
@Composable
fun MestoKarta(
    mesto: Mesto,
    onKlik: () -> Unit,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false                      // vybrané město dostane rámeček (lekce 08)
) {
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
                    text = if (mesto.teplotaC != null) {
                        stringResource(R.string.mesto_teplota, mesto.teplotaC)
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

// Pevná data jen pro náhledy; aplikace bere města z MestaZdroj přes ViewModel.
internal val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 18.5),
    Mesto(id = 2, nazev = "Brno", teplotaC = 21.0),
    Mesto(id = 3, nazev = "Uherské Hradiště", teplotaC = null)
)

// ---------- Řádek pro přidání města (bezstavový) ----------
@Composable
fun PridatMestoRadek(
    nazev: String,
    jeChyba: Boolean,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank(),
            // Tlačítko zůstane v úrovni pole, i když pole pod sebou ukazuje chybu.
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(text = stringResource(R.string.mesto_pridat))
        }
    }
}

// ---------- Seznam měst ----------
@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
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
                key = { mesto -> mesto.id }
            ) { mesto ->
                // id doplní až seznam, karta o něm nic neví.
                MestoKarta(
                    mesto = mesto,
                    vybrane = mesto.id == vybraneMestoId,
                    onKlik = { onMestoKliknuto(mesto.id) },
                    onSmazat = { onSmazatMesto(mesto.id) }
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
    SeznamMestObsah(
        stav = stav,
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)       // id do SavedStateHandle
            onMestoKliknuto(id)            // o navigaci rozhodne NavHost
        },
        onPridejMesto = viewModel::pridejMesto,
        onNazevZmenen = viewModel::zrusChybu,
        onSmazatMesto = viewModel::smazMesto,
        modifier = modifier
    )
}

// ---------- Bezstavový obsah: stav dolů, události nahoru (jde do náhledu) ----------
@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar je v Material 3 stále experimentální
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onPridejMesto: (String) -> Boolean,
    onNazevZmenen: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Rozepsaný text patří jen tomuto poli a mění se s každým písmenem, ViewModel ho nepotřebuje;
    // rememberSaveable ho navíc udrží přes otočení i smrt procesu.
    var rozepsanyNazev by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            PridatMestoRadek(
                nazev = rozepsanyNazev,
                jeChyba = stav.jeDuplikat,
                onNazevChange = {
                    rozepsanyNazev = it
                    onNazevZmenen()
                },
                onPridat = {
                    // Pole se vyprázdní, jen když ViewModel město opravdu přidal.
                    if (onPridejMesto(rozepsanyNazev)) rozepsanyNazev = ""
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            if (stav.mesta.isNotEmpty()) {
                Text(
                    text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            MestaSeznam(
                mesta = stav.mesta,
                vybraneMestoId = stav.vybraneMestoId,
                onMestoKliknuto = onMestoKliknuto,
                onSmazatMesto = onSmazatMesto
            )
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
            mesto = ukazkovaMesta.first(),
            vybrane = true,
            onKlik = {},
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PridatMestoRadekPreview() {
    MeteoDenikTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PridatMestoRadek(nazev = "", jeChyba = false, onNazevChange = {}, onPridat = {})
            Spacer(modifier = Modifier.height(16.dp))
            PridatMestoRadek(nazev = "Otrokovice", jeChyba = false, onNazevChange = {}, onPridat = {})
            Spacer(modifier = Modifier.height(16.dp))
            PridatMestoRadek(nazev = "Brno", jeChyba = true, onNazevChange = {}, onPridat = {})
        }
    }
}

@Preview(name = "Seznam, světlý", showBackground = true)
@Preview(name = "Seznam, tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, vybraneMestoId = 2),
            onMestoKliknuto = {},
            onPridejMesto = { true },
            onNazevZmenen = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Seznam, chyba duplicity", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, jeDuplikat = true),
            onMestoKliknuto = {},
            onPridejMesto = { false },
            onNazevZmenen = {},
            onSmazatMesto = {}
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
            onPridejMesto = { true },
            onNazevZmenen = {},
            onSmazatMesto = {}
        )
    }
}
