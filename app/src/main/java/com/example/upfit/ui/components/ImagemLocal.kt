package com.example.upfit.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Copia uma imagem selecionada para o armazenamento privado do app e devolve o caminho local. */
fun salvarFotoLocal(context: Context, uri: Uri): String? {
    return try {
        val pasta = File(context.filesDir, "medicamentos").apply { mkdirs() }
        val destino = File(pasta, "med_${System.currentTimeMillis()}.img")
        val entrada = context.contentResolver.openInputStream(uri) ?: return null
        entrada.use { input ->
            FileOutputStream(destino).use { output -> input.copyTo(output) }
        }
        destino.absolutePath
    } catch (_: Exception) {
        null
    }
}

/** Carrega de forma assíncrona a miniatura de uma imagem guardada em um caminho local. */
@Composable
fun rememberMiniatura(caminho: String?): State<ImageBitmap?> =
    produceState<ImageBitmap?>(initialValue = null, caminho) {
        value = withContext(Dispatchers.IO) {
            if (caminho.isNullOrBlank()) {
                null
            } else {
                runCatching { BitmapFactory.decodeFile(caminho)?.asImageBitmap() }.getOrNull()
            }
        }
    }
