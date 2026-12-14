package com.example.upfit.ui.data.repository

import com.example.upfit.data.model.AlimentoConsumido
import com.example.upfit.data.model.AtividadeDiaria
import com.example.upfit.data.model.MissaoDiaria
import com.example.upfit.data.model.PerfilGamificacao
import com.example.upfit.data.model.PesoRegistro
import com.example.upfit.ui.data.api.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import com.example.upfit.ui.screens.desafios.badgeIdParaMissao


// ==========================================
// DTOs DO DIÁRIO E CONQUISTAS
// ==========================================
@Serializable
data class PerfilStreakDto(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("streak") val streak: Int = 0,
    @SerialName("recorde") val recordeStreak: Int = 0,
    @SerialName("respiros") val respiros: Int = 0,
    @SerialName("ultima_data_concluida") val ultimaDataConcluida: String? = null
)

@Serializable
data class PerfilUsuarioDto(
    @SerialName("id") val id: String,
    @SerialName("nome") val nome: String = "Usuário",
    @SerialName("idade") val idade: Int? = null,
    @SerialName("altura_cm") val alturaCm: Float? = null,
    @SerialName("peso_atual_kg") val pesoAtualKg: Float? = null,
    @SerialName("peso_alvo_kg") val pesoAlvoKg: Float? = null,
    @SerialName("sexo") val sexo: String? = null,
    @SerialName("tema") val tema: String = "SISTEMA",
    @SerialName("notificacoes_som") val notificacoesSom: Boolean = true,
    @SerialName("notificacoes_vibracao") val notificacoesVibracao: Boolean = true
)


@Serializable
data class MedidaRegistroDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("nome") val nome: String,
    @SerialName("valor") val valor: Float,
    @SerialName("unidade") val unidade: String,
    @SerialName("grupo") val grupo: String,
    @SerialName("data") val data: String
)

@Serializable
data class PesoDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("data") val data: String,
    @SerialName("peso") val peso: Double
)

@Serializable
data class DoencaDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("nome") val nome: String,
    @SerialName("sintomas_descricao") val sintomasDescricao: String
)

@Serializable
data class MedicamentoDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("doenca_id") val doencaId: String? = null,
    @SerialName("nome") val nome: String,
    @SerialName("dosagem") val dosagem: String,
    @SerialName("horario_alarme") val horarioAlarme: String,
    @SerialName("tarja") val tarja: String = "BRANCA" // <- ADICIONE ISTO
)

@Serializable
data class AlarmeDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("medicamento_id") val medicamentoId: String? = null,
    @SerialName("titulo") val titulo: String,
    @SerialName("horario") val horario: String,
    @SerialName("dias") val dias: List<String> = emptyList(),
    @SerialName("ativo") val ativo: Boolean = true
)

@Serializable
data class SonoDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("data") val data: String,
    @SerialName("horas_dormidas") val horasDormidas: Double,
    @SerialName("qualidade") val qualidade: String
)

@Serializable
data class ExercicioDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("data") val data: String,
    @SerialName("nome") val nome: String,
    @SerialName("duracao_min") val duracaoMin: Int,
    @SerialName("calorias") val calorias: Int = 0,
    @SerialName("exercicios") val exercicios: List<String> = emptyList()
)

@Serializable
data class ConquistaUsuarioDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("badge_id") val badgeId: String,
    @SerialName("data_desbloqueio") val dataDesbloqueio: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
)

@Serializable
data class PassosDiarioDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("data") val data: String, // Formato YYYY-MM-DD
    @SerialName("quantidade") val quantidade: Int
)

@Serializable
data class MissaoDiariaDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("user_id") val userId: String? = null,
    @SerialName("nome") val nome: String,
    @SerialName("concluida") val concluida: Boolean = false,
    @SerialName("data") val data: String
)
@Serializable
data class NovaMissaoDiariaDto(
    @SerialName("user_id") val userId: String,
    @SerialName("nome") val nome: String,
    @SerialName("concluida") val concluida: Boolean,
    @SerialName("data") val data: String
)

@Serializable
data class MissaoDiariaLeituraDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("nome") val nome: String = "",
    @SerialName("concluida") val concluida: Boolean = false,
    @SerialName("data") val data: String = ""
)

@Serializable
data class NovoPerfilGamificacaoDto(
    @SerialName("user_id") val userId: String,
    @SerialName("streak") val streak: Int = 0,
    @SerialName("recorde") val recorde: Int = 0,
    @SerialName("respiros") val respiros: Int = 0,
    @SerialName("dificuldade") val dificuldade: String = "Padrão"
)

