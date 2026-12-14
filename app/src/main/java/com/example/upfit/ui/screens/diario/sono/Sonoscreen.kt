package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.*
import com.example.upfit.ui.data.repository.SonoDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SonoScreen(onBackClick: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var dayOffset by remember { mutableStateOf(0) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var registros by remember { mutableStateOf<List<SonoDto>>(emptyList()) }

    val dataSelecionada = LocalDate.now().plusDays(dayOffset.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    val carregarSono = {
        scope.launch {
            registros = SupabaseRepository.obterRegistrosSono().filter { it.data == dataSelecionada }
        }
    }

    LaunchedEffect(dayOffset) { carregarSono() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        ScreenHeader(titulo = "Sono", onBack = onBackClick) {
            BotaoAdicionar(onClick = { mostrarDialogo = true }, descricao = "Novo registro")
            Spacer(modifier = Modifier.width(8.dp))
        }

        DateNavigator(dayOffset = dayOffset, onDayOffsetChange = { dayOffset = it })
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (registros.isEmpty()) {
                item {
                    Text(
                        "Nenhum registro de sono neste dia.\nToque em + para adicionar.",
                        color = TextoCinza,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    )
                }
            } else {
                val totalHoras = (registros.sumOf { it.horasDormidas } * 10.0).roundToInt() / 10.0
                item {
                    Text(
                        text = "Total do dia: ${String.format(Locale.getDefault(), "%.1f", totalHoras)}h",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(registros, key = { it.id }) { registro ->
                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Bedtime,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Noite de sono", fontWeight = FontWeight.Bold)
                                Text(
                                    "Qualidade: ${registro.qualidade}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoCinza
                                )
                            }
                            Text(
                                "${String.format(Locale.getDefault(), "%.1f", registro.horasDormidas)}h",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        var inicio by remember { mutableStateOf(LocalTime.of(22, 0)) }
        var acordou by remember { mutableStateOf(LocalTime.of(6, 0)) }
        var relogioAberto by remember { mutableStateOf<String?>(null) }
        var salvando by remember { mutableStateOf(false) }

        // Arredondamento matemático independente do idioma (evita NumberFormatException em pt-BR)
        val duracaoMin = java.time.Duration.between(inicio, acordou).toMinutes().let { if (it < 0) it + 1440 else it }
        val horas = ((duracaoMin / 60.0) * 10.0).roundToInt() / 10.0
        val qualidade = if (horas in 7.0..9.0) "Boa" else if (horas in 6.0..10.0) "Regular" else "Péssima"

        DialogoPadrao(
            titulo = "Novo registro de sono",
            onDismiss = { if (!salvando) mostrarDialogo = false },
            confirmarHabilitado = inicio != acordou && !salvando,
            onConfirmar = {
                salvando = true
                scope.launch {
                    SupabaseRepository.salvarSono(dataSelecionada, horas, qualidade)
                    salvando = false
                    mostrarDialogo = false
                    carregarSono()
                }
            }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { relogioAberto = "inicio" }, modifier = Modifier.weight(1f)) {
                    Text("Dormiu ${inicio.format(DateTimeFormatter.ofPattern("HH:mm"))}")
                }
                OutlinedButton(onClick = { relogioAberto = "acordou" }, modifier = Modifier.weight(1f)) {
                    Text("Acordou ${acordou.format(DateTimeFormatter.ofPattern("HH:mm"))}")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Calculado: ${String.format(Locale.getDefault(), "%.1f", horas)} horas ($qualidade)",
                fontWeight = FontWeight.Bold
            )
        }

        relogioAberto?.let { qual ->
            TimePickerDialogSimples(
                horaInicial = if (qual == "inicio") inicio else acordou,
                titulo = "Horário",
                onConfirmar = {
                    if (qual == "inicio") inicio = it else acordou = it
                    relogioAberto = null
                },
                onDismiss = { relogioAberto = null }
            )
        }
    }
}