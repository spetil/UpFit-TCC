package com.example.upfit.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingCriarContaScreen(
    viewModel: OnboardingViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        OnboardingTopBar(title = "Criar uma conta", progress = 4f / 5f, onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Quase pronto! Crie sua conta.", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text(text = "E-mail: ", fontWeight = FontWeight.SemiBold)
            Text(text = viewModel.email, color = Color(0xFF6B6B6B))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ajuste esse texto se o fluxo final não usar login Google (ele veio do print original do Figma)
        Text(
            text = "Usaremos seu e-mail para enviar atualizações importantes da conta e de segurança. " +
                    "Certifique-se de que esse e-mail esteja acessível para receber essas mensagens.",
            color = Color(0xFF6B6B6B)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.Top) {
            Checkbox(
                checked = viewModel.aceitaTermos,
                onCheckedChange = { viewModel.aceitaTermos = it }
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                // Troque "UpFit" pelo nome final do app quando definido
                text = "Concordo com os Termos e Condições e a Política de Privacidade do UpFit.",
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNextClick,
            enabled = viewModel.aceitaTermos,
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
private fun OnboardingCriarContaScreenPreview() {
    OnboardingCriarContaScreen(viewModel = OnboardingViewModel(), onBackClick = {}, onNextClick = {})
}