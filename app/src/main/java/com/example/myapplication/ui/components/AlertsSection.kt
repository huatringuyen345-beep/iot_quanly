package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.domain.AlertItem
import com.example.myapplication.domain.AlertType

@Composable
fun AlertsSection(
    alerts: List<AlertItem>,
    onDeviceControl: (String, Int) -> Unit,
    onSnooze: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "CẢNH BÁO VÀ YÊU CẦU XỬ LÝ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE0F2E8), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "✔ Hệ thống đang ổn định — không có yêu cầu mới",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E8B57)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (alert in alerts) {
                        AlertCard(
                            alert = alert,
                            onDeviceControl = onDeviceControl,
                            onSnooze = onSnooze
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertCard(
    alert: AlertItem,
    onDeviceControl: (String, Int) -> Unit,
    onSnooze: (String) -> Unit
) {
    val (borderColor, bgColor, textColor) = when (alert.type) {
        AlertType.DANGER -> Triple(Color(0xFFC73E3A), Color(0xFFFAE4E2), Color(0xFFC73E3A))
        AlertType.WARN -> Triple(Color(0xFFC9801A), Color(0xFFFBF0DC), Color(0xFF9A5E00))
        AlertType.RAIN -> Triple(Color(0xFF2F7FD1), Color(0xFFE1EEFB), Color(0xFF1B599E))
        AlertType.OK -> Triple(Color(0xFF2E8B57), Color(0xFFE0F2E8), Color(0xFF1E633C))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, shape = RoundedCornerShape(8.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = alert.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = alert.description,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                alert.primaryAction?.let { action ->
                    val btnBg = if (action.targetState == 1) Color(0xFF10B981) else Color(0xFFEF4444)
                    Button(
                        onClick = { onDeviceControl(action.device, action.targetState) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = btnBg)
                    ) {
                        Text(
                            text = action.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                if (alert.allowSnooze) {
                    OutlinedButton(
                        onClick = { onSnooze(alert.key) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Bỏ qua 1p", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
