package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.components.*
import com.example.upfit.ui.data.repository.ExercicioDto
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ExerciciosScreen(onBackClick: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var busca by remember { mutableStateOf("") }
    var criando by remember { mutableStateOf(false) }
    var treinos by remember { mutableStateOf<List<ExercicioDto>>(emptyList()) }
    var excluindo by remember { mutableStateOf<ExercicioDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val carregarExercicios = {
        scope.launch {
            isLoading = true
            treinos = SupabaseRepository.obterExercicios()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarExercicios() }

    val lista = treinos.filter { busca.isBlank() || it.nome.contains(busca, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)) {
        ScreenHeader(titulo = "Exercícios", onBack = onBackClick) {
            BotaoAdicionar(onClick = { criando = true }, descricao = "Novo exercício")
            Spacer(modifier = Modifier.width(8.dp))
        }

        OutlinedTextField(
            value = busca, onValueChange = { busca = it }, placeholder = { Text("Buscar por nome") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }, singleLine = true,
            shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (lista.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Nenhuma atividade encontrada.\nToque em + para adicionar.", color = TextoCinza, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(lista, key = { it.id }) { treino ->
                    ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = treino.nome, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFFF5722))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${treino.calorias} kcal", fontWeight = FontWeight.SemiBold, color = Color(0xFFFF5722), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextoCinza)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(treino.data, style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                                Spacer(modifier = Modifier.width(16.dp))
                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextoCinza)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${treino.duracaoMin} min", style = MaterialTheme.typography.bodySmall, color = TextoCinza)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { excluindo = treino },
                                border = BorderStroke(1.dp, VermelhoAlerta),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = VermelhoAlerta),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Excluir") }
                        }
                    }
                }
            }
        }
    }

    if (criando) {
        var nome by remember { mutableStateOf("") }
        var duracaoTexto by remember { mutableStateOf("") }
        var caloriasTexto by remember { mutableStateOf("") }

        val duracao = duracaoTexto.toIntOrNull() ?: 0
        val calorias = caloriasTexto.toIntOrNull() ?: 0

        DialogoPadrao(
            titulo = "Novo exercício",
            onDismiss = { criando = false },
            confirmarHabilitado = nome.isNotBlank() && duracao > 0,
            onConfirmar = {
                scope.launch {
                    val dataIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                    SupabaseRepository.salvarExercicio(
                        data = dataIso,
                        nome = nome.trim(),
                        duracaoMin = duracao,
                        calorias = calorias,
                        exercicios = emptyList()
                    )
                    carregarExercicios()
                    criando = false
                }
            }
        ) {
            OutlinedTextField(
                value = nome, onValueChange = { nome = it },
                label = { Text("Nome da atividade (ex: Corrida)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = duracaoTexto, onValueChange = { duracaoTexto = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Duração (minutos)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = caloriasTexto, onValueChange = { caloriasTexto = it.filter { c -> c.isDigit() }.take(5) },
                label = { Text("Calorias gastas (kcal)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    excluindo?.let { alvo ->
        AlertDialog(
            onDismissRequest = { excluindo = null },
            title = { Text("Excluir atividade?") },
            text = { Text("\"${alvo.nome}\" será removida.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        SupabaseRepository.excluirExercicio(alvo.id)
                        carregarExercicios()
                        excluindo = null
                    }
                }) { Text("Excluir", color = VermelhoAlerta) }
            },
            dismissButton = { TextButton(onClick = { excluindo = null }) { Text("Cancelar") } }
        )
    }
}