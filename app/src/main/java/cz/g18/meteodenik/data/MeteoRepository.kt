package cz.g18.meteodenik.data

import cz.g18.meteodenik.data.remote.MeteoApi
import cz.g18.meteodenik.data.remote.Sit
import cz.g18.meteodenik.data.remote.toDomain
import cz.g18.meteodenik.model.Mesto
import cz.g18.meteodenik.model.MeteoZaznam
import java.util.concurrent.ConcurrentHashMap

// Jediné rozhraní, přes které zbytek aplikace získává počasí.
// Vrací doménový model a důvod selhání – nikdy DTO ani výjimku.
interface MeteoRepository {
    suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<MeteoZaznam>
}

// Implementace: zavolá API, převede DTO na doménu a rozhodne o cache.
class MeteoRepositoryImpl(
    private val meteoApi: MeteoApi = Sit.meteoApi   // v testu se dá podstrčit vlastní MeteoApi
) : MeteoRepository {

    private data class ZaznamVCache(val zaznam: MeteoZaznam, val stazenoV: Long)

    // ConcurrentHashMap: volá se z více korutin naráz (seznam + detail).
    private val cache = ConcurrentHashMap<Int, ZaznamVCache>()

    override suspend fun aktualniPocasi(
        mesto: Mesto,
        vynutitObnovu: Boolean
    ): VysledekSite<MeteoZaznam> {
        val ulozene = cache[mesto.id]
        val jeSvezi = ulozene != null &&
            System.currentTimeMillis() - ulozene.stazenoV < PLATNOST_CACHE_MS
        if (!vynutitObnovu && ulozene != null && jeSvezi) {
            return VysledekSite.Uspech(ulozene.zaznam)   // z cache, bez požadavku na síť
        }

        val vysledek = bezpecneVolani {
            meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka).toDomain()
        }
        if (vysledek is VysledekSite.Uspech) {
            cache[mesto.id] = ZaznamVCache(vysledek.data, System.currentTimeMillis())
        }
        return vysledek
    }

    private companion object {
        const val PLATNOST_CACHE_MS = 10 * 60 * 1000L   // 10 minut
    }
}

// Dočasné místo, odkud si ViewModely berou Repository. V lekci 12 to udělá Hilt.
object Repozitare {
    val meteo: MeteoRepository by lazy { MeteoRepositoryImpl() }
}
