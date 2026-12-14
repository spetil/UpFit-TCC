package com.example.upfit.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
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
import java.util.UUID

private fun calcularAmostragem(largura: Int, altura: Int, maxLado: Int): Int {
    var amostra = 1
    var l = largura
    var a = altura
    while (l / 2 >= maxLado || a / 2 >= maxLado) {
        l /= 2
        a /= 2
        amostra *= 2
    }
    return amostra
}

/**
 * Copia a foto escolhida na galeria pro armazenamento interno do app (reduzida
 * e já corrigida de rotação) e devolve o caminho do arquivo. Rodar fora da main thread.
 */
fun salvarFotoLocal(context: Context, uri: Uri, maxLado: Int = 1024): String? {
    return try {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }

        val opcoes = BitmapFactory.Options().apply {
            inSampleSize = calcularAmostragem(limites.outWidth, limites.outHeight, maxLado)
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opcoes)
        } ?: return null

        val orientacao = context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
        val graus = when (orientacao) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val final = if (graus != 0f) {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(graus) }, true)
        } else bitmap

        val arquivo = File(context.filesDir, "foto_${UUID.randomUUID()}.jpg")
        FileOutputStream(arquivo).use { final.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        arquivo.absolutePath
    } catch (e: Exception) {
        null
    }
}

/** Carrega uma miniatura do arquivo em segundo plano (null enquanto carrega ou se falhar). */
@Composable
fun rememberMiniatura(caminho: String?, maxLado: Int = 256): State<ImageBitmap?> =
    produceState<ImageBitmap?>(initialValue = null, caminho, maxLado) {
        value = if (caminho == null) null else withContext(Dispatchers.IO) {
            try {
                val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(caminho, limites)
                val opcoes = BitmapFactory.Options().apply {
                    inSampleSize = calcularAmostragem(limites.outWidth, limites.outHeight, maxLado)
                }
                BitmapFactory.decodeFile(caminho, opcoes)?.asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }
    }