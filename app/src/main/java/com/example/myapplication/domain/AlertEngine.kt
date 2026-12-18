package com.example.myapplication.domain

import com.example.myapplication.data.model.Esp32Data

enum class AlertType {
    DANGER, WARN, RAIN, OK
}

data class AlertAction(
    val label: String,
    val device: String,
    val targetState: Int,
    val isPrimary: Boolean = true
)

data class AlertItem(
    val key: String,
    val type: AlertType,
    val title: String,
    val description: String,
    val logMessage: String,
    val urgent: Boolean,
    val primaryAction: AlertAction? = null,
    val allowSnooze: Boolean = true
)

object AlertEngine {

    fun evaluateAlerts(
        data: Esp32Data,
        snoozeMap: Map<String, Long>,
        nowMs: Long = System.currentTimeMillis()
    ): List<AlertItem> {
        val list = mutableListOf<AlertItem>()
        val isAuto = (data.auto == 1)

        // 1) Cháy (Ưu tiên cao nhất)
        if (data.fire == 1) {
            val buzzerOn = (data.buzzer == 1)
            list.add(
                AlertItem(
                    key = "fire",
                    type = AlertType.DANGER,
                    title = "🚨 PHÁT HIỆN CÓ LỬA!",
                    description = if (buzzerOn)
                        "Còi K4 đang hú báo động. Hãy kiểm tra hiện trường ngay!"
                    else
                        "Còi K4 đang tắt. Hãy kiểm tra khu vực!",
                    logMessage = "PHÁT HIỆN CHÁY tại cảm biến GPIO 35!",
                    urgent = true,
                    primaryAction = AlertAction(
                        label = if (buzzerOn) "TẮT CÒI TẠM" else "BẬT CÒI",
                        device = "buzzer",
                        targetState = if (buzzerOn) 0 else 1
                    ),
                    allowSnooze = false
                )
            )
        }

        // Helper check for snooze
        fun isSnoozed(key: String): Boolean {
            val snoozeUntil = snoozeMap[key] ?: 0L
            return snoozeUntil > nowMs
        }

        // 2) Pin yếu
        if (data.batStatus == "LOW" && !isSnoozed("bat_low")) {
            list.add(
                AlertItem(
                    key = "bat_low",
                    type = AlertType.WARN,
                    title = "⚠️ Pin yếu (${data.batPct}%)",
                    description = "Điện áp ${data.bat?.let { String.format(java.util.Locale.US, "%.2f", it) } ?: "--"} V. Hãy sạc pin sớm để mạch không bị tắt giữa chừng.",
                    logMessage = "Pin yếu ${data.batPct}%.",
                    urgent = false,
                    allowSnooze = true
                )
            )
        }

        // 3) Đất khô, trời không mưa, bơm đang tắt
        if (data.soil < data.soilLow && data.rain == 0 && data.pump == 0 && !isSnoozed("dry_pump")) {
            list.add(
                AlertItem(
                    key = "dry_pump",
                    type = AlertType.WARN,
                    title = "💧 ĐẤT ĐANG KHÔ (${data.soil}%)",
                    description = if (isAuto)
                        "Hệ thống tự động sắp bật máy bơm K2."
                    else
                        "Yêu cầu bạn xác nhận BẬT máy bơm (K2) để tưới cây.",
                    logMessage = "Đất khô (${data.soil}%) → Yêu cầu bật máy bơm.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "BẬT MÁY BƠM",
                        device = "pump",
                        targetState = 1
                    ),
                    allowSnooze = true
                )
            )
        }

        // 4) Mưa khi bơm đang bật / đất khô nhưng có mưa
        if (data.rain == 1 && data.pump == 1 && !isSnoozed("rain_pump")) {
            list.add(
                AlertItem(
                    key = "rain_pump",
                    type = AlertType.RAIN,
                    title = "🌧️ TRỜI ĐANG MƯA!",
                    description = "Máy bơm K2 đang chạy. Yêu cầu TẮT bơm để tránh ngập úng và hao pin.",
                    logMessage = "Có mưa trong khi bơm đang bật → Yêu cầu tắt bơm.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "TẮT MÁY BƠM",
                        device = "pump",
                        targetState = 0
                    ),
                    allowSnooze = true
                )
            )
        } else if (data.soil < data.soilLow && data.rain == 1 && data.pump == 0 && !isSnoozed("dry_rain")) {
            list.add(
                AlertItem(
                    key = "dry_rain",
                    type = AlertType.RAIN,
                    title = "🌧️ Đất khô (${data.soil}%) nhưng đang mưa",
                    description = "Nên theo dõi lượng nước mưa trước khi quyết định bật bơm.",
                    logMessage = "Đất khô nhưng có mưa → Hoãn yêu cầu bật bơm.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "VẪN BẬT BƠM",
                        device = "pump",
                        targetState = 1
                    ),
                    allowSnooze = true
                )
            )
        }

        // 5) Đất đủ ẩm mà bơm vẫn bật
        if (data.soil > data.soilHigh && data.pump == 1 && !isSnoozed("wet_pump")) {
            list.add(
                AlertItem(
                    key = "wet_pump",
                    type = AlertType.OK,
                    title = "✅ ĐẤT ĐÃ ĐỦ ẨM (${data.soil}%)",
                    description = "Bạn có thể TẮT máy bơm (K2) ngay để tiết kiệm nước và pin.",
                    logMessage = "Đất đủ ẩm (${data.soil}%) → Nhắc tắt máy bơm.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "TẮT MÁY BƠM",
                        device = "pump",
                        targetState = 0
                    ),
                    allowSnooze = true
                )
            )
        }

        // 6) Nhiệt độ cao & quạt đang tắt
        if (data.temp != null && data.temp > data.tempHigh && data.fan == 0 && !isSnoozed("hot_fan")) {
            list.add(
                AlertItem(
                    key = "hot_fan",
                    type = AlertType.WARN,
                    title = "🌡️ NHIỆT ĐỘ CAO (${data.temp}°C)",
                    description = if (isAuto)
                        "Hệ thống tự động sắp bật quạt K3."
                    else
                        "Yêu cầu xác nhận BẬT quạt làm mát (K3).",
                    logMessage = "Nhiệt độ cao (${data.temp}°C) → Yêu cầu bật quạt.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "BẬT QUẠT",
                        device = "fan",
                        targetState = 1
                    ),
                    allowSnooze = true
                )
            )
        }

        // 7) Nhiệt độ đã mát & quạt vẫn bật
        if (data.temp != null && data.temp < data.tempLow && data.fan == 1 && !isSnoozed("cool_fan")) {
            list.add(
                AlertItem(
                    key = "cool_fan",
                    type = AlertType.OK,
                    title = "🍃 NHIỆT ĐỘ ĐÃ MÁT (${data.temp}°C)",
                    description = "Bạn có thể TẮT quạt (K3) để tiết kiệm điện.",
                    logMessage = "Nhiệt độ hạ (${data.temp}°C) → Nhắc tắt quạt.",
                    urgent = false,
                    primaryAction = AlertAction(
                        label = "TẮT QUẠT",
                        device = "fan",
                        targetState = 0
                    ),
                    allowSnooze = true
                )
            )
        }

        return list
    }
}
