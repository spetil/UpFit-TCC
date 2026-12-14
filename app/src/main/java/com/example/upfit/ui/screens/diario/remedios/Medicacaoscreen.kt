package com.example.upfit.ui.screens.diario.remedios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.BotaoAdicionar
import com.example.upfit.ui.components.ScreenHeader
import com.example.upfit.ui.components.TextoCinza
import com.example.upfit.ui.components.VermelhoAlerta
import com.example.upfit.ui.data.repository.MedicamentoDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch

@Composable
fun MedicacaoScreen(
    onBackClick: () -> Unit = {},
    onNovo: () -> Unit = {},
    onEditar: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var medicamentos by remember { mutableStateOf<List<MedicamentoDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var busca by remember { mutableStateOf("") }
    var excluindo by remember { mutableStateOf<MedicamentoDto?>(null) }

    val carregarMedicamentos = {
        scope.launch {
            isLoading = true
            medicamentos = SupabaseRepository.obterTodosMedicamentosUsuario()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarMedicamentos() }

    val lista = medicamentos.filter { busca.isBlank() || it.nome.contains(busca, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)) {
        ScreenHeader(titulo = "Medicação", onBack = onBackClick) {
            BotaoAdicionar(onClick = onNovo, descricao = "Novo medicamento")
            Spacer(modifier = Modifier.width(8.dp))
        }

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            placeholder = { Text("Buscar medicamento por nome") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (lista.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = if (medicamentos.isEmpty()) "Nenhum medicamento cadastrado.\nToque em + para adicionar." else "Nenhum medicamento encontrado.",
                    color = TextoCinza,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(lista, key = { it.id }) { med ->
                    ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(med.nome, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(if (med.dosagem.isBlank()) "Sem dosagem informada" else med.dosagem, style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                    if (med.horarioAlarme.isNotBlank()) Text("Lembrete: ${med.horarioAlarme}", style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEDEDED))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { onEditar(med.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("Editar")
                                }
                                TextButton(onClick = { excluindo = med }, colors = ButtonDefaults.textButtonColors(contentColor = VermelhoAlerta)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("Excluir")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    excluindo?.let { alvo ->
        AlertDialog(
            onDismissRequest = { excluindo = null },
            title = { Text("Excluir medicamento?") },
            text = { Text("\"${alvo.nome}\" será removido.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        SupabaseRepository.excluirMedicamento(alvo.id)
                        carregarMedicamentos()
                        excluindo = null
                    }
                }) { Text("Excluir", color = VermelhoAlerta) }
            },
            dismissButton = { TextButton(onClick = { excluindo = null }) { Text("Cancelar") } }
        )
    }
}