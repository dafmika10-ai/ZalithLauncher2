package com.movtery.zalithlauncher.zenith.shell

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.zenith.designsystem.GlassButton
import com.movtery.zalithlauncher.zenith.designsystem.GlassCard
import com.movtery.zalithlauncher.zenith.designsystem.GlassDialog
import com.movtery.zalithlauncher.zenith.designsystem.GlassNavItem
import com.movtery.zalithlauncher.zenith.designsystem.GlassNavigation
import com.movtery.zalithlauncher.zenith.designsystem.GlassPanel
import com.movtery.zalithlauncher.zenith.designsystem.GlassPreset
import com.movtery.zalithlauncher.zenith.designsystem.GlassPresets
import com.movtery.zalithlauncher.zenith.designsystem.GlassQuality
import com.movtery.zalithlauncher.zenith.designsystem.GlassSwitch
import com.movtery.zalithlauncher.zenith.designsystem.LocalGlassHazeState
import com.movtery.zalithlauncher.zenith.designsystem.LocalGlassTokens
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.hazeSource
import com.movtery.zalithlauncher.zenith.designsystem.glassBlur
import com.movtery.zalithlauncher.zenith.designsystem.glassSurface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.Process
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Kategori katalog Jelajahi. Urutan dan isi mengikuti tab katalog
 * upstream (DownloadScreen): Game, Modpack, Mod, Resource Pack,
 * Saves, Shaders, Cari via ID, Favorites. Activity yang memetakan
 * tiap kategori ke key layar upstream-nya.
 */
enum class ZenithDiscoverCategory {
    Game, Modpack, Mod, ResourcePack, Saves, Shaders, SearchById, Favorites
}

/** Halaman pengaturan upstream yang bisa dibuka langsung dari ZENITH. */
enum class ZenithSettingsPage {
    Renderer, Game, Control, Gamepad, Launcher, Java, ControlManager, About
}

private val PAGE_TITLES = listOf(
    "Beranda", "Versi", "Jelajahi", "Sesuaikan", "Pengaturan"
)

/**
 * Shell ZENITH AETHER: pengalaman utama setelah splash.
 *
 * Dashboard tablet landscape: sidebar kaca kiri (logo Z + 5 menu)
 * bila lebar >= 840dp, top bar kaca berisi judul halaman, jam nyata,
 * dan status akun/versi nyata. Layar sempit memakai navigasi kaca
 * bawah yang sama. Latar anime ungu bergerak bawaan (aurora,
 * bintang, kelopak, bulan sabit, siluet atap orisinal) atau wallpaper
 * gambar impor pengguna, di belakang permukaan Liquid Glass.
 *
 * Data nyata upstream: akun [AccountsManager.currentAccountFlow],
 * versi [VersionsManager]. Play lewat [onPlay]
 * (LaunchGameViewModel.tryLaunch di Activity). Layar upstream dibuka
 * lewat callback per tujuan; [onOpenUpstreamFull] membuka
 * MainActivity upstream penuh sebagai jalan kembali.
 */
