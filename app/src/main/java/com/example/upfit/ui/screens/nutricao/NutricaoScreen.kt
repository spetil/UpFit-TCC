package com.example.upfit.ui.screens.nutricao

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val TextGray = Color(0xFF6B6B6B)
private val CardBg = Color.White
private val BluePrimary = Color(0xFF1966FF)

data class RefeicaoShare(val nome: String, val percentual: Int, val calorias: Int, val color: Color)
data class AlimentoCalorico(val nome: String, val valor: String, val bloqueado: Boolean = false)

data class NutricaoUiState(
    val diaRefeicoes: List<RefeicaoShare> = emptyList(),
    val totalCaloriasDia: Int = 0,
    val metaDia: Int = 0,
    val alimentosMaisCaloricosDia: List<AlimentoCalorico> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutricaoScreen(
    uiState: NutricaoUiState = NutricaoUiState(),
    onBackClick: () -> Unit = {},
    onMetaChange: (Int) -> Unit = {},
    onDateChange: (LocalDate) -> Unit = {} // NOVO: Informa o ViewModel que o dia mudou
) {
    var dataSelecionada by remember { mutableStateOf(LocalDate.now()) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // TopBar limpa (sem botão de engrenagem)
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp)) {
            IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
            }
            Text(text = "Nutrição", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Seletor de Data com Calendário
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                dataSelecionada = dataSelecionada.minusDays(1)
                onDateChange(dataSelecionada)
            }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Dia anterior")
            }

            val textoData = if (dataSelecionada == LocalDate.now()) {
                "Hoje"
            } else {
                dataSelecionada.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            }

            // Clicar nesta secção abre o calendário
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { mostrarDatePicker = true }.padding(8.dp)
            ) {
                Icon(Icons.Default.CalendarToday, contentDescription = "Calendário", modifier = Modifier.size(18.dp), tint = TextGray)
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Visualização diária", style = MaterialTheme.typography.bodySmall, color = TextGray)
                    Text(text = textoData, fontWeight = FontWeight.SemiBold)
                }
            }

            IconButton(onClick = {
                dataSelecionada = dataSelecionada.plusDays(1)
                onDateChange(dataSelecionada)
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Próximo dia")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Conteúdo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            CaloriasDiaContent(
                uiState = uiState,
                onMetaEditada = onMetaChange
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal do Calendário
    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dataSelecionada = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        onDateChange(dataSelecionada)
                    }
                    mostrarDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun CaloriasDiaContent(
    uiState: NutricaoUiState,
    onMetaEditada: (Int) -> Unit
) {
    var mostrarDialogMeta by remember { mutableStateOf(false) }
    var valorInputMeta by remember { mutableStateOf("") }

    Spacer(modifier = Modifier.height(8.dp))

    PieChartWithLegend(
        fatias = uiState.diaRefeicoes,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Total Consumido", color = TextGray)
        Text(text = "${uiState.totalCaloriasDia} kcal", fontWeight = FontWeight.SemiBold)
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Novo layout da Meta com Botão "Editar Meta" explícito
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Meta Diária", color = TextGray)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "${uiState.metaDia} kcal", fontWeight = FontWeight.SemiBold, color = BluePrimary)
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedButton(
                onClick = {
                    valorInputMeta = uiState.metaDia.toString()
                    mostrarDialogMeta = true
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Editar meta", fontSize = 12.sp)
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Se houver alimentos consumidos, exibe o Card
    if (uiState.alimentosMaisCaloricosDia.isNotEmpty()) {
        AlimentosCaloricosCard(titulo = "Top Alimentos (Hoje)", itens = uiState.alimentosMaisCaloricosDia)
    }

    if (mostrarDialogMeta) {
        AlertDialog(
            onDismissRequest = { mostrarDialogMeta = false },
            title = { Text("Editar Meta de Calorias") },
            text = {
                OutlinedTextField(
                    value = valorInputMeta,
                    onValueChange = { input -> if (input.all { it.isDigit() }) valorInputMeta = input },
                    label = { Text("Nova Meta (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val novaMetaInt = valorInputMeta.toIntOrNull() ?: uiState.metaDia
                        onMetaEditada(novaMetaInt)
                        mostrarDialogMeta = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogMeta = false }) { Text("Cancelar", color = TextGray) }
            }
        )
    }
}

@Composable
private fun AlimentosCaloricosCard(titulo: String, itens: List<AlimentoCalorico>) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = titulo, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            itens.forEach { item ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = item.nome)
                    Text(text = item.valor)
                }
            }
        }
    }
}

@Composable
private fun PieChartWithLegend(fatias: List<RefeicaoShare>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(180.dp)) {
            if (fatias.isEmpty() || fatias.sumOf { it.calorias } == 0) {
                // Desenha um círculo cinza se não houver calorias
                drawArc(color = Color(0xFFE0E0E0), startAngle = 0f, sweepAngle = 360f, useCenter = true)
            } else {
                var startAngle = -90f
                val total = fatias.sumOf { it.percentual }.coerceAtLeast(1)

                fatias.forEach { fatia ->
                    val sweep = 360f * fatia.percentual / total
                    drawArc(color = fatia.color, startAngle = startAngle, sweepAngle = sweep, useCenter = true)
                    startAngle += sweep
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (fatias.isEmpty()) {
            Text(text = "Nenhum alimento registado hoje.", color = TextGray, style = MaterialTheme.typography.bodyMedium)
        } else {
            val linhas = fatias.chunked(2)
            linhas.forEach { linha ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    linha.forEach { fatia ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(modifier = Modifier.size(10.dp).background(fatia.color, shape = RoundedCornerShape(2.dp)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(text = fatia.nome, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(text = "${fatia.percentual}% · ${fatia.calorias} cal", style = MaterialTheme.typography.bodySmall, color = TextGray)
                            }
                        }
                    }
                    if (linha.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun NutricaoScreenPreview() {
    NutricaoScreen()
}