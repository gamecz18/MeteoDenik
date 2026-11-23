package cz.g18.meteodenik.data

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException
import kotlin.coroutines.cancellation.CancellationException

// Obalí síťové volání a převede každou výjimku na DuvodSelhani.
// Jediné místo v aplikaci, kde se chytají síťové výjimky.
// Pořadí catch bloků je důležité: konkrétní výjimky dřív než jejich předek IOException.
internal suspend fun <T> bezpecneVolani(blok: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e                                  // rušení korutiny nikdy nespolknout
    } catch (e: UnknownHostException) {
        VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: SocketTimeoutException) {
        VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
    } catch (e: HttpException) {                 // odpověď přišla, ale s chybovým kódem
        VysledekSite.Selhani(
            when {
                e.code() == 429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
                e.code() in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
                else -> DuvodSelhani.CHYBA_SERVERU
            }
        )
    } catch (e: SerializationException) {        // jiný JSON, než popisuje DTO
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: DateTimeParseException) {        // čas v nečekaném formátu (mapper)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: IOException) {                   // záchranná síť až na konci
        VysledekSite.Selhani(DuvodSelhani.JINA_CHYBA_SITE)
    }
