package com.example.upfit.ui.screens.desafios

import androidx.annotation.DrawableRes
import com.example.upfit.R
import java.util.Random

enum class Dificuldade(val label: String, val multiplicadorXp: Float) {
    LEVE("Leve", 0.7f),
    PADRAO("Padrão", 1f),
    INTENSO("Intenso", 1.4f)
}

data class Missao(
    val id: String,
    val titulo: String,
    val xp: Int,
    val concluida: Boolean = false,
    val destaque: Boolean = false
)

data class StreakState(
    val atual: Int,
    val recorde: Int,
    val respirosDisponiveis: Int,
    val protegidoOntem: Boolean = false
)

private val missoesFaceis = listOf(
    "Registrar 1 refeição" to 10,
    "Registrar um medicamento" to 10,
    "Registrar o seu peso" to 10
)

private val missoesMedias = listOf(
    "Registrar duas refeições do dia" to 20,
    "15 minutos de caminhada ou exercício" to 20,
    "Registrar a sua noite de sono" to 20
)

private val missoesDificeis = listOf(
    "Registrar todas as refeições do dia" to 30,
    "Manter-se dentro da meta calórica" to 30,
    "30 minutos de exercício físico intenso" to 30
)

private val missoesEpicas = listOf(
    "Desafio: 7 dias de ofensiva ininterrupta" to 100,
    "Desafio: 7 dias de registos perfeitos" to 100
)

fun gerarMissoesDoDia(dificuldade: Dificuldade, diaDoCiclo: Int, dataIso: String): List<Missao> {
    val random = Random(dataIso.hashCode().toLong())

    val faceisEmbaralhadas = missoesFaceis.shuffled(random)
    val mediasEmbaralhadas = missoesMedias.shuffled(random)
    val dificeisEmbaralhadas = missoesDificeis.shuffled(random)
    val epicasEmbaralhadas = missoesEpicas.shuffled(random)

    val missoesSorteadas = mutableListOf<Pair<String, Int>>()

    when (diaDoCiclo) {
        1, 2 -> {
            missoesSorteadas.add(faceisEmbaralhadas[0])
            missoesSorteadas.add(faceisEmbaralhadas[1])
        }
        3, 4 -> {
            missoesSorteadas.add(mediasEmbaralhadas[0])
            missoesSorteadas.add(faceisEmbaralhadas[0])
        }
        5 -> {
            missoesSorteadas.add(dificeisEmbaralhadas[0])
            missoesSorteadas.add(mediasEmbaralhadas[0])
        }
        6 -> {
            missoesSorteadas.add(faceisEmbaralhadas[0])
        }
        else -> {
            missoesSorteadas.add(epicasEmbaralhadas[0])
        }
    }

    return missoesSorteadas.mapIndexed { index, (titulo, xp) ->
        Missao(
            id = "$dataIso-$index",
            titulo = titulo,
            xp = (xp * dificuldade.multiplicadorXp).toInt(),
            destaque = diaDoCiclo == 7
        )
    }
}

fun calcularNovoStreak(atual: StreakState, todasMissoesConcluidas: Boolean): StreakState {
    return when {
        todasMissoesConcluidas -> {
            val novaAtual = atual.atual + 1
            val ganhouRespiro = (novaAtual % 3 == 0)
            val novosRespiros = if (ganhouRespiro && atual.respirosDisponiveis < 2) {
                atual.respirosDisponiveis + 1
            } else {
                atual.respirosDisponiveis
            }

            atual.copy(
                atual = novaAtual,
                recorde = maxOf(atual.recorde, novaAtual),
                respirosDisponiveis = novosRespiros,
                protegidoOntem = false
            )
        }
        atual.respirosDisponiveis > 0 -> atual.copy(
            respirosDisponiveis = atual.respirosDisponiveis - 1,
            protegidoOntem = true
        )
        else -> atual.copy(
            atual = atual.atual / 2,
            protegidoOntem = false
        )
    }
}

data class ConquistaDef(
    val id: String,
    val nome: String,
    val descricao: String,
    @DrawableRes val iconRes: Int
)

val conquistasDef = listOf(
    // Fáceis
    ConquistaDef(
        id = "facil_refeicao",
        nome = "Primeira Refeição",
        descricao = "Registrou 1 refeição no dia.",
        iconRes = R.drawable.facil_refeicao
    ),
    ConquistaDef(
        id = "facil_medicamento",
        nome = "Medicação em Dia",
        descricao = "Registrou um medicamento.",
        iconRes = R.drawable.facil_medicamento
    ),
    ConquistaDef(
        id = "facil_peso",
        nome = "Peso Registrado",
        descricao = "Registrou o seu peso.",
        iconRes = R.drawable.facil_peso
    ),

    // Médias
    ConquistaDef(
        id = "media_duas_refeicoes",
        nome = "Duas Refeições",
        descricao = "Registrou duas refeições do dia.",
        iconRes = R.drawable.media_duas_refeicoes
    ),
    ConquistaDef(
        id = "media_caminhada",
        nome = "Corpo Ativo",
        descricao = "Completou 15 minutos de caminhada ou exercício.",
        iconRes = R.drawable.media_caminhada
    ),
    ConquistaDef(
        id = "media_sono",
        nome = "Noite de Sono",
        descricao = "Registrou a sua noite de sono.",
        iconRes = R.drawable.media_sono
    ),

    // Difíceis
    ConquistaDef(
        id = "dificil_todas_refeicoes",
        nome = "Cardápio Completo",
        descricao = "Registrou todas as refeições do dia.",
        iconRes = R.drawable.dificil_todas_refeicoes
    ),
    ConquistaDef(
        id = "dificil_meta_calorica",
        nome = "Na Meta Calórica",
        descricao = "Manteve-se dentro da meta calórica.",
        iconRes = R.drawable.dificil_meta_calorica
    ),
    ConquistaDef(
        id = "dificil_exercicio_intenso",
        nome = "Treino Intenso",
        descricao = "Completou 30 minutos de exercício físico intenso.",
        iconRes = R.drawable.dificil_exercicio_intenso
    ),

    // Épicas
    ConquistaDef(
        id = "epica_ofensiva_7",
        nome = "Ofensiva de 7 Dias",
        descricao = "Manteve 7 dias de ofensiva ininterrupta.",
        iconRes = R.drawable.epica_ofensiva_7
    ),
    ConquistaDef(
        id = "epica_registros_perfeitos_7",
        nome = "Semana Perfeita",
        descricao = "Completou 7 dias de registos perfeitos.",
        iconRes = R.drawable.epica_registros_perfeitos_7
    )
)

/**
 * Converte o título exato da missão no ID da badge correspondente.
 */
fun badgeIdParaMissao(tituloMissao: String): String? = when (tituloMissao) {
    "Registrar 1 refeição" -> "facil_refeicao"
    "Registrar um medicamento" -> "facil_medicamento"
    "Registrar o seu peso" -> "facil_peso"
    "Registrar duas refeições do dia" -> "media_duas_refeicoes"
    "15 minutos de caminhada ou exercício" -> "media_caminhada"
    "Registrar a sua noite de sono" -> "media_sono"
    "Registrar todas as refeições do dia" -> "dificil_todas_refeicoes"
    "Manter-se dentro da meta calórica" -> "dificil_meta_calorica"
    "30 minutos de exercício físico intenso" -> "dificil_exercicio_intenso"
    "Desafio: 7 dias de ofensiva ininterrupta" -> "epica_ofensiva_7"
    "Desafio: 7 dias de registos perfeitos" -> "epica_registros_perfeitos_7"
    else -> null
}