// ==========================================
// REPOSITÓRIO CENTRAL
// ==========================================

object SupabaseRepository {

    private fun currentUserId(): String? =
        SupabaseClient.client.auth.currentUserOrNull()?.id


    // ==========================================
    // SESSÃO E PERFIL (AUTO-LOGIN E CONFIGURAÇÕES)
    // ==========================================

    // Verifica se há um utilizador logado no momento (usado no AppNavHost para pular o Login)
    fun isUsuarioLogado(): Boolean {
        return SupabaseClient.client.auth.currentUserOrNull() != null
    }

    // Retorna o e-mail real do utilizador logado
    fun obterEmailUsuario(): String {
        return SupabaseClient.client.auth.currentUserOrNull()?.email ?: "Sem e-mail"
    }

    // Faz o logout limpando a sessão permanentemente
    suspend fun sairDaConta() = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun obterPerfil(): PerfilUsuarioDto = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext PerfilUsuarioDto(id = "")

            // Tenta buscar o perfil
            val perfil = SupabaseClient.client.postgrest["se_perfis"]
                .select { filter { eq("id", uid) } }
                .decodeSingleOrNull<PerfilUsuarioDto>()

            // Se não existir, cria um padrão e devolve
            if (perfil == null) {
                val novoPerfil = PerfilUsuarioDto(id = uid)
                SupabaseClient.client.postgrest["se_perfis"].insert(novoPerfil)
                return@withContext novoPerfil
            }
            return@withContext perfil
        } catch (e: Exception) {
            e.printStackTrace()
            PerfilUsuarioDto(id = "")
        }
    }

    suspend fun atualizarPerfil(perfilAtualizado: PerfilUsuarioDto): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_perfis"].upsert(perfilAtualizado)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun atualizarSenha(novaSenha: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.auth.updateUser {
                password = novaSenha
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // ALIMENTOS E ATIVIDADES
    // ==========================================
    suspend fun salvarAlimentos(alimentos: List<AlimentoConsumido>): Boolean {
        if (alimentos.isEmpty()) return true
        return withContext(Dispatchers.IO) {
            try {
                val uid = currentUserId() ?: return@withContext false
                val alimentosComUsuario = alimentos.map { it.copy(userId = uid) }

                SupabaseClient.client.postgrest["se_alimentos_consumidos"].insert(alimentosComUsuario)

                val dataRegistro = alimentosComUsuario.first().data.orEmpty().ifBlank {
                    LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                }

                val alimentosDoDia = buscarAlimentosDoDia(dataRegistro)
                val qtdRefeicoes = alimentosDoDia
                    .map { it.refeicao.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .size

                if (qtdRefeicoes >= 1) {
                    dispararGatilhoDeMissao("Registrar 1 refeição", dataRegistro)
                }
                if (qtdRefeicoes >= 2) {
                    dispararGatilhoDeMissao("Registrar duas refeições do dia", dataRegistro)
                }
                if (qtdRefeicoes >= 4) {
                    dispararGatilhoDeMissao("Registrar todas as refeições do dia", dataRegistro)
                }

                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun buscarAlimentosDoDia(data: String): List<AlimentoConsumido> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()

            SupabaseClient.client.postgrest["se_alimentos_consumidos"]
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("data", data)
                    }
                }
                .decodeList<AlimentoConsumido>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun limparAlimentosDaRefeicao(data: String, refeicaoNome: String) = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext
            SupabaseClient.client.postgrest["se_alimentos_consumidos"]
                .delete {
                    filter {
                        eq("user_id", uid)
                        eq("data", data)
                        ilike("refeicao", refeicaoNome)
                    }
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun buscarAtividadeDoDia(data: String): AtividadeDiaria? = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext null
            val result = SupabaseClient.client.postgrest["se_atividades"]
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("data", data)
                    }
                }
                .decodeList<AtividadeDiaria>()
            result.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    // ==========================================
    // PESO
    // ==========================================
    suspend fun buscarHistoricoPesos(): List<PesoRegistro> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_pesos"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<PesoRegistro>()
                .sortedBy { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun salvarPeso(peso: Double, data: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val uid = currentUserId() ?: return@withContext false
                val dto = PesoDto(userId = uid, data = data, peso = peso)
                SupabaseClient.client.postgrest["se_pesos"].insert(dto)
                dispararGatilhoDeMissao("Registrar o seu peso", data)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    suspend fun excluirPeso(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_pesos"].delete { filter { eq("id", id) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // DOENÇAS & SINTOMAS
    // ==========================================
    suspend fun obterDoencas(): List<DoencaDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_doencas"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<DoencaDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarDoenca(nome: String, sintomas: String, idExistente: String? = null): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val uid = currentUserId() ?: return@withContext false
                val dto = DoencaDto(
                    id = idExistente ?: UUID.randomUUID().toString(),
                    userId = uid,
                    nome = nome,
                    sintomasDescricao = sintomas
                )
                SupabaseClient.client.postgrest["se_doencas"].upsert(dto)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    suspend fun excluirDoenca(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_doencas"].delete { filter { eq("id", id) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // MEDICAMENTOS
    // ==========================================
    suspend fun obterTodosMedicamentosUsuario(): List<MedicamentoDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_medicamentos"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<MedicamentoDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun obterMedicamentosDaDoenca(doencaId: String): List<MedicamentoDto> = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_medicamentos"]
                .select { filter { eq("doenca_id", doencaId) } }
                .decodeList<MedicamentoDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarMedicamento(
        doencaId: String?,
        nome: String,
        dosagem: String,
        horario: String,
        tarja: String = "BRANCA",
        idExistente: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val medId = idExistente ?: UUID.randomUUID().toString()
            val dto = MedicamentoDto(
                id = medId,
                userId = uid,
                doencaId = doencaId,
                nome = nome,
                dosagem = dosagem,
                horarioAlarme = horario,
                tarja = tarja
            )
            SupabaseClient.client.postgrest["se_medicamentos"].upsert(dto)

            // Busca se já existe alarme vinculado a este medicamento para não duplicar
            val alarmesExistentes = SupabaseClient.client.postgrest["se_alarmes"]
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("medicamento_id", medId)
                    }
                }
                .decodeList<AlarmeDto>()

            if (horario.isNotBlank()) {
                val tituloAlarme = if (dosagem.isNotBlank()) "Medicação: $nome ($dosagem)" else "Medicação: $nome"
                if (alarmesExistentes.isNotEmpty()) {
                    // Atualiza o primeiro alarme existente mantendo o mesmo ID e posição
                    val primeiro = alarmesExistentes.first()
                    SupabaseClient.client.postgrest["se_alarmes"].update({
                        set("titulo", tituloAlarme)
                        set("horario", horario)
                        set("ativo", true)
                    }) {
                        filter { eq("id", primeiro.id) }
                    }
                    // Se havia duplicatas antigas desse mesmo remédio, limpa as extras
                    alarmesExistentes.drop(1).forEach { extra ->
                        SupabaseClient.client.postgrest["se_alarmes"].delete {
                            filter { eq("id", extra.id) }
                        }
                    }
                } else {
                    val alarmeVinculado = AlarmeDto(
                        userId = uid,
                        medicamentoId = medId,
                        titulo = tituloAlarme,
                        horario = horario,
                        ativo = true
                    )
                    SupabaseClient.client.postgrest["se_alarmes"].insert(alarmeVinculado)
                }
            } else {
                // Se o usuário desmarcou o lembrete na edição, remove o alarme vinculado
                SupabaseClient.client.postgrest["se_alarmes"].delete {
                    filter {
                        eq("user_id", uid)
                        eq("medicamento_id", medId)
                    }
                }
            }

            dispararGatilhoDeMissao("Registrar um medicamento")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun excluirMedicamento(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // Remove também os alarmes vinculados ao medicamento excluído
            SupabaseClient.client.postgrest["se_alarmes"].delete {
                filter { eq("medicamento_id", id) }
            }
            SupabaseClient.client.postgrest["se_medicamentos"].delete {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // ALARMES
    // ==========================================
    suspend fun obterAlarmes(): List<AlarmeDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_alarmes"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<AlarmeDto>()
                // Desempate por id garante que alternar o Switch não faça o card pular na lista
                .sortedWith(compareBy({ it.horario }, { it.id }))
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarAlarme(alarme: AlarmeDto): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val dto = alarme.copy(userId = uid)
            SupabaseClient.client.postgrest["se_alarmes"].upsert(dto)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun alternarAlarme(id: String, ativo: Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_alarmes"].update({ set("ativo", ativo) }) {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun excluirAlarme(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_alarmes"].delete { filter { eq("id", id) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // SONO
    // ==========================================
    suspend fun obterRegistrosSono(): List<SonoDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_sono"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<SonoDto>()
                .sortedByDescending { it.data }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarSono(data: String, horas: Double, qualidade: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val dto = SonoDto(userId = uid, data = data, horasDormidas = horas, qualidade = qualidade)
            SupabaseClient.client.postgrest["se_sono"].insert(dto)
            dispararGatilhoDeMissao("Registrar a sua noite de sono", data)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // EXERCÍCIOS
    // ==========================================
    suspend fun obterExercicios(): List<ExercicioDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_exercicios"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<ExercicioDto>()
                .sortedByDescending { it.data }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarExercicio(
        data: String,
        nome: String,
        duracaoMin: Int,
        calorias: Int = 0,
        exercicios: List<String> = emptyList(),
        idExistente: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val dto = ExercicioDto(
                id = idExistente ?: UUID.randomUUID().toString(),
                userId = uid,
                data = data,
                nome = nome,
                duracaoMin = duracaoMin,
                calorias = calorias,
                exercicios = exercicios
            )
            SupabaseClient.client.postgrest["se_exercicios"].upsert(dto)

            if (duracaoMin >= 15) dispararGatilhoDeMissao("15 minutos de caminhada ou exercício", data)
            if (duracaoMin >= 30) dispararGatilhoDeMissao("30 minutos de exercício físico intenso", data)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun excluirExercicio(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            SupabaseClient.client.postgrest["se_exercicios"].delete { filter { eq("id", id) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // GAMIFICAÇÃO, MISSÕES E CONQUISTAS
    // ==========================================
    suspend fun buscarGamificacao(): PerfilGamificacao? = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext null

            val result = SupabaseClient.client.postgrest["se_gamificacao"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<PerfilGamificacao>()

            if (result.isNotEmpty()) {
                val atual = result.first()

                val streakInfo = SupabaseClient.client.postgrest["se_gamificacao"]
                    .select { filter { eq("user_id", uid) } }
                    .decodeSingleOrNull<PerfilStreakDto>()

                val hoje = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val ontem = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
                val ultimaData = streakInfo?.ultimaDataConcluida

                if (atual.streak > 0 && ultimaData != null && ultimaData != hoje && ultimaData != ontem) {
                    SupabaseClient.client.postgrest["se_gamificacao"].update({
                        set<Int>("streak", 0)
                    }) {
                        filter { eq("user_id", uid) }
                    }
                    return@withContext atual.copy(streak = 0)
                }

                atual
            } else {
                SupabaseClient.client.postgrest["se_gamificacao"].insert(
                    NovoPerfilGamificacaoDto(userId = uid)
                )
                PerfilGamificacao(streak = 0, recorde = 0, respiros = 0, dificuldade = "Padrão")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun atualizarDificuldade(novaDificuldade: String) = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext
            SupabaseClient.client.postgrest["se_gamificacao"].update({ set("dificuldade", novaDificuldade) }) {
                filter { eq("user_id", uid) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun buscarMissoesDoDia(data: String): List<MissaoDiaria> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            val listaDto = SupabaseClient.client.postgrest["se_missoes"]
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("data", data)
                    }
                }
                .decodeList<MissaoDiariaLeituraDto>()

            listaDto.map { dto ->
                MissaoDiaria(
                    id = dto.id,
                    data = dto.data,
                    nome = dto.nome,
                    concluida = dto.concluida
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    suspend fun alternarMissao(data: String, nomeMissao: String, concluida: Boolean) = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext
            val missaoExistente = buscarMissoesDoDia(data).find { it.nome == nomeMissao }
            val idNumerico = missaoExistente?.id

            if (idNumerico != null) {
                SupabaseClient.client.postgrest["se_missoes"].update({
                    set("concluida", concluida)
                }) {
                    filter {
                        eq("id", idNumerico)
                        eq("user_id", uid)
                    }
                }
            } else {
                SupabaseClient.client.postgrest["se_missoes"].insert(
                    NovaMissaoDiariaDto(
                        userId = uid,
                        data = data,
                        nome = nomeMissao,
                        concluida = concluida
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun dispararGatilhoDeMissao(
        nomeDaAcao: String,
        data: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    ): Unit = withContext(Dispatchers.IO) {
        try {
            val missoesDoDia = buscarMissoesDoDia(data)
            val jaConcluida = missoesDoDia.any { it.nome == nomeDaAcao && it.concluida }

            if (!jaConcluida) {
                alternarMissao(data, nomeDaAcao, true)
                atualizarProgressoStreak(data, true)
            }

            // Desbloqueia automaticamente a badge correspondente à missão cumprida
            badgeIdParaMissao(nomeDaAcao)?.let { badgeId ->
                desbloquearConquista(badgeId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun buscarConquistasUsuario(): List<ConquistaUsuarioDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_conquistas_usuario"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<ConquistaUsuarioDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun desbloquearConquista(badgeId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val jaPossui = buscarConquistasUsuario().any { it.badgeId == badgeId }
            if (jaPossui) return@withContext false

            val dto = ConquistaUsuarioDto(userId = uid, badgeId = badgeId)
            SupabaseClient.client.postgrest["se_conquistas_usuario"].insert(dto)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun obterStreakAtual(): Int = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext 0
            val resposta = SupabaseClient.client.postgrest["se_gamificacao"]
                .select { filter { eq("user_id", uid) } }
                .decodeSingleOrNull<PerfilStreakDto>() ?: return@withContext 0

            val hoje = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val ontem = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val ultimaData = resposta.ultimaDataConcluida

            // Se a última missão concluída não foi hoje nem ontem, zera a ofensiva
            if (resposta.streak > 0 && ultimaData != null && ultimaData != hoje && ultimaData != ontem) {
                SupabaseClient.client.postgrest["se_gamificacao"].update({
                    set<Int>("streak", 0)
                }) {
                    filter { eq("user_id", uid) }
                }
                return@withContext 0
            }

            resposta.streak
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }


    suspend fun atualizarProgressoStreak(
        dataHoje: String,
        temConcluida: Boolean
    ): Unit = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext

            // Busca o perfil atual
            val perfilAtual = SupabaseClient.client.postgrest["se_gamificacao"]
                .select { filter { eq("user_id", uid) } }
                .decodeSingleOrNull<PerfilStreakDto>() ?: PerfilStreakDto(userId = uid)

            val ontem = LocalDate.parse(dataHoje).minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)

            var novoStreak = perfilAtual.streak
            var novoRecorde = perfilAtual.recordeStreak
            var ultimaData = perfilAtual.ultimaDataConcluida

            if (temConcluida) {
                if (ultimaData != dataHoje) {
                    if (ultimaData == ontem || ultimaData == null) {
                        novoStreak += 1 // Incrementa a ofensiva!
                    } else {
                        novoStreak = 1 // Reinicia se pulou o dia
                    }
                    if (novoStreak > novoRecorde) novoRecorde = novoStreak
                    ultimaData = dataHoje
                }
            } else {
                if (ultimaData == dataHoje) {
                    novoStreak = (novoStreak - 1).coerceAtLeast(0)
                    ultimaData = ontem
                }
            }

            // Salva especificamente os campos no Supabase
            SupabaseClient.client.postgrest["se_gamificacao"].update({
                set("streak", novoStreak)
                set("recorde", novoRecorde)
                set("ultima_data_concluida", ultimaData)
            }) {
                filter { eq("user_id", uid) }
            }

            // Se atingir 7 dias de ofensiva, desbloqueia a missão/conquista épica
            if (novoStreak >= 7) {
                dispararGatilhoDeMissao("Desafio: 7 dias de ofensiva ininterrupta", dataHoje)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



    // ==========================================
    // MEDIDAS CORPORAIS
    // ==========================================
    suspend fun obterMedidas(): List<MedidaRegistroDto> = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext emptyList()
            SupabaseClient.client.postgrest["se_medidas"]
                .select { filter { eq("user_id", uid) } }
                .decodeList<MedidaRegistroDto>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun salvarMedida(nome: String, valor: Float, unidade: String, grupo: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false
            val dataIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

            val dto = MedidaRegistroDto(
                userId = uid, nome = nome, valor = valor, unidade = unidade, grupo = grupo, data = dataIso
            )
            SupabaseClient.client.postgrest["se_medidas"].insert(dto)

            if (nome.equals("Peso", ignoreCase = true)) {
                dispararGatilhoDeMissao("Registrar o seu peso", dataIso)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ==========================================
    // PASSOS DIÁRIOS (Zera à meia-noite)
    // ==========================================
    suspend fun obterPassosDoDia(dataIso: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)): Int = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext 0
            val registros = SupabaseClient.client.postgrest["se_passos_diarios"]
                .select {
                    filter {
                        eq("user_id", uid)
                        eq("data", dataIso)
                    }
                }
                .decodeList<PassosDiarioDto>()

            registros.firstOrNull()?.quantidade ?: 0
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    suspend fun atualizarPassosDoDia(quantidade: Int, dataIso: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)): Boolean = withContext(Dispatchers.IO) {
        try {
            val uid = currentUserId() ?: return@withContext false

            val dto = PassosDiarioDto(
                userId = uid,
                data = dataIso,
                quantidade = quantidade
            )

            SupabaseClient.client.postgrest["se_passos_diarios"].upsert(listOf(dto)) {
                onConflict = "user_id, data"
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}