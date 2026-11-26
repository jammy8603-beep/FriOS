package org.frios.browser

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.UUID

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val isPrivate: Boolean = false
)

class FriBrowserState(initialHomepage: String = "https://frios.org/start") {
    var homepage by mutableStateOf(initialHomepage)
    val tabs = mutableStateListOf(BrowserTab(title = "FriOS Start", url = initialHomepage))
    var activeTabIndex by mutableIntStateOf(0)
    val bookmarks = mutableStateListOf("https://frios.org/start", "https://github.com/jammy8603-beep/FriOS")
    val history = mutableStateListOf<String>()
    val downloads = mutableStateListOf<String>()
    var httpsOnly by mutableStateOf(true)

    val activeTab: BrowserTab get() = tabs[activeTabIndex.coerceIn(0, tabs.lastIndex)]

    fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> if (httpsOnly) trimmed.replaceFirst("http://", "https://") else trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${trimmed.replace(" ", "+")}"
        }
    }

    fun navigate(rawInput: String) {
        val target = normalizeUrl(rawInput)
        val current = activeTab
        tabs[activeTabIndex] = current.copy(url = target, title = target.removePrefix("https://").take(22))
        if (!current.isPrivate) history.add(0, target)
    }

    fun addTab(isPrivate: Boolean = false) {
        tabs.add(BrowserTab(title = if (isPrivate) "Private Tab" else "New Tab", url = homepage, isPrivate = isPrivate))
        activeTabIndex = tabs.lastIndex
    }

    fun toggleBookmark(url: String) {
        if (bookmarks.contains(url)) bookmarks.remove(url) else bookmarks.add(url)
    }
}

@Composable
fun FriBrowserScreen(
    browserState: FriBrowserState = remember { FriBrowserState() },
    onBackToHome: () -> Unit
) {
    val tab = browserState.activeTab
    var addressInput by remember(tab.id, tab.url) { mutableStateOf(tab.url) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (tab.isPrivate) "FriBrowser • Private" else "FriBrowser",
                color = if (tab.isPrivate) Color(0xFF7C5CFF) else Color(0xFF00E5FF),
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { browserState.addTab(isPrivate = false) }) { Text("+ Tab") }
                TextButton(onClick = { browserState.addTab(isPrivate = true) }) { Text("+ Private") }
                TextButton(onClick = onBackToHome) { Text("Home") }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(browserState.tabs.size) { idx ->
                val item = browserState.tabs[idx]
                FilterChip(
                    selected = idx == browserState.activeTabIndex,
                    onClick = { browserState.activeTabIndex = idx },
                    label = { Text("${if (item.isPrivate) "🕵 " else ""}${item.title}") }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = addressInput,
                onValueChange = { addressInput = it },
                singleLine = true,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search or enter HTTPS address") }
            )
            Button(onClick = { browserState.navigate(addressInput) }) { Text("Go") }
            OutlinedButton(onClick = { browserState.toggleBookmark(tab.url) }) {
                Text(if (browserState.bookmarks.contains(tab.url)) "★" else "☆")
            }
        }

        Surface(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = !tab.isPrivate
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val next = request?.url?.toString() ?: return false
                                if (browserState.httpsOnly && next.startsWith("http://")) {
                                    view?.loadUrl(next.replaceFirst("http://", "https://"))
                                    return true
                                }
                                return false
                            }
                        }
                        setDownloadListener { url, _, _, _, _ ->
                            browserState.downloads.add(0, url)
                        }
                        loadUrl(tab.url)
                    }
                },
                update = { webView ->
                    if (webView.url != tab.url) webView.loadUrl(tab.url)
                }
            )
        }
    }
}
