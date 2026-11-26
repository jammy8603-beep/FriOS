package org.frios.store

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FriStoreApp(
    val packageName: String,
    val name: String,
    val category: String,
    val developer: String,
    val version: String,
    val installedVersion: String?,
    val sizeMb: Int,
    val minApi: Int,
    val abi: String,
    val description: String,
    val featured: Boolean = false,
    val downloadProgress: Float? = null
) {
    val hasUpdate: Boolean get() = installedVersion != null && installedVersion != version
}

data class FriStoreUiState(
    val query: String = "",
    val selectedCategory: String = "All",
    val apps: List<FriStoreApp> = defaultCatalog(),
    val selectedApp: FriStoreApp? = null,
    val apkInspectorStatus: String = "Select or drop an .apk package to inspect ABI/API compatibility."
)

private fun defaultCatalog(): List<FriStoreApp> = listOf(
    FriStoreApp(
        packageName = "org.frios.browser",
        name = "FriBrowser",
        category = "Internet",
        developer = "FriOS Core Team",
        version = "1.4.2",
        installedVersion = "1.4.0",
        sizeMb = 42,
        minApi = 33,
        abi = "arm64-v8a",
        description = "Multi-tab privacy-hardened browser with HTTPS enforcement and ephemeral sandboxes.",
        featured = true
    ),
    FriStoreApp(
        packageName = "org.frios.notes",
        name = "Prism Notes",
        category = "Productivity",
        developer = "FriOS Studio",
        version = "2.1.0",
        installedVersion = null,
        sizeMb = 18,
        minApi = 31,
        abi = "arm64-v8a",
        description = "Local-first Markdown and spatial canvas notebook synced across FriOS devices.",
        featured = true
    ),
    FriStoreApp(
        packageName = "org.frios.terminal",
        name = "FriShell",
        category = "Developer",
        developer = "FriOS Core Team",
        version = "1.1.0",
        installedVersion = "1.1.0",
        sizeMb = 14,
        minApi = 33,
        abi = "arm64-v8a",
        description = "Native Wayland/ART terminal emulator with SSH, Git, and logcat inspection."
    ),
    FriStoreApp(
        packageName = "org.frios.media",
        name = "Aether Audio",
        category = "Media",
        developer = "FriOS Acoustics",
        version = "3.0.4",
        installedVersion = null,
        sizeMb = 29,
        minApi = 30,
        abi = "arm64-v8a",
        description = "Lossless FLAC/Opus player wired directly into the FriOS spatial audio HAL."
    )
)

class FriStoreController {
    private val _state = MutableStateFlow(FriStoreUiState())
    val state: StateFlow<FriStoreUiState> = _state.asStateFlow()

    fun setQuery(q: String) = _state.update { it.copy(query = q) }
    fun setCategory(cat: String) = _state.update { it.copy(selectedCategory = cat) }
    fun selectApp(app: FriStoreApp?) = _state.update { it.copy(selectedApp = app) }

    fun installOrUpdate(packageName: String) {
        _state.update { s ->
            val updated = s.apps.map { app ->
                if (app.packageName == packageName) {
                    app.copy(installedVersion = app.version, downloadProgress = null)
                } else app
            }
            s.copy(
                apps = updated,
                selectedApp = updated.find { it.packageName == s.selectedApp?.packageName }
            )
        }
    }

    fun inspectSimulatedApk(fileName: String, abi: String, minApi: Int) {
        val verdict = when {
            minApi > 35 -> "INCOMPATIBLE: Requires API $minApi (FriOS kernel provides API 35)."
            abi == "x86_64" -> "INCOMPATIBLE: x86_64 native library cannot execute on arm64-v8a hardware."
            abi == "armeabi-v7a" -> "COMPATIBLE (32-BIT BRIDGE): $fileName verified for zygote32 translation."
            else -> "COMPATIBLE (NATIVE): $fileName ($abi, API $minApi) ready for authorized install."
        }
        _state.update { it.copy(apkInspectorStatus = verdict) }
    }
}
