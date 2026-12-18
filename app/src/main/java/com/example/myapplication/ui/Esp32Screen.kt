package com.example.myapplication.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.AlertsSection
import com.example.myapplication.ui.components.BatteryGaugeSection
import com.example.myapplication.ui.components.HeaderSection
import com.example.myapplication.ui.components.HistoryChartSection
import com.example.myapplication.ui.components.LogSection
import com.example.myapplication.ui.components.RelayControlSection
import com.example.myapplication.ui.components.SensorTilesSection
import com.example.myapplication.ui.components.SettingsCalibrationSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Esp32Screen(
    viewModel: Esp32ViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "TƯỚI TIÊU IOT - ESP32",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HeaderSection(
                    uiState = uiState,
                    onIpChange = { newIp -> viewModel.updateIpAddress(newIp) },
                    onToggleMode = { viewModel.toggleMode() },
                    onToggleSound = { viewModel.toggleSound() }
                )
            }

            item {
                BatteryGaugeSection(data = uiState.data)
            }

            item {
                AlertsSection(
                    alerts = uiState.activeAlerts,
                    onDeviceControl = { dev, state -> viewModel.setDevice(dev, state) },
                    onSnooze = { key -> viewModel.snooze(key) }
                )
            }

            item {
                SensorTilesSection(data = uiState.data)
            }

            item {
                RelayControlSection(
                    data = uiState.data,
                    onControl = { dev, state -> viewModel.setDevice(dev, state) }
                )
            }

            item {
                HistoryChartSection(history = uiState.history)
            }

            item {
                SettingsCalibrationSection(
                    uiState = uiState,
                    onFormChange = { sl, sh, th, tl -> viewModel.updateFormFields(sl, sh, th, tl) },
                    onSaveSettings = { sl, sh, th, tl -> viewModel.saveSettings(sl, sh, th, tl) },
                    onCalibrate = { type -> viewModel.calibrate(type) }
                )
            }

            item {
                LogSection(logs = uiState.logs)
            }
        }
    }
}
