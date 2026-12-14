package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upfit.data.model.MissaoDiaria
import com.example.upfit.ui.components.DateNavigator
import com.example.upfit.ui.components.ScreenHeader
import com.example.upfit.ui.components.TextoCinza
import com.example.upfit.ui.components.VerdeOk
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MissoesConcluidasScreen(onBackClick: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var dayOffset by remember { mutableStateOf(0) }
    var missoes by remember { mutableStateOf<List<MissaoDiaria>>(emptyList()) }

    val dataSelecionada = LocalDate.now().plusDays(dayOffset.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)

    LaunchedEffect(dayOffset) {
        scope.launch {
            // Busca apenas as missões concluídas no dia
            missoes = SupabaseRepository.buscarMissoesDoDia(dataSelecionada).filter { it.concluida }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)) {
        ScreenHeader(titulo = "Missões concluídas", onBack = onBackClick)
        DateNavigator(dayOffset = dayOffset, onDayOffsetChange = { dayOffset = it })
        Spacer(modifier = Modifier.height(16.dp))

        if (missoes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "Nenhuma missão concluída neste dia.\nAs missões que você concluir em Desafios aparecem aqui.",
                    color = TextoCinza, textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(missoes, key = { it.id ?: it.nome }) { missao ->
                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerdeOk)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = missao.nome, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}