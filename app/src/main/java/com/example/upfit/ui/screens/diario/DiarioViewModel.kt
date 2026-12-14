package com.example.upfit.ui.screens.diario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upfit.data.model.AlimentoConsumido
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.desafios.Dificuldade
import com.example.upfit.ui.screens.desafios.Missao
import com.example.upfit.ui.screens.desafios.StreakState
import com.example.upfit.ui.screens.desafios.calcularNovoStreak
import com.example.upfit.ui.screens.desafios.conquistasDef
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DiarioViewModel : ViewModel() {

    var alimentosConsumidos by mutableStateOf<List<AlimentoConsumido>>(emptyList())
        private set

    var carregando by mutableStateOf(false)
        private set

    fun carregarDiario(
        data: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    ) {
        viewModelScope.launch {
            carregando = true
            alimentosConsumidos = SupabaseRepository.buscarAlimentosDoDia(data)
            carregando = false
        }
    }

    // ---------- Alarmes / medicação ----------
    var alarmes by mutableStateOf<List<Alarme>>(emptyList())
        private set
    var medicamentos by mutableStateOf<List<Medicamento>>(emptyList())
        private set

    fun salvarAlarme(alarme: Alarme) {
        alarmes = if (alarmes.any { it.id == alarme.id }) {
            alarmes.map { if (it.id == alarme.id) alarme else it }
        } else alarmes + alarme

    }

    fun alternarAlarme(id: String) {
        alarmes = alarmes.map { if (it.id == id) it.copy(ativo = !it.ativo) else it }
    }

    fun excluirAlarme(id: String) {
        alarmes = alarmes.filterNot { it.id == id && it.medicamentoId == null }
    }

    fun salvarMedicamento(med: Medicamento) {
        medicamentos = if (medicamentos.any { it.id == med.id }) {
            medicamentos.map { if (it.id == med.id) med else it }
        } else medicamentos + med
        sincronizarAlarme(med)
    }

    fun excluirMedicamento(id: String) {
        medicamentos = medicamentos.filterNot { it.id == id }
        alarmes = alarmes.filterNot { it.medicamentoId == id }
    }

    fun concluirTratamento(id: String) {
        medicamentos = medicamentos.map { if (it.id == id) it.copy(concluido = true) else it }
        alarmes = alarmes.filterNot { it.medicamentoId == id }
    }

    /** Mantém o alarme ligado ao medicamento em dia com o lembrete configurado nele. */
    private fun sincronizarAlarme(med: Medicamento) {
        val anterior = alarmes.firstOrNull { it.medicamentoId == med.id }
        val semAlarme = alarmes.filterNot { it.medicamentoId == med.id }
        val horario = med.horarioLembrete
        alarmes = if (horario != null && !med.concluido) {
            semAlarme + Alarme(
                id = anterior?.id ?: novoId(),
                titulo = "Medicação: ${med.nome}",
                horario = horario,
                dias = med.diasLembrete,
                ativo = anterior?.ativo ?: true,
                medicamentoId = med.id
            )
        } else semAlarme
    }

    // ---------- Sono / exercícios ----------
    var registrosSono by mutableStateOf<List<RegistroSono>>(emptyList())
        private set
    var treinos by mutableStateOf<List<Treino>>(emptyList())
        private set

    fun adicionarSono(registro: RegistroSono) {
        registrosSono = registrosSono + registro

        viewModelScope.launch {
            SupabaseRepository.dispararGatilhoDeMissao("Registrar a sua noite de sono")
        }

    }

    fun salvarTreino(treino: Treino) {
        treinos = if (treinos.any { it.id == treino.id }) {
            treinos.map { if (it.id == treino.id) treino else it }
        } else treinos + treino

        viewModelScope.launch {
            val minutos = treino.duracaoMin

            if (minutos >= 15) {
                SupabaseRepository.dispararGatilhoDeMissao("15 minutos de caminhada ou exercício")
            }
            if (minutos >= 30) {
                SupabaseRepository.dispararGatilhoDeMissao("30 minutos de exercício físico intenso")
            }
        }
    }

    fun excluirTreino(id: String) {
        treinos = treinos.filterNot { it.id == id }
    }

    // ---------- Desafios: missões, conquistas, sequência ----------
    var missoesConcluidas by mutableStateOf<List<MissaoConcluida>>(emptyList())
        private set
    var conquistas by mutableStateOf<List<ConquistaObtida>>(emptyList())
        private set

    var streak by mutableStateOf(StreakState(atual = 12, recorde = 21, respirosDisponiveis = 1))
        private set

    var dificuldade by mutableStateOf(Dificuldade.PADRAO)

    var diasSimulados by mutableStateOf(0)
        private set

    val hojeDesafios: LocalDate get() = LocalDate.now().plusDays(diasSimulados.toLong())
    val diaDoCiclo: Int get() = (((hojeDesafios.toEpochDay() % 7) + 7) % 7).toInt() + 1

    fun missaoConcluidaHoje(missaoId: String): Boolean =
        missoesConcluidas.any { it.data == hojeDesafios && it.missaoId == missaoId }

    fun concluirMissao(missao: Missao, missoesDoDia: List<Missao>) {
        if (missaoConcluidaHoje(missao.id)) return

        missoesConcluidas = missoesConcluidas + MissaoConcluida(
            id = novoId(),
            missaoId = missao.id,
            titulo = missao.titulo,
            xp = missao.xp,
            dificuldade = dificuldade,
            data = hojeDesafios,
            destaque = missao.destaque
        )

        desbloquear("primeira_missao")
        if (missoesDoDia.all { missaoConcluidaHoje(it.id) }) desbloquear("dia_completo")
        if (missao.destaque) desbloquear("desafio_semanal")
        if (dificuldade == Dificuldade.INTENSO) desbloquear("modo_intenso")

        val xpTotal = missoesConcluidas.sumOf { it.xp }
        if (xpTotal >= 100) desbloquear("xp_100")
        if (xpTotal >= 500) desbloquear("xp_500")
    }

    fun fecharDia(missoesDoDia: List<Missao>) {
        val todasConcluidas = missoesDoDia.isNotEmpty() && missoesDoDia.all { missaoConcluidaHoje(it.id) }

        val novo = calcularNovoStreak(streak, todasConcluidas)
        streak = novo

        if (todasConcluidas) {
            if (novo.atual >= 3) desbloquear("sequencia_3")
            if (novo.atual >= 7) desbloquear("sequencia_7")
            if (novo.atual >= 14) desbloquear("sequencia_14")
        }
        if (novo.protegidoOntem) desbloquear("escudo_ativado")

        diasSimulados += 1
    }

    private fun desbloquear(id: String) {
        if (conquistas.any { it.id == id }) return
        val def = conquistasDef.firstOrNull { it.id == id } ?: return
        conquistas = conquistas + ConquistaObtida(
            id = def.id,
            nome = def.nome,
            descricao = def.descricao,
            data = hojeDesafios
        )
    }
}