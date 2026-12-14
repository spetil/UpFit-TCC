package com.example.upfit.ui.screens.home

/**
 * Estado de UI do Painel. Por enquanto com valores fixos batendo com o print
 * (Painel_1.png) - na Etapa 1, quando ligarmos o Supabase, isso vira um
 * StateFlow alimentado pelo HomeViewModel a partir de clinical_records/meals/activities.
 */
data class HomeUiState(
    val userName: String = "Lucas",
    val streakCount: Int = 5,
    val metaBasicaCal: Int = 1550,
    val comidaCal: Int = 989,
    val exercicioCal: Int = 215,
    val passosAtual: Int = 449,
    val passosMeta: Int = 10_000,
    val exercicioCalQueimadas: Int = 224,
    val exercicioDuracaoHoras: Double = 0.25,
    val pesoHistoricoKg: List<Float> = listOf(88f, 87.2f, 86.8f, 87.5f, 86f, 85.2f, 84.5f)
) {
    val caloriasRestante: Int
        get() = metaBasicaCal - comidaCal + exercicioCal
}