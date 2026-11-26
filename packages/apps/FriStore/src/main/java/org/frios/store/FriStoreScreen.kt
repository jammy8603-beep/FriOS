package org.frios.store

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
fun FriStoreScreen(
    controller: FriStoreController,
    onBackToHome: () -> Unit
) {
    val state by controller.state.collectAsState()
    val accent = Color(0xFF00E5FF)
    val categories = listOf("All", "Internet", "Productivity", "Developer", "Media")

    val filtered = state.apps.filter { app ->
        (state.selectedCategory == "All" || app.category == state.selectedCategory) &&
            (state.query.isBlank() || app.name.contains(state.query, ignoreCase = true) ||
                app.description.contains(state.query, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("FriStore", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = onBackToHome) { Text("Home", color = accent) }
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = controller::setQuery,
            placeholder = { Text("Search FriStore apps & packages...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = state.selectedCategory == cat,
                    onClick = { controller.setCategory(cat) },
                    label = { Text(cat) }
                )
            }
        }

        // APK Compatibility Inspector Card
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF161F36), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("APK Compatibility Bridge", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(state.apkInspectorStatus, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { controller.inspectSimulatedApk("arm64_app.apk", "arm64-v8a", 33) }) {
                        Text("Test ARM64 APK", fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { controller.inspectSimulatedApk("desktop_x86.apk", "x86_64", 33) }) {
                        Text("Test x86 APK", fontSize = 11.sp)
                    }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(filtered) { app ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF131A2C),
                    modifier = Modifier.fillMaxWidth().clickable { controller.selectApp(app) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("${app.category} • v${app.version} • ${app.sizeMb} MB • ${app.abi}", color = accent, fontSize = 11.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(app.description, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                        }
                        Button(onClick = { controller.installOrUpdate(app.packageName) }) {
                            Text(
                                when {
                                    app.hasUpdate -> "Update"
                                    app.installedVersion != null -> "Installed"
                                    else -> "Install"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
