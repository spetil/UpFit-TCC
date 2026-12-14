package com.example.upfit.data.repository

import android.content.Context
import org.json.JSONObject

data class LocalTacoFood(
    val description: String,
    val category: String,
    val kcal: Double
)

object TacoLocalRepository {
    fun carregarAlimentos(context: Context): List<LocalTacoFood> {
        val lista = mutableListOf<LocalTacoFood>()
        try {
            val assetManager = context.assets
            // Acessa a pasta "foods" dentro de assets
            val files = assetManager.list("foods") ?: return emptyList()

            for (fileName in files) {
                // Garante que só lê ficheiros JSON
                if (fileName.endsWith(".json")) {
                    val jsonString = assetManager.open("foods/$fileName").bufferedReader().use { it.readText() }
                    val item = JSONObject(jsonString)

                    // Extrai as chaves exatas baseadas no formato do seu ficheiro 15.json
                    val desc = item.optString("description", "Sem nome")
                    val category = item.optString("category", "TACO")
                    val kcal = item.optDouble("energy_kcal", 0.0)

                    lista.add(LocalTacoFood(desc, category, kcal))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Ordena a lista alfabeticamente para facilitar a visualização no ecrã
        return lista.sortedBy { it.description }
    }
}