package org.frios.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FriAppItem(
    val id: String,
    val name: String,
    val category: String,
    val accent: Color
)

@Composable
fun FriPrismLauncher(
    onLaunchApp: (String) -> Unit
) {
    val apps = remember {
        listOf(
            FriAppItem("fristore", "FriStore", "Marketplace", Color(0xFF00E5FF)),
            FriAppItem("fribrowser", "FriBrowser", "Web", Color(0xFF7C5CFF)),
            FriAppItem("frisettings", "Settings", "System", Color(0xFF00D68F)),
            FriAppItem("camera", "Camera", "Media", Color(0xFFFFB703)),
            FriAppItem("messages", "Messages", "Comms", Color(0xFFFF4D6D)),
            FriAppItem("files", "Files & APK", "Storage", Color(0xFF4EA8DE))
        )
    }
    var activeTask by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF141B2D),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("PRISM STREAM", color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("FriOS 1.0 Aurora", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        Text("Native compositor active • All subsystems nominal", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                }
            }

            item {
                Text("Recent Tasks", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(apps.take(4)) { app ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = app.accent.copy(alpha = 0.14f),
                            modifier = Modifier
                                .width(136.dp)
                                .height(84.dp)
                                .clickable {
                                    activeTask = app.name
                                    onLaunchApp(app.id)
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(app.accent))
                                Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text("Applications", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }

            items(apps.chunked(3)) { rowApps ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowApps.forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    activeTask = app.name
                                    onLaunchApp(app.id)
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(app.accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.name.take(1),
                                    color = app.accent,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(app.name, color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                    repeat(3 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // Orbital Dock
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF161E33),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                apps.take(4).forEach { dockApp ->
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(dockApp.accent.copy(alpha = 0.25f))
                            .clickable { onLaunchApp(dockApp.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(dockApp.name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
