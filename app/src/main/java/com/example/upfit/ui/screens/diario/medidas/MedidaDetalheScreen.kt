package com.example.upfit.ui.screens.diario.medidas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.upfit.ui.data.repository.SupabaseRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val TextGray = Color(0xFF6B6B6B)
private val Accent = Color(0xFF7B3FF2)
private val GoalGreen = Color(0xFF2E7D5B)

enum class PeriodoMedida(val label: String) { DIARIO("Diário"), SEMANAL("Semanal") }

@Composable
fun MedidaDetalheScreen(
    medidaId: String,
    valorMeta: Float? = null,
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var periodo by remember { mutableStateOf(PeriodoMedida.DIARIO) }
    var dialogAberto by remember { mutableStateOf(false) }
    var medidaAtual by remember { mutableStateOf<Medida?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val carregarDetalhes = {
        scope.launch {
            isLoading = true
            val registrosBrutos = SupabaseRepository.obterMedidas()
            val registrosDestaMedida = registrosBrutos.filter { it.nome.lowercase().replace(" ", "_") == medidaId }

            if (registrosDestaMedida.isNotEmpty()) {
                val historicoOrdenado = registrosDestaMedida.sortedBy { it.data }
                val maisRecente = historicoOrdenado.last()
                val formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                val dataFormatada = try {
                    LocalDate.parse(maisRecente.data).format(formatador)
                } catch (e: Exception) { maisRecente.data }

                medidaAtual = Medida(
                    id = medidaId,
                    nome = maisRecente.nome,
                    valorAtual = maisRecente.valor,
                    unidade = maisRecente.unidade,
                    dataUltimoRegistro = dataFormatada,
                    grupo = maisRecente.grupo, // PEGA A STRING LIVRE DIRETAMENTE DO BANCO
                    historico = historicoOrdenado.map { it.valor },
                    icon = if (medidaId == "peso") Icons.Default.MonitorWeight else Icons.Default.Straighten
                )
            }
            isLoading = false
        }
    }

    LaunchedEffect(medidaId) { carregarDetalhes() }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val medida = medidaAtual
    if (medida == null) {
        LaunchedEffect(Unit) { onBackClick() }
        return
    }

    val valorInicial = medida.historico.firstOrNull() ?: medida.valorAtual

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar") }
            Text(text = medida.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { dialogAberto = true }) { Icon(Icons.Default.Add, contentDescription = "Novo registro", tint = Accent) }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PeriodoMedida.entries.forEach { p ->
                FilterChip(selected = periodo == p, onClick = { periodo = p }, label = { Text(p.label) }, shape = RoundedCornerShape(50), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = MaterialTheme.colorScheme.surface))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = if (periodo == PeriodoMedida.DIARIO) "Flutuação diária" else "Flutuação semanal", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = if (valorMeta != null) "Linha tracejada = sua meta" else "Defina uma meta para ver a linha de referência", style = MaterialTheme.typography.bodySmall, color = TextGray)
                Spacer(modifier = Modifier.height(16.dp))
                GraficoComMeta(valores = agruparPorPeriodo(medida.historico, periodo), meta = valorMeta, modifier = Modifier.fillMaxWidth().height(180.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                StatusColuna("Inicial", valorInicial, medida.unidade)
                StatusColuna("Atual", medida.valorAtual, medida.unidade, destaque = true)
                StatusColuna("Meta", valorMeta, medida.unidade, cor = GoalGreen)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = textoSaldo(medida.valorAtual, valorMeta, medida.unidade), fontWeight = FontWeight.SemiBold)
                valorMeta?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    val progresso = calcularProgresso(valorInicial, medida.valorAtual, it)
                    LinearProgressIndicator(progress = { progresso }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Accent, trackColor = Color(0xFFE3D9F5))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "${(progresso * 100).toInt()}% do caminho percorrido", style = MaterialTheme.typography.bodySmall, color = TextGray)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (dialogAberto) {
        var valorTexto by remember { mutableStateOf("") }
        val valor = valorTexto.replace(',', '.').toFloatOrNull()

        AlertDialog(
            onDismissRequest = { dialogAberto = false },
            title = { Text("Novo registro de ${medida.nome}") },
            text = {
                OutlinedTextField(
                    value = valorTexto, onValueChange = { valorTexto = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                    label = { Text("Valor (${medida.unidade})") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = valor != null,
                    onClick = {
                        scope.launch {
                            // Salva no banco de dados. O `.name` foi removido porque agora o campo "grupo" já é uma String livre.
                            SupabaseRepository.salvarMedida(medida.nome, valor!!, medida.unidade, medida.grupo)
                            carregarDetalhes()
                            dialogAberto = false
                        }
                    }
                ) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { dialogAberto = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun StatusColuna(label: String, valor: Float?, unidade: String, destaque: Boolean = false, cor: Color = Color.Unspecified) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextGray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = if (valor != null) "${formatar(valor)} $unidade" else "--", fontWeight = if (destaque) FontWeight.Bold else FontWeight.SemiBold, style = if (destaque) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium, color = cor)
    }
}

private fun formatar(valor: Float): String = String.format("%.1f", valor).replace('.', ',')

private fun textoSaldo(atual: Float, meta: Float?, unidade: String): String {
    if (meta == null) return "Defina uma meta para acompanhar seu saldo."
    val diff = meta - atual
    return when {
        abs(diff) < 0.05f -> "Você atingiu sua meta! 🎉"
        diff < 0 -> "Faltam ${formatar(abs(diff))} $unidade para seu objetivo."
        else -> "Faltam ${formatar(diff)} $unidade para seu objetivo."
    }
}

private fun calcularProgresso(inicial: Float, atual: Float, meta: Float): Float {
    val totalPercorrer = meta - inicial
    if (abs(totalPercorrer) < 0.001f) return 1f
    val percorrido = atual - inicial
    return (percorrido / totalPercorrer).coerceIn(0f, 1f)
}

private fun agruparPorPeriodo(historico: List<Float>, periodo: PeriodoMedida): List<Float> = when (periodo) {
    PeriodoMedida.DIARIO -> historico
    PeriodoMedida.SEMANAL -> historico.chunked(2).map { grupo -> grupo.average().toFloat() }
}

@Composable
private fun GraficoComMeta(valores: List<Float>, meta: Float?, modifier: Modifier = Modifier) {
    if (valores.size < 2) return
    val todosValores = if (meta != null) valores + meta else valores
    val min = todosValores.min(); val max = todosValores.max(); val range = (max - min).takeIf { it > 0f } ?: 1f

    Canvas(modifier = modifier) {
        val padding = size.height * 0.1f
        val stepX = size.width / (valores.size - 1)
        fun yFor(valor: Float): Float { val normalized = (valor - min) / range; return size.height - padding - normalized * (size.height - padding * 2) }
        fun pointFor(index: Int) = Offset(index * stepX, yFor(valores[index]))
        val linePath = Path().apply {
            moveTo(pointFor(0).x, pointFor(0).y)
            for (i in 1 until valores.size) { val prev = pointFor(i - 1); val curr = pointFor(i); val midX = (prev.x + curr.x) / 2f; cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y) }
        }
        val fillPath = Path().apply { addPath(linePath); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
        drawPath(path = fillPath, brush = Brush.verticalGradient(listOf(Accent.copy(alpha = 0.22f), Color.Transparent)))
        drawPath(path = linePath, color = Accent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        valores.indices.forEach { i -> drawCircle(color = Accent, radius = 3.dp.toPx(), center = pointFor(i)) }
        drawCircle(color = Accent, radius = 6.dp.toPx(), center = pointFor(valores.lastIndex))

        meta?.let {
            val y = yFor(it)
            drawLine(color = GoalGreen, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
        }
    }
}