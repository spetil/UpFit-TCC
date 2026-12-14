package com.example.upfit.ui.screens.desafios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Security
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
import com.example.upfit.data.model.MissaoDiaria
import com.example.upfit.data.model.PerfilGamificacao
import com.example.upfit.ui.data.repository.SupabaseRepository
import com.example.upfit.ui.screens.diario.DiarioViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.example.upfit.ui.data.repository.MissaoDiariaLeituraDto

private val TextGray = Color(0xFF9E9E9E)
private val Fire = Color(0xFFFF9500)
private val ShieldGreen = Color(0xFF4CAF50)

@Composable
fun DesafiosScreen(
    vm: DiarioViewModel,
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var gamificacao by remember {
        mutableStateOf(PerfilGamificacao(streak = 0, recorde = 0, respiros = 0, dificuldade = "Padrão"))
    }
    var missoesBd by remember { mutableStateOf<List<MissaoDiaria>>(emptyList()) }
    // Mantém a data atual fixa até dar 00:00
    var dataAtual by remember { mutableStateOf(LocalDate.now()) }
    val dataHoje = remember(dataAtual) { dataAtual.format(DateTimeFormatter.ISO_LOCAL_DATE) }

    // Temporizador exato até a próxima meia-noite (00:00) para virar os desafios a cada 24h
    LaunchedEffect(dataAtual) {
        val agora = LocalDateTime.now()
        val proximaMeiaNoite = dataAtual.plusDays(1).atStartOfDay()
        val millisAteMeiaNoite = Duration.between(agora, proximaMeiaNoite).toMillis().coerceAtLeast(1000L)
        delay(millisAteMeiaNoite)
        dataAtual = LocalDate.now()
    }

    val carregarDados = {
        scope.launch {
            val diaCorrente = LocalDate.now()
            if (diaCorrente != dataAtual) {
                dataAtual = diaCorrente
            }
            val dataIso = diaCorrente.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val perfil = SupabaseRepository.buscarGamificacao()
            if (perfil != null) gamificacao = perfil
            missoesBd = SupabaseRepository.buscarMissoesDoDia(dataIso)
        }
    }

    LaunchedEffect(dataHoje) {
        carregarDados()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) carregarDados()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val dificuldadeAtualEnum = Dificuldade.entries.find { it.label == gamificacao.dificuldade } ?: Dificuldade.PADRAO
    val diaDoCicloAtual = remember(dataAtual, vm.diasSimulados) {
        (((dataAtual.plusDays(vm.diasSimulados.toLong()).toEpochDay() % 7) + 7) % 7).toInt() + 1
    }

    // Sorteia apenas 1 vez por data (00:00 -> 23:59) usando a semente fixa do dia
    val missoesSorteadasDoDia = remember(dificuldadeAtualEnum, diaDoCicloAtual, dataHoje) {
        gerarMissoesDoDia(dificuldadeAtualEnum, diaDoCicloAtual, dataHoje)
    }

    // Mescla as missões fixas do dia com o status concluído do Supabase
    val missoes = remember(missoesSorteadasDoDia, missoesBd) {
        missoesSorteadasDoDia.map { missaoOriginal ->
            val estaConcluidaNoBd = missoesBd.any { it.nome == missaoOriginal.titulo && it.concluida }
            missaoOriginal.copy(concluida = estaConcluidaNoBd)
        }
    }

    val streakState = StreakState(
        protegidoOntem = false,
        atual = gamificacao.streak,
        recorde = gamificacao.recorde,
        respirosDisponiveis = gamificacao.respiros
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(bottom = 24.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp)) {
            IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(
                text = "Desafios",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        StreakCard(streak = streakState, modifier = Modifier.padding(horizontal = 20.dp))

        Spacer(modifier = Modifier.height(24.dp))

        val concluidas = missoes.count { it.concluida }
        val total = missoes.size
        val progresso = if (total > 0) concluidas.toFloat() / total else 0f
        val porcentagemTexto = if (total > 0) "${(progresso * 100).toInt()}%" else "0%"

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progresso diário",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$concluidas/$total concluídas ($porcentagemTexto)",
                color = TextGray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progresso },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(8.dp).clip(RoundedCornerShape(50)),
            color = Color(0xFF4CAF50),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            missoes.forEach { missao ->
                MissaoCard(missao = missao)
            }
        }

        Text(
            text = "Os desafios renovam automaticamente todos os dias às 00:00. Missões concluídas ficam salvas em Diário > Missões.",
            style = MaterialTheme.typography.bodySmall,
            color = TextGray,
            modifier = Modifier.padding(horizontal = 20.dp).padding(top = 8.dp)
        )
    }
}

@Composable
private fun StreakCard(streak: StreakState, modifier: Modifier = Modifier) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (streak.protegidoOntem) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = ShieldGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "A sua sequência foi protegida ontem por um Respiro!",
                        color = ShieldGreen,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Fire)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${streak.atual}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(text = "dias seguidos", color = TextGray, style = MaterialTheme.typography.bodySmall)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFC107))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${streak.recorde}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(text = "recorde", color = TextGray, style = MaterialTheme.typography.bodySmall)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = ShieldGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${streak.respirosDisponiveis}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(text = "respiros", color = TextGray, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Ganhe 1 Respiro a cada 3 dias perfeitos (Máximo: 2). Com pelo menos 1 missão diária concluída, o seu Respiro é protegido.",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )
        }
    }
}

@Composable
private fun MissaoCard(missao: Missao) {
    val azulPrincipal = Color(0xFF1966FF)
    val azulFundoSuave = Color(0xFFE3F2FD)
    val azulTextoEscuro = Color(0xFF0D47A1)

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = when {
                missao.concluida -> azulFundoSuave
                missao.destaque -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = missao.concluida,
                onCheckedChange = null,
                enabled = false,
                colors = CheckboxDefaults.colors(
                    disabledCheckedColor = azulPrincipal,
                    disabledUncheckedColor = TextGray
                )
            )

            Spacer(modifier = Modifier.width(4.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (missao.destaque) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "DESAFIO DA SEMANA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB300),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = missao.titulo,
                    fontWeight = FontWeight.SemiBold,
                    color = if (missao.concluida) azulTextoEscuro else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (missao.concluida) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when {
                            missao.concluida -> azulPrincipal
                            missao.destaque -> Color(0xFFFFC107)
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "+${missao.xp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        missao.concluida -> Color.White
                        missao.destaque -> Color.Black
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }
        }
    }
}