@Composable
fun ZenithShell(
    onPlay: () -> Unit,
    onOpenUpstream: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit = { onOpenUpstream() },
    onOpenSettings: () -> Unit = onOpenUpstream,
    onOpenAccount: () -> Unit = onOpenUpstream,
    onOpenVersionSettings: (Version) -> Unit = { onOpenUpstream() },
    selectedPageIndex: Int = 0,
    onSelectPage: (Int) -> Unit = {},
    onOpenUpstreamFull: () -> Unit = onOpenUpstream,
    onOpenSettingsPage: (ZenithSettingsPage) -> Unit = { onOpenSettings() },
    onOpenFileManager: () -> Unit = onOpenUpstream,
    onOpenSkin: () -> Unit = onOpenAccount,
    onOpenMultiplayer: () -> Unit = onOpenUpstream
) {
    val selectedIndex = selectedPageIndex.coerceIn(0, PAGE_TITLES.lastIndex)
    val showLabels = ZenithSettings.showNavLabels.state
    val navHeight = ZenithSettings.parseFloat(
        ZenithSettings.navHeightDp.state, 72f, 56f..96f
    )
    val navAlpha = ZenithSettings.parseFloat(
        ZenithSettings.navAlpha.state, 1f, 0.3f..1f
    )

    val navItems = remember {
        listOf(
            GlassNavItem(id = "home", label = "Beranda", glyph = "⌂"),
            GlassNavItem(id = "library", label = "Versi", glyph = "▦"),
            GlassNavItem(id = "discover", label = "Jelajahi", glyph = "⌕"),
            GlassNavItem(id = "customize", label = "Sesuaikan", glyph = "✦"),
            GlassNavItem(id = "settings", label = "Pengaturan", glyph = "⚙")
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        DecorativeBackground()
        val wide = maxWidth >= 840.dp

        if (wide) {
            Row(modifier = Modifier.fillMaxSize()) {
                ZenithSidebar(
                    items = navItems,
                    selectedIndex = selectedIndex,
                    onSelect = onSelectPage,
                    containerAlpha = navAlpha,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 20.dp, top = 16.dp)
                ) {
                    ZenithTopBar(selectedIndex = selectedIndex)
                    Spacer(modifier = Modifier.height(14.dp))
                    PageContent(
                        selectedIndex = selectedIndex,
                        onPlay = onPlay,
                        onOpenUpstream = onOpenUpstream,
                        onOpenDiscover = onOpenDiscover,
                        onOpenSettings = onOpenSettings,
                        onOpenAccount = onOpenAccount,
                        onOpenVersionSettings = onOpenVersionSettings,
                        onSelectPage = onSelectPage,
                        onOpenUpstreamFull = onOpenUpstreamFull,
                        onOpenSettingsPage = onOpenSettingsPage,
                        onOpenFileManager = onOpenFileManager,
                        onOpenSkin = onOpenSkin,
                        onOpenMultiplayer = onOpenMultiplayer,
                        bottomPadding = 20.dp
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                ZenithTopBar(selectedIndex = selectedIndex)
                Spacer(modifier = Modifier.height(12.dp))
                PageContent(
                    selectedIndex = selectedIndex,
                    onPlay = onPlay,
                    onOpenUpstream = onOpenUpstream,
                    onOpenDiscover = onOpenDiscover,
                    onOpenSettings = onOpenSettings,
                    onOpenAccount = onOpenAccount,
                    onOpenVersionSettings = onOpenVersionSettings,
                    onSelectPage = onSelectPage,
                    onOpenUpstreamFull = onOpenUpstreamFull,
                    onOpenSettingsPage = onOpenSettingsPage,
                    onOpenFileManager = onOpenFileManager,
                    onOpenSkin = onOpenSkin,
                    onOpenMultiplayer = onOpenMultiplayer,
                    bottomPadding = navHeight.dp + 40.dp
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
            ) {
                GlassNavigation(
                    items = navItems,
                    selectedIndex = selectedIndex,
                    onSelect = onSelectPage,
                    showLabels = showLabels,
                    heightDp = navHeight.dp,
                    containerAlpha = navAlpha
                )
            }
        }
    }
}

@Composable
private fun PageContent(
    selectedIndex: Int,
    onPlay: () -> Unit,
    onOpenUpstream: () -> Unit,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenVersionSettings: (Version) -> Unit,
    onSelectPage: (Int) -> Unit,
    onOpenUpstreamFull: () -> Unit,
    onOpenSettingsPage: (ZenithSettingsPage) -> Unit,
    onOpenFileManager: () -> Unit,
    onOpenSkin: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                // Dashboard Beranda memakai grid lebar; halaman lain
                // dibatasi 840dp agar teks tetap nyaman dibaca.
                .widthIn(max = if (selectedIndex == 0) 1180.dp else 840.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = bottomPadding)
        ) {
            when (selectedIndex) {
                0 -> HomePage(
                    onPlay = onPlay,
                    onSelectPage = onSelectPage,
                    onOpenDiscover = onOpenDiscover,
                    onOpenAccount = onOpenAccount,
                    onOpenSettings = onOpenSettings
                )
                1 -> LibraryPage(
                    onOpenDiscoverGame = {
                        onOpenDiscover(ZenithDiscoverCategory.Game)
                    },
                    onOpenVersionSettings = onOpenVersionSettings
                )
                2 -> DiscoverPage(onOpenDiscover = onOpenDiscover)
                3 -> CustomizePage()
                else -> SettingsPage(
                    onOpenSettings = onOpenSettings,
                    onOpenAccount = onOpenAccount,
                    onOpenUpstreamFull = onOpenUpstreamFull,
                    onOpenSettingsPage = onOpenSettingsPage,
                    onOpenFileManager = onOpenFileManager,
                    onOpenSkin = onOpenSkin,
                    onOpenMultiplayer = onOpenMultiplayer,
                    onOpenDiscover = onOpenDiscover,
                    onSelectPage = onSelectPage
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/** Logo Z miring ZENITH AETHER, digambar vektor Compose orisinal. */
@Composable
private fun ZenithLogo(modifier: Modifier = Modifier) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF050508))
            .border(1.dp, tokens.border, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val z = Path().apply {
                moveTo(w * 0.30f, h * 0.30f)
                lineTo(w * 0.74f, h * 0.30f)
                lineTo(w * 0.56f, h * 0.46f)
                lineTo(w * 0.78f, h * 0.46f)
                lineTo(w * 0.63f, h * 0.70f)
                lineTo(w * 0.26f, h * 0.70f)
                lineTo(w * 0.44f, h * 0.46f)
                lineTo(w * 0.22f, h * 0.46f)
                close()
            }
            drawPath(
                path = z,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD6C6FF),
                        Color(0xFFA78BFA),
                        Color(0xFF7C5CFC)
                    ),
                    start = Offset(w * 0.2f, h * 0.3f),
                    end = Offset(w * 0.8f, h * 0.7f)
                )
            )
        }
    }
}

@Composable
private fun ZenithSidebar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    containerAlpha: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .width(196.dp)
            .glassSurface(tokens, shape, strong = true, alphaScale = containerAlpha)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ZenithLogo(modifier = Modifier.size(52.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "ZENITH",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "AETHER",
                    color = tokens.accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val itemShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(itemShape)
                    .background(
                        if (isSelected) {
                            tokens.accent.copy(alpha = 0.24f)
                        } else {
                            Color.Transparent
                        },
                        itemShape
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) {
                            tokens.accent.copy(alpha = 0.5f)
                        } else {
                            Color.Transparent
                        },
                        shape = itemShape
                    )
                    .clickable { if (!isSelected) onSelect(index) }
                    .semantics {
                        contentDescription = item.label
                        role = Role.Tab
                        selected = isSelected
                    }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.glyph,
                    color = if (isSelected) tokens.accent else tokens.textSecondary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = item.label,
                    color = if (isSelected) tokens.textPrimary else tokens.textSecondary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Liquid Glass • Minecraft Java",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2
        )
    }
}

