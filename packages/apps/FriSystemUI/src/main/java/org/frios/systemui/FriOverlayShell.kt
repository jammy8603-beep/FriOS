package org.frios.systemui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FriSystemShell(
    controller: FriStateController,
    onOpenSettings: () -> Unit,
    content: @Composable () -> Unit
) {
    val state by controller.state.collectAsState()
    val bgColor = if (state.darkTheme) Color(0xFF07090E) else Color(0xFFF3F6FB)
    val surfaceColor = if (state.darkTheme) Color(0xFF121726) else Color(0xFFFFFFFF)
    val inkColor = if (state.darkTheme) Color(0xFFF5F7FF) else Color(0xFF0D1321)
    val accentCyan = Color(0xFF00E5FF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .pointerInput(state.isLocked) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (!state.isLocked && dragAmount > 24f) {
                        controller.setControlCenterOpen(true)
                    } else if (dragAmount < -24f) {
                        controller.setControlCenterOpen(false)
                    }
                }
            }
    ) {
        if (state.isLocked) {
            FriLockScreen(
                state = state,
                inkColor = inkColor,
                accentColor = accentCyan,
                onDismissNotification = controller::dismissNotification,
                onUnlock = controller::unlock
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                FriStatusBar(
                    state = state,
                    inkColor = inkColor,
                    accentColor = accentCyan,
                    onOpenControlCenter = { controller.setControlCenterOpen(true) }
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
            }
        }

        AnimatedVisibility(
            visible = state.controlCenterOpen && !state.isLocked,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            FriControlCenter(
                state = state,
                surfaceColor = surfaceColor,
                inkColor = inkColor,
                accentColor = accentCyan,
                controller = controller,
                onClose = { controller.setControlCenterOpen(false) },
                onOpenSettings = {
                    controller.setControlCenterOpen(false)
                    onOpenSettings()
                }
            )
        }
    }
}

@Composable
private fun FriStatusBar(
    state: FriSystemState,
    inkColor: Color,
    accentColor: Color,
    onOpenControlCenter: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accentColor))
            Text("FriOS", color = inkColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            if (state.screenRecording) {
                Text("● REC", color = Color(0xFFFF4D6D), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(inkColor.copy(alpha = 0.08f))
                .clickable(onClick = onOpenControlCenter)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    state.airplaneMode -> "AIR"
                    state.wifiEnabled -> state.selectedWifi
                    state.mobileDataEnabled -> "5G"
                    else -> "OFF"
                },
                color = inkColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text("${state.batteryPercent}%", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FriLockScreen(
    state: FriSystemState,
    inkColor: Color,
    accentColor: Color,
    onDismissNotification: (String) -> Unit,
    onUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 48.dp)) {
            Text("15:42", color = inkColor, fontSize = 64.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
            Text("Thursday, Nov 26 • FriOS Aurora", color = inkColor.copy(alpha = 0.7f), fontSize = 14.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            state.notifications.forEach { note ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = inkColor.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth().clickable { onDismissNotification(note.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(note.appName, color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(note.timestamp, color = inkColor.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(note.title, color = inkColor, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(note.body, color = inkColor.copy(alpha = 0.75f), fontSize = 12.sp)
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 24.dp)) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .clickable(onClick = onUnlock),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(accentColor))
            }
            Spacer(Modifier.height(10.dp))
            Text("Tap or swipe up to unlock", color = inkColor.copy(alpha = 0.75f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun FriControlCenter(
    state: FriSystemState,
    surfaceColor: Color,
    inkColor: Color,
    accentColor: Color,
    controller: FriStateController,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        shape = RoundedCornerShape(28.dp),
        color = surfaceColor,
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Control Center", color = inkColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onOpenSettings) { Text("Settings", color = accentColor) }
                    TextButton(onClick = onClose) { Text("Done", color = inkColor) }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Wi-Fi", if (state.wifiEnabled) state.selectedWifi else "Off", state.wifiEnabled, accentColor, inkColor, controller::toggleWifi, Modifier.weight(1f))
                QuickTile("Bluetooth", if (state.bluetoothEnabled) "On" else "Off", state.bluetoothEnabled, accentColor, inkColor, controller::toggleBluetooth, Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Mobile Data", if (state.mobileDataEnabled) "5G Active" else "Off", state.mobileDataEnabled, accentColor, inkColor, controller::toggleMobileData, Modifier.weight(1f))
                QuickTile("Airplane", if (state.airplaneMode) "On" else "Off", state.airplaneMode, accentColor, inkColor, controller::toggleAirplaneMode, Modifier.weight(1f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Brightness ${(state.brightness * 100).toInt()}%", color = inkColor, fontSize = 13.sp)
                Slider(value = state.brightness, onValueChange = controller::setBrightness)
                Text("Volume ${(state.volume * 100).toInt()}%", color = inkColor, fontSize = 13.sp)
                Slider(value = state.volume, onValueChange = controller::setVolume)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Flashlight", if (state.flashlightOn) "On" else "Off", state.flashlightOn, accentColor, inkColor, controller::toggleFlashlight, Modifier.weight(1f))
                QuickTile("Theme", if (state.darkTheme) "Obsidian" else "Daylight", true, accentColor, inkColor, controller::toggleTheme, Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Record", if (state.screenRecording) "Stop" else "Start", state.screenRecording, accentColor, inkColor, controller::toggleScreenRecording, Modifier.weight(1f))
                QuickTile("Screenshot", "Capture", false, accentColor, inkColor, controller::captureScreenshot, Modifier.weight(1f))
            }

            Text(
                text = "Battery: ${state.batteryPercent}% • ${if (state.isCharging) "Charging" else "Discharging"}" +
                    (state.lastScreenshotSaved?.let { " • Saved $it" } ?: ""),
                color = inkColor.copy(alpha = 0.75f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    subtitle: String,
    active: Boolean,
    accentColor: Color,
    inkColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (active) accentColor.copy(alpha = 0.22f) else inkColor.copy(alpha = 0.06f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = inkColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = if (active) accentColor else inkColor.copy(alpha = 0.65f), fontSize = 12.sp)
        }
    }
}
