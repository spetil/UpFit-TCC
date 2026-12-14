package com.example.upfit.ui.screens.nutricao

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upfit.ui.data.repository.NutricaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class NutricaoViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NutricaoUiState())
    val uiState: StateFlow<NutricaoUiState> = _uiState.asStateFlow()

    init {
        // NOVO: Fica a escutar as mudanças da meta de forma contínua
        viewModelScope.launch {
            NutricaoRepository.metaCaloriasFlow.collect { metaAtualizada ->
                _uiState.update { it.copy(metaDia = metaAtualizada) }
            }
        }
        carregarDadosDoDia(LocalDate.now())
    }

    fun carregarDadosDoDia(data: LocalDate) {
        viewModelScope.launch {
            val dataString = data.toString() // Converte para "YYYY-MM-DD"

            // Busca dados reais do Supabase
            NutricaoRepository.buscarMetaCalorias() ?: 2000
            val consumos = NutricaoRepository.buscarConsumoPorData(dataString)

            // Cálculos para o Gráfico de Pizza
            val totalCalorias = consumos.sumOf { it.kcal }
            val agrupadoPorRefeicao = consumos.groupBy { it.refeicao }

            // Cores padrão para cada tipo de refeição
            val coresRefeicao = mapOf(
                "Café da manhã" to Color(0xFF7AAFFF),
                "Almoço" to Color(0xFF2FBFA0),
                "Lanche" to Color(0xFF0D1B4C),
                "Jantar" to Color(0xFF4C8DFF),
                "Lanches" to Color(0xFF1966FF)
            )

            // Monta as fatias do gráfico com a % exata
            val fatias = agrupadoPorRefeicao.map { (refeicao, lista) ->
                val kcalRefeicao = lista.sumOf { it.kcal }
                val percentual = if (totalCalorias > 0) (kcalRefeicao * 100) / totalCalorias else 0
                val cor = coresRefeicao[refeicao] ?: Color.Gray

                RefeicaoShare(nome = refeicao, percentual = percentual, calorias = kcalRefeicao, color = cor)
            }

            // Lista os alimentos mais calóricos do dia
            val topAlimentos = consumos
                .sortedByDescending { it.kcal }
                .take(3)
                .map { AlimentoCalorico(nome = it.nomeAlimento ?: it.refeicao, valor = "${it.kcal} kcal") }

            _uiState.update {
                it.copy(
                    diaRefeicoes = fatias,
                    totalCaloriasDia = totalCalorias,
                    alimentosMaisCaloricosDia = topAlimentos
                )
            }
        }
    }

    fun atualizarMetaCalorias(novaMeta: Int) {
        // Como o repositório agora atualiza o Flow, basta mandar salvar!
        viewModelScope.launch {
            NutricaoRepository.salvarMetaCalorias(novaMeta)
        }
    }
}