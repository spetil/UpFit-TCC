package com.example.upfit.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Straighten // Fita métrica em vez de balança
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class DiarioAtalho(val label: String, val icon: ImageVector)

private val atalhosIniciais = listOf(
    DiarioAtalho("Peso e Medidas", Icons.Default.Straighten),
    DiarioAtalho("Alarme", Icons.Default.Alarm),
    DiarioAtalho("Medicação", Icons.Default.Medication),
    DiarioAtalho("Sono", Icons.Default.NightsStay),
    DiarioAtalho("Exercício", Icons.Default.FitnessCenter),
    DiarioAtalho("Missões", Icons.Default.Checklist),
    DiarioAtalho("Conquistas", Icons.Default.EmojiEvents)
)

@Composable
fun DiarioScreen(
    onTabSelected: (HomeTab) -> Unit = {},
    onSearchFoodClick: () -> Unit = {},
    onDoencasClick: () -> Unit = {},
    onAtalhoClick: (String) -> Unit = {}
) {
    var atalhosList by remember { mutableStateOf(atalhosIniciais) }
    var editMode by remember { mutableStateOf(false) }
    var atalhoSelecionado by remember { mutableStateOf<DiarioAtalho?>(null) }

    TabScaffold(
        selectedTab = HomeTab.DIARIO,
        onTabSelected = onTabSelected,
        onSearchClick = onSearchFoodClick
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Diário",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hoje",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (editMode) {
                    Text(
                        text = if (atalhoSelecionado == null) "Toque num botão para selecionar" else "Toque noutro botão para trocar",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    editMode = !editMode
                    atalhoSelecionado = null
                },
                shape = RoundedCornerShape(50)
            ) {
                Text(if (editMode) "Concluir" else "Editar")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val resumoPages = listOf("doencas")
        val pagerState = rememberPagerState(pageCount = { resumoPages.size })

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
            when (resumoPages[page]) {
                "doencas" -> DoencasCard(onClick = onDoencasClick)
            }
        }

        if (resumoPages.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(resumoPages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        atalhosList.chunked(3).forEachIndexed { index, linha ->
            if (index > 0) Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                linha.forEach { atalho ->
                    val isSelected = atalhoSelecionado == atalho

                    DiarioAtalhoCard(
                        atalho = atalho,
                        editMode = editMode,
                        isSelected = isSelected,
                        onClick = {
                            if (editMode) {
                                when (atalhoSelecionado) {
                                    null -> atalhoSelecionado = atalho
                                    atalho -> atalhoSelecionado = null
                                    else -> {
                                        val novaLista = atalhosList.toMutableList()
                                        val index1 = novaLista.indexOf(atalhoSelecionado)
                                        val index2 = novaLista.indexOf(atalho)

                                        novaLista[index1] = atalho
                                        novaLista[index2] = atalhoSelecionado!!

                                        atalhosList = novaLista
                                        atalhoSelecionado = null
                                    }
                                }
                            } else {
                                val destino = if (atalho.label == "Peso e Medidas") "Medidas" else atalho.label
                                onAtalhoClick(destino)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - linha.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DoencasCard(onClick: () -> Unit) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Doenças",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = Color(0xFFFF4B4B),
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
private fun DiarioAtalhoCard(
    atalho: DiarioAtalho,
    editMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else if (editMode) MaterialTheme.colorScheme.outlineVariant else Color.Transparent
    val borderWidth = if (isSelected) 2.dp else if (editMode) 1.dp else 0.dp
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface

    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        modifier = modifier
            .height(110.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .border(borderWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = atalho.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = atalho.icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            if (editMode && !isSelected) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820)
@Composable
private fun DiarioScreenPreview() {
    DiarioScreen()
}