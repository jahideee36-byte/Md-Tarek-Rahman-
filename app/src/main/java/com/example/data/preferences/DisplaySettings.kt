package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.displayDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "display_settings"
)

enum class DeviceProfileMode(val label: String, val shortLabel: String) {
    AUTO("Auto (Screen Width)", "Auto"),
    PC("PC / Desktop Mode", "PC"),
    MOBILE("Mobile Mode", "Mobile")
}

enum class ScreenAspectRatio(
    val label: String,
    val description: String,
    val ratio: Float?
) {
    RATIO_16_9("16:9", "Widescreen 16:9", 16f / 9f),
    FULL_SIZE("Full Size", "Full screen edge-to-edge", null),
    RATIO_4_8("4:8", "Tall Frame 4:8", 4f / 8f)
}

enum class PcResolution(
    val label: String,
    val dimensions: String,
    val densityScale: Float
) {
    HD("HD", "1280 × 720", 1.0f),
    FULL_HD_1080("Full HD 1080", "1920 × 1080", 0.90f),
    QHD_2K("2K HD", "2560 × 1440", 0.80f)
}

enum class MobileResolution(
    val label: String,
    val dimensions: String,
    val densityScale: Float
) {
    HD_720("HD 720", "1280 × 720", 1.0f),
    HD_480("480 HD", "854 × 480", 1.08f),
    HD_240("240 HD", "426 × 240", 1.15f)
}

data class DisplaySettings(
    val deviceMode: DeviceProfileMode = DeviceProfileMode.AUTO,
    val pcResolution: PcResolution = PcResolution.FULL_HD_1080,
    val pcAspectRatio: ScreenAspectRatio = ScreenAspectRatio.RATIO_16_9,
    val mobileResolution: MobileResolution = MobileResolution.HD_720,
    val mobileAspectRatio: ScreenAspectRatio = ScreenAspectRatio.FULL_SIZE
) {
    fun resolveIsPc(isWideScreen: Boolean): Boolean = when (deviceMode) {
        DeviceProfileMode.AUTO -> isWideScreen
        DeviceProfileMode.PC -> true
        DeviceProfileMode.MOBILE -> false
    }

    fun activeAspectRatio(isPc: Boolean): ScreenAspectRatio =
        if (isPc) pcAspectRatio else mobileAspectRatio

    fun activeResolutionLabel(isPc: Boolean): String =
        if (isPc) pcResolution.label else mobileResolution.label

    fun activeDimensions(isPc: Boolean): String =
        if (isPc) pcResolution.dimensions else mobileResolution.dimensions

    fun activeDensityScale(isPc: Boolean): Float =
        if (isPc) pcResolution.densityScale else mobileResolution.densityScale
}

class DisplaySettingsRepository(private val context: Context) {

    private object Keys {
        val DEVICE_MODE = stringPreferencesKey("device_mode")
        val PC_RESOLUTION = stringPreferencesKey("pc_resolution")
        val PC_ASPECT_RATIO = stringPreferencesKey("pc_aspect_ratio")
        val MOBILE_RESOLUTION = stringPreferencesKey("mobile_resolution")
        val MOBILE_ASPECT_RATIO = stringPreferencesKey("mobile_aspect_ratio")
    }

    val settingsFlow: Flow<DisplaySettings> = context.displayDataStore.data.map { prefs ->
        DisplaySettings(
            deviceMode = prefs[Keys.DEVICE_MODE]
                ?.let { runCatching { DeviceProfileMode.valueOf(it) }.getOrNull() }
                ?: DeviceProfileMode.AUTO,
            pcResolution = prefs[Keys.PC_RESOLUTION]
                ?.let { runCatching { PcResolution.valueOf(it) }.getOrNull() }
                ?: PcResolution.FULL_HD_1080,
            pcAspectRatio = prefs[Keys.PC_ASPECT_RATIO]
                ?.let { runCatching { ScreenAspectRatio.valueOf(it) }.getOrNull() }
                ?: ScreenAspectRatio.RATIO_16_9,
            mobileResolution = prefs[Keys.MOBILE_RESOLUTION]
                ?.let { runCatching { MobileResolution.valueOf(it) }.getOrNull() }
                ?: MobileResolution.HD_720,
            mobileAspectRatio = prefs[Keys.MOBILE_ASPECT_RATIO]
                ?.let { runCatching { ScreenAspectRatio.valueOf(it) }.getOrNull() }
                ?: ScreenAspectRatio.FULL_SIZE
        )
    }

    suspend fun setDeviceMode(mode: DeviceProfileMode) {
        context.displayDataStore.edit { it[Keys.DEVICE_MODE] = mode.name }
    }

    suspend fun setPcResolution(resolution: PcResolution) {
        context.displayDataStore.edit { it[Keys.PC_RESOLUTION] = resolution.name }
    }

    suspend fun setPcAspectRatio(ratio: ScreenAspectRatio) {
        context.displayDataStore.edit { it[Keys.PC_ASPECT_RATIO] = ratio.name }
    }

    suspend fun setMobileResolution(resolution: MobileResolution) {
        context.displayDataStore.edit { it[Keys.MOBILE_RESOLUTION] = resolution.name }
    }

    suspend fun setMobileAspectRatio(ratio: ScreenAspectRatio) {
        context.displayDataStore.edit { it[Keys.MOBILE_ASPECT_RATIO] = ratio.name }
    }

    suspend fun resetDefaults() {
        context.displayDataStore.edit { it.clear() }
    }
}
