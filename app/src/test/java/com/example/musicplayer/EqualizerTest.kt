package com.example.musicplayer

import com.example.musicplayer.audio.EqFilterType
import com.example.musicplayer.audio.ParametricBand
import com.example.musicplayer.audio.ParametricEqController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EqualizerTest {

    @Test
    fun parseEqualizerApoAutoEqPreset() {
        val raw = """
            # Sennheiser HD 650 AutoEq
            Preamp: -6.4 dB
            Filter 1: ON LSC Fc 105 Hz Gain 5.8 dB Q 0.70
            Filter 2: ON PK Fc 240 Hz Gain -1.5 dB Q 1.25
            Filter 3: ON PK Fc 3200 Hz Gain 3.4 dB Q 2.10
            Filter 4: OFF PK Fc 5000 Hz Gain 2.0 dB Q 1.41
            Filter 5: ON HSC Fc 10000 Hz Gain -1.2 dB Q 0.71
        """.trimIndent()

        val preset = ParametricEqController.importPresetAny(raw, "Fallback")
        assertNotNull(preset)
        preset!!
        assertEquals("Sennheiser HD 650 AutoEq", preset.name)
        assertEquals(-6.4f, preset.preampDb, 0.01f)
        assertEquals(5, preset.bands.size)
        assertEquals(EqFilterType.LOW_SHELF, preset.bands[0].filterType)
        assertEquals(105f, preset.bands[0].freqHz, 0.1f)
        assertEquals(5.8f, preset.bands[0].gainDb, 0.01f)
        assertEquals(false, preset.bands[3].enabled)
        assertEquals(EqFilterType.HIGH_SHELF, preset.bands[4].filterType)
    }

    @Test
    fun parseWaveletGraphicEqPreset() {
        val raw = "GraphicEQ: 20 -2.0; 40 -1.0; 80 1.5; 160 2.5; 320 1.0; 640 0.0; 1250 -1.0; 2500 1.5; 5000 3.0; 10000 2.0; 16000 1.0"
        val preset = ParametricEqController.importPresetAny(raw, "Wavelet Phone")
        assertNotNull(preset)
        preset!!
        assertEquals("Wavelet Phone", preset.name)
        assertTrue(preset.bands.size in 8..14)
        assertEquals(EqFilterType.LOW_SHELF, preset.bands.first().filterType)
        assertEquals(EqFilterType.HIGH_SHELF, preset.bands.last().filterType)
        assertTrue(preset.preampDb <= 0f)
    }

    @Test
    fun tiltAndBandPassBiquadResponses() {
        val tiltBand = listOf(ParametricBand(0, 1000f, 6.0f, 0.71f, EqFilterType.TILT, true))
        val lowTilt = ParametricEqController.computeMagnitudeDbAt(50f, tiltBand, preamp = 0f, sampleRate = 48000)
        val pivotTilt = ParametricEqController.computeMagnitudeDbAt(1000f, tiltBand, preamp = 0f, sampleRate = 48000)
        val highTilt = ParametricEqController.computeMagnitudeDbAt(15000f, tiltBand, preamp = 0f, sampleRate = 48000)
        assertTrue("Expected low shelf negative for +tilt, got $lowTilt", lowTilt < -1.5f)
        assertEquals(0f, pivotTilt, 0.25f)
        assertTrue("Expected high shelf positive for +tilt, got $highTilt", highTilt > 1.5f)

        val bpfBand = listOf(ParametricBand(0, 1000f, 0f, 2.0f, EqFilterType.BAND_PASS, true))
        val centerDb = ParametricEqController.computeMagnitudeDbAt(1000f, bpfBand, preamp = 0f, sampleRate = 48000)
        val offLowDb = ParametricEqController.computeMagnitudeDbAt(100f, bpfBand, preamp = 0f, sampleRate = 48000)
        val offHighDb = ParametricEqController.computeMagnitudeDbAt(10000f, bpfBand, preamp = 0f, sampleRate = 48000)
        assertEquals(0f, centerDb, 0.25f)
        assertTrue("Expected low rejection, got $offLowDb", offLowDb < -12f)
        assertTrue("Expected high rejection, got $offHighDb", offHighDb < -12f)
    }
}
