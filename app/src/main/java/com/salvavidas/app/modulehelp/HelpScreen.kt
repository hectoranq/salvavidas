package com.salvavidas.app.modulehelp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.salvavidas.app.home.PreferencesManager
import java.io.File
import java.io.FileOutputStream

@Composable
fun HelpScreen() {

    val context = LocalContext.current
    val preferencesManager = PreferencesManager(context)
    var selectedLanguage by remember { mutableStateOf( preferencesManager.getLanguage() ?: "Español") }
    val languages = listOf(
        "Español", "English", "Arabic", "Chinese", "Dutch", "French",
        "German", "Greek", "Hindi", "Italian", "Japanese", "Kanuri",
        "Polish", "Portuguese", "Russian", "Turkish", "Ukrainian"
    )

    val localeMap = mapOf(
        "Español" to "es",
        "English" to "en",
        "Arabic" to "ar",
        "Chinese" to "zh",
        "Dutch" to "nl",
        "French" to "fr",
        "German" to "de",
        "Greek" to "el",
        "Hindi" to "hi",
        "Italian" to "it",
        "Japanese" to "ja",
        "Kanuri" to "kr",
        "Polish" to "pl",
        "Portuguese" to "pt",
        "Russian" to "ru",
        "Turkish" to "tr",
        "Ukrainian" to "uk"
    )

    val localeCode = localeMap[selectedLanguage] ?: "es"



    val scrollState = rememberScrollState()

    // Procesar el PDF y obtener todas las páginas como bitmaps
    val pages = remember("$localeCode.pdf") {
        renderPdfPages(context, "$localeCode.pdf")
    }

    Column(
        modifier = Modifier
            .verticalScroll(scrollState)
            .fillMaxWidth()
            .background(Color.White)
    ) {
        pages.forEach { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Página PDF",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


private fun renderPdfPages(context: Context, fileName: String): List<Bitmap> {
    val pages = mutableListOf<Bitmap>()
    val scaleFactor = 5f // ⬅️ Aumenta este valor para hacer la página más grande

    context.assets.open(fileName).use { asset ->
        val file = File.createTempFile("pdf_cache", null, context.cacheDir).apply {
            deleteOnExit()
        }

        FileOutputStream(file).use { output ->
            asset.copyTo(output)
        }

        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fileDescriptor ->
            PdfRenderer(fileDescriptor).use { renderer ->
                for (i in 0 until renderer.pageCount) {
                    renderer.openPage(i).use { page ->
                        val width = (page.width * scaleFactor).toInt()
                        val height = (page.height * scaleFactor).toInt()
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

                        val matrix = Matrix().apply {
                            postScale(scaleFactor, scaleFactor)
                        }

                        page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        pages.add(bitmap)
                    }
                }
            }
        }
    }

    return pages
}


