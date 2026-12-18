package com.example.myapplication.domain

import android.media.AudioManager
import android.media.ToneGenerator

class SoundManager {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        } catch (e: Exception) {
            toneGenerator = null
        }
    }

    fun playBeep(urgent: Boolean) {
        try {
            val toneType = if (urgent) ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK else ToneGenerator.TONE_PROP_BEEP
            val durationMs = if (urgent) 380 else 180
            toneGenerator?.startTone(toneType, durationMs)
        } catch (e: Exception) {
            // Ignore sound errors on devices without tone generator
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