@Composable
private fun ZenithTopBar(selectedIndex: Int) {
    val tokens = LocalGlassTokens.current
    val account by AccountsManager.currentAccountFlow.collectAsState()
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    var clock by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        while (true) {
            clock = format.format(Date())
            delay(1000)
        }
    }
    // Real network indicator: connection type from ConnectivityManager
    // and measured app download throughput from TrafficStats deltas.
    val context = LocalContext.current
    var networkLabel by remember { mutableStateOf("Jaringan …") }
    LaunchedEffect(Unit) {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        var lastRx = TrafficStats.getUidRxBytes(Process.myUid())
        var lastTime = System.currentTimeMillis()
        while (true) {
            delay(1000)
            val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
            val type = when {
                caps == null -> "Offline"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Seluler"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Online"
            }
            val rx = TrafficStats.getUidRxBytes(Process.myUid())
            val now = System.currentTimeMillis()
            val seconds = ((now - lastTime) / 1000.0).coerceAtLeast(0.001)
            val bytesPerSecond = if (rx >= 0 && lastRx >= 0 && rx >= lastRx) {
                ((rx - lastRx) / seconds).toLong()
            } else 0L
            lastRx = rx; lastTime = now
            val speed = when {
                bytesPerSecond >= 1_000_000 -> String.format(Locale.US, "%.1f MB/s", bytesPerSecond / 1_000_000.0)
                bytesPerSecond >= 1_000 -> String.format(Locale.US, "%.0f KB/s", bytesPerSecond / 1_000.0)
                else -> "$bytesPerSecond B/s"
            }
            networkLabel = if (type == "Offline") "⬤ Offline" else "⬤ $type · ↓ $speed"
        }
    }
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(tokens, shape, strong = true)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ZenithLogo(modifier = Modifier.size(38.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = PAGE_TITLES[selectedIndex],
                color = tokens.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "ZENITH AETHER",
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
        }
        StatusChip(
            text = account?.username ?: "Belum ada akun"
        )
        Spacer(modifier = Modifier.width(8.dp))
        StatusChip(
            text = currentVersion?.getVersionName() ?: "Belum ada versi"
        )
        Spacer(modifier = Modifier.width(8.dp))
        StatusChip(text = networkLabel)
        Spacer(modifier = Modifier.width(8.dp))
        StatusChip(text = "◷ $clock")
    }
}

@Composable
private fun StatusChip(text: String) {
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(tokens.accent.copy(alpha = 0.16f), shape)
            .border(1.dp, tokens.border, shape)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Latar shell: gradasi tema + anime ungu bergerak orisinal (aurora,
 * bintang, kelopak, bulan sabit, siluet atap/bukit) digambar Compose,
 * atau wallpaper gambar impor pengguna bila ada. Animasi berhenti
 * saat lifecycle tidak RESUMED atau dimatikan di Sesuaikan.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
private fun DecorativeBackground() {
    val tokens = LocalGlassTokens.current
    val context = LocalContext.current
    val wallpaperName = ZenithSettings.wallpaperName.state
    val wallpaperAlpha = ZenithSettings.parseFloat(
        ZenithSettings.wallpaperAlpha.state, 0.85f, 0f..1f
    )
    val animated = ZenithSettings.animatedBackground.state

    val wallpaper = remember(wallpaperName) {
        ZenithPersonalization.fileIn(context, wallpaperName)?.let { file ->
            ZenithPersonalization.loadBitmap(file)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = event == Lifecycle.Event.ON_RESUME ||
                (resumed && event != Lifecycle.Event.ON_PAUSE &&
                    event != Lifecycle.Event.ON_STOP)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val transition = rememberInfiniteTransition(label = "zenithAnimeBg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zenithAnimePhase"
    )
    val t = if (animated && resumed) phase else 0f

    val hazeState = LocalGlassHazeState.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (hazeState != null) {
                    Modifier.hazeSource(hazeState)
                } else {
                    Modifier
                }
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tokens.background,
                        tokens.primary.copy(alpha = 0.22f),
                        tokens.background
                    )
                )
            )
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(wallpaperAlpha)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.primary.copy(alpha = 0.20f))
            )
        }

        // Aurora ungu bergerak (blob besar buram).
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(
                    x = (70 + 36 * sin(t.toDouble())).dp,
                    y = (-80 + 26 * sin(t.toDouble() * 0.7)).dp
                )
                .size(340.dp)
                .glassBlur()
                .clip(CircleShape)
                .background(tokens.accent.copy(alpha = 0.24f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(
                    x = (-120 + 30 * sin(t.toDouble() * 0.8 + 2.0)).dp,
                    y = (80 + 22 * sin(t.toDouble() * 0.6 + 1.0)).dp
                )
                .size(360.dp)
                .glassBlur()
                .clip(CircleShape)
                .background(tokens.primary.copy(alpha = 0.22f))
        )

        AnimeSkyCanvas(phase = t)
    }
}

