package com.example.upfit.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val TextGray = Color(0xFF6B6B6B)
private val CardBg = Color.White

/**
 * Tela "Mais" - não existia print no protótipo do Figma pra essa aba,
 * então montei do zero seguindo o mesmo padrão visual das outras (cards
 * brancos arredondados, mesma paleta). Se você desenhar essa tela depois,
 * me manda o print que eu ajusto pra bater certinho.
 */
@Composable
fun MaisScreen(
    userName: String = "Lucas",
    userEmail: String = "lucas@example.com",
    onTabSelected: (HomeTab) -> Unit = {},
    onSearchFoodClick: () -> Unit = {},
    onPerfilClick: () -> Unit = {},
    onNotificacoesClick: () -> Unit = {},
    onPreferenciasClick: () -> Unit = {},
    onAjudaClick: () -> Unit = {},
    onTermosClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    TabScaffold(
        selectedTab = HomeTab.PERFIL,
        onTabSelected = onTabSelected,
        onSearchClick = onSearchFoodClick
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Mais", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(20.dp))

        // Cabeçalho com o usuário - clicável, leva pro Perfil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .clickable { onPerfilClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3D9F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1966FF))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = userName, fontWeight = FontWeight.SemiBold)
                Text(text = userEmail, style = MaterialTheme.typography.bodySmall, color = TextGray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        MaisMenuItem(icon = Icons.Default.Person, label = "Perfil", onClick = onPerfilClick)
        MaisMenuItem(icon = Icons.Default.Notifications, label = "Notificações", onClick = onNotificacoesClick)
        MaisMenuItem(icon = Icons.Default.Settings, label = "Preferências do app", onClick = onPreferenciasClick)
        MaisMenuItem(icon = Icons.Default.HelpOutline, label = "Ajuda e suporte", onClick = onAjudaClick)
        MaisMenuItem(icon = Icons.Default.PrivacyTip, label = "Termos e Privacidade", onClick = onTermosClick)

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color(0xFFEDEDED))
        Spacer(modifier = Modifier.height(16.dp))

        MaisMenuItem(
            icon = Icons.AutoMirrored.Filled.Logout,
            label = "Sair",
            labelColor = Color(0xFFE53935),
            onClick = onLogoutClick
        )
    }
}

@Composable
private fun MaisMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    labelColor: Color = Color(0xFF1C1C1E)
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = labelColor)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, color = labelColor, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820)
@Composable
private fun MaisScreenPreview() {
    MaisScreen()
}