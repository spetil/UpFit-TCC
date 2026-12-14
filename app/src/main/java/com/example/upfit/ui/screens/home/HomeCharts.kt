package com.example.upfit.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// NOTA: gráficos feitos "na mão" com Canvas pra não trazer uma lib de charts só
// pra essas duas telas. Se RF06/RF15 crescer (mais gráficos no Dashboard), vale
// avaliar trocar por uma lib tipo Vico (com.patrykandpatrick.vico) - já deixei
// comentada como opção no build.gradle.kts lá na Etapa 0.

/**
 * Anel de calorias: comida (azul) + exercício (laranja) somados sobre o track,
 * com o valor "restante" no centro. Replica o card "Calorias" do Painel_1.png.
 */
@Composable
fun CalorieDonutChart(
    metaBasicaCal: Int,
    comidaCal: Int,
    exercicioCal: Int,
    caloriasRestante: Int,
    modifier: Modifier = Modifier
) {
    val trackColor = Color(0xFFE3D9F5)
    val comidaColor = Color(0xFF1966FF)
    val exercicioColor = Color(0xFFFF9500)

    val total = (metaBasicaCal + exercicioCal).coerceAtLeast(1)
    val comidaSweep = 360f * (comidaCal.toFloat() / total)
    val exercicioSweep = 360f * (exercicioCal.toFloat() / total)

    Box(modifier = modifier.size(140.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val strokeWidth = 18.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val arcSize = Size(diameter, diameter)

            // Track de fundo (círculo completo)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Fatia "comida"
            drawArc(
                color = comidaColor,
                startAngle = -90f,
                sweepAngle = comidaSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Fatia "exercício", encostada na ponta da fatia de comida
            drawArc(
                color = exercicioColor,
                startAngle = -90f + comidaSweep,
                sweepAngle = exercicioSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$caloriasRestante",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Restante",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6B6B6B)
            )
        }
    }
}

/**
 * Linha de evolução do peso. Curva simples ligando os pontos (sem lib externa),
 * com o último ponto destacado - igual ao card "Peso" do Painel_1.png.
 */
@Composable
fun WeightLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF2E7D5B)
) {
    if (values.size < 2) return

    val min = values.min()
    val max = values.max()
    val range = (max - min).takeIf { it > 0f } ?: 1f

    Canvas(modifier = modifier) {
        val stepX = size.width / (values.size - 1)

        fun pointFor(index: Int): Offset {
            val normalized = (values[index] - min) / range // 0f..1f
            val y = size.height - (normalized * size.height)
            return Offset(index * stepX, y)
        }

        val path = Path().apply {
            moveTo(pointFor(0).x, pointFor(0).y)
            for (i in 1 until values.size) {
                val prev = pointFor(i - 1)
                val curr = pointFor(i)
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        // Linhas de grade horizontais (decorativas, iguais ao print)
        val gridColor = Color(0xFFE0E0E0)
        repeat(3) { i ->
            val y = size.height * (i + 1) / 4f
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }

        drawPath(path = path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

        val lastPoint = pointFor(values.lastIndex)
        drawCircle(color = lineColor, radius = 6.dp.toPx(), center = lastPoint)
    }
}