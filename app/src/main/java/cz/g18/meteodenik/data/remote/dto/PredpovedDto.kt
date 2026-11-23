package cz.g18.meteodenik.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Přesný opis odpovědi Open-Meteo (/v1/forecast?current=...).
// Názvy a typy diktuje server; pole, která nepotřebujeme, vynecháváme
// (generationtime_ms, utc_offset_seconds, timezone_abbreviation) – ignoruje je Json.
@Serializable
data class PredpovedDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val elevation: Double,
    @SerialName("current_units") val jednotky: JednotkyDto,
    val current: AktualneDto
)

@Serializable
data class JednotkyDto(
    @SerialName("temperature_2m") val teplota: String,
    @SerialName("wind_speed_10m") val vitr: String
)

@Serializable
data class AktualneDto(
    val time: String,               // "2026-11-23T13:00" – na datum se převede až v mapování
    val interval: Int,
    @SerialName("temperature_2m") val teplotaC: Double,
    @SerialName("relative_humidity_2m") val vlhkostProcent: Int,
    @SerialName("weather_code") val kodPocasi: Int,          // číselník WMO
    @SerialName("wind_speed_10m") val rychlostVetruKmH: Double
)
