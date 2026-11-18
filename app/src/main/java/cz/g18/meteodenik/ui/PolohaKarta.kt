package cz.g18.meteodenik.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import cz.g18.meteodenik.R

// Řádek v manifestu je jen nárok. Souhlas dá uživatel až v systémovém dialogu.
private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

// Čtyři stavy místo Boolean: „ještě jsem se neptal“ a „zamítnuto natrvalo“ jsou dvě různé věci.
enum class StavOpravneni(@StringRes val popis: Int) {
    NEZNAMY(R.string.stav_neznamy),
    ODMITNUTO(R.string.stav_odmitnuto),
    ODMITNUTO_NATRVALO(R.string.stav_odmitnuto_natrvalo),
    UDELENO(R.string.stav_udeleno)
}

private fun maOpravneni(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Poslední známá poloha ze všech zapnutých poskytovatelů (nejčerstvější vyhrává).
 * Vrací null, když oprávnění chybí nebo systém polohu zatím nezná
 * (na emulátoru bez adb emu geo fix je to běžné).
 */
private fun posledniZnamaPoloha(context: Context): Location? {
    // Kontrola před každým použitím chráněného API, ne jen jednou při startu.
    if (!maOpravneni(context)) return null
    val locationManager = context.getSystemService(LocationManager::class.java) ?: return null
    return try {
        locationManager.getProviders(true)
            .mapNotNull { poskytovatel -> locationManager.getLastKnownLocation(poskytovatel) }
            .maxByOrNull { it.time }
    } catch (e: SecurityException) {
        // Oprávnění mohl uživatel odebrat mezi kontrolou a čtením.
        null
    }
}

@Composable
fun PolohaKarta(
    modifier: Modifier = Modifier,
    onPolohaPovolena: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = LocalActivity.current   // shouldShowRequestPermissionRationale chce Activity

    // Počáteční stav zjistíme kontrolou: uživatel mohl polohu povolit už minule.
    var stav by remember {
        mutableStateOf(if (maOpravneni(context)) StavOpravneni.UDELENO else StavOpravneni.NEZNAMY)
    }
    var zobrazitVysvetleni by remember { mutableStateOf(false) }
    var poloha by remember { mutableStateOf<Location?>(null) }

    // Spouštěč systémového dialogu. Vzniká při složení obrazovky, nikdy v onClick.
    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        // Pořadí je podstatné: úspěch → „ještě se smím zeptat“ → zbytek je trvalé zamítnutí.
        stav = when {
            povoleno -> StavOpravneni.UDELENO
            activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                -> StavOpravneni.ODMITNUTO
            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }
        if (povoleno) onPolohaPovolena()
    }

    // Návrat z Nastavení: callback spouštěče nepřijde, proto kontrola při každém ON_RESUME.
    val aktualniOnPolohaPovolena by rememberUpdatedState(onPolohaPovolena)
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle
    DisposableEffect(lifecycle) {
        val pozorovatel = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME) {
                val mame = maOpravneni(context)
                if (mame && stav != StavOpravneni.UDELENO) {
                    stav = StavOpravneni.UDELENO
                    zobrazitVysvetleni = false
                    aktualniOnPolohaPovolena()
                } else if (!mame && stav == StavOpravneni.UDELENO) {
                    // Uživatel oprávnění v Nastavení odebral.
                    stav = StavOpravneni.NEZNAMY
                    poloha = null
                }
            }
        }
        lifecycle?.addObserver(pozorovatel)
        onDispose { lifecycle?.removeObserver(pozorovatel) }
    }

    // Jakmile je oprávnění udělené, přečteme poslední známou polohu.
    LaunchedEffect(stav) {
        if (stav == StavOpravneni.UDELENO) poloha = posledniZnamaPoloha(context)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.poloha_titulek),
                style = MaterialTheme.typography.titleMedium
            )
            when (stav) {
                StavOpravneni.UDELENO -> {
                    Text(stringResource(R.string.poloha_povolena))
                    // Ošetřený null: bez známé polohy text místo pádu.
                    val aktualni = poloha
                    if (aktualni != null) {
                        Text(
                            stringResource(
                                R.string.poloha_souradnice,
                                aktualni.latitude,
                                aktualni.longitude
                            )
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.poloha_neznama),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    OutlinedButton(onClick = { poloha = posledniZnamaPoloha(context) }) {
                        Text(stringResource(R.string.poloha_obnovit))
                    }
                }

                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(
                        text = stringResource(R.string.poloha_bez_opravneni),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    // Tlačítko do Nastavení jen tady: je to jediná zbývající cesta.
                    Button(onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }) { Text(stringResource(R.string.otevrit_nastaveni)) }
                }

                StavOpravneni.NEZNAMY, StavOpravneni.ODMITNUTO -> if (zobrazitVysvetleni) {
                    // Vysvětlení PŘED dialogem: konkrétně, k čemu polohu potřebujeme.
                    Text(stringResource(R.string.poloha_vysvetleni))
                    Button(onClick = {
                        zobrazitVysvetleni = false
                        spoustec.launch(OPRAVNENI_POLOHA)
                    }) { Text(stringResource(R.string.poloha_pokracovat)) }
                } else {
                    Button(onClick = {
                        val potrebaVysvetlit = activity != null && ActivityCompat
                            .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                        if (potrebaVysvetlit) zobrazitVysvetleni = true
                        else spoustec.launch(OPRAVNENI_POLOHA)
                    }) { Text(stringResource(R.string.poloha_zjistit)) }
                }
            }
            // Řádek se stavem: na snímcích pro 6.2 je hned vidět, o který ze čtyř stavů jde.
            Text(
                text = stringResource(R.string.poloha_stav, stringResource(stav.popis)),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
