package com.example.myapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Esp32Data
import com.example.myapplication.data.repository.Esp32Repository
import com.example.myapplication.domain.AlertEngine
import com.example.myapplication.domain.AlertItem
import com.example.myapplication.domain.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HistoryPoint(
    val soil: Float?,
    val temp: Float?,
    val batPct: Float?
)

data class LogItem(
    val time: String,
    val text: String
)

data class Esp32UiState(
    val ipAddress: String = "192.168.4.1",
    val isConnected: Boolean = false,
    val statusText: String = "Đang kết nối ESP32...",
    val data: Esp32Data = Esp32Data(),
    val soundOn: Boolean = false,
    val activeAlerts: List<AlertItem> = emptyList(),
    val snoozeMap: Map<String, Long> = emptyMap(),
    val history: List<HistoryPoint> = emptyList(),
    val logs: List<LogItem> = emptyList(),
    val formSoilLow: String = "30",
    val formSoilHigh: String = "70",
    val formTempHigh: String = "35.0",
    val formTempLow: String = "25.0",
    val isFormFilled: Boolean = false
)

class Esp32ViewModel(
    private val repository: Esp32Repository = Esp32Repository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(Esp32UiState())
    val uiState: StateFlow<Esp32UiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null
    private val prevAlertKeys = mutableSetOf<String>()
    private var soundManager: SoundManager? = null

    init {
        startPolling()
    }

    fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (true) {
                fetchData()
                delay(1500)
            }
        }
    }

    fun updateIpAddress(newIp: String) {
        _uiState.update { it.copy(ipAddress = newIp) }
        startPolling()
    }

    fun toggleSound() {
        val newSoundState = !_uiState.value.soundOn
        if (newSoundState && soundManager == null) {
            soundManager = SoundManager()
        }
        if (newSoundState) {
            soundManager?.playBeep(urgent = false)
        }
        _uiState.update { it.copy(soundOn = newSoundState) }
    }

    private suspend fun fetchData() {
        val currentIp = _uiState.value.ipAddress
        val result = repository.fetchData(currentIp)
        result.fold(
            onSuccess = { data ->
                val nowMs = System.currentTimeMillis()
                val currentAlerts = AlertEngine.evaluateAlerts(
                    data = data,
                    snoozeMap = _uiState.value.snoozeMap,
                    nowMs = nowMs
                )

                // Check for new alert keys to trigger sound & log
                val currentKeys = currentAlerts.map { it.key }.toSet()
                for (alert in currentAlerts) {
                    if (!prevAlertKeys.contains(alert.key)) {
                        addLog(alert.logMessage)
                        if (_uiState.value.soundOn) {
                            soundManager?.playBeep(alert.urgent)
                        }
                    }
                }
                prevAlertKeys.clear()
                prevAlertKeys.addAll(currentKeys)

                // Update history
                val newHistory = _uiState.value.history.toMutableList()
                newHistory.add(
                    HistoryPoint(
                        soil = data.soil.toFloat(),
                        temp = data.temp?.toFloat(),
                        batPct = if (data.bat != null && data.batStatus != "NO BAT") data.batPct.toFloat() else null
                    )
                )
                if (newHistory.size > 80) {
                    newHistory.removeAt(0)
                }

                val minutes = data.up / 60
                val connText = "Đã kết nối ${data.ip} - chạy $minutes phút"

                _uiState.update { state ->
                    val filled = state.isFormFilled
                    state.copy(
                        isConnected = true,
                        statusText = connText,
                        data = data,
                        activeAlerts = currentAlerts,
                        history = newHistory,
                        formSoilLow = if (!filled) data.soilLow.toString() else state.formSoilLow,
                        formSoilHigh = if (!filled) data.soilHigh.toString() else state.formSoilHigh,
                        formTempHigh = if (!filled) data.tempHigh.toString() else state.formTempHigh,
                        formTempLow = if (!filled) data.tempLow.toString() else state.formTempLow,
                        isFormFilled = true
                    )
                }
            },
            onFailure = {
                _uiState.update { state ->
                    state.copy(
                        isConnected = false,
                        statusText = "Mất kết nối ESP32 (${state.ipAddress})"
                    )
                }
            }
        )
    }

    fun setDevice(device: String, state: Int) {
        val deviceNames = mapOf(
            "light" to "đèn K1",
            "pump" to "máy bơm K2",
            "fan" to "quạt K3",
            "buzzer" to "còi K4"
        )
        val name = deviceNames[device] ?: device
        val actionText = if (state == 1) "bật" else "tắt"
        addLog("Bạn đã $actionText $name.")

        viewModelScope.launch {
            repository.sendControl(_uiState.value.ipAddress, device, state)
            fetchData()
        }
    }

    fun toggleMode() {
        viewModelScope.launch {
            repository.toggleMode(_uiState.value.ipAddress)
            fetchData()
        }
    }

    fun saveSettings(soilLowStr: String, soilHighStr: String, tempHighStr: String, tempLowStr: String) {
        val soilLow = soilLowStr.toIntOrNull() ?: 30
        val soilHigh = soilHighStr.toIntOrNull() ?: 70
        val tempHigh = tempHighStr.toDoubleOrNull() ?: 35.0
        val tempLow = tempLowStr.toDoubleOrNull() ?: 25.0

        viewModelScope.launch {
            val res = repository.saveSettings(_uiState.value.ipAddress, soilLow, soilHigh, tempHigh, tempLow)
            res.fold(
                onSuccess = { msg ->
                    addLog(if (msg.trim() == "OK") "Đã lưu ngưỡng mới." else "Ngưỡng không hợp lệ: $msg")
                    _uiState.update { it.copy(isFormFilled = false) }
                    fetchData()
                },
                onFailure = {
                    addLog("Lỗi khi lưu ngưỡng cài đặt.")
                }
            )
        }
    }

    fun calibrate(type: String) {
        val label = if (type == "dry") "Đã lấy mốc khô." else "Đã lấy mốc ướt."
        viewModelScope.launch {
            repository.calibrate(_uiState.value.ipAddress, type)
            addLog(label)
            fetchData()
        }
    }

    fun snooze(key: String, durationMs: Long = 60000L) {
        val newSnoozeMap = _uiState.value.snoozeMap.toMutableMap()
        newSnoozeMap[key] = System.currentTimeMillis() + durationMs
        _uiState.update { it.copy(snoozeMap = newSnoozeMap) }
        addLog("Đã bỏ qua một cảnh báo trong 60 giây.")
        viewModelScope.launch { fetchData() }
    }

    fun updateFormFields(soilLow: String, soilHigh: String, tempHigh: String, tempLow: String) {
        _uiState.update {
            it.copy(
                formSoilLow = soilLow,
                formSoilHigh = soilHigh,
                formTempHigh = tempHigh,
                formTempLow = tempLow,
                isFormFilled = true
            )
        }
    }

    private fun addLog(message: String) {
        val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val newLogs = _uiState.value.logs.toMutableList()
        newLogs.add(0, LogItem(timeStr, message))
        if (newLogs.size > 15) {
            newLogs.removeAt(newLogs.size - 1)
        }
        _uiState.update { it.copy(logs = newLogs) }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager?.release()
    }
}
