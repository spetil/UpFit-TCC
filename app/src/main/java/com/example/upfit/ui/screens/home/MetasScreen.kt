package com.example.upfit.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.upfit.data.model.AlimentoConsumido
import com.example.upfit.ui.components.DateNavigator
import com.example.upfit.ui.data.repository.NutricaoRepository
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val TextGray = Color(0xFF6B6B6B)

val refeicoesPadrao = listOf("Café da manhã", "Almoço", "Lanche da tarde", "Jantar", "Ceia")

@Composable
fun MetasScreen(
    onTabSelected: (HomeTab) -> Unit = {},
    onSearchFoodClick: () -> Unit = {},
    onAdicionarAlimento: (refeicao: String) -> Unit = {},
    onEditarRefeicao: (refeicao: String) -> Unit = {},
    onLimparRefeicao: (refeicao: String) -> Unit = {},
    onNutricaoClick: () -> Unit = {}
) {
    val metaCaloriasAtual by NutricaoRepository.metaCaloriasFlow.collectAsState()
    var dayOffset by remember { mutableIntStateOf(0) }
    var alimentosConsumidos by remember { mutableStateOf<List<AlimentoConsumido>>(emptyList()) }
    var exercicioCal by remember { mutableIntStateOf(0) }
    var carregando by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val podeEditar = dayOffset == 0

    val carregarDadosDoDia = {
        scope.launch {
            carregando = true
            NutricaoRepository.buscarMetaCalorias()
            val dataAlvo = LocalDate.now().plusDays(dayOffset.toLong())
            val dataFormatada = dataAlvo.format(DateTimeFormatter.ISO_LOCAL_DATE)

            alimentosConsumidos = SupabaseRepository.buscarAlimentosDoDia(dataFormatada)
            val exerciciosDoDia = SupabaseRepository.obterExercicios().filter { it.data == dataFormatada }
            exercicioCal = exerciciosDoDia.sumOf { it.calorias }

            carregando = false
        }
    }

    LaunchedEffect(dayOffset) {
        carregarDadosDoDia()
    }

    DisposableEffect(lifecycleOwner, dayOffset) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                carregarDadosDoDia()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val comidaCal = alimentosConsumidos.sumOf { it.kcal }
    val restante = metaCaloriasAtual - comidaCal + exercicioCal

    TabScaffold(
        selectedTab = HomeTab.METAS,
        onTabSelected = onTabSelected,
        onSearchClick = onSearchFoodClick
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Metas",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        DateNavigator(dayOffset = dayOffset, onDayOffsetChange = { dayOffset = it })

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Calorias restantes", fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onNutricaoClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Ver nutrição detalhada",
                    tint = Color(0xFF1966FF)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormulaColumn(value = "$metaCaloriasAtual", label = "Meta")
            Text(text = "-", fontWeight = FontWeight.Bold, color = TextGray)
            FormulaColumn(value = "$comidaCal", label = "Comida")
            Text(text = "+", fontWeight = FontWeight.Bold, color = TextGray)
            FormulaColumn(value = "$exercicioCal", label = "Exercício")
            Text(text = "=", fontWeight = FontWeight.Bold, color = TextGray)
            FormulaColumn(value = "$restante", label = "Restante")
        }

        Spacer(modifier = Modifier.height(20.dp))

        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Progresso", fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(12.dp))

                val orcamentoTotal = metaCaloriasAtual + exercicioCal
                val progresso = if (orcamentoTotal > 0) {
                    (comidaCal.toFloat() / orcamentoTotal).coerceIn(0f, 1f)
                } else 0f

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progresso },
                        modifier = Modifier.size(120.dp),
                        strokeWidth = 8.dp,
                        color = Color(0xFF5B4FE0),
                        trackColor = Color(0xFFE3D9F5)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "$restante", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text(text = "kcal restantes", style = MaterialTheme.typography.bodySmall, color = TextGray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (carregando) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1966FF))
            }
        } else {
            refeicoesPadrao.forEach { nomeRefeicao ->
                val alimentosDaRefeicao = alimentosConsumidos.filter {
                    it.refeicao.equals(nomeRefeicao, ignoreCase = true)
                }
                val dataAlvo = LocalDate.now().plusDays(dayOffset.toLong())
                val dataFormatada = dataAlvo.format(DateTimeFormatter.ISO_LOCAL_DATE)

                RefeicaoSection(
                    nomeRefeicao = nomeRefeicao,
                    alimentos = alimentosDaRefeicao,
                    podeEditar = podeEditar,
                    onAdicionarAlimento = { onAdicionarAlimento(nomeRefeicao) },
                    onEditar = { onEditarRefeicao(nomeRefeicao) },
                    onLimpar = {
                        scope.launch {
                            carregando = true
                            SupabaseRepository.limparAlimentosDaRefeicao(dataFormatada, nomeRefeicao)
                            alimentosConsumidos = SupabaseRepository.buscarAlimentosDoDia(dataFormatada)
                            carregando = false
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FormulaColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.SemiBold)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextGray)
    }
}

@Composable
private fun RefeicaoSection(
    nomeRefeicao: String,
    alimentos: List<AlimentoConsumido>,
    podeEditar: Boolean,
    onAdicionarAlimento: () -> Unit,
    onEditar: () -> Unit,
    onLimpar: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val totalKcalRefeicao = alimentos.sumOf { it.kcal }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = nomeRefeicao, fontWeight = FontWeight.SemiBold)
            Text(text = "$totalKcalRefeicao kcal", color = TextGray, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = Color(0xFFEDEDED))
        Spacer(modifier = Modifier.height(8.dp))

        if (alimentos.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (podeEditar) {
                    TextButton(onClick = onAdicionarAlimento) {
                        Text(text = "ADICIONAR ALIMENTO", color = Color(0xFF1966FF), fontWeight = FontWeight.SemiBold)
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Opções de $nomeRefeicao", tint = TextGray)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(text = { Text("Editar") }, onClick = { menuExpanded = false; onEditar() })
                            DropdownMenuItem(text = { Text("Limpar alimentos") }, onClick = { menuExpanded = false; onLimpar() })
                        }
                    }
                } else {
                    Text(
                        text = "Nenhum alimento registrado.",
                        color = TextGray,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        } else {
            Column {
                alimentos.forEach { alimento ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = alimento.nome, style = MaterialTheme.typography.bodyMedium)
                        Text(text = "${alimento.kcal} kcal", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    }
                }

                if (podeEditar) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Opções de $nomeRefeicao", tint = TextGray)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(text = { Text("Editar / Adicionar") }, onClick = { menuExpanded = false; onEditar() })
                            DropdownMenuItem(text = { Text("Limpar alimentos") }, onClick = { menuExpanded = false; onLimpar() })
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun MetasScreenPreview() {
    MetasScreen()
}