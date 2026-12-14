package com.example.upfit.ui.screens.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upfit.ui.components.AccentRoxo
import java.time.DayOfWeek

@Composable
fun SeletorDiasSemana(
    selecionados: Set<DayOfWeek>,
    onChange: (Set<DayOfWeek>) -> Unit
) {
    val ordem = listOf(
        DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ordem.forEach { dia ->
            val ativo = dia in selecionados
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (ativo) AccentRoxo else Color(0xFFEDE7FB))
                    .clickable { onChange(if (ativo) selecionados - dia else selecionados + dia) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dia.inicial(),
                    color = if (ativo) MaterialTheme.colorScheme.surface else Color(0xFF3C3C43),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}