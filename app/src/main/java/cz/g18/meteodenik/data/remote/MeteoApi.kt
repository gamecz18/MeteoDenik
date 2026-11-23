package cz.g18.meteodenik.data.remote

import cz.g18.meteodenik.data.remote.dto.PredpovedDto
import retrofit2.http.GET
import retrofit2.http.Query

// Popis té části Open-Meteo API, kterou MeteoDeník používá.
// Implementaci za běhu vyrobí Retrofit (Sit.meteoApi).
interface MeteoApi {

    // Cesta bez úvodního lomítka – připojí se za baseUrl ze Sit.
    // suspend + návratový typ přímo DTO: Retrofit je main-safe, žádný withContext(IO).
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String = VYCHOZI_PROMENNE,   // jeden String s čárkami, ne List
        @Query("timezone") casovaZona: String = "auto"           // bez toho by čas přišel v UTC
    ): PredpovedDto

    companion object {
        const val VYCHOZI_PROMENNE =
            "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
    }
}
