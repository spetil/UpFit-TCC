package com.example.upfit.ui.screens.busca

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.upfit.data.repository.TacoLocalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BuscaAlimentoViewModel(application: Application) : AndroidViewModel(application) {

    // Todos os 597 alimentos carregados na memória
    private var listaCompletaTaco = listOf<AlimentoUi>()
    private val tamanhoPagina = 20

    var paginaAtual by mutableStateOf(1)
        private set

    var totalPaginas by mutableStateOf(1)
        private set

    var alimentosExibidos by mutableStateOf<List<AlimentoUi>>(emptyList())
        private set

    var carregando by mutableStateOf(true)
        private set

    init {
        carregarAlimentos()
    }

    private fun carregarAlimentos() {
        // Assegura que o UI thread inicie com o loader visível antes do processamento pesado.
        carregando = true

        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext

            // withContext move o peso da leitura I/O JSON para fora do thread do Compose
            val listaBruta = withContext(Dispatchers.IO) {
                TacoLocalRepository.carregarAlimentos(context)
            }

            // O mapeamento também é feito em background para evitar solavancos na interface
            val mapeados = withContext(Dispatchers.Default) {
                listaBruta.map { taco ->
                    AlimentoUi(
                        nome = taco.description,
                        kcalPor100g = taco.kcal.toInt(),
                        categoria = taco.category
                    )
                }
            }

            listaCompletaTaco = mapeados
            atualizarListaExibida("", null)
            carregando = false
        }
    }

    fun aplicarFiltroEPesquisa(query: String, maxKcal: Int?) {
        paginaAtual = 1 // Reseta para a primeira página ao pesquisar
        atualizarListaExibida(query, maxKcal)
    }

    fun proximaPagina(query: String, maxKcal: Int?) {
        if (paginaAtual < totalPaginas) {
            paginaAtual++
            atualizarListaExibida(query, maxKcal)
        }
    }

    fun paginaAnterior(query: String, maxKcal: Int?) {
        if (paginaAtual > 1) {
            paginaAtual--
            atualizarListaExibida(query, maxKcal)
        }
    }

    private fun atualizarListaExibida(query: String, maxKcal: Int?) {
        viewModelScope.launch(Dispatchers.Default) {
            val filtrados = listaCompletaTaco.filter { item ->
                (query.isBlank() || item.nome.contains(query, ignoreCase = true)) &&
                        (maxKcal == null || item.kcalPor100g <= maxKcal)
            }

            val novoTotalPaginas = if (filtrados.isEmpty()) 1 else (filtrados.size + tamanhoPagina - 1) / tamanhoPagina

            val inicio = (paginaAtual - 1) * tamanhoPagina
            val fim = minOf(inicio + tamanhoPagina, filtrados.size)
            val novosExibidos = if (inicio < filtrados.size) filtrados.subList(inicio, fim) else emptyList()

            // Atualiza os estados mutáveis de volta na Thread Principal para que o Compose os desenhe sem dar crash
            withContext(Dispatchers.Main) {
                totalPaginas = novoTotalPaginas
                alimentosExibidos = novosExibidos
            }
        }
    }
}