/**
 * Langit anime orisinal: bulan sabit, bintang berkelip, kelopak
 * melayang, dan siluet bukit/atap di bawah. Tanpa karakter atau aset
 * berhak cipta; semua bentuk digambar dari primitif Compose.
 */
@Composable
private fun AnimeSkyCanvas(phase: Float) {
    val tokens = LocalGlassTokens.current
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Bulan sabit kanan atas.
        val moonCenter = Offset(w * 0.86f, h * 0.16f)
        val moonRadius = h * 0.055f
        drawCircle(
            color = tokens.secondary.copy(alpha = 0.95f),
            radius = moonRadius,
            center = moonCenter
        )
        drawCircle(
            color = tokens.background.copy(alpha = 0.92f),
            radius = moonRadius * 0.86f,
            center = moonCenter + Offset(moonRadius * 0.45f, -moonRadius * 0.18f)
        )

        // Bintang deterministik berkelip + melayang perlahan.
        for (i in 0 until 70) {
            val seedX = ((i * 37) % 100) / 100f
            val seedY = ((i * 53) % 62) / 100f
            val twinkle = 0.35f + 0.65f *
                ((sin(phase.toDouble() * 2.0 + i * 1.7) + 1.0) / 2.0).toFloat()
            val drift = sin(phase.toDouble() * 0.5 + i).toFloat() * 6f
            drawCircle(
                color = Color.White.copy(alpha = 0.55f * twinkle),
                radius = if (i % 7 == 0) 2.6f else 1.5f,
                center = Offset(w * seedX + drift, h * seedY)
            )
        }

        // Kelopak lavender melayang turun miring.
        for (i in 0 until 16) {
            val speed = 0.012f + (i % 5) * 0.004f
            val progress = ((phase / (2 * PI).toFloat()) * speed * 24f +
                i * 0.173f) % 1f
            val x = w * ((i * 29 % 100) / 100f) +
                sin(phase.toDouble() + i * 2.1).toFloat() * 26f
            val y = h * progress
            val petal = Path().apply {
                moveTo(x, y)
                quadraticTo(x + 10f, y - 6f, x + 16f, y + 4f)
                quadraticTo(x + 8f, y + 10f, x, y)
                close()
            }
            drawPath(
                path = petal,
                color = tokens.accent.copy(alpha = 0.55f)
            )
        }

        // Siluet bukit + atap pagoda orisinal di bawah.
        val hill = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.88f)
            quadraticTo(w * 0.22f, h * 0.78f, w * 0.45f, h * 0.88f)
            quadraticTo(w * 0.68f, h * 0.97f, w * 0.85f, h * 0.86f)
            quadraticTo(w * 0.95f, h * 0.80f, w, h * 0.84f)
            lineTo(w, h)
            close()
        }
        drawPath(hill, color = tokens.background.copy(alpha = 0.62f))

        val roofX = w * 0.08f
        val roofY = h * 0.86f
        val roof = Path().apply {
            moveTo(roofX - 70f, roofY)
            quadraticTo(roofX, roofY - 34f, roofX + 70f, roofY)
            lineTo(roofX + 46f, roofY + 10f)
            lineTo(roofX - 46f, roofY + 10f)
            close()
        }
        drawPath(roof, color = tokens.primary.copy(alpha = 0.38f))
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String) {
    val tokens = LocalGlassTokens.current
    Text(
        text = title,
        color = tokens.textPrimary,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = subtitle,
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(20.dp))
}

