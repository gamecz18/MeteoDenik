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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.g18.meteodenik.R
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme

// Cvičení 7.1: vizitková karta s kulatým avatarem a třemi řádky textu ze zdrojů.
@Composable
fun VizitkaKarta(modifier: Modifier = Modifier) {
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
                    // Iniciály jsou ozdoba: celé jméno je hned vedle, čtečka by ho četla dvakrát.
                    .clearAndSetSemantics { },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.vizitka_iniciala),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f): texty dostanou zbytek řádku a při velkém písmu se zalomí,
            // místo aby vytlačily avatar nebo vylezly z karty.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.vizitka_jmeno),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.vizitka_obor),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(R.string.vizitka_skola),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        VizitkaKarta(modifier = Modifier.padding(16.dp))
    }
}
