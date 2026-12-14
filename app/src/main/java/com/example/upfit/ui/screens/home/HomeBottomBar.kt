package com.example.upfit.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val NavBlue = Color(0xFF1966FF)

enum class HomeTab(val label: String) {
    PAINEL("Painel"),
    METAS("Metas"),
    DESAFIOS("Desafios"),
    DIARIO("Diário"),
    PERFIL("Perfil") // <-- ALTERADO DE "MAIS" PARA "PERFIL"
}

@Composable
fun HomeBottomBar(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(NavBlue)
            .padding(top = 16.dp, bottom = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surface)
                .clickableNoRipple(onSearchClick)
                .padding(horizontal = 16.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF8A8A8E))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Procure por comida", color = Color(0xFF8A8A8E))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { tab ->
                val icon = when (tab) {
                    HomeTab.PAINEL -> Icons.Default.Dashboard
                    HomeTab.METAS -> Icons.Default.TrackChanges
                    HomeTab.DESAFIOS -> Icons.Default.LocalFireDepartment
                    HomeTab.DIARIO -> Icons.Default.MonitorHeart
                    HomeTab.PERFIL -> Icons.Default.Person // <-- ÍCONE DE PESSOA AQUI
                }
                val selected = tab == selectedTab

                if (tab == HomeTab.DESAFIOS) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickableNoRipple { onTabSelected(tab) }
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-18).dp)
                                .size(60.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = icon, contentDescription = tab.label, tint = Color(0xFFFF9500), modifier = Modifier.size(32.dp))
                        }
                        Text(
                            text = tab.label, color = MaterialTheme.colorScheme.surface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            style = MaterialTheme.typography.labelSmall, modifier = Modifier.offset(y = (-14).dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickableNoRipple { onTabSelected(tab) }
                    ) {
                        Icon(imageVector = icon, contentDescription = tab.label, tint = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label, color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    val interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    return this.then(Modifier.clickable(interactionSource = interactionSource, indication = null, onClick = onClick))
}