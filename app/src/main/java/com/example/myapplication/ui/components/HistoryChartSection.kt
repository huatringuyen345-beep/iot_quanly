package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.HistoryPoint

@Composable
fun HistoryChartSection(history: List<HistoryPoint>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "DIỄN BIẾN GẦN ĐÂY",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(134.dp)) {
                    val w = size.width
                    val h = size.height
                    val pad = 6.dp.toPx()
                    val maxPoints = 80

                    // Draw grid lines
                    val gridColor = Color.LightGray.copy(alpha = 0.3f)
                    for (i in 0..4) {
                        val y = pad + (h - 2 * pad) * i / 4f
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    if (history.isEmpty()) return@Canvas

                    fun drawSeries(values: List<Float?>, color: Color) {
                        val path = Path()
                        var started = false

                        values.forEachIndexed { i, value ->
                            if (value != null) {
                                val x = w * i / (maxPoints - 1).coerceAtLeast(1)
                                val clampedVal = value.coerceIn(0f, 100f)
                                val y = h - pad - (clampedVal / 100f) * (h - 2 * pad)

                                if (!started) {
                                    path.moveTo(x, y)
                                    started = true
                                } else {
                                    path.lineTo(x, y)
                                }
                            } else {
                                started = false
                            }
                        }

                        if (started) {
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = 2.5f.dp.toPx())
                            )
                        }
                    }

                    drawSeries(history.map { it.soil }, Color(0xFF2F7FD1)) // Soil moisture (Water blue)
                    drawSeries(history.map { it.temp }, Color(0xFFC9801A)) // Temperature (Amber)
                    drawSeries(history.map { it.batPct }, Color(0xFF2E8B57)) // Battery (Green)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                LegendItem(color = Color(0xFF2F7FD1), label = "Độ ẩm đất %")
                LegendItem(color = Color(0xFFC9801A), label = "Nhiệt độ °C")
                LegendItem(color = Color(0xFF2E8B57), label = "Pin %")
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp, 4.dp)
                .background(color, shape = RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
