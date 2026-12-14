package com.example.upfit.ui.screens.welcome

import androidx.annotation.DrawableRes
import com.example.upfit.R

/**
 * Representa um slide do carrossel de boas-vindas (tela "Inicio" do Figma).
 * Ajuste os textos e trocando os drawables conforme a identidade final do app.
 */
data class OnboardingPage(
    @DrawableRes val imageRes: Int,
    val caption: String
)

val onboardingPages = listOf(
    OnboardingPage(
        imageRes = R.drawable.welcom1,
        caption = "Crie o hábito de comer com atenção plena!"
    ),
    OnboardingPage(
        imageRes = R.drawable.welcom2,
        caption = "Acompanhe suas metas e mantenha sua consistência diária." // ajuste conforme o texto real do Figma
    ),
    OnboardingPage(
        imageRes = R.drawable.welcom3,
        caption = "Acompanhe sua alimentação com dados nutricionais confiáveis." // ajuste conforme o texto real do Figma
    )
)