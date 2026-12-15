package com.example.ui.os.apps

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.VirtualBookmarkEntity
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldMint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class AuroraCatalogApp(
    val id: String,
    val title: String,
    val developer: String,
    val category: String,
    val version: String,
    val description: String,
    val url: String,
    val accentHex: Long,
    val icon: ImageVector,
)

data class FDroidSearchResult(
    val name: String,
    val summary: String,
    val url: String,
    val packageId: String,
)

private val auroraCatalog = listOf(
    AuroraCatalogApp(
        id = "osm",
        title = "OsmAnd Web Maps",
        developer = "OpenStreetMap",
        category = "Privacy",
        version = "v4.8 • Open",
        description = "Privacy-respecting global maps, routes, and points of interest with zero tracking.",
        url = "https://www.openstreetmap.org",
        accentHex = 0xFF10B981,
        icon = Icons.Default.Map
    ),
    AuroraCatalogApp(
        id = "photopea",
        title = "Photopea Studio",
        developer = "Photopea",
        category = "Creative",
        version = "v5.4 • PWA",
        description = "Full-featured raster & vector image editor supporting PSD, XCF, Sketch, and RAW.",
        url = "https://www.photopea.com",
        accentHex = 0xFF06B6D4,
        icon = Icons.Default.Brush
    ),
    AuroraCatalogApp(
        id = "excalidraw",
        title = "Excalidraw",
        developer = "Excalidraw OSS",
        category = "Creative",
        version = "v2.2 • OSS",
        description = "Hand-drawn style virtual whiteboard for diagrams, wireframes, and sketches.",
        url = "https://excalidraw.com",
        accentHex = 0xFF6366F1,
        icon = Icons.Default.AutoAwesome
    ),
    AuroraCatalogApp(
        id = "lichess",
        title = "Lichess",
        developer = "Lichess.org",
        category = "Games",
        version = "v8.1 • OSS",
        description = "Free, ad-free open-source chess server with puzzles, analysis board, and live games.",
        url = "https://lichess.org",
        accentHex = 0xFF0EA5E9,
        icon = Icons.Default.Games
    ),
    AuroraCatalogApp(
        id = "2048",
        title = "2048 Classic",
        developer = "Gabriele Cirulli",
        category = "Games",
        version = "v1.4 • Web",
        description = "Join the numbers and reach the 2048 tile in this lightweight arcade puzzle.",
        url = "https://play2048.co",
        accentHex = 0xFFF59E0B,
        icon = Icons.Default.Games
    ),
    AuroraCatalogApp(
        id = "github",
        title = "GitHub Mobile",
        developer = "GitHub",
        category = "Productivity",
        version = "v3.9 • Dev",
        description = "Browse repositories, pull requests, issues, and code directly inside your virtual phone.",
        url = "https://github.com",
        accentHex = 0xFF334155,
        icon = Icons.Default.Code
    ),
    AuroraCatalogApp(
        id = "mdn",
        title = "MDN Web Docs",
        developer = "Mozilla",
        category = "Knowledge",
        version = "v2026 • Docs",
        description = "Authoritative open documentation for web standards, HTML, CSS, and JavaScript.",
        url = "https://developer.mozilla.org",
        accentHex = 0xFF3B82F6,
        icon = Icons.Default.MenuBook
    ),
    AuroraCatalogApp(
        id = "archive",
        title = "Internet Archive",
        developer = "archive.org",
        category = "Knowledge",
        version = "v3.0 • Non-Profit",
        description = "Digital library of millions of free books, audio, software, and historical web pages.",
        url = "https://archive.org",
        accentHex = 0xFF8B5CF6,
        icon = Icons.Default.MenuBook
    ),
    AuroraCatalogApp(
        id = "soundcloud",
        title = "SoundCloud",
        developer = "SoundCloud",
        category = "Creative",
        version = "v6.2 • Audio",
        description = "Stream independent music, DJ sets, and podcasts inside your isolated workspace.",
        url = "https://m.soundcloud.com",
        accentHex = 0xFFFF5500,
        icon = Icons.Default.MusicNote
    ),
    AuroraCatalogApp(
        id = "proton",
        title = "Proton Mail",
        developer = "Proton AG",
        category = "Privacy",
        version = "v5.0 • Encrypted",
        description = "End-to-end encrypted email client isolated in your virtual Android profile.",
        url = "https://mail.proton.me",
        accentHex = 0xFF6D28D9,
        icon = Icons.Default.Security
    ),
    AuroraCatalogApp(
        id = "hackernews",
        title = "Hacker News",
        developer = "Y Combinator",
        category = "Knowledge",
        version = "v1.2 • Feed",
        description = "Fast, clean technology and startup news reader.",
        url = "https://news.ycombinator.com",
        accentHex = 0xFFEA580C,
        icon = Icons.Default.Public
    ),
    AuroraCatalogApp(
        id = "devdocs",
        title = "DevDocs API",
        developer = "DevDocs OSS",
        category = "Productivity",
        version = "v2.8 • Offline-ready",
        description = "All-in-one fast API documentation browser for Kotlin, Python, Rust, and Android.",
        url = "https://devdocs.io",
        accentHex = 0xFF0D9488,
        icon = Icons.Default.Code
    ),
)

