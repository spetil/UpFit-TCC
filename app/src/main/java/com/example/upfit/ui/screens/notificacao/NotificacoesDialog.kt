package com.example.upfit.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.data.repository.AlarmeDto
import com.example.upfit.ui.data.repository.ConquistaUsuarioDto
import com.example.upfit.ui.data.repository.MedicamentoDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.desafios.conquistasDef
import kotlinx.coroutines.launch

@Composable
fun NotificacoesDialog(
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var alarmes by remember { mutableStateOf<List<AlarmeDto>>(emptyList()) }
    var medicamentos by remember { mutableStateOf<List<MedicamentoDto>>(emptyList()) }
    var conquistas by remember { mutableStateOf<List<ConquistaUsuarioDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        scope.launch {
            alarmes = SupabaseRepository.obterAlarmes().filter { it.ativo }
            medicamentos = SupabaseRepository.obterTodosMedicamentosUsuario().filter { it.horarioAlarme.isNotBlank() }
            conquistas = SupabaseRepository.buscarConquistasUsuario().reversed()
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Central de Alertas", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (alarmes.isEmpty() && medicamentos.isEmpty() && conquistas.isEmpty()) {
                Text("Nenhum lembrete, alarme ou conquista recente.", color = TextoCinza)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (conquistas.isNotEmpty()) {
                        item {
                            Text(
                                "Conquistas Desbloqueadas",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(conquistas, key = { it.badgeId }) { conquistaSalva ->
                            val detalhes = conquistasDef.find { it.id == conquistaSalva.badgeId }
                            if (detalhes != null) {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = detalhes.iconRes),
                                            contentDescription = detalhes.nome,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(detalhes.nome, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(detalhes.descricao, style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                            Text("Conquistado em: ${conquistaSalva.dataDesbloqueio}", style = MaterialTheme.typography.labelSmall, color = TextoCinza)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (alarmes.isNotEmpty()) {
                        item {
                            if (conquistas.isNotEmpty()) Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Alarmes de Hoje",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(alarmes) { alarme ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(alarme.titulo, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text("Horário: ${alarme.horario}", style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                    }
                                }
                            }
                        }
                    }

                    if (medicamentos.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Medicações com Horário",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(medicamentos) { med ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(med.nome, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text("Dose: ${med.dosagem} • ${med.horarioAlarme}", style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )
}