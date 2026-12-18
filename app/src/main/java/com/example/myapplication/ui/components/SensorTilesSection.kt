package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.Esp32Data

@Composable
fun SensorTilesSection(data: Esp32Data) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "THÔNG SỐ CẢM BIẾN",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3x2 Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tempColor = if (data.temp != null && data.temp > data.tempHigh) Color(0xFFC9801A) else MaterialTheme.colorScheme.onSurface
                    SensorTile(
                        label = "Nhiệt độ",
                        value = if (data.temp != null) "${data.temp}°C" else "Lỗi",
                        valueColor = tempColor,
                        modifier = Modifier.weight(1f)
                    )

                    SensorTile(
                        label = "Độ ẩm KK",
                        value = if (data.hum != null) "${data.hum}%" else "--",
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    val soilColor = when {
                        data.soil < data.soilLow -> Color(0xFFC9801A)
                        data.soil > data.soilHigh -> Color(0xFF2E8B57)
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    SensorTile(
                        label = "Độ ẩm đất",
                        value = "${data.soil}%",
                        valueColor = soilColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rainText = if (data.rain == 1) "Có mưa" else "Khô"
                    val rainColor = if (data.rain == 1) Color(0xFF2F7FD1) else Color(0xFF2E8B57)
                    SensorTile(
                        label = "Thời tiết",
                        value = rainText,
                        valueColor = rainColor,
                        modifier = Modifier.weight(1f)
                    )

                    val fireText = if (data.fire == 1) "CÓ LỬA" else "An toàn"
                    val fireColor = if (data.fire == 1) Color(0xFFC73E3A) else Color(0xFF2E8B57)
                    SensorTile(
                        label = "Báo cháy",
                        value = fireText,
                        valueColor = fireColor,
                        modifier = Modifier.weight(1f)
                    )

                    val rssiText = if (data.rssi != null) "${data.rssi} dBm" else "AP"
                    SensorTile(
                        label = "WiFi RSSI",
                        value = rssiText,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SensorTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
