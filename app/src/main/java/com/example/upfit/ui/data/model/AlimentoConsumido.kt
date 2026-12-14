package com.example.upfit.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class AlimentoConsumido(
    @SerialName("user_id") val userId: String? = null,
    private val rawId: JsonElement? = null,
    val nome: String = "",
    val kcal: Int = 0,
    val categoria: String = "",
    val refeicao: String = "",
    val data: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
) {
    val id: Int?
        get() = rawId?.jsonPrimitive?.intOrNull
}

@Serializable
data class PesoRegistro(val id: Int? = null, val data: String, val peso: Float)

@Serializable
data class AtividadeDiaria(val data: String, val passos: Int = 0, val exercicio_minutos: Int = 0, val exercicio_cal: Int = 0)

@Serializable
data class MissaoDiaria(val id: Int? = null, val data: String, val nome: String, val concluida: Boolean)

@Serializable
data class PerfilGamificacao(
    @SerialName("streak") val streak: Int = 0,
    @SerialName("recorde") val recorde: Int = 0,
    @SerialName("respiros") val respiros: Int = 0,
    @SerialName("dificuldade") val dificuldade: String = "Padrão"
)