package cz.g18.meteodenik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.g18.meteodenik.navigace.MeteoDenikNavHost
import cz.g18.meteodenik.ui.theme.MeteoDenikTheme

// Jediná aktivita aplikace; obrazovky jsou destinace v MeteoDenikNavHost.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                MeteoDenikNavHost()
            }
        }
    }
}
