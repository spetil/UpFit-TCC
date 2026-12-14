package com.example.upfit.ui.screens.diario.medidas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val TextGray = Color(0xFF6B6B6B)
private val Accent = Color(0xFF7B3FF2)

enum class UnidadeMedida(val label: String, val sufixo: String) {
    TODAS("Todas", ""), PESO("Peso", "kg"), COMPRIMENTO("Medida", "cm"), PERCENTUAL("Percentual", "%")
}

private fun unidadeDe(sufixo: String): UnidadeMedida = when (sufixo) {
    "kg" -> UnidadeMedida.PESO
    "%" -> UnidadeMedida.PERCENTUAL
    else -> UnidadeMedida.COMPRIMENTO
}

enum class Ordenacao(val label: String) { NOME("Nome (A-Z)"), VALOR("Maior valor primeiro"), RECENTE("Mais recente primeiro") }

data class Medida(
    val id: String,
    val nome: String,
    val valorAtual: Float,
    val unidade: String,
    val dataUltimoRegistro: String,
    val grupo: String, // AGORA É UMA STRING LIVRE
    val historico: List<Float>,
    val icon: ImageVector = Icons.Default.Straighten
)

@Composable
fun MedidasScreen(
    onBackClick: () -> Unit = {},
    onMedidaClick: (Medida) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var medidas by remember { mutableStateOf<List<Medida>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var grupoSelecionado by remember { mutableStateOf<String?>(null) } // AGORA O FILTRO USA STRING
    var unidadeSelecionada by remember { mutableStateOf(UnidadeMedida.TODAS) }
    var ordenacao by remember { mutableStateOf(Ordenacao.NOME) }
    var menuFiltrosAberto by remember { mutableStateOf(false) }
    var dialogAdicionarAberto by remember { mutableStateOf(false) }

    val carregarMedidas = {
        scope.launch {
            isLoading = true
            val registrosBrutos = SupabaseRepository.obterMedidas()

            val agrupado = registrosBrutos.groupBy { it.nome.lowercase() }
            val listaUi = agrupado.map { (key, lista) ->
                val historicoOrdenado = lista.sortedBy { it.data }
                val maisRecente = historicoOrdenado.last()
                val formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                val dataFormatada = try {
                    LocalDate.parse(maisRecente.data).format(formatador)
                } catch (e: Exception) { maisRecente.data }

                Medida(
                    id = key.replace(" ", "_"),
                    nome = maisRecente.nome,
                    valorAtual = maisRecente.valor,
                    unidade = maisRecente.unidade,
                    dataUltimoRegistro = dataFormatada,
                    grupo = maisRecente.grupo, // PEGA DIRETAMENTE O TEXTO LIVRE SALVO NO BANCO
                    historico = historicoOrdenado.map { it.valor },
                    icon = if (key == "peso") Icons.Default.MonitorWeight else Icons.Default.Straighten
                )
            }
            medidas = listaUi
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { carregarMedidas() }

    val medidasFiltradas = medidas
        .filter { grupoSelecionado == null || it.grupo == grupoSelecionado }
        .filter { unidadeSelecionada == UnidadeMedida.TODAS || unidadeDe(it.unidade) == unidadeSelecionada }
        .let { lista ->
            when (ordenacao) {
                Ordenacao.NOME -> lista.sortedBy { it.nome }
                Ordenacao.VALOR -> lista.sortedByDescending { it.valorAtual }
                Ordenacao.RECENTE -> lista.reversed()
            }
        }

    // EXTRAI OS GRUPOS EXISTENTES PARA GERAR OS BOTÕES DE FILTRO DINAMICAMENTE
    val gruposDisponiveis = medidas.map { it.grupo }.distinct().sorted()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
            Text("Peso e Medidas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { menuFiltrosAberto = true }) { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Ordenar e filtrar") }
                FiltrosDropdown(
                    expanded = menuFiltrosAberto, onDismiss = { menuFiltrosAberto = false },
                    ordenacaoAtual = ordenacao, onOrdenacaoSelecionada = { ordenacao = it },
                    unidadeAtual = unidadeSelecionada, onUnidadeSelecionada = { unidadeSelecionada = it }
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Accent),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { dialogAdicionarAberto = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = MaterialTheme.colorScheme.surface)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 20.dp)) {
            item { FiltroChip("Todas", grupoSelecionado == null) { grupoSelecionado = null } }
            // CRIA OS CHIPS AUTOMATICAMENTE BASEADO NO QUE O UTILIZADOR DIGITOU
            items(gruposDisponiveis) { grupoStr ->
                FiltroChip(grupoStr, grupoSelecionado == grupoStr) { grupoSelecionado = grupoStr }
            }
        }

        if (unidadeSelecionada != UnidadeMedida.TODAS) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.padding(horizontal = 20.dp)) {
                AssistChip(onClick = { unidadeSelecionada = UnidadeMedida.TODAS }, label = { Text("${unidadeSelecionada.label} ✕") })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (medidasFiltradas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (medidas.isEmpty()) "Nenhuma medida registada." else "Nenhuma medida encontrada com esse filtro.", color = TextGray)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(medidasFiltradas, key = { it.id }) { medida ->
                    MedidaCard(medida = medida, onClick = { onMedidaClick(medida) })
                }
            }
        }
    }

    if (dialogAdicionarAberto) {
        AdicionarMedidaDialog(
            medidasExistentes = medidas,
            onDismiss = { dialogAdicionarAberto = false },
            onSalvar = { nome, valor, unidade, grupo ->
                scope.launch {
                    SupabaseRepository.salvarMedida(nome, valor, unidade, grupo)
                    carregarMedidas()
                    dialogAdicionarAberto = false
                }
            }
        )
    }
}

