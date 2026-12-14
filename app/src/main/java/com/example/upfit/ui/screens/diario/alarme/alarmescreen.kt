package com.example.upfit.ui.screens.diario.alarme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.BotaoAdicionar
import com.example.upfit.ui.components.DialogoPadrao
import com.example.upfit.ui.components.ScreenHeader
import com.example.upfit.ui.screens.diario.SeletorDiasSemana
import com.example.upfit.ui.components.TextoCinza
import com.example.upfit.ui.components.TimePickerDialogSimples
import com.example.upfit.ui.components.VermelhoAlerta
import com.example.upfit.ui.data.repository.AlarmeDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun AlarmesScreen(onBackClick: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var alarmes by remember { mutableStateOf<List<AlarmeDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var criando by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<AlarmeDto?>(null) }
    var excluindo by remember { mutableStateOf<AlarmeDto?>(null) }

    val carregarAlarmes = {
        scope.launch {
            isLoading = true
            alarmes = SupabaseRepository.obterAlarmes()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarAlarmes() }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)) {
        ScreenHeader(titulo = "Alarmes", onBack = onBackClick) {
            BotaoAdicionar(onClick = { criando = true }, descricao = "Novo alarme")
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (alarmes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Nenhum alarme ainda.\nToque em + para criar um lembrete.", color = TextoCinza, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(alarmes, key = { it.id }) { alarme ->
                    AlarmeCard(
                        alarme = alarme,
                        onToggle = {
                            val novoEstado = !alarme.ativo
                            alarmes = alarmes.map { if (it.id == alarme.id) it.copy(ativo = novoEstado) else it }
                            scope.launch {
                                SupabaseRepository.alternarAlarme(alarme.id, novoEstado)
                            }
                        },
                        onEditar = { editando = alarme },
                        onExcluir = { excluindo = alarme }
                    )
                }
            }
        }
    }

    if (criando) {
        AlarmeDialog(
            alarme = null,
            onDismiss = { criando = false },
            onSalvar = { titulo, horarioStr, diasStr ->
                scope.launch {
                    SupabaseRepository.salvarAlarme(AlarmeDto(titulo = titulo, horario = horarioStr, dias = diasStr))
                    carregarAlarmes()
                    criando = false
                }
            }
        )
    }

    editando?.let { atual ->
        AlarmeDialog(
            alarme = atual,
            onDismiss = { editando = null },
            onSalvar = { titulo, horarioStr, diasStr ->
                scope.launch {
                    SupabaseRepository.salvarAlarme(atual.copy(titulo = titulo, horario = horarioStr, dias = diasStr))
                    carregarAlarmes()
                    editando = null
                }
            }
        )
    }

    excluindo?.let { alvo ->
        AlertDialog(
            onDismissRequest = { excluindo = null },
            title = { Text("Excluir alarme?") },
            text = { Text("\"${alvo.titulo}\" será removido.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        SupabaseRepository.excluirAlarme(alvo.id)
                        carregarAlarmes()
                        excluindo = null
                    }
                }) { Text("Excluir", color = VermelhoAlerta) }
            },
            dismissButton = { TextButton(onClick = { excluindo = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun AlarmeCard(alarme: AlarmeDto, onToggle: () -> Unit, onEditar: () -> Unit, onExcluir: () -> Unit) {
    val deMedicacao = alarme.medicamentoId != null
    ElevatedCard(
        onClick = { if (!deMedicacao) onEditar() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = alarme.horario, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = if (alarme.ativo) Color(0xFF1C1C1E) else TextoCinza)
                Text(text = alarme.titulo, fontWeight = FontWeight.SemiBold)
                if (deMedicacao) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vem de Medicação", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (!deMedicacao) IconButton(onClick = onExcluir) { Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = VermelhoAlerta) }
            Switch(checked = alarme.ativo, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun AlarmeDialog(alarme: AlarmeDto?, onDismiss: () -> Unit, onSalvar: (String, String, List<String>) -> Unit) {
    var nome by remember { mutableStateOf(alarme?.titulo ?: "") }
    var horario by remember { mutableStateOf(if (alarme != null) LocalTime.parse(alarme.horario) else LocalTime.of(8, 0)) }
    var mostrarRelogio by remember { mutableStateOf(false) }

    DialogoPadrao(
        titulo = if (alarme == null) "Novo alarme" else "Editar alarme",
        onDismiss = onDismiss,
        confirmarHabilitado = nome.isNotBlank(),
        onConfirmar = { onSalvar(nome.trim(), horario.format(DateTimeFormatter.ofPattern("HH:mm")), emptyList()) } // Dias simplificados por agora
    ) {
        OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome do lembrete") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = { mostrarRelogio = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Horário: ${horario.format(DateTimeFormatter.ofPattern("HH:mm"))}")
        }
    }

    if (mostrarRelogio) {
        TimePickerDialogSimples(
            horaInicial = horario,
            titulo = "Horário",
            onConfirmar = { horario = it; mostrarRelogio = false },
            onDismiss = { mostrarRelogio = false }
        )
    }
}