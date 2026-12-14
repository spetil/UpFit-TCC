package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.AccentRoxo
import com.example.upfit.ui.components.ScreenHeader
import com.example.upfit.ui.components.TextoCinza
import com.example.upfit.ui.components.TimePickerDialogSimples
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun MedicacaoFormScreen(
    medicamentoId: String?,
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var nome by remember { mutableStateOf("") }
    var dosagem by remember { mutableStateOf("") }
    var tarja by remember { mutableStateOf(Tarja.BRANCA) }
    var comLembrete by remember { mutableStateOf(false) }
    var horario by remember { mutableStateOf(LocalTime.of(8, 0)) }
    var mostrarRelogio by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var salvando by remember { mutableStateOf(false) }

    // VARIÁVEL NOVA: Para não perdermos a que doença este remédio pertence!
    var doencaIdAtual by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(medicamentoId) {
        if (medicamentoId != null) {
            val med = SupabaseRepository.obterTodosMedicamentosUsuario().find { it.id == medicamentoId }
            if (med != null) {
                nome = med.nome
                dosagem = med.dosagem
                doencaIdAtual = med.doencaId // Salva o vínculo

                try { tarja = Tarja.valueOf(med.tarja) } catch (e: Exception) { }

                if (med.horarioAlarme.isNotBlank()) {
                    comLembrete = true
                    // PROTEÇÃO CONTRA CRASH: Se vier um texto estranho, usa 08:00 como fallback em vez de fechar a app
                    try {
                        horario = LocalTime.parse(med.horarioAlarme)
                    } catch (e: Exception) {
                        horario = LocalTime.of(8, 0)
                    }
                }
            }
        }
        isLoading = false
    }

    val podeSalvar = nome.isNotBlank()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)) {
        ScreenHeader(titulo = if (medicamentoId == null) "Novo medicamento" else "Editar medicamento", onBack = onBackClick)

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {

                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome do medicamento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = dosagem, onValueChange = { dosagem = it }, label = { Text("Dosagem (ex: 1 comprimido)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(24.dp))

                Text("Tarja", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Tarja.values().forEach { opcao ->
                        val selecionada = opcao == tarja
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selecionada) Color(0xFFEDE7FB) else Color.Transparent)
                                .border(width = if (selecionada) 2.dp else 1.dp, color = if (selecionada) AccentRoxo else Color(0xFFDDDDDD), shape = RoundedCornerShape(12.dp))
                                .clickable { tarja = opcao }
                                .padding(vertical = 12.dp)
                        ) {
                            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(opcao.cor).border(1.dp, Color(0xFFBDBDBD), CircleShape))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(opcao.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Criar lembrete", fontWeight = FontWeight.SemiBold)
                        Text("Também aparece na tela de Alarmes.", style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                    }
                    Switch(checked = comLembrete, onCheckedChange = { comLembrete = it })
                }

                if (comLembrete) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = { mostrarRelogio = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Horário: ${horario.format(DateTimeFormatter.ofPattern("HH:mm"))}")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            Button(
                onClick = {
                    if (!salvando) {
                        salvando = true
                        scope.launch {
                            val horarioSalvar = if (comLembrete) horario.format(DateTimeFormatter.ofPattern("HH:mm")) else ""
                            SupabaseRepository.salvarMedicamento(
                                doencaId = doencaIdAtual,
                                nome = nome.trim(),
                                dosagem = dosagem.trim(),
                                horario = horarioSalvar,
                                tarja = tarja.name,
                                idExistente = medicamentoId
                            )
                            salvando = false
                            onBackClick()
                        }
                    }
                },
                enabled = podeSalvar && !salvando,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp).height(56.dp)
            ) {
                Text(if (salvando) "Salvando..." else "Salvar", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (mostrarRelogio) {
        TimePickerDialogSimples(
            horaInicial = horario,
            titulo = "Horário do lembrete",
            onConfirmar = { horario = it; mostrarRelogio = false },
            onDismiss = { mostrarRelogio = false }
        )
    }
}