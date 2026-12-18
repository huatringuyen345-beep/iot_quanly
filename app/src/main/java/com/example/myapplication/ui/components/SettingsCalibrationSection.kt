package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.Esp32Data
import com.example.myapplication.ui.Esp32UiState

@Composable
fun SettingsCalibrationSection(
    uiState: Esp32UiState,
    onFormChange: (soilLow: String, soilHigh: String, tempHigh: String, tempLow: String) -> Unit,
    onSaveSettings: (soilLow: String, soilHigh: String, tempHigh: String, tempLow: String) -> Unit,
    onCalibrate: (type: String) -> Unit
) {
    val data: Esp32Data = uiState.data

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "CÀI ĐẶT NGƯỠNG & HIỆU CHUẨN",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2x2 Form grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.formSoilLow,
                    onValueChange = {
                        onFormChange(it, uiState.formSoilHigh, uiState.formTempHigh, uiState.formTempLow)
                    },
                    label = { Text("Đất khô, bơm khi dưới (%)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = uiState.formSoilHigh,
                    onValueChange = {
                        onFormChange(uiState.formSoilLow, it, uiState.formTempHigh, uiState.formTempLow)
                    },
                    label = { Text("Đủ ẩm, tắt bơm trên (%)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.formTempHigh,
                    onValueChange = {
                        onFormChange(uiState.formSoilLow, uiState.formSoilHigh, it, uiState.formTempLow)
                    },
                    label = { Text("Nóng, quạt trên (°C)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = uiState.formTempLow,
                    onValueChange = {
                        onFormChange(uiState.formSoilLow, uiState.formSoilHigh, uiState.formTempHigh, it)
                    },
                    label = { Text("Mát, tắt quạt dưới (°C)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    onSaveSettings(
                        uiState.formSoilLow,
                        uiState.formSoilHigh,
                        uiState.formTempHigh,
                        uiState.formTempLow
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B6E))
            ) {
                Text("Lưu ngưỡng cài đặt", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Hiệu chuẩn đất: khô = ${data.dry}, ướt = ${data.wet} (ADC đang đọc: ${data.rawSoil})",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onCalibrate("dry") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Lấy mốc KHÔ (Ngoài KK)", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { onCalibrate("wet") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Lấy mốc ƯỚT (Nhúng nước)", fontSize = 11.sp)
                }
            }
        }
    }
}
