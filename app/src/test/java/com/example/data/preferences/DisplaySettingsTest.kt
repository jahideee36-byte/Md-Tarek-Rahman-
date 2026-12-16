package com.example.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplaySettingsTest {

    @Test
    fun separatePcAndMobileSettings_resolveIndependently() {
        val settings = DisplaySettings(
            deviceMode = DeviceProfileMode.AUTO,
            pcResolution = PcResolution.QHD_2K,
            pcAspectRatio = ScreenAspectRatio.RATIO_16_9,
            mobileResolution = MobileResolution.HD_240,
            mobileAspectRatio = ScreenAspectRatio.RATIO_4_8
        )

        // Wide screen -> resolves PC settings
        assertTrue(settings.resolveIsPc(isWideScreen = true))
        assertEquals("2K HD", settings.activeResolutionLabel(isPc = true))
        assertEquals(ScreenAspectRatio.RATIO_16_9, settings.activeAspectRatio(isPc = true))
        assertEquals(0.80f, settings.activeDensityScale(isPc = true), 0.001f)

        // Narrow screen -> resolves Mobile settings
        assertFalse(settings.resolveIsPc(isWideScreen = false))
        assertEquals("240 HD", settings.activeResolutionLabel(isPc = false))
        assertEquals(ScreenAspectRatio.RATIO_4_8, settings.activeAspectRatio(isPc = false))
        assertEquals(1.15f, settings.activeDensityScale(isPc = false), 0.001f)
    }

    @Test
    fun manualDeviceMode_overridesScreenWidth() {
        val pcForced = DisplaySettings(deviceMode = DeviceProfileMode.PC)
        assertTrue(pcForced.resolveIsPc(isWideScreen = false))

        val mobileForced = DisplaySettings(deviceMode = DeviceProfileMode.MOBILE)
        assertFalse(mobileForced.resolveIsPc(isWideScreen = true))
    }

    @Test
    fun screenAspectRatio_valuesMatchRequestedSizes() {
        assertEquals(16f / 9f, ScreenAspectRatio.RATIO_16_9.ratio!!, 0.001f)
        assertNull(ScreenAspectRatio.FULL_SIZE.ratio)
        assertEquals(4f / 8f, ScreenAspectRatio.RATIO_4_8.ratio!!, 0.001f)
    }

    @Test
    fun resolutionsContainAllRequestedOptions() {
        assertEquals(
            listOf(PcResolution.HD, PcResolution.FULL_HD_1080, PcResolution.QHD_2K),
            PcResolution.entries
        )
        assertEquals(
            listOf(MobileResolution.HD_720, MobileResolution.HD_480, MobileResolution.HD_240),
            MobileResolution.entries
        )
    }
}
