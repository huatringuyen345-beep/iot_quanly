package com.example.myapplication.data.model

import org.json.JSONObject

data class Esp32Data(
    val auto: Int = 0,
    val soil: Int = 0,
    val soilLow: Int = 30,
    val soilHigh: Int = 70,
    val temp: Double? = null,
    val tempLow: Double = 25.0,
    val tempHigh: Double = 35.0,
    val hum: Int? = null,
    val rain: Int = 0,
    val fire: Int = 0,
    val rssi: Int? = null,
    val light: Int = 0,
    val pump: Int = 0,
    val fan: Int = 0,
    val buzzer: Int = 0,
    val bat: Double? = null,
    val batPct: Int = 0,
    val batStatus: String = "NO BAT",
    val dry: Int = 3200,
    val wet: Int = 1500,
    val rawSoil: Int = 0,
    val ip: String = "192.168.4.1",
    val up: Long = 0L
) {
    companion object {
        fun fromJson(json: JSONObject): Esp32Data {
            fun optDouble(key: String): Double? {
                return if (json.isNull(key)) null else json.optDouble(key, Double.NaN).let {
                    if (it.isNaN()) null else it
                }
            }

            fun optInt(key: String): Int? {
                return if (json.isNull(key)) null else json.optInt(key)
            }

            return Esp32Data(
                auto = json.optInt("auto", 0),
                soil = json.optInt("soil", 0),
                soilLow = json.optInt("soilLow", 30),
                soilHigh = json.optInt("soilHigh", 70),
                temp = optDouble("temp"),
                tempLow = json.optDouble("tempLow", 25.0),
                tempHigh = json.optDouble("tempHigh", 35.0),
                hum = optInt("hum"),
                rain = json.optInt("rain", 0),
                fire = json.optInt("fire", 0),
                rssi = optInt("rssi"),
                light = json.optInt("light", 0),
                pump = json.optInt("pump", 0),
                fan = json.optInt("fan", 0),
                buzzer = json.optInt("buzzer", 0),
                bat = optDouble("bat"),
                batPct = json.optInt("batPct", 0),
                batStatus = json.optString("batStatus", "NO BAT"),
                dry = json.optInt("dry", 3200),
                wet = json.optInt("wet", 1500),
                rawSoil = json.optInt("rawSoil", 0),
                ip = json.optString("ip", "192.168.4.1"),
                up = json.optLong("up", 0L)
            )
        }
    }
}
