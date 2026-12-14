package com.example.upfit.ui.data.repository

import com.example.upfit.data.model.AlimentoConsumido
import com.example.upfit.ui.data.api.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// --- DTOs ---

@Serializable
data class MetaNutricaoDto(
    @SerialName("user_id") val userId: String,
    @SerialName("meta_calorias") val metaCalorias: Int
)

@Serializable
data class AlimentoConsumidoDto(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("refeicao") val refeicao: String,
    @SerialName("data") val data: String, // Formato "YYYY-MM-DD"
    @SerialName("kcal") val kcal: Int,
    // Caso tenha uma coluna com o nome do alimento, adicione-a aqui
    @SerialName("nome_alimento") val nomeAlimento: String? = null
)

object NutricaoRepository {

    private val _metaCaloriasFlow = MutableStateFlow(2000)
    val metaCaloriasFlow: StateFlow<Int> = _metaCaloriasFlow.asStateFlow()

    suspend fun buscarMetaCalorias(): Int = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@withContext 2000
            val resultado = SupabaseClient.client.from("metas_nutricao")
                .select { filter { eq("user_id", user.id) } }
                .decodeSingleOrNull<MetaNutricaoDto>()

            val metaReal = resultado?.metaCalorias ?: 2000

            // Atualiza o transmissor com o valor do banco de dados
            _metaCaloriasFlow.value = metaReal
            metaReal
        } catch (e: Exception) {
            e.printStackTrace()
            2000
        }
    }

    suspend fun salvarMetaCalorias(novaMeta: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@withContext false
            val dto = MetaNutricaoDto(userId = user.id, metaCalorias = novaMeta)
            SupabaseClient.client.from("metas_nutricao").upsert(dto)

            // Atualiza o transmissor imediatamente! Todas as telas mudam na hora.
            _metaCaloriasFlow.value = novaMeta
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }



    // Busca os alimentos consumidos num dia específico com filtro flexível
    suspend fun buscarConsumoPorData(dataIso: String): List<AlimentoConsumidoDto> = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@withContext emptyList()

            val resultado = SupabaseClient.client.from("se_alimentos_consumidos")
                .select {
                    filter {
                        eq("user_id", user.id)
                        // O % diz ao Supabase: "Pegue tudo que começa com 2026-11-09, ignorando as horas"
                        eq("data", "$dataIso%")
                    }
                }.decodeList<AlimentoConsumidoDto>()

            // RASTREADOR: Avisa no Logcat quantos alimentos encontrou!
            android.util.Log.d("GRAFICO_TESTE", "Sucesso! Encontrou ${resultado.size} alimentos para o dia $dataIso")
            resultado
        } catch (e: Exception) {
            // RASTREADOR: Se os nomes das colunas estiverem errados, ele avisa aqui!
            android.util.Log.e("GRAFICO_ERRO", "Falha ao puxar os dados: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun verificarSeUsuarioENovo(): Boolean = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull() ?: return@withContext true

            // Vamos procurar se ele já tem uma meta de calorias definida (que é criada na entrevista)
            val resultado = SupabaseClient.client.from("metas_nutricao")
                .select { filter { eq("user_id", user.id) } }
                .decodeSingleOrNull<MetaNutricaoDto>()

            // Se o resultado for nulo, significa que ele nunca fez a entrevista!
            return@withContext resultado == null
        } catch (e: Exception) {
            return@withContext true // Em caso de dúvida, manda para a entrevista
        }
    }

}