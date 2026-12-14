package com.example.upfit.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingMetaSemanalScreen(
    viewModel: OnboardingViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val canSubmit = viewModel.metaSemanalKg != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        OnboardingTopBar(title = "Objetivos semanais", progress = 3f / 5f, onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Qual é a sua meta semanal?", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Escolha uma opção.")

        Spacer(modifier = Modifier.height(20.dp))

        metasSemanais.forEach { opcao ->
            RadioOptionRow(
                label = opcao.label,
                subLabel = if (opcao.recomendado) "Recomendado" else null,
                selected = viewModel.metaSemanalKg == opcao.kg,
                onClick = { viewModel.metaSemanalKg = opcao.kg },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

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
private fun OnboardingMetaSemanalScreenPreview() {
    OnboardingMetaSemanalScreen(viewModel = OnboardingViewModel(), onBackClick = {}, onNextClick = {})
}