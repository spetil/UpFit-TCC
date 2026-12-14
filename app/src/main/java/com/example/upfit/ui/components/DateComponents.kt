package com.example.upfit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** dd/MM no ano atual, dd/MM/yyyy em outros anos. */
fun rotuloData(data: LocalDate): String {
    val padrao = if (data.year == LocalDate.now().year) "dd/MM" else "dd/MM/yyyy"
    return data.format(DateTimeFormatter.ofPattern(padrao))
}

/** "Hoje"/"Ontem"/"Amanhã" nos dias próximos, senão a data. */
fun rotuloDoDia(offset: Int): String = when (offset) {
    0 -> "Hoje"
    -1 -> "Ontem"
    1 -> "Amanhã"
    else -> rotuloData(LocalDate.now().plusDays(offset.toLong()))
}

/**
 * Seletor de dia: setas (anterior/próximo) + ícone de calendário pra pular
 * direto pra uma data distante. Usado em Metas, Sono e Missões.
 */
@Composable
fun DateNavigator(
    dayOffset: Int,
    onDayOffsetChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarCalendario by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onDayOffsetChange(dayOffset - 1) }) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Dia anterior")
        }
        Text(
            text = rotuloDoDia(dayOffset),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 80.dp)
        )
        IconButton(onClick = { onDayOffsetChange(dayOffset + 1) }) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Próximo dia")
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(onClick = { mostrarCalendario = true }) {
            Icon(Icons.Default.CalendarMonth, contentDescription = "Abrir calendário", tint = AzulPrimario)
        }
    }

    if (mostrarCalendario) {
        DatePickerDialogSimples(
            dataInicial = LocalDate.now().plusDays(dayOffset.toLong()),
            onConfirmar = { data ->
                onDayOffsetChange(ChronoUnit.DAYS.between(LocalDate.now(), data).toInt())
                mostrarCalendario = false
            },
            onDismiss = { mostrarCalendario = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialogSimples(
    dataInicial: LocalDate,
    onConfirmar: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = dataInicial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onConfirmar(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialogSimples(
    horaInicial: LocalTime,
    titulo: String = "Selecionar horário",
    onConfirmar: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = horaInicial.hour,
        initialMinute = horaInicial.minute,
        is24Hour = true
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .height(IntrinsicSize.Min)
                .background(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                )
                TimePicker(state = state)
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    TextButton(onClick = { onConfirmar(LocalTime.of(state.hour, state.minute)) }) { Text("OK") }
                }
            }
        }
    }
}