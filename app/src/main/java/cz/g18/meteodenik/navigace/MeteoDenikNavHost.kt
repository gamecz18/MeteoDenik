package cz.g18.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.g18.meteodenik.ui.detail.DetailObrazovka
import cz.g18.meteodenik.ui.mesta.SeznamMestObrazovka

// Jediné místo, které zná navController. Obrazovky dostávají jen lambdy.
@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true      // dvojklik neotevře detail dvakrát
                    }
                }
            )
        }
        composable<Detail> {
            // DetailViewModel si argument přečte sám ze svého SavedStateHandle.
            DetailObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
