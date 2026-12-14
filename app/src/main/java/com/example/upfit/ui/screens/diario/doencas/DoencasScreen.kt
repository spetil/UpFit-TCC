package com.example.upfit.ui.screens.diario.doencas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.TimePickerDialogSimples
import com.example.upfit.ui.data.repository.DoencaDto
import com.example.upfit.ui.data.repository.MedicamentoDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoencasScreen(onBackClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    var doencas by remember { mutableStateOf<List<DoencaDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDoencaDialog by remember { mutableStateOf(false) }
    var doencaParaRemedio by remember { mutableStateOf<String?>(null) }

    val carregarDados = {
        scope.launch {
            isLoading = true
            doencas = SupabaseRepository.obterDoencas()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarDados() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Acompanhamento de Saúde", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDoencaDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color.White)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (doencas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Nenhuma condição cadastrada.\nToque no + para adicionar.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
            ) {
                items(doencas, key = { it.id }) { doenca ->
                    DoencaCard(
                        doenca = doenca,
                        onApagar = {
                            scope.launch {
                                SupabaseRepository.excluirDoenca(doenca.id)
                                carregarDados()
                            }
                        },
                        onSalvarEdicao = { nome, sintomas ->
                            scope.launch {
                                SupabaseRepository.salvarDoenca(nome, sintomas, doenca.id)
                                carregarDados()
                            }
                        },
                        onAddRemedioClick = { doencaParaRemedio = doenca.id }
                    )
                }
            }
        }
    }

    if (showAddDoencaDialog) {
        var nomeInput by remember { mutableStateOf("") }
        var sintomasInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDoencaDialog = false },
            title = { Text("Nova Condição") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = nomeInput, onValueChange = { nomeInput = it }, label = { Text("Nome da Doença/Condição") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = sintomasInput, onValueChange = { sintomasInput = it }, label = { Text("Sintomas / Anotações") }, modifier = Modifier.fillMaxWidth().height(100.dp), maxLines = 4)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nomeInput.isNotBlank()) {
                        scope.launch {
                            SupabaseRepository.salvarDoenca(nomeInput, sintomasInput)
                            showAddDoencaDialog = false
                            carregarDados()
                        }
                    }
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { showAddDoencaDialog = false }) { Text("Cancelar") } }
        )
    }

    if (doencaParaRemedio != null) {
        var nomeRemedio by remember { mutableStateOf("") }
        var dosagem by remember { mutableStateOf("") }
        var comLembrete by remember { mutableStateOf(false) }
        var horario by remember { mutableStateOf(LocalTime.of(8, 0)) }
        var mostrarRelogio by remember { mutableStateOf(false) }
        var salvandoRemedio by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!salvandoRemedio) doencaParaRemedio = null },
            title = { Text("Adicionar Medicação") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = nomeRemedio, onValueChange = { nomeRemedio = it }, label = { Text("Nome do Remédio") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dosagem, onValueChange = { dosagem = it }, label = { Text("Dosagem (ex: 1 comp)") }, modifier = Modifier.fillMaxWidth())

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Criar Lembrete / Alarme", modifier = Modifier.weight(1f))
                        Switch(checked = comLembrete, onCheckedChange = { comLembrete = it })
                    }

                    if (comLembrete) {
                        OutlinedButton(onClick = { mostrarRelogio = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Horário: ${horario.format(DateTimeFormatter.ofPattern("HH:mm"))}")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = nomeRemedio.isNotBlank() && !salvandoRemedio,
                    onClick = {
                        salvandoRemedio = true
                        scope.launch {
                            val horarioStr = if (comLembrete) horario.format(DateTimeFormatter.ofPattern("HH:mm")) else ""
                            SupabaseRepository.salvarMedicamento(doencaParaRemedio!!, nomeRemedio.trim(), dosagem.trim(), horarioStr)
                            salvandoRemedio = false
                            doencaParaRemedio = null
                            carregarDados()
                        }
                    }
                ) { Text(if (salvandoRemedio) "Criando..." else "Criar") }
            },
            dismissButton = {
                TextButton(enabled = !salvandoRemedio, onClick = { doencaParaRemedio = null }) { Text("Cancelar") }
            }
        )

        if (mostrarRelogio) {
            TimePickerDialogSimples(
                horaInicial = horario,
                titulo = "Horário do lembrete",
                onConfirmar = { horario = it; mostrarRelogio = false },
                onDismiss = { mostrarRelogio = false }
            )
        }
    }
}

@Composable
private fun DoencaCard(doenca: DoencaDto, onApagar: () -> Unit, onSalvarEdicao: (String, String) -> Unit, onAddRemedioClick: () -> Unit) {
    var editMode by remember { mutableStateOf(false) }
    var sintomasEdit by remember { mutableStateOf(doenca.sintomasDescricao) }
    var medicamentos by remember { mutableStateOf<List<MedicamentoDto>>(emptyList()) }

    LaunchedEffect(doenca.id) { medicamentos = SupabaseRepository.obterMedicamentosDaDoenca(doenca.id) }

    ElevatedCard(shape = RoundedCornerShape(16.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = doenca.nome, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onApagar) { Icon(Icons.Default.DeleteOutline, contentDescription = "Apagar", tint = Color(0xFFFF4B4B)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Sintomas e Anotações:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            if (editMode) {
                OutlinedTextField(value = sintomasEdit, onValueChange = { sintomasEdit = it }, modifier = Modifier.fillMaxWidth().height(100.dp), maxLines = 4)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { editMode = false }) { Text("Cancelar") }
                    TextButton(onClick = { onSalvarEdicao(doenca.nome, sintomasEdit); editMode = false }) { Text("Salvar") }
                }
            } else {
                Text(text = doenca.sintomasDescricao.ifBlank { "Sem anotações. Toque para editar." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().clickable { editMode = true }.padding(vertical = 8.dp))
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Medicamentos", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onAddRemedioClick) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adicionar")
                }
            }
            if (medicamentos.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    medicamentos.forEach { med ->
                        Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Medication, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(med.nome, fontWeight = FontWeight.Bold)
                                Text(med.dosagem, style = MaterialTheme.typography.bodySmall)
                            }
                            if (med.horarioAlarme.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(med.horarioAlarme, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}