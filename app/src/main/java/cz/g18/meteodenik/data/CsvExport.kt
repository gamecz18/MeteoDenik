package cz.g18.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.g18.meteodenik.ui.mesta.MestoSPocasim
import java.io.File
import java.util.Locale

// Cvičení 10.1: export seznamu měst do CSV a jeho sdílení přes FileProvider.
object CsvExport {

    private const val ODDELOVAC = ";"
    private val CESKY: Locale = Locale.forLanguageTag("cs-CZ")

    /**
     * Zapíše CSV do files/export/ a vrátí content:// adresu z FileProvideru.
     * Blokující zápis na disk, volat jen na Dispatchers.IO.
     */
    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        // Bez mkdirs() spadne getUriForFile na "Failed to find configured root".
        val slozka = File(context.filesDir, "export").apply { mkdirs() }
        val soubor = File(slozka, "meteodenik.csv")

        // use { } writer zavře a vyprázdní buffer; bez toho by soubor měl 0 B.
        soubor.bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("﻿")                          // BOM: Excel pozná UTF-8, „Zlín“ nebude „ZlÃ­n“
            out.write("id;mesto;teplota\n")
            for ((mesto, pocasi) in mesta) {
                // Poslední měření; neměřené město = prázdná buňka.
                // Desetinná čárka, protože český Excel by „2.3“ převedl na datum 2. března.
                val teplota = pocasi?.teplotaC?.let { String.format(CESKY, "%.1f", it) } ?: ""
                val radek = listOf(mesto.id.toString(), mesto.nazev, teplota)
                    .joinToString(ODDELOVAC) { bunka(it) }
                out.write(radek)
                out.write("\n")
            }
        }

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
    }

    fun sdilejIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            // U ACTION_SEND ho systém doplní sám, u jiných intentů ne, proto ho píšu vždy.
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    /** Escapování CSV: hodnotu se středníkem, čárkou, uvozovkou nebo koncem řádku
     *  dát do uvozovek a uvozovky uvnitř zdvojit. */
    private fun bunka(hodnota: String): String =
        if (hodnota.any { it == ';' || it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + hodnota.replace("\"", "\"\"") + "\""
        } else {
            hodnota
        }
}
