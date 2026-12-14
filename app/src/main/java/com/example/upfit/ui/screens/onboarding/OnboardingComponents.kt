package com.example.upfit.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val BluePrimary = Color(0xFF1966FF)
private val ProgressTrack = Color(0xFFE3D9F5)
private val BorderIdle = Color(0xFFDDDDDD)
private val BoxSelectedBg = Color(0xFFF2F0FB)

/**
 * Cabeçalho padrão das telas de onboarding: seta de voltar (opcional),
 * título e barra de progresso, iguais aos prints do Figma.
 */
@Composable
fun OnboardingTopBar(
    title: String,
    progress: Float, // 0f..1f
    onBackClick: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            onBackClick?.let {
                IconButton(onClick = it, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
            color = BluePrimary,
            trackColor = ProgressTrack
        )
    }
}

/**
 * Caixa de seleção única (círculo/radio), usada em Sexo e Meta semanal.
 */
@Composable
fun RadioOptionRow(
    label: String,
    subLabel: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) BoxSelectedBg else Color.Transparent)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) BluePrimary else BorderIdle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontWeight = FontWeight.SemiBold)
            subLabel?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A8A8E))
            }
        }
        RadioButton(selected = selected, onClick = onClick)
    }
}

/**
 * Caixa de seleção múltipla (checkbox), usada na tela de Objetivos.
 */
@Composable
fun CheckboxOptionRow(
    label: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) BoxSelectedBg else Color.Transparent)
            .border(
                width = if (checked) 2.dp else 1.dp,
                color = if (checked) BluePrimary else BorderIdle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Checkbox(checked = checked, onCheckedChange = { onClick() })
    }
}