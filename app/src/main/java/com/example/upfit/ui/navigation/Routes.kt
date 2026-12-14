package com.example.upfit.ui.navigation

/**
 * Rotas centralizadas de navegação. Manter tudo aqui evita strings soltas
 * espalhadas pelas telas (fonte comum de bug de digitação em NavHost).
 */
sealed class Routes(val route: String) {
    data object Welcome : Routes("welcome")
    data object Login : Routes("login")
    data object Cadastro : Routes("cadastro")
    data object ForgotPassword : Routes("forgot_password")

    // Onboarding (RF13) - 5 etapas, todas compartilhando o mesmo OnboardingViewModel
    data object OnboardingPerfil : Routes("onboarding/perfil")
    data object OnboardingObjetivos : Routes("onboarding/objetivos")
    data object OnboardingMetaSemanal : Routes("onboarding/meta_semanal")
    data object OnboardingCriarConta : Routes("onboarding/criar_conta")
    data object OnboardingContaCriada : Routes("onboarding/conta_criada")

    // Pós-login / pós-onboarding - as 4 abas principais + Perfil (acessado via Mais)
    data object Home : Routes("home")
    data object Metas : Routes("metas")
    data object Diario : Routes("diario")
    data object Mais : Routes("mais")
    data object Perfil : Routes("perfil")
    data object BuscaAlimento : Routes("busca_alimento")
    data object Nutricao : Routes("nutricao")
    data object Medidas : Routes("medidas")
    data object MedidaDetalhe : Routes("medida_detalhe")
    data object Desafios : Routes("desafios")
    data object Alarmes : Routes("alarmes")
    data object Medicacao : Routes("medicacao")
    data object MedicacaoForm : Routes("medicacao_form")
    data object Sono : Routes("sono")
    data object Exercicios : Routes("exercicios")
    data object MissoesConcluidas : Routes("missoes_concluidas")
    data object Conquistas : Routes("conquistas")
    data object Doencas : Routes("doencas")
}