@Composable
fun VirtualAuroraStoreApp(
    vmName: String,
    installedBookmarks: List<VirtualBookmarkEntity>,
    onInstallApp: (title: String, url: String, accentHex: Long) -> Unit,
    onUninstallApp: (Long) -> Unit,
    onOpenInstalledApp: (VirtualBookmarkEntity) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showCustomInstallDialog by remember { mutableStateOf(false) }

    // F-Droid live search state
    var fdroidQuery by remember { mutableStateOf("privacy") }
    var fdroidResults by remember { mutableStateOf<List<FDroidSearchResult>>(emptyList()) }
    var fdroidLoading by remember { mutableStateOf(false) }
    var fdroidError by remember { mutableStateOf<String?>(null) }

    fun runFDroidSearch(query: String) {
        val q = query.trim()
        if (q.isEmpty()) return
        fdroidLoading = true
        fdroidError = null
        scope.launch {
            val result = fetchFDroidApps(q)
            fdroidLoading = false
            result.onSuccess { list ->
                fdroidResults = list
            }.onFailure { err ->
                fdroidError = err.message ?: "Unable to reach F-Droid search index."
            }
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1 && fdroidResults.isEmpty() && !fdroidLoading) {
            runFDroidSearch(fdroidQuery)
        }
    }

    val categories = listOf("All", "Privacy", "Productivity", "Creative", "Games", "Knowledge")
    val filteredCatalog = remember(searchQuery, selectedCategory) {
        auroraCatalog.filter { app ->
            val matchesCat = selectedCategory == "All" || app.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                app.title.contains(searchQuery, ignoreCase = true) ||
                app.description.contains(searchQuery, ignoreCase = true) ||
                app.category.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Aurora Store Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0E7490), Color(0xFF1D4ED8), Color(0xFF4338CA))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = "Aurora Store",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Aurora Store",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Anonymous Sandbox • $vmName",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showCustomInstallDialog = true },
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("aurora_custom_install_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("For You") },
                modifier = Modifier.testTag("aurora_tab_for_you")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("F-Droid Live") },
                modifier = Modifier.testTag("aurora_tab_fdroid")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Installed (${installedBookmarks.size})") },
                modifier = Modifier.testTag("aurora_tab_installed")
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search apps") },
                            placeholder = { Text("Search Aurora Store apps...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("aurora_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    items(filteredCatalog, key = { it.id }) { app ->
                        val installedEntry = installedBookmarks.find {
                            it.url.equals(app.url, ignoreCase = true)
                        }
                        AuroraAppCard(
                            app = app,
                            installedBookmark = installedEntry,
                            onInstall = { onInstallApp(app.title, app.url, app.accentHex) },
                            onOpen = { installedEntry?.let(onOpenInstalledApp) },
                            onUninstall = { installedEntry?.let { onUninstallApp(it.id) } }
                        )
                    }
                }
            }

            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = fdroidQuery,
                            onValueChange = { fdroidQuery = it },
                            label = { Text("Search F-Droid Open-Source Index") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { runFDroidSearch(fdroidQuery) }),
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { runFDroidSearch(fdroidQuery) }) {
                            Icon(Icons.Default.Search, contentDescription = "Search F-Droid")
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("privacy", "terminal", "notes", "browser", "music")) { tag ->
                            FilterChip(
                                selected = fdroidQuery.equals(tag, ignoreCase = true),
                                onClick = {
                                    fdroidQuery = tag
                                    runFDroidSearch(tag)
                                },
                                label = { Text(tag) }
                            )
                        }
                    }

                    when {
                        fdroidLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        fdroidError != null -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("F-Droid Search Unavailable", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = fdroidError.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(onClick = { runFDroidSearch(fdroidQuery) }) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(fdroidResults, key = { it.url }) { item ->
                                    val installed = installedBookmarks.find {
                                        it.url.equals(item.url, ignoreCase = true)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "F-Droid App",
                                                    tint = EmeraldMint,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = item.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (item.packageId.isNotBlank()) {
                                                Text(
                                                    text = item.packageId,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Text(
                                                text = item.summary,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (installed == null) {
                                                    Button(onClick = {
                                                        onInstallApp(item.name, item.url, 0xFF0EA5E9)
                                                    }) {
                                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Pin Portal")
                                                    }
                                                } else {
                                                    Button(onClick = { onOpenInstalledApp(installed) }) {
                                                        Text("Open")
                                                    }
                                                }
                                                OutlinedButton(onClick = {
                                                    runCatching {
                                                        context.startActivity(
                                                            Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                                                        )
                                                    }
                                                }) {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Host Store")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (installedBookmarks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No apps installed from Aurora Store yet.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(installedBookmarks, key = { it.id }) { bm ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenInstalledApp(bm) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(bm.accentHex),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = bm.title,
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bm.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = bm.url,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(onClick = { onOpenInstalledApp(bm) }) {
                                        Text("Open")
                                    }
                                    IconButton(onClick = { onUninstallApp(bm.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Uninstall ${bm.title}"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomInstallDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomInstallDialog = false },
            title = { Text("Install Custom Web App") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("App Title") },
                        placeholder = { Text("e.g., Notion, YouTube") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("App URL") },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (url.isNotBlank()) {
                        onInstallApp(title.ifBlank { url }, url, 0xFF00E5FF)
                        showCustomInstallDialog = false
                    }
                }) { Text("Install") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomInstallDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AuroraAppCard(
    app: AuroraCatalogApp,
    installedBookmark: VirtualBookmarkEntity?,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
    onUninstall: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (installedBookmark != null) CyanElectric.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aurora_app_card_${app.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(app.accentHex),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = app.icon,
                            contentDescription = app.title,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.developer} • ${app.version}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = app.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = app.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (installedBookmark == null) {
                    Button(
                        onClick = onInstall,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("aurora_install_${app.id}")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Install")
                    }
                } else {
                    TextButton(onClick = onUninstall) {
                        Text("Uninstall", color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpen,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("aurora_open_${app.id}")
                    ) {
                        Text("Open")
                    }
                }
            }
        }
    }
}

private suspend fun fetchFDroidApps(query: String): Result<List<FDroidSearchResult>> =
    withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val endpoint = URL("https://search.f-droid.org/api/search_apps?q=$encoded")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                error("F-Droid API returned HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val arr = json.optJSONArray("apps") ?: return@runCatching emptyList()
            val results = mutableListOf<FDroidSearchResult>()
            for (i in 0 until minOf(arr.length(), 25)) {
                val obj = arr.getJSONObject(i)
                val appUrl = obj.optString("url")
                val pkgId = appUrl.substringAfterLast("/packages/", "").trimEnd('/')
                results += FDroidSearchResult(
                    name = obj.optString("name", "App"),
                    summary = obj.optString("summary", ""),
                    url = appUrl.ifBlank { "https://f-droid.org" },
                    packageId = pkgId
                )
            }
            results
        }
    }
