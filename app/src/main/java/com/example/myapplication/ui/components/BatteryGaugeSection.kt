package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.Esp32Data
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BatteryGaugeSection(data: Esp32Data) {
    val hasBat = (data.bat != null && data.batStatus != "NO BAT")
    val pct = if (hasBat) data.batPct.coerceIn(0, 100) else 0
    val color = when {
        !hasBat -> Color.Gray
        pct <= 15 -> Color(0xFFC73E3A)
        pct <= 40 -> Color(0xFFC9801A)
        else -> Color(0xFF2E8B57)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "PIN 18650",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Arc Gauge Canvas
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(140.dp, 110.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val diameter = size.width - strokeWidth
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                        val arcSize = Size(diameter, diameter)

                        // Base Arc (Gray background)
                        drawArc(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Progress Arc
                        val sweep = 180f * (pct / 100f)
                        drawArc(
                            color = color,
                            startAngle = 180f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Ticks for 0, 25, 50, 75, 100
                        val cx = size.width / 2
                        val cy = size.width / 2
                        for (p in 0..100 step 25) {
                            val angleRad = Math.toRadians(-180.0 + p * 1.8)
                            val r1 = (diameter / 2) - 12.dp.toPx()
                            val r2 = (diameter / 2) - 4.dp.toPx()
                            val x1 = cx + (r1 * cos(angleRad)).toFloat()
                            val y1 = cy + (r1 * sin(angleRad)).toFloat()
                            val x2 = cx + (r2 * cos(angleRad)).toFloat()
                            val y2 = cy + (r2 * sin(angleRad)).toFloat()

                            drawLine(
                                color = Color.Gray,
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = 2.dp.toPx()
                            )
                        }

                        // Needle Line
                        val needleAngle = -90f + (pct * 1.8f)
                        rotate(degrees = needleAngle, pivot = Offset(cx, cy)) {
                            drawLine(
                                color = Color.DarkGray,
                                start = Offset(cx, cy),
                                end = Offset(cx, cy - (diameter / 2) + 16.dp.toPx()),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        // Needle center dot
                        drawCircle(
                            color = Color.DarkGray,
                            radius = 6.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Stats Text Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasBat) "$pct%" else "--%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = color
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (hasBat)
                            "${String.format(Locale.US, "%.2f", data.bat)} V (1S Li-ion)"
                        else
                            "Chưa gắn pin",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Chip Badge
                    val chipBg = when (data.batStatus) {
                        "LOW" -> Color(0xFFFAE4E2)
                        "NO BAT" -> Color.LightGray
                        else -> Color(0xFFE0F2E8)
                    }
                    val chipTextColor = when (data.batStatus) {
                        "LOW" -> Color(0xFFC73E3A)
                        "NO BAT" -> Color.DarkGray
                        else -> Color(0xFF2E8B57)
                    }

                    Box(
                        modifier = Modifier
                            .background(chipBg, shape = RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = data.batStatus,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipTextColor
                        )
                    }
                }
            }
        }
    }
}
