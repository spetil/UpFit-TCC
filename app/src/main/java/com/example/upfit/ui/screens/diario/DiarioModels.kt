package com.example.upfit.ui.screens.diario

import androidx.compose.ui.graphics.Color
import com.example.upfit.ui.screens.desafios.Dificuldade
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

val formatoHora: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
val formatoDataCompleta: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
val todosOsDias: Set<DayOfWeek> = DayOfWeek.values().toSet()

fun novoId(): String = UUID.randomUUID().toString()

fun DayOfWeek.abrev(): String = when (this) {
    DayOfWeek.MONDAY -> "Seg"
    DayOfWeek.TUESDAY -> "Ter"
    DayOfWeek.WEDNESDAY -> "Qua"
    DayOfWeek.THURSDAY -> "Qui"
    DayOfWeek.FRIDAY -> "Sex"
    DayOfWeek.SATURDAY -> "Sáb"
    DayOfWeek.SUNDAY -> "Dom"
}

fun DayOfWeek.inicial(): String = when (this) {
    DayOfWeek.MONDAY -> "S"
    DayOfWeek.TUESDAY -> "T"
    DayOfWeek.WEDNESDAY -> "Q"
    DayOfWeek.THURSDAY -> "Q"
    DayOfWeek.FRIDAY -> "S"
    DayOfWeek.SATURDAY -> "S"
    DayOfWeek.SUNDAY -> "D"
}

fun descreverDias(dias: Set<DayOfWeek>): String =
    if (dias.size == 7) "Todos os dias"
    else DayOfWeek.values().filter { it in dias }.joinToString(", ") { it.abrev() }

fun formatarDuracao(minutos: Int): String = String.format("%dh %02dmin", minutos / 60, minutos % 60)

// ---------- Alarmes e medicação ----------

data class Alarme(
    val id: String,
    val titulo: String,
    val horario: LocalTime,
    val dias: Set<DayOfWeek> = todosOsDias,
    val ativo: Boolean = true,
    val medicamentoId: String? = null // preenchido quando o alarme veio de um medicamento
)

enum class Tarja(val label: String, val cor: Color) {
    BRANCA("Branca", Color(0xFFFFFFFF)),
    VERMELHA("Vermelha", Color(0xFFE53935)),
    PRETA("Preta", Color(0xFF212121)),
    AMARELA("Amarela", Color(0xFFFFD600))
}

data class Medicamento(
    val id: String,
    val nome: String,
    val fotoPath: String? = null,
    val tarja: Tarja = Tarja.BRANCA,
    val horarioLembrete: LocalTime? = null,
    val diasLembrete: Set<DayOfWeek> = todosOsDias,
    val concluido: Boolean = false
)

// ---------- Sono ----------

enum class QualidadeSono(val label: String, val cor: Color) {
    BOA("Boa noite de sono", Color(0xFF2E7D5B)),
    REGULAR("Sono regular", Color(0xFFF59E0B)),
    PESSIMA("Péssima noite de sono", Color(0xFFE53935))
}

/** Duração em minutos; se acordou "antes" de dormir no relógio, atravessou a meia-noite. */
fun duracaoEntre(inicio: LocalTime, fim: LocalTime): Int {
    val diff = Duration.between(inicio, fim).toMinutes().toInt()
    return if (diff <= 0) diff + 24 * 60 else diff
}

/**
 * Boa: 7 a 9 h. Regular: 6 a 7 h ou 9 a 10 h. Péssima: menos de 6 h ou mais de 10 h.
 */
fun qualidadeDoSono(minutos: Int): QualidadeSono = when {
    minutos in 420..540 -> QualidadeSono.BOA
    minutos in 360..419 || minutos in 541..600 -> QualidadeSono.REGULAR
    else -> QualidadeSono.PESSIMA
}

data class RegistroSono(
    val id: String,
    val data: LocalDate,
    val nome: String,
    val inicio: LocalTime,
    val acordou: LocalTime
) {
    val duracaoMin: Int get() = duracaoEntre(inicio, acordou)
    val qualidade: QualidadeSono get() = qualidadeDoSono(duracaoMin)
}

// ---------- Exercícios ----------

data class Treino(
    val id: String,
    val nome: String,
    val exercicios: List<String>,
    val data: LocalDate,
    val duracaoMin: Int
)

// ---------- Missões e conquistas (vindas dos Desafios) ----------

data class MissaoConcluida(
    val id: String,
    val missaoId: String,
    val titulo: String,
    val xp: Int,
    val dificuldade: Dificuldade,
    val data: LocalDate,
    val destaque: Boolean
)

data class ConquistaObtida(
    val id: String,
    val nome: String,
    val descricao: String,
    val data: LocalDate
)