package cz.g18.meteodenik.data.remote

import cz.g18.meteodenik.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

// Jediné místo, kde se sestavuje síťová vrstva.
// V lekci 12 ho nahradí modul Hiltu.
object Sit {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"   // https + lomítko na konci

    private val json = Json {
        ignoreUnknownKeys = true    // server posílá i pole, která v DTO nemáme
        coerceInputValues = true    // null do pole s výchozí hodnotou -> výchozí hodnota
    }

    // Jeden klient pro celou aplikaci (drží connection pool a vlákna).
    private val klient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            // Výpis celé komunikace do Logcatu jen v debug buildu.
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                )
            }
        }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(URL_PREDPOVED)
        .client(klient)   // bez toho by Retrofit použil vlastního klienta bez timeoutů a logování
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))   // malé j = naše instance
        .build()

    val meteoApi: MeteoApi by lazy { retrofit.create(MeteoApi::class.java) }
}
