package com.example.upfit.ui.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class Sexo(val label: String) {
    MASCULINO("Masculino"),
    FEMININO("Feminino"),
    OUTRO("Outro")
}

data class ObjetivoOption(val id: String, val label: String)

// TODO: complete com o restante das opções do Figma (ex: "Manter peso", "Planejar refeições"...)
val objetivosDisponiveis = listOf(
    ObjetivoOption("perder_peso", "Perder peso"),
    ObjetivoOption("ganhar_massa", "Ganhar massa magra"),
    ObjetivoOption("controlar_alimentacao", "Controlar a alimentação"),
    ObjetivoOption("ganhar_peso", "Ganhar peso")
)

data class MetaSemanalOption(val kg: Double, val label: String, val recomendado: Boolean = false)

val metasSemanais = listOf(
    MetaSemanalOption(0.25, "Perder 0,25 kg por semana", recomendado = true),
    MetaSemanalOption(0.5, "Perder 0,5 kg por semana"),
    MetaSemanalOption(0.75, "Perder 0,75 kg por semana"),
    MetaSemanalOption(1.0, "Perder 1 kg por semana")
)

/**
 * Estado compartilhado por todas as telas do onboarding (RF13).
 * Instanciado uma única vez em AppNavHost e passado adiante -
 * assim nada se perde ao navegar entre as 5 etapas.
 */
class OnboardingViewModel : ViewModel() {

    // Vindo da tela de Cadastro
    var email by mutableStateOf("")
    var senha by mutableStateOf("")

    // Tela "Perfil" (Bem-vindo consolidado)
    var nome by mutableStateOf("")
    var idade by mutableStateOf("")
    var altura by mutableStateOf("")
    var peso by mutableStateOf("")
    var pesoAlvo by mutableStateOf("")
    var sexo by mutableStateOf<Sexo?>(null)

    // Tela "Objetivos" (até 3, igual ao protótipo)
    var objetivosSelecionados by mutableStateOf<Set<String>>(emptySet())

    // Tela "Meta semanal"
    var metaSemanalKg by mutableStateOf<Double?>(null)

    // Tela "Criar conta"
    var aceitaTermos by mutableStateOf(false)

    // Tela "Conta criada"
    var aceitaLembretes by mutableStateOf(true)

    fun toggleObjetivo(id: String) {
        objetivosSelecionados = if (id in objetivosSelecionados) {
            objetivosSelecionados - id
        } else {
            if (objetivosSelecionados.size >= 3) return // máx 3, igual à Tela_objetivos do Figma
            objetivosSelecionados + id
        }
    }
}