package com.example.myapplication

import com.example.myapplication.data.model.Esp32Data
import com.example.myapplication.domain.AlertEngine
import com.example.myapplication.domain.AlertType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEngineTest {

    @Test
    fun testFireAlert_triggersUrgentDanger() {
        val data = Esp32Data(fire = 1, buzzer = 1, soil = 50)
        val alerts = AlertEngine.evaluateAlerts(data, emptyMap())

        assertEquals(1, alerts.size)
        val fireAlert = alerts[0]
        assertEquals("fire", fireAlert.key)
        assertEquals(AlertType.DANGER, fireAlert.type)
        assertTrue(fireAlert.urgent)
        assertEquals("buzzer", fireAlert.primaryAction?.device)
        assertEquals(0, fireAlert.primaryAction?.targetState) // Turn OFF buzzer
    }

    @Test
    fun testDrySoilNoRainPumpOff_triggersDryPumpWarning() {
        val data = Esp32Data(soil = 15, soilLow = 30, rain = 0, pump = 0)
        val alerts = AlertEngine.evaluateAlerts(data, emptyMap())

        assertEquals(1, alerts.size)
        val dryAlert = alerts[0]
        assertEquals("dry_pump", dryAlert.key)
        assertEquals(AlertType.WARN, dryAlert.type)
        assertEquals("pump", dryAlert.primaryAction?.device)
        assertEquals(1, dryAlert.primaryAction?.targetState) // Turn ON pump
    }

    @Test
    fun testRainWhilePumpOn_triggersRainAlert() {
        val data = Esp32Data(rain = 1, pump = 1, soil = 50)
        val alerts = AlertEngine.evaluateAlerts(data, emptyMap())

        assertEquals(1, alerts.size)
        val rainAlert = alerts[0]
        assertEquals("rain_pump", rainAlert.key)
        assertEquals(AlertType.RAIN, rainAlert.type)
        assertEquals("pump", rainAlert.primaryAction?.device)
        assertEquals(0, rainAlert.primaryAction?.targetState) // Turn OFF pump
    }

    @Test
    fun testHighTempFanOff_triggersHotFanWarning() {
        val data = Esp32Data(temp = 38.0, tempHigh = 35.0, fan = 0, soil = 50)
        val alerts = AlertEngine.evaluateAlerts(data, emptyMap())

        assertEquals(1, alerts.size)
        val hotAlert = alerts[0]
        assertEquals("hot_fan", hotAlert.key)
        assertEquals(AlertType.WARN, hotAlert.type)
        assertEquals("fan", hotAlert.primaryAction?.device)
        assertEquals(1, hotAlert.primaryAction?.targetState) // Turn ON fan
    }

    @Test
    fun testSnoozeMap_hidesActiveAlerts() {
        val data = Esp32Data(soil = 10, soilLow = 30, rain = 0, pump = 0)
        val snoozeMap = mapOf("dry_pump" to System.currentTimeMillis() + 60000L)
        val alerts = AlertEngine.evaluateAlerts(data, snoozeMap)

        assertTrue(alerts.isEmpty())
    }
}
