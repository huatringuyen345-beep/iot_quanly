package com.example.myapplication

import com.example.myapplication.data.model.Esp32Data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Esp32DataTest {

    @Test
    fun testEsp32Data_defaultValues() {
        val data = Esp32Data()

        assertEquals(0, data.auto)
        assertEquals(0, data.soil)
        assertEquals(30, data.soilLow)
        assertEquals(70, data.soilHigh)
        assertNull(data.temp)
        assertEquals(25.0, data.tempLow, 0.001)
        assertEquals(35.0, data.tempHigh, 0.001)
        assertNull(data.hum)
        assertEquals(0, data.rain)
        assertEquals(0, data.fire)
        assertNull(data.rssi)
        assertEquals(0, data.light)
        assertEquals(0, data.pump)
        assertEquals(0, data.fan)
        assertEquals(0, data.buzzer)
        assertNull(data.bat)
        assertEquals(0, data.batPct)
        assertEquals("NO BAT", data.batStatus)
        assertEquals(3200, data.dry)
        assertEquals(1500, data.wet)
        assertEquals(0, data.rawSoil)
        assertEquals("192.168.4.1", data.ip)
        assertEquals(0L, data.up)
    }

    @Test
    fun testEsp32Data_customValues() {
        val data = Esp32Data(
            auto = 1,
            soil = 45,
            temp = 29.5,
            batPct = 80,
            batStatus = "GOOD",
            ip = "192.168.1.100"
        )

        assertEquals(1, data.auto)
        assertEquals(45, data.soil)
        assertEquals(29.5, data.temp!!, 0.001)
        assertEquals(80, data.batPct)
        assertEquals("GOOD", data.batStatus)
        assertEquals("192.168.1.100", data.ip)
    }
}
