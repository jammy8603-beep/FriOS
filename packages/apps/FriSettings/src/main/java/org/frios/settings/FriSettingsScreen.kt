package org.frios.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FriSettingsScreen(
    controller: FriSettingsController,
    onBackToHome: () -> Unit
) {
    val state by controller.state.collectAsState()
    val accent = Color(0xFF00E5FF)

    Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.activeSection?.title ?: "FriOS Settings",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = {
                if (state.activeSection != null) controller.openSection(null) else onBackToHome()
            }) {
                Text(if (state.activeSection != null) "Back" else "Home", color = accent)
            }
        }

        Spacer(Modifier.height(12.dp))

        when (val section = state.activeSection) {
            null -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(FriSettingsSection.entries) { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF131A2C),
                            modifier = Modifier.fillMaxWidth().clickable { controller.openSection(item) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(item.summary, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            FriSettingsSection.SYSTEM_UPDATES -> {
                val pkg = state.availableOta
                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF131A2C), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Current Build: FriOS 1.0.0-Aurora", color = accent, fontWeight = FontWeight.SemiBold)
                        Text(state.otaStatusMessage, color = Color.White, fontSize = 13.sp)
                        if (pkg != null) {
                            Text("Target: ${pkg.version} (${pkg.sizeMb} MB)", color = Color.White, fontWeight = FontWeight.Medium)
                            Text(pkg.changelog, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                            Text("SHA-256: ${pkg.sha256.take(24)}...", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                            LinearProgressIndicator(progress = { state.otaProgress }, modifier = Modifier.fillMaxWidth())
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = controller::checkForUpdates) { Text("Check OTA") }
                            Button(onClick = { controller.advanceOtaDownload(0.25f) }) {
                                Text(if (state.otaProgress >= 1f) "Staged" else "Download Delta")
                            }
                        }
                    }
                }
            }

            FriSettingsSection.DISPLAY -> {
                ToggleRow("Adaptive 120Hz Refresh Rate", state.highRefreshRate, controller::toggleHighRefreshRate)
            }

            FriSettingsSection.SOUND_VIBRATION -> {
                ToggleRow("Tactile Haptic Feedback", state.hapticsEnabled, controller::toggleHaptics)
                ToggleRow("Startup Boot Chime (Default Off)", state.bootChimeEnabled, controller::toggleBootChime)
            }

            FriSettingsSection.DEVELOPER_OPTIONS -> {
                ToggleRow("ADB & USB Debugging", state.adbEnabled, controller::toggleAdb)
                ToggleRow("Compositor Frame Timing Overlay", state.showFrameTiming, controller::toggleFrameTiming)
            }

            else -> {
                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF131A2C), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(section.title, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(section.summary, color = Color.White, fontSize = 13.sp)
                        Text("Locale: ${state.localeTag} • HAL & Treble VNDK active", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF131A2C), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.White, fontSize = 14.sp)
            Switch(checked = checked, onCheckedChange = { onToggle() })
        }
    }
}
