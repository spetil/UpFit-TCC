package com.example.upfit.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.upfit.ui.components.NotificacoesDialog
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.data.repository.NutricaoRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val CardBg = Color.White
private val TextGray = Color(0xFF6B6B6B)



@Composable
fun HomeScreen(
    onAvatarClick: () -> Unit = {},
    onCaloriasClick: () -> Unit = {},
    onPesoClick: () -> Unit = {},
    onSearchFoodClick: () -> Unit = {},
    onTabSelected: (HomeTab) -> Unit = {}
) {
    var showNotifications by remember { mutableStateOf(false) }

    // --- ESTADOS DO BANCO DE DADOS ---
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var comidaCal by remember { mutableIntStateOf(0) }
    var passosAtual by remember { mutableIntStateOf(0) }
    var exercicioCal by remember { mutableIntStateOf(0) }
    var exercicioHoras by remember { mutableDoubleStateOf(0.0) }
    var pesoHistorico by remember { mutableStateOf<List<Float>>(emptyList()) }
    var streakCount by remember { mutableIntStateOf(0) }

    val metaCaloriasAtual by NutricaoRepository.metaCaloriasFlow.collectAsState()

    LaunchedEffect(Unit) {
        NutricaoRepository.buscarMetaCalorias()
    }

    val passosMeta = 20000

    val carregarDados = {
        scope.launch {
            val hoje = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

            val alimentos = SupabaseRepository.buscarAlimentosDoDia(hoje)
            comidaCal = alimentos.sumOf { it.kcal }

            passosAtual = SupabaseRepository.obterPassosDoDia(hoje)

            val exerciciosHoje = SupabaseRepository.obterExercicios().filter { it.data == hoje }
            exercicioCal = exerciciosHoje.sumOf { it.calorias }
            val totalMinutos = exerciciosHoje.sumOf { it.duracaoMin }
            exercicioHoras = String.format("%.2f", totalMinutos / 60.0).replace(",", ".").toDouble()

            val todasAsMedidas = SupabaseRepository.obterMedidas()
            pesoHistorico = todasAsMedidas
                .filter { it.nome.equals("Peso", ignoreCase = true) }
                .sortedBy { it.data }
                .map { it.valor }

            val gamificacao = SupabaseRepository.buscarGamificacao()
            if (gamificacao != null) streakCount = gamificacao.streak
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) carregarDados() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    TabScaffold(
        selectedTab = HomeTab.PAINEL,
        onTabSelected = onTabSelected,
        onSearchClick = onSearchFoodClick
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        HomeTopBar(
            streakCount = streakCount,
            onAvatarClick = onAvatarClick,
            onNotificationsClick = { showNotifications = true }
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = "Hoje", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))

        val summaryPages = listOf("calorias")
        val pagerState = rememberPagerState(pageCount = { summaryPages.size })

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
            when (summaryPages[page]) {
                "calorias" -> CaloriasCard(
                    meta = metaCaloriasAtual,
                    comida = comidaCal,
                    exercicioCal = exercicioCal, // <- Passando as calorias reais do exercício para o card
                    restante = metaCaloriasAtual - comidaCal + exercicioCal,
                    onClick = onCaloriasClick
                )
            }
        }

        if (summaryPages.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(summaryPages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color(0xFF1966FF) else Color(0xFFE3D9F5))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            PassosCard(
                atual = passosAtual,
                meta = passosMeta,
                modifier = Modifier.weight(1f)
            )
            ExercicioCard(
                calorias = exercicioCal,
                horas = exercicioHoras,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PesoCard(historico = pesoHistorico, onClick = onPesoClick)
    }

}

@Composable
private fun HomeTopBar(titulo: String = "TCC",
                       streakCount: Int? = null,
                       onAvatarClick: () -> Unit = {},
                       onNotificationsClick: (() -> Unit)? = null,
                       onStreakClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var streakSupabase by remember { mutableStateOf(0) }
    var mostrarNotificacoes by remember { mutableStateOf(false) }

    // Busca o streak atualizado do Supabase caso não seja passado diretamente
    LaunchedEffect(Unit) {
        scope.launch {
            streakSupabase = SupabaseRepository.obterStreakAtual()
        }
    }

    val streakExibido = if (streakSupabase > 0) streakSupabase else (streakCount ?: 0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar do Usuário
        IconButton(onClick = onAvatarClick) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Título central
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Lado direito: Fogo (Streak) + Sininho de Notificações
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Indicador de Fogo (Dias Seguidos)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onStreakClick() }
            ) {
                Text("🔥", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$streakExibido",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Ícone de Notificação (Sininho)
            IconButton(onClick = {
                mostrarNotificacoes = true
                onNotificationsClick?.invoke()
            }) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notificações",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    // Abre a Central de Alertas ao clicar no sininho
    if (mostrarNotificacoes) {
        NotificacoesDialog(
            onDismiss = { mostrarNotificacoes = false }
        )
    }
}

@Composable
private fun CaloriasCard(meta: Int, comida: Int, exercicioCal: Int, restante: Int, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Calorias", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "Restante = Meta - Alimentação + Exercício",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                CalorieDonutChart(
                    metaBasicaCal = meta,
                    comidaCal = comida,
                    exercicioCal = exercicioCal, // <- Usando o valor dinâmico obtido do Supabase
                    caloriasRestante = restante
                )

                Spacer(modifier = Modifier.width(20.dp))

                Column {
                    CalorieInfoRow(label = "Meta básica", value = "$meta")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalorieInfoRow(label = "Comida", value = "$comida")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalorieInfoRow(label = "Exercício", value = "+$exercicioCal")
                }
            }
        }
    }
}

@Composable
private fun CalorieInfoRow(label: String, value: String) {
    Column {
        Text(text = value, fontWeight = FontWeight.SemiBold)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextGray)
    }
}

@Composable
private fun PassosCard(atual: Int, meta: Int, modifier: Modifier = Modifier) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Passos", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "$atual", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "Meta: ${String.format("%,d", meta).replace(",", ".")} passos",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (atual.toFloat() / meta).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                color = Color(0xFFFF3B30),
                trackColor = Color(0xFFE3D9F5)
            )
        }
    }
}

@Composable
private fun ExercicioCard(calorias: Int, horas: Double, modifier: Modifier = Modifier) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Exercício", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFF9500))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "$calorias cal", fontWeight = FontWeight.SemiBold)
            }
            Text(text = "${horas} hr", style = MaterialTheme.typography.bodySmall, color = TextGray)
        }
    }
}

@Composable
private fun PesoCard(historico: List<Float>, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Peso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            WeightLineChart(
                values = historico,
                modifier = Modifier.fillMaxWidth().height(100.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tem uma meta de peso? Veja seu progresso mais recente aqui.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
            )
        }
    }
}