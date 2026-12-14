package com.example.upfit.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingPerfilScreen(
    viewModel: OnboardingViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val canSubmit = viewModel.nome.isNotBlank() &&
            viewModel.idade.isNotBlank() &&
            viewModel.altura.isNotBlank() &&
            viewModel.peso.isNotBlank() &&
            viewModel.pesoAlvo.isNotBlank() &&
            viewModel.sexo != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        OnboardingTopBar(title = "Bem Vindo", progress = 1f / 5f, onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Fale um pouco sobre você",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = viewModel.nome,
                onValueChange = { viewModel.nome = it },
                label = { Text("Nome preferido") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.idade,
                onValueChange = { viewModel.idade = it.filter { c -> c.isDigit() } },
                label = { Text("Idade") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = viewModel.altura,
                    onValueChange = { viewModel.altura = it.filter { c -> c.isDigit() } },
                    label = { Text("Altura (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.peso,
                    onValueChange = { viewModel.peso = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.pesoAlvo,
                onValueChange = { viewModel.pesoAlvo = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Meta de peso (kg)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Sexo biológico", fontWeight = FontWeight.SemiBold)
            Text(
                text = "Usamos essa informação para calcular suas necessidades calóricas.",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            Sexo.entries.forEach { opcao ->
                RadioOptionRow(
                    label = opcao.label,
                    selected = viewModel.sexo == opcao,
                    onClick = { viewModel.sexo = opcao },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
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
private fun OnboardingPerfilScreenPreview() {
    OnboardingPerfilScreen(viewModel = OnboardingViewModel(), onBackClick = {}, onNextClick = {})
}