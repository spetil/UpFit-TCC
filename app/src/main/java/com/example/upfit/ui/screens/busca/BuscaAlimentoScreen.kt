package com.example.upfit.ui.screens.busca

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upfit.data.model.AlimentoConsumido
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.home.refeicoesPadrao
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

data class AlimentoUi(val nome: String, val kcalPor100g: Int, val categoria: String)

@Composable
fun BuscaAlimentoScreen(
    refeicao: String? = null,
    modoEdicao: Boolean = false,
    onBackClick: () -> Unit = {},
    onAlimentoSalvo: () -> Unit = onBackClick,
    viewModel: BuscaAlimentoViewModel = viewModel()
) {
    var query by remember { mutableStateOf("") }
    var maxKcal by remember { mutableStateOf<Int?>(null) }
    // Agora o valor do mapa guarda a gramatura (g) selecionada pelo usuário
    var selecionados by remember { mutableStateOf(mapOf<AlimentoUi, Int>()) }
    var mostrarDialogoRefeicao by remember { mutableStateOf(false) }

    // Estados para o diálogo de gramatura
    var alimentoParaGramatura by remember { mutableStateOf<AlimentoUi?>(null) }
    var gramasTexto by remember { mutableStateOf("100") }

    val scope = rememberCoroutineScope()

    // Carrega os alimentos já salvos na refeição quando entrar em modoEdicao
    LaunchedEffect(refeicao, modoEdicao) {
        if (modoEdicao && !refeicao.isNullOrBlank()) {
            val hoje = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val salvosHoje = SupabaseRepository.buscarAlimentosDoDia(hoje)
                .filter { it.refeicao.equals(refeicao, ignoreCase = true) }

            val mapaInicial = salvosHoje.associate { item ->
                val kcalBase = item.kcal.coerceAtLeast(1)
                AlimentoUi(
                    nome = item.nome,
                    kcalPor100g = kcalBase,
                    categoria = item.categoria
                ) to 100
            }
            selecionados = mapaInicial
        }
    }

    val salvarListaNoSupabase = { refEscolhida: String ->
        val targetDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        val listaEnvio = selecionados.map { (alim, gramas) ->
            val kcalCalculada = ((alim.kcalPor100g * gramas) / 100.0).roundToInt()
            AlimentoConsumido(
                nome = "${alim.nome} (${gramas}g)",
                kcal = kcalCalculada,
                categoria = alim.categoria,
                refeicao = refEscolhida,
                data = targetDate
            )
        }
        scope.launch {
            if (modoEdicao) {
                SupabaseRepository.limparAlimentosDaRefeicao(targetDate, refEscolhida)
            }

            val sucesso = if (listaEnvio.isEmpty()) {
                true
            } else {
                SupabaseRepository.salvarAlimentos(listaEnvio)
            }

            if (sucesso) {
                selecionados = emptyMap()
                onAlimentoSalvo()
            }
        }
    }

    LaunchedEffect(query, maxKcal) {
        viewModel.aplicarFiltroEPesquisa(query, maxKcal)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp)) {
            IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                text = when {
                    modoEdicao && refeicao != null -> "Editar - $refeicao"
                    refeicao != null -> "Adicionar - $refeicao"
                    else -> "Buscar alimento"
                },
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Procure por comida na TACO") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.carregando) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1966FF))
            }
        } else {
            val itensParaMostrar = remember(viewModel.alimentosExibidos, selecionados) {
                val selecionadosKeys = selecionados.keys.toList()
                (selecionadosKeys + viewModel.alimentosExibidos).distinctBy { it.nome }
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(itensParaMostrar) { alimento ->
                    val gramasAtuais = selecionados[alimento]

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                gramasTexto = (gramasAtuais ?: 100).toString()
                                alimentoParaGramatura = alimento
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = alimento.nome, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${alimento.kcalPor100g} kcal / 100g · ${alimento.categoria}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B6B6B)
                            )
                        }

                        if (gramasAtuais != null && gramasAtuais > 0) {
                            val kcalItem = ((alimento.kcalPor100g * gramasAtuais) / 100.0).roundToInt()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    gramasTexto = gramasAtuais.toString()
                                    alimentoParaGramatura = alimento
                                }
                            ) {
                                Text(
                                    text = "${gramasAtuais}g ($kcalItem kcal)",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1966FF),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Editar gramas",
                                    tint = Color(0xFF1966FF),
                                    modifier = Modifier.padding(start = 6.dp).size(18.dp)
                                )
                            }
                        } else {
                            IconButton(onClick = {
                                gramasTexto = "100"
                                alimentoParaGramatura = alimento
                            }) {
                                Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color(0xFF1966FF))
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFEDEDED))
                }
            }
        }

        if (selecionados.isNotEmpty() || modoEdicao) {
            val totalKcal = selecionados.entries.sumOf { ((it.key.kcalPor100g * it.value) / 100.0).roundToInt() }
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${selecionados.size} itens selecionados", fontWeight = FontWeight.Bold)
                        Text("$totalKcal kcal totais", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            if (refeicao != null) {
                                salvarListaNoSupabase(refeicao)
                            } else {
                                mostrarDialogoRefeicao = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1966FF))
                    ) {
                        Text("Concluir")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.paginaAnterior(query, maxKcal) },
                enabled = viewModel.paginaAtual > 1
            ) { Text("Anterior") }
            Text(
                text = "Página ${viewModel.paginaAtual} de ${viewModel.totalPaginas}",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(
                onClick = { viewModel.proximaPagina(query, maxKcal) },
                enabled = viewModel.paginaAtual < viewModel.totalPaginas
            ) { Text("Próxima") }
        }
    }

    // Diálogo para informar a quantidade em gramas (g)
    alimentoParaGramatura?.let { alimento ->
        val gramasDigitadas = gramasTexto.toIntOrNull() ?: 0
        val kcalPreview = ((alimento.kcalPor100g * gramasDigitadas) / 100.0).roundToInt()

        AlertDialog(
            onDismissRequest = { alimentoParaGramatura = null },
            title = {
                Text(text = alimento.nome, style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = gramasTexto,
                        onValueChange = { novo ->
                            if (novo.all { it.isDigit() } && novo.length <= 4) {
                                gramasTexto = novo
                            }
                        },
                        label = { Text("Quantidade consumida (g)") },
                        suffix = { Text("g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Valor proporcional: $kcalPreview kcal (Base TACO: ${alimento.kcalPor100g} kcal/100g)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B6B6B)
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = gramasDigitadas > 0,
                    onClick = {
                        selecionados = selecionados + (alimento to gramasDigitadas)
                        alimentoParaGramatura = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1966FF))
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                Row {
                    if (selecionados.containsKey(alimento)) {
                        TextButton(
                            onClick = {
                                selecionados = selecionados - alimento
                                alimentoParaGramatura = null
                            }
                        ) {
                            Text("Remover", color = Color.Red)
                        }
                    }
                    TextButton(onClick = { alimentoParaGramatura = null }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }

    if (mostrarDialogoRefeicao) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRefeicao = false },
            confirmButton = {},
            title = { Text("Para qual refeição?") },
            text = {
                Column {
                    refeicoesPadrao.forEach { nomeRefeicao ->
                        Text(
                            text = nomeRefeicao,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    mostrarDialogoRefeicao = false
                                    salvarListaNoSupabase(nomeRefeicao)
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        )
    }
}