package cz.g18.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.g18.meteodenik.R
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme

// Cvičení 7.1: vizitková karta. Jméno, obor a e-mail jsou data a přicházejí parametrem,
// ostatní texty jsou ve strings.xml.
@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    // Iniciály z dat: první písmeno každého slova jména, nejvýš dvě.
    val inicialy = jmeno.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
    val popisAvataru = stringResource(R.string.vizitka_avatar_popis, jmeno)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)                       // clip před background, jinak čtverec
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    // TalkBack přečte jméno, ne iniciály.
                    .semantics { contentDescription = popisAvataru },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f): texty dostanou jen zbytek řádku, při velkém písmu se zalomí nebo zkrátí.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.vizitka_email_popis, email),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(name = "Vizitka, světlá", showBackground = true)
@Preview(name = "Vizitka, tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Vizitka, písmo 150 %", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaPreview() {
    MeteoDenikTheme {
        // Ukázková data, stejně jako ukazkovaMesta: v reálné aplikaci přijdou odjinud.
        VizitkaKarta(
            jmeno = "Ella Schober",
            obor = "Softwarové inženýrství, 1. ročník",
            email = "e_schober@utb.cz",
            modifier = Modifier.padding(16.dp)
        )
    }
}