@Composable
private fun FiltrosDropdown(expanded: Boolean, onDismiss: () -> Unit, ordenacaoAtual: Ordenacao, onOrdenacaoSelecionada: (Ordenacao) -> Unit, unidadeAtual: UnidadeMedida, onUnidadeSelecionada: (UnidadeMedida) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Text("ORDENAR POR", style = MaterialTheme.typography.labelSmall, color = TextGray, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        Ordenacao.entries.forEach { opcao ->
            DropdownMenuItem(text = { Text(opcao.label) }, trailingIcon = { if (opcao == ordenacaoAtual) Icon(Icons.Default.Check, contentDescription = null) }, onClick = { onOrdenacaoSelecionada(opcao); onDismiss() })
        }
        HorizontalDivider()
        Text("FILTRAR POR TIPO", style = MaterialTheme.typography.labelSmall, color = TextGray, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        UnidadeMedida.entries.forEach { opcao ->
            DropdownMenuItem(text = { Text(if (opcao == UnidadeMedida.TODAS) opcao.label else "${opcao.label} (${opcao.sufixo})") }, trailingIcon = { if (opcao == unidadeAtual) Icon(Icons.Default.Check, contentDescription = null) }, onClick = { onUnidadeSelecionada(opcao); onDismiss() })
        }
    }
}

@Composable
private fun AdicionarMedidaDialog(medidasExistentes: List<Medida>, onDismiss: () -> Unit, onSalvar: (String, Float, String, String) -> Unit) {
    var nome by remember { mutableStateOf("") }
    var valorTexto by remember { mutableStateOf("") }
    var unidade by remember { mutableStateOf(UnidadeMedida.COMPRIMENTO) }
    var grupo by remember { mutableStateOf("") }
    var salvando by remember { mutableStateOf(false) }
    val medidaExistente = medidasExistentes.firstOrNull { it.nome.equals(nome, ignoreCase = true) }
    val valor = valorTexto.replace(',', '.').toFloatOrNull()
    val podeSalvar = nome.isNotBlank() && valor != null

    AlertDialog(
        onDismissRequest = { if (!salvando) onDismiss() },
        title = { Text("Adicionar registro") },
        text = {
            Column {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome da medida") }, placeholder = { Text("Ex: Peso, Cintura...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = valorTexto, onValueChange = { valorTexto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Valor") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                if (medidaExistente == null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Unidade", style = MaterialTheme.typography.labelMedium, color = TextGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(UnidadeMedida.PESO, UnidadeMedida.COMPRIMENTO, UnidadeMedida.PERCENTUAL).forEach { opcao -> FilterChip(selected = unidade == opcao, onClick = { unidade = opcao }, label = { Text(opcao.sufixo) }) } }

                    Spacer(modifier = Modifier.height(16.dp))

                    // SUBSTITUIÇÃO: CAMPO DE TEXTO LIVRE PARA O UTILIZADOR DIGITAR A PARTE DO CORPO
                    OutlinedTextField(
                        value = grupo,
                        onValueChange = { grupo = it },
                        label = { Text("Parte do Corpo / Grupo") },
                        placeholder = { Text("Ex: Braços, Costas, Geral...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Já existe \"${medidaExistente.nome}\" (${medidaExistente.unidade}) - vamos adicionar ao histórico.", style = MaterialTheme.typography.bodySmall, color = TextGray)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = podeSalvar && !salvando,
                onClick = {
                    salvando = true
                    val u = medidaExistente?.unidade ?: unidade.sufixo
                    val g = medidaExistente?.grupo ?: grupo.ifBlank { "Geral" }
                    onSalvar(nome.trim(), valor!!, u, g)
                }
            ) {
                Text(if (salvando) "Salvando..." else "Salvar")
            }
        },
        dismissButton = {
            TextButton(enabled = !salvando, onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun FiltroChip(label: String, selecionado: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selecionado, onClick = onClick, label = { Text(label) }, shape = RoundedCornerShape(50), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = MaterialTheme.colorScheme.surface))
}

@Composable
private fun MedidaCard(medida: Medida, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(medida.icon, contentDescription = null, modifier = Modifier.size(20.dp)); Spacer(modifier = Modifier.width(8.dp))
                Text(text = medida.nome, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(text = medida.dataUltimoRegistro, color = TextGray, style = MaterialTheme.typography.bodySmall)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = String.format("%.1f", medida.valorAtual).replace('.', ','), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = medida.unidade, color = TextGray, modifier = Modifier.padding(bottom = 6.dp))
                Spacer(modifier = Modifier.weight(1f))
                Sparkline(values = medida.historico, modifier = Modifier.width(140.dp).height(56.dp))
            }
        }
    }
}

@Composable
private fun Sparkline(values: List<Float>, modifier: Modifier = Modifier) {
    if (values.size < 2) return
    val min = values.min(); val max = values.max(); val range = (max - min).takeIf { it > 0f } ?: 1f
    Canvas(modifier = modifier) {
        val stepX = size.width / (values.size - 1); val padding = size.height * 0.15f
        fun pointFor(index: Int): Offset { val y = size.height - padding - ((values[index] - min) / range) * (size.height - padding * 2); return Offset(index * stepX, y) }
        val linePath = Path().apply {
            moveTo(pointFor(0).x, pointFor(0).y)
            for (i in 1 until values.size) { val prev = pointFor(i - 1); val curr = pointFor(i); val midX = (prev.x + curr.x) / 2f; cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y) }
        }
        val fillPath = Path().apply { addPath(linePath); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
        drawPath(path = fillPath, brush = Brush.verticalGradient(listOf(Accent.copy(alpha = 0.25f), Color.Transparent)))
        drawPath(path = linePath, color = Accent, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(color = Accent, radius = 4.dp.toPx(), center = pointFor(values.lastIndex))
    }
}