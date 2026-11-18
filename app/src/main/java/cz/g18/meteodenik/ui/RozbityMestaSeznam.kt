package cz.g18.meteodenik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.g18.meteodenik.R

// Cvičení 7.6: obrazovka ze zadání s opravenými čtyřmi chybami (A až D).
// Popis chyb a oprav je v docs/lekce-07-debug.md.
@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {
    // OPRAVA A: sledovaný a zapamatovaný stav místo obyčejné proměnné.
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by remember { mutableStateOf(listOf("Zlín", "Brno", "Ostrava", "Olomouc")) }

    Column(modifier = modifier.padding(16.dp)) {
        OutlinedTextField(
            value = novyNazev,
            onValueChange = { novyNazev = it },
            label = { Text(stringResource(R.string.mesto_pole_label)) },     // OPRAVA D
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            val nazev = novyNazev.trim()
            // Klíčem je název (oprava C), takže dva stejné názvy by aplikaci shodily
            // na „Key was already used“. Duplicitu proto nepřidáme.
            if (nazev.isNotBlank() && mesta.none { it.equals(nazev, ignoreCase = true) }) {
                mesta = mesta + nazev
                novyNazev = ""
            }
        }) {
            Text(stringResource(R.string.mesto_pridat))                       // OPRAVA D
        }
        Text(
            text = stringResource(R.string.rozbity_pocet, mesta.size),         // OPRAVA D
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                // OPRAVA B: nejdřív pozadí, pak odsazení uvnitř něj.
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(8.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // OPRAVA C: key = stálá identita položky, stav rozbalení putuje s městem.
            items(items = mesta, key = { nazev -> nazev }) { nazev ->
                var rozbaleno by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { rozbaleno = !rozbaleno }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = nazev, modifier = Modifier.weight(1f))
                            TextButton(onClick = { mesta = mesta - nazev }) {
                                Text(stringResource(R.string.rozbity_smazat))  // OPRAVA D
                            }
                        }
                        if (rozbaleno) {
                            Text(
                                text = stringResource(R.string.rozbity_poznamka),  // OPRAVA D
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
