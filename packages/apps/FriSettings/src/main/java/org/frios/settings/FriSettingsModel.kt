package org.frios.settings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FriSettingsSection(val title: String, val summary: String) {
    NETWORK("Network & Connectivity", "Wi-Fi, Bluetooth, Mobile Data, GPS"),
    DISPLAY("Display", "Refresh rate, brightness curve, dark/light mode"),
    SOUND_VIBRATION("Sound & Vibration", "Media, ring volume, haptics, boot chime"),
    BATTERY("Battery", "Capacity, health, thermal & power profile"),
    STORAGE("Storage", "System partitions, user data, APK cache"),
    SECURITY_PRIVACY("Security & Privacy", "AVB 2.0 verified boot, permissions, app signing"),
    APPLICATIONS("Applications", "Installed FriStore & APK packages"),
    SYSTEM_UPDATES("System Updates", "A/B seamless OTA packages & version channel"),
    LANGUAGE_REGION("Language & Region", "Locale, units, time & regional format"),
    ABOUT_FRIOS("About FriOS", "FriOS 1.0 Aurora • Prism codename • build info"),
    DEVELOPER_OPTIONS("Developer Options", "ADB, USB debugging, frame pacing & logs")
}

data class FriOtaPackage(
    val version: String,
    val channel: String,
    val sizeMb: Int,
    val sha256: String,
    val changelog: String
)

data class FriSettingsState(
    val activeSection: FriSettingsSection? = null,
    val highRefreshRate: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val bootChimeEnabled: Boolean = false,
    val adbEnabled: Boolean = false,
    val showFrameTiming: Boolean = false,
    val localeTag: String = "en-US",
    val otaChecking: Boolean = false,
    val otaDownloading: Boolean = false,
    val otaProgress: Float = 0f,
    val availableOta: FriOtaPackage? = FriOtaPackage(
        version = "1.0.1-Aurora",
        channel = "Stable A/B",
        sizeMb = 148,
        sha256 = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08",
        changelog = "Improved Control Center gesture latency, APK ABI verification & Wi-Fi roaming."
    ),
    val otaStatusMessage: String = "Ready to install 1.0.1-Aurora without data wipe."
)

class FriSettingsController {
    private val _state = MutableStateFlow(FriSettingsState())
    val state: StateFlow<FriSettingsState> = _state.asStateFlow()

    fun openSection(section: FriSettingsSection?) = _state.update { it.copy(activeSection = section) }
    fun toggleHighRefreshRate() = _state.update { it.copy(highRefreshRate = !it.highRefreshRate) }
    fun toggleHaptics() = _state.update { it.copy(hapticsEnabled = !it.hapticsEnabled) }
    fun toggleBootChime() = _state.update { it.copy(bootChimeEnabled = !it.bootChimeEnabled) }
    fun toggleAdb() = _state.update { it.copy(adbEnabled = !it.adbEnabled) }
    fun toggleFrameTiming() = _state.update { it.copy(showFrameTiming = !it.showFrameTiming) }
    fun setLocale(tag: String) = _state.update { it.copy(localeTag = tag) }

    fun checkForUpdates() = _state.update {
        it.copy(
            otaChecking = true,
            otaStatusMessage = "Querying FriOS OTA repository..."
        )
    }.also {
        _state.update {
            it.copy(
                otaChecking = false,
                otaStatusMessage = it.availableOta?.let { pkg ->
                    "Update available: FriOS ${pkg.version} (${pkg.sizeMb} MB)"
                } ?: "FriOS is up to date."
            )
        }
    }

    fun advanceOtaDownload(step: Float = 0.25f) = _state.update { s ->
        val next = (s.otaProgress + step).coerceAtMost(1f)
        val completed = next >= 1f
        s.copy(
            otaDownloading = !completed,
            otaProgress = next,
            otaStatusMessage = if (completed) {
                "OTA staged on inactive slot. Reboot to complete seamless update."
            } else {
                "Downloading & verifying SHA-256 (${(next * 100).toInt()}%)..."
            }
        )
    }
}
