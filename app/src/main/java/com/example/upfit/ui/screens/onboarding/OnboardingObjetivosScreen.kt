package com.example.upfit.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingObjetivosScreen(
    viewModel: OnboardingViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val canSubmit = viewModel.objetivosSelecionados.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        OnboardingTopBar(title = "Objetivos", progress = 2f / 5f, onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Vamos começar a falar sobre seus objetivos.",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Selecione até 3 metas que são importantes para você.",
                color = Color(0xFF6B6B6B)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // TODO: você mesmo pode completar objetivosDisponiveis (em OnboardingViewModel.kt)
            // com o restante das opções do Figma - essa lista já funciona com qualquer tamanho.
            objetivosDisponiveis.forEach { opcao ->
                CheckboxOptionRow(
                    label = opcao.label,
                    checked = opcao.id in viewModel.objetivosSelecionados,
                    onClick = { viewModel.toggleObjetivo(opcao.id) },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }

        Button(
            onClick = onNextClick,
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Próximo", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun OnboardingObjetivosScreenPreview() {
    OnboardingObjetivosScreen(viewModel = OnboardingViewModel(), onBackClick = {}, onNextClick = {})
}