package org.frios.systemui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FriNotification(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timestamp: String
)

data class FriSystemState(
    val isLocked: Boolean = true,
    val controlCenterOpen: Boolean = false,
    val wifiEnabled: Boolean = true,
    val selectedWifi: String = "FriNet-5G",
    val availableWifi: List<String> = listOf("FriNet-5G", "PrismMesh-2.4G", "StudioGuest"),
    val bluetoothEnabled: Boolean = true,
    val mobileDataEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val brightness: Float = 0.78f,
    val volume: Float = 0.65f,
    val flashlightOn: Boolean = false,
    val batteryPercent: Int = 92,
    val isCharging: Boolean = false,
    val screenRecording: Boolean = false,
    val lastScreenshotSaved: String? = null,
    val darkTheme: Boolean = true,
    val notifications: List<FriNotification> = listOf(
        FriNotification("1", "FriStore", "System Apps Ready", "3 packages verified for FriOS 1.0", "Now"),
        FriNotification("2", "FriOS OTA", "Aurora Build Verified", "Incremental package signature valid", "2m ago")
    )
)

class FriStateController {
    private val _state = MutableStateFlow(FriSystemState())
    val state: StateFlow<FriSystemState> = _state.asStateFlow()

    fun unlock() = _state.update { it.copy(isLocked = false) }
    fun lock() = _state.update { it.copy(isLocked = true, controlCenterOpen = false) }
    fun setControlCenterOpen(open: Boolean) = _state.update { it.copy(controlCenterOpen = open) }

    fun toggleWifi() = _state.update { s ->
        if (s.airplaneMode) s else s.copy(wifiEnabled = !s.wifiEnabled)
    }

    fun selectWifi(ssid: String) = _state.update { it.copy(selectedWifi = ssid, wifiEnabled = true) }
    fun toggleBluetooth() = _state.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    fun toggleMobileData() = _state.update { s ->
        if (s.airplaneMode) s else s.copy(mobileDataEnabled = !s.mobileDataEnabled)
    }

    fun toggleAirplaneMode() = _state.update { s ->
        val next = !s.airplaneMode
        s.copy(
            airplaneMode = next,
            wifiEnabled = if (next) false else s.wifiEnabled,
            mobileDataEnabled = if (next) false else s.mobileDataEnabled
        )
    }

    fun setBrightness(value: Float) = _state.update { it.copy(brightness = value.coerceIn(0.05f, 1f)) }
    fun setVolume(value: Float) = _state.update { it.copy(volume = value.coerceIn(0f, 1f)) }
    fun toggleFlashlight() = _state.update { it.copy(flashlightOn = !it.flashlightOn) }
    fun toggleTheme() = _state.update { it.copy(darkTheme = !it.darkTheme) }
    fun toggleScreenRecording() = _state.update { it.copy(screenRecording = !it.screenRecording) }

    fun captureScreenshot() = _state.update {
        it.copy(lastScreenshotSaved = "FriShot_${System.currentTimeMillis()}.png")
    }

    fun dismissNotification(id: String) = _state.update { s ->
        s.copy(notifications = s.notifications.filterNot { it.id == id })
    }
}
EOFcat << 'EOF' > packages/apps/FriSystemUI/src/main/java/org/frios/systemui/FriStateController.kt
package org.frios.systemui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FriNotification(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timestamp: String
)

data class FriSystemState(
    val isLocked: Boolean = true,
    val controlCenterOpen: Boolean = false,
    val wifiEnabled: Boolean = true,
    val selectedWifi: String = "FriNet-5G",
    val availableWifi: List<String> = listOf("FriNet-5G", "PrismMesh-2.4G", "StudioGuest"),
    val bluetoothEnabled: Boolean = true,
    val mobileDataEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val brightness: Float = 0.78f,
    val volume: Float = 0.65f,
    val flashlightOn: Boolean = false,
    val batteryPercent: Int = 92,
    val isCharging: Boolean = false,
    val screenRecording: Boolean = false,
    val lastScreenshotSaved: String? = null,
    val darkTheme: Boolean = true,
    val notifications: List<FriNotification> = listOf(
        FriNotification("1", "FriStore", "System Apps Ready", "3 packages verified for FriOS 1.0", "Now"),
        FriNotification("2", "FriOS OTA", "Aurora Build Verified", "Incremental package signature valid", "2m ago")
    )
)

class FriStateController {
    private val _state = MutableStateFlow(FriSystemState())
    val state: StateFlow<FriSystemState> = _state.asStateFlow()

    fun unlock() = _state.update { it.copy(isLocked = false) }
    fun lock() = _state.update { it.copy(isLocked = true, controlCenterOpen = false) }
    fun setControlCenterOpen(open: Boolean) = _state.update { it.copy(controlCenterOpen = open) }

    fun toggleWifi() = _state.update { s ->
        if (s.airplaneMode) s else s.copy(wifiEnabled = !s.wifiEnabled)
    }

    fun selectWifi(ssid: String) = _state.update { it.copy(selectedWifi = ssid, wifiEnabled = true) }
    fun toggleBluetooth() = _state.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    fun toggleMobileData() = _state.update { s ->
        if (s.airplaneMode) s else s.copy(mobileDataEnabled = !s.mobileDataEnabled)
    }

    fun toggleAirplaneMode() = _state.update { s ->
        val next = !s.airplaneMode
        s.copy(
            airplaneMode = next,
            wifiEnabled = if (next) false else s.wifiEnabled,
            mobileDataEnabled = if (next) false else s.mobileDataEnabled
        )
    }

    fun setBrightness(value: Float) = _state.update { it.copy(brightness = value.coerceIn(0.05f, 1f)) }
    fun setVolume(value: Float) = _state.update { it.copy(volume = value.coerceIn(0f, 1f)) }
    fun toggleFlashlight() = _state.update { it.copy(flashlightOn = !it.flashlightOn) }
    fun toggleTheme() = _state.update { it.copy(darkTheme = !it.darkTheme) }
    fun toggleScreenRecording() = _state.update { it.copy(screenRecording = !it.screenRecording) }

    fun captureScreenshot() = _state.update {
        it.copy(lastScreenshotSaved = "FriShot_${System.currentTimeMillis()}.png")
    }

    fun dismissNotification(id: String) = _state.update { s ->
        s.copy(notifications = s.notifications.filterNot { it.id == id })
    }
}