@Composable
private fun SectionTitle(text: String) {
    val tokens = LocalGlassTokens.current
    Text(
        text = text,
        color = tokens.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun StatusRow(label: String, value: String) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Tombol sekunder kaca (GlassButton adalah tombol utama bergradasi). */
@Composable
private fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        onClick = onClick
    ) {
        Text(
            text = text,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// ---------------------------------------------------------------- Home

@Composable
private fun HomePage(
    onPlay: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val order = ZenithPersonalization.parseWidgetOrder(
        ZenithSettings.homeWidgetOrder.state
    )
    val hidden = ZenithPersonalization.parseWidgetHidden(
        ZenithSettings.homeWidgetHidden.state
    )
    val visible = order.filter { it !in hidden }

    PageHeader(
        title = "Selamat datang di ZENITH AETHER",
        subtitle = "Dashboard Minecraft Java dengan Liquid Glass ungu. " +
            "Semua kartu terhubung ke data dan layar upstream nyata."
    )

    if (visible.isEmpty()) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Semua widget Beranda disembunyikan. " +
                    "Tampilkan lagi lewat Sesuaikan → Widget Beranda.",
                color = LocalGlassTokens.current.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val twoColumns = maxWidth >= 720.dp
        if (twoColumns) {
            Column {
                visible.chunked(2).forEach { rowWidgets ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowWidgets.forEach { id ->
                            Box(modifier = Modifier.weight(1f)) {
                                HomeWidget(
                                    id = id,
                                    onPlay = onPlay,
                                    onSelectPage = onSelectPage,
                                    onOpenDiscover = onOpenDiscover,
                                    onOpenAccount = onOpenAccount,
                                    onOpenSettings = onOpenSettings
                                )
                            }
                        }
                        if (rowWidgets.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        } else {
            Column {
                visible.forEach { id ->
                    HomeWidget(
                        id = id,
                        onPlay = onPlay,
                        onSelectPage = onSelectPage,
                        onOpenDiscover = onOpenDiscover,
                        onOpenAccount = onOpenAccount,
                        onOpenSettings = onOpenSettings
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeWidget(
    id: String,
    onPlay: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit
) {
    when (id) {
        "account" -> AccountWidget(onOpenAccount = onOpenAccount)
        "version" -> VersionWidget(
            onSelectPage = onSelectPage,
            onOpenDiscover = onOpenDiscover
        )
        "photo1" -> PhotoWidget(slot = 1)
        "photo2" -> PhotoWidget(slot = 2)
        "play" -> PlayWidget(onPlay = onPlay)
        else -> ActionsWidget(
            onSelectPage = onSelectPage,
            onOpenDiscover = onOpenDiscover,
            onOpenSettings = onOpenSettings
        )
    }
}

/**
 * Widget foto pribadi di Beranda: pilih dari galeri, tampil dalam
 * kartu kaca, posisi crop bisa digeser (tengah/atas/bawah), ganti
 * atau hapus. File hanya disimpan lokal di aplikasi, tidak diupload.
 */
@Composable
private fun PhotoWidget(slot: Int) {
    val tokens = LocalGlassTokens.current
    val context = LocalContext.current
    val nameSetting = if (slot == 1) ZenithSettings.photo1Name else ZenithSettings.photo2Name
    val alignSetting = if (slot == 1) ZenithSettings.photo1Align else ZenithSettings.photo2Align
    val photoName = nameSetting.state
    val align = alignSetting.state
    var refresh by remember { mutableStateOf(0) }
    val bitmap = remember(photoName, refresh) {
        ZenithPersonalization.fileIn(context, photoName)?.let {
            ZenithPersonalization.loadBitmap(it, maxDim = 1024)
        }
    }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val saved = ZenithPersonalization.importPhoto(context, uri, slot)
            if (saved != null) {
                nameSetting.save(saved)
                refresh++
            }
        }
    }
    val alignment = when (align) {
        "top" -> Alignment.TopCenter
        "bottom" -> Alignment.BottomCenter
        else -> Alignment.Center
    }
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Foto saya $slot",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Lokal saja",
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(tokens.accent.copy(alpha = 0.14f))
                    .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Foto widget $slot",
                        contentScale = ContentScale.Crop,
                        alignment = alignment,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "＋\nPilih foto dari galeri",
                        color = tokens.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            if (bitmap != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "Posisi: " + when (align) {
                            "top" -> "Atas"; "bottom" -> "Bawah"; else -> "Tengah"
                        },
                        onClick = {
                            alignSetting.save(
                                when (align) {
                                    "center" -> "top"
                                    "top" -> "bottom"
                                    else -> "center"
                                }
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Ganti",
                        onClick = { picker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Hapus",
                        onClick = {
                            ZenithPersonalization.deletePhoto(context, slot)
                            nameSetting.save("")
                            refresh++
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountWidget(onOpenAccount: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val account by AccountsManager.currentAccountFlow.collectAsState()
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Selamat datang kembali",
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = account?.username ?: "Belum ada akun aktif",
                color = tokens.textPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (account == null) {
                    "Tambahkan atau pilih akun agar bisa bermain."
                } else {
                    "Akun aktif siap dipakai untuk bermain."
                },
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton(
                text = "Kelola akun",
                onClick = onOpenAccount,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun VersionWidget(
    onSelectPage: (Int) -> Unit,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    val isRefreshing by VersionsManager.isRefreshing.collectAsState()
    val versions by VersionsManager.versions.collectAsState()
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Versi terpilih",
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when {
                    isRefreshing -> "Memuat daftar versi…"
                    currentVersion != null -> currentVersion!!.getVersionName()
                    else -> "Belum ada versi terpilih"
                },
                color = tokens.textPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${versions.size} versi terinstal" +
                    if (isRefreshing) " • sedang dimuat ulang" else " • siap",
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Pilih versi",
                    onClick = { onSelectPage(1) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Unduh versi",
                    onClick = { onOpenDiscover(ZenithDiscoverCategory.Game) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PlayWidget(onPlay: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val account by AccountsManager.currentAccountFlow.collectAsState()
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Siap bermain?",
                color = tokens.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    account == null ->
                        "Belum ada akun aktif; dialog resmi akan memandu."
                    currentVersion == null ->
                        "Belum ada versi terpilih; dialog resmi akan memandu."
                    else ->
                        "${account!!.username} • ${currentVersion!!.getVersionName()}"
                },
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(18.dp))
            // Tombol selalu aktif: dialog resmi LaunchGameOperation
            // (NoAccount/NoVersion) menjelaskan bila belum siap.
            GlassButton(
                text = "MAIN",
                glyph = "▶",
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )
        }
    }
}

@Composable
private fun ActionsWidget(
    onSelectPage: (Int) -> Unit,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit,
    onOpenSettings: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Aksi cepat",
                color = tokens.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "▦ Versi saya",
                    onClick = { onSelectPage(1) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "◆ Jelajahi mod",
                    onClick = { onOpenDiscover(ZenithDiscoverCategory.Mod) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "☀ Shader",
                    onClick = {
                        onOpenDiscover(ZenithDiscoverCategory.Shaders)
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "⚙ Pengaturan cepat",
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ------------------------------------------------------------- Library

@Composable
private fun LibraryPage(
    onOpenDiscoverGame: () -> Unit,
    onOpenVersionSettings: (Version) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val versions by VersionsManager.versions.collectAsState()
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    val isRefreshing by VersionsManager.isRefreshing.collectAsState()

    PageHeader(
        title = "Versi Terinstal",
        subtitle = "Versi Minecraft yang terinstal. Ketuk versi untuk memilihnya, atau buka detail untuk konfigurasi per versi."
    )

    SecondaryButton(
        text = if (isRefreshing) "Sedang memuat ulang…" else "Muat ulang daftar versi",
        onClick = { VersionsManager.refresh("zenith-aether-library") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(16.dp))

    when {
        versions.isEmpty() && isRefreshing -> {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Memuat daftar versi terinstal…",
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        versions.isEmpty() -> {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Belum ada versi terinstal",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Unduh versi Minecraft pertama lewat katalog " +
                        "Game di Discover, lalu kembali ke sini untuk memilihnya.",
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                GlassButton(
                    text = "Unduh versi Minecraft",
                    onClick = onOpenDiscoverGame,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        else -> {
            versions.forEach { version ->
                VersionCard(
                    version = version,
                    isSelected = version.getVersionName() ==
                        currentVersion?.getVersionName(),
                    onOpenVersionSettings = onOpenVersionSettings
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun VersionCard(
    version: Version,
    isSelected: Boolean,
    onOpenVersionSettings: (Version) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val isValid = version.isValid()
    var showRenameDialog by remember(version.getVersionName()) {
        mutableStateOf(false)
    }
    var showDeleteDialog by remember(version.getVersionName()) {
        mutableStateOf(false)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        strong = isSelected,
        onClick = if (isValid) {
            {
                VersionsManager.saveVersion(version)
                Unit
            }
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.getVersionName(),
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        !isValid ->
                            "Versi ini tidak valid (folder atau konfigurasi bermasalah). Buka detail untuk memperbaikinya di layar upstream."
                        isSelected -> "Versi aktif untuk tombol Main."
                        else -> "Ketuk untuk memilih versi ini."
                    },
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (isSelected) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "● Terpilih",
                    color = tokens.accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallGlassButton(
                text = "Detail & konfigurasi",
                onClick = { onOpenVersionSettings(version) },
                modifier = Modifier.weight(1.4f)
            )
            SmallGlassButton(
                text = "Ubah nama",
                onClick = { showRenameDialog = true },
                modifier = Modifier.weight(1f)
            )
            SmallGlassButton(
                text = "Hapus",
                onClick = { showDeleteDialog = true },
                modifier = Modifier.weight(0.8f)
            )
        }
    }

    if (showRenameDialog) {
        RenameVersionDialog(
            version = version,
            onDismiss = { showRenameDialog = false }
        )
    }
    if (showDeleteDialog) {
        DeleteVersionDialog(
            version = version,
            onDismiss = { showDeleteDialog = false }
        )
    }
}

/** Tombol kaca kecil untuk aksi di dalam kartu. */
@Composable
private fun SmallGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Text(
            text = text,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

/**
 * Dialog ubah nama versi. [VersionsManager.renameVersion] tidak
 * memvalidasi nama dan menghapus folder tujuan bila sudah ada, jadi
 * nama baru wajib lolos pemeriksaan di sini dulu: tidak kosong, beda
 * dari nama lama, tanpa karakter pemisah path/terlarang, dan belum
 * dipakai versi lain ([VersionsManager.isVersionExists]).
 */
@Composable
private fun RenameVersionDialog(version: Version, onDismiss: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val oldName = version.getVersionName()
    var newName by remember(oldName) { mutableStateOf(oldName) }
    val trimmed = newName.trim()
    val errorText = when {
        trimmed.isEmpty() -> "Nama tidak boleh kosong."
        trimmed == oldName -> "Nama baru sama dengan nama sekarang."
        trimmed == "." || trimmed == ".." ||
            trimmed.any { it in "\\/:*?\"<>|" } ->
            "Nama mengandung karakter yang tidak boleh dipakai."
        VersionsManager.isVersionExists(trimmed) ->
            "Sudah ada versi dengan nama itu."
        else -> null
    }

    GlassDialog(
        onDismissRequest = onDismiss,
        title = "Ubah nama versi"
    ) {
        Text(
            text = "Nama versi juga nama foldernya. Konfigurasi dan " +
                "berkas versi ikut berpindah.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Nama baru") },
            singleLine = true,
            isError = errorText != null,
            modifier = Modifier.fillMaxWidth()
        )
        if (errorText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorText,
                color = tokens.accent,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        GlassButton(
            text = "Simpan nama baru",
            enabled = errorText == null,
            onClick = {
                VersionsManager.renameVersion(version, trimmed)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        SecondaryButton(
            text = "Batal",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Dialog konfirmasi hapus versi. [VersionsManager.deleteVersion]
 * menghapus folder versi lalu memuat ulang daftar; tidak bisa
 * dibatalkan, jadi wajib konfirmasi eksplisit di sini.
 */
@Composable
private fun DeleteVersionDialog(version: Version, onDismiss: () -> Unit) {
    val tokens = LocalGlassTokens.current
    GlassDialog(
        onDismissRequest = onDismiss,
        title = "Hapus versi ini?"
    ) {
        Text(
            text = "Versi \"${version.getVersionName()}\" beserta folder " +
                "dan konfigurasinya akan dihapus permanen. Dunia dan " +
                "berkas di dalam folder versi ikut terhapus bila " +
                "isolasi versi aktif. Tindakan ini tidak bisa dibatalkan.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        GlassButton(
            text = "Ya, hapus permanen",
            onClick = {
                VersionsManager.deleteVersion(version)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        SecondaryButton(
            text = "Batal",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ------------------------------------------------------------ Discover

private data class DiscoverCategory(
    val category: ZenithDiscoverCategory,
    val glyph: String,
    val title: String,
    val description: String
)

@Composable
private fun DiscoverPage(
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit
) {
    val tokens = LocalGlassTokens.current
    // Kategori dan urutan mengikuti tab katalog upstream.
    val categories = remember {
        listOf(
            DiscoverCategory(
                ZenithDiscoverCategory.Game, "▶", "Game",
                "Unduh versi Minecraft Java baru."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.Modpack, "▦", "Modpack",
                "Paket mod siap main dalam satu unduhan."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.Mod, "◆", "Mod",
                "Tambahan fitur dan konten untuk permainan."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.ResourcePack, "◐", "Resource Pack",
                "Tekstur dan tampilan dunia yang berbeda."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.Saves, "◎", "Saves",
                "Dunia siap jelajah buatan komunitas."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.Shaders, "☀", "Shaders",
                "Pencahayaan dan efek visual yang lebih hidup."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.SearchById, "#", "Cari via ID",
                "Buka proyek katalog langsung dari ID-nya."
            ),
            DiscoverCategory(
                ZenithDiscoverCategory.Favorites, "♥", "Favorit",
                "Proyek katalog yang kamu tandai favorit."
            )
        )
    }

    PageHeader(
        title = "Jelajahi",
        subtitle = "Jelajahi dan unduh konten Minecraft dari katalog upstream."
    )

    categories.chunked(2).forEach { rowCategories ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowCategories.forEach { category ->
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenDiscover(category.category) }
                ) {
                    Text(
                        text = category.glyph,
                        color = tokens.accent,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = category.title,
                        color = tokens.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = category.description,
                        color = tokens.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Buka katalog ›",
                        color = tokens.accent,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            if (rowCategories.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

// ----------------------------------------------------------- Customize

@Composable
private fun CustomizePage() {
    val tokens = LocalGlassTokens.current
    val currentPresetName = ZenithSettings.themePreset.state
    val currentQuality = ZenithSettings.qualityFromName(
        ZenithSettings.glassQuality.state
    )
    val showLabels = ZenithSettings.showNavLabels.state

    PageHeader(
        title = "Sesuaikan",
        subtitle = "Tema kaca diterapkan langsung dan tersimpan otomatis."
    )

    SectionTitle("Preset tema (${GlassPresets.all.size})")

    GlassPresets.all.chunked(2).forEach { rowPresets ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowPresets.forEach { preset ->
                PresetCard(
                    preset = preset,
                    isSelected = preset.name == currentPresetName &&
                        ZenithSettings.customThemeJson.state.isBlank(),
                    modifier = Modifier.weight(1f)
                )
            }
            if (rowPresets.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    Spacer(modifier = Modifier.height(8.dp))
    SectionTitle("Kualitas kaca")

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QualityCard(
            quality = GlassQuality.High,
            label = "Tinggi",
            description = "Blur penuh",
            isSelected = currentQuality == GlassQuality.High,
            modifier = Modifier.weight(1f)
        )
        QualityCard(
            quality = GlassQuality.Medium,
            label = "Sedang",
            description = "Blur dikurangi",
            isSelected = currentQuality == GlassQuality.Medium,
            modifier = Modifier.weight(1f)
        )
        QualityCard(
            quality = GlassQuality.Low,
            label = "Rendah",
            description = "Tanpa blur, paling ringan",
            isSelected = currentQuality == GlassQuality.Low,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(20.dp))
    SectionTitle("Navigasi")

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Label navigasi bawah",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tampilkan nama halaman di bawah ikon navigasi.",
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            GlassSwitch(
                checked = showLabels,
                onCheckedChange = { ZenithSettings.showNavLabels.save(it) }
            )
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
    ZenithCustomizeExtras()
}

@Composable
private fun PresetCard(
    preset: GlassPreset,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier,
        strong = isSelected,
        onClick = {
            ZenithSettings.themePreset.save(preset.name)
            ZenithSettings.customThemeJson.save("")
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(preset.primary)
                    .border(1.dp, tokens.border, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(preset.background)
                    .border(1.dp, tokens.border, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(preset.accent)
                    .border(1.dp, tokens.border, CircleShape)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = preset.name,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = when {
                isSelected -> "● Aktif"
                preset.isLight -> "Preset terang"
                else -> "Preset gelap"
            },
            color = if (isSelected) tokens.accent else tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun QualityCard(
    quality: GlassQuality,
    label: String,
    description: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier,
        strong = isSelected,
        onClick = { ZenithSettings.glassQuality.save(quality.name) }
    ) {
        Text(
            text = label,
            color = if (isSelected) tokens.accent else tokens.textPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// ------------------------------------------------------------ Settings

@Composable
private fun SettingsPage(
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenUpstreamFull: () -> Unit = onOpenSettings,
    onOpenSettingsPage: (ZenithSettingsPage) -> Unit = { onOpenSettings() },
    onOpenFileManager: () -> Unit = onOpenSettings,
    onOpenSkin: () -> Unit = onOpenAccount,
    onOpenMultiplayer: () -> Unit = onOpenSettings,
    onOpenDiscover: (ZenithDiscoverCategory) -> Unit = {},
    onSelectPage: (Int) -> Unit = {}
) {
    val tokens = LocalGlassTokens.current
    val currentPresetName = ZenithSettings.themePreset.state
    val currentQuality = ZenithSettings.qualityFromName(
        ZenithSettings.glassQuality.state
    )

    PageHeader(
        title = "Pengaturan",
        subtitle = "Pengaturan shell ZENITH AETHER dan jalan ke pengaturan upstream."
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        StatusRow(label = "Aplikasi", value = "ZENITH AETHER")
        Spacer(modifier = Modifier.height(10.dp))
        StatusRow(label = "Tema aktif", value = currentPresetName)
        Spacer(modifier = Modifier.height(10.dp))
        StatusRow(
            label = "Kualitas kaca",
            value = when (currentQuality) {
                GlassQuality.High -> "Tinggi"
                GlassQuality.Medium -> "Sedang"
                GlassQuality.Low -> "Rendah"
            }
        )
    }


    Spacer(modifier = Modifier.height(20.dp))
    SectionTitle("Semua fungsi")
    Text(
        text = "Semua fungsi upstream terjangkau dari sini, tanpa " +
            "perlu berpindah aplikasi atau UI terpisah.",
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodySmall
    )
    Spacer(modifier = Modifier.height(12.dp))
    val functions: List<Pair<String, () -> Unit>> = listOf(
        "Akun" to onOpenAccount,
        "Skin / wardrobe" to onOpenSkin,
        "Versi saya" to { onSelectPage(1) },
        "Unduh game" to { onOpenDiscover(ZenithDiscoverCategory.Game) },
        "Modpack" to { onOpenDiscover(ZenithDiscoverCategory.Modpack) },
        "Mod" to { onOpenDiscover(ZenithDiscoverCategory.Mod) },
        "Resource pack" to {
            onOpenDiscover(ZenithDiscoverCategory.ResourcePack)
        },
        "Shader" to { onOpenDiscover(ZenithDiscoverCategory.Shaders) },
        "Saves" to { onOpenDiscover(ZenithDiscoverCategory.Saves) },
        "Favorit" to { onOpenDiscover(ZenithDiscoverCategory.Favorites) },
        "File manager" to onOpenFileManager,
        "Multiplayer" to onOpenMultiplayer,
        "Grafis / renderer" to {
            onOpenSettingsPage(ZenithSettingsPage.Renderer)
        },
        "Pengaturan game" to { onOpenSettingsPage(ZenithSettingsPage.Game) },
        "Sentuh / kontrol" to {
            onOpenSettingsPage(ZenithSettingsPage.Control)
        },
        "Gamepad" to { onOpenSettingsPage(ZenithSettingsPage.Gamepad) },
        "Tampilan launcher" to {
            onOpenSettingsPage(ZenithSettingsPage.Launcher)
        },
        "Java" to { onOpenSettingsPage(ZenithSettingsPage.Java) },
        "Layout kontrol" to {
            onOpenSettingsPage(ZenithSettingsPage.ControlManager)
        },
        "Tentang" to { onOpenSettingsPage(ZenithSettingsPage.About) }
    )
    functions.chunked(2).forEach { rowFunctions ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowFunctions.forEach { (label, action) ->
                SecondaryButton(
                    text = label,
                    onClick = action,
                    modifier = Modifier.weight(1f)
                )
            }
            if (rowFunctions.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    Spacer(modifier = Modifier.height(8.dp))
    SectionTitle("ZalithLauncher upstream")

    SecondaryButton(
        text = "Buka UI upstream penuh",
        onClick = onOpenUpstreamFull,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))
    SecondaryButton(
        text = "Pengaturan upstream",
        onClick = onOpenSettings,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))
    SecondaryButton(
        text = "Akun upstream",
        onClick = onOpenAccount,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Pengaturan membuka layar pengaturan upstream " +
            "(renderer, game, kontrol, launcher, Java, tentang). Akun " +
            "membuka pengelola akun upstream untuk masuk dan berganti akun.",
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodySmall
    )

    Spacer(modifier = Modifier.height(20.dp))
    SectionTitle("Tema")

    SecondaryButton(
        text = "Reset tema ke bawaan",
        onClick = {
            ZenithSettings.themePreset.save(GlassPresets.default.name)
            ZenithSettings.customThemeJson.save("")
            ZenithSettings.glassQuality.save(GlassQuality.High.name)
            ZenithSettings.showNavLabels.save(true)
        },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Mengembalikan preset ${GlassPresets.default.name}, kualitas kaca " +
            "Tinggi, dan label navigasi menyala.",
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodySmall
    )
}
