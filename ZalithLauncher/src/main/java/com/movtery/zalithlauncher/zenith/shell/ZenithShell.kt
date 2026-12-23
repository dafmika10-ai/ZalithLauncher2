package com.movtery.zalithlauncher.zenith.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.zenith.designsystem.GlassButton
import com.movtery.zalithlauncher.zenith.designsystem.GlassCard
import com.movtery.zalithlauncher.zenith.designsystem.GlassNavItem
import com.movtery.zalithlauncher.zenith.designsystem.GlassNavigation
import com.movtery.zalithlauncher.zenith.designsystem.GlassPanel
import com.movtery.zalithlauncher.zenith.designsystem.GlassPreset
import com.movtery.zalithlauncher.zenith.designsystem.GlassPresets
import com.movtery.zalithlauncher.zenith.designsystem.GlassQuality
import com.movtery.zalithlauncher.zenith.designsystem.GlassSwitch
import com.movtery.zalithlauncher.zenith.designsystem.LocalGlassTokens
import com.movtery.zalithlauncher.zenith.designsystem.glassBlur

/**
 * Shell ZENITH AETHER: 5 halaman (Home, Library, Discover, Customize,
 * Settings) dengan navigasi kaca melayang di bawah.
 *
 * Data nyata dari upstream: akun aktif
 * [AccountsManager.currentAccountFlow], daftar/versi terpilih/status
 * refresh [VersionsManager]. Play diteruskan ke [onPlay] (Activity yang
 * memanggil LaunchGameViewModel.tryLaunch). Layar yang belum ada di
 * shell ini (katalog Discover, pengaturan/akun upstream) dibuka lewat
 * [onOpenUpstream] dan diberi label jujur di UI; tidak ada data palsu.
 *
 * Tema/kualitas/label navigasi dibaca dari [ZenithSettings] lewat
 * `.state` dan ditulis dengan `.save(...)`, jadi perubahan di Customize
 * langsung diterapkan oleh GlassThemeProvider di Activity.
 */
@Composable
fun ZenithShell(
    onPlay: () -> Unit,
    onOpenUpstream: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember { mutableStateOf(0) }
    val showLabels = ZenithSettings.showNavLabels.state

    val navItems = remember {
        listOf(
            GlassNavItem(id = "home", label = "Home", glyph = "⌂"),
            GlassNavItem(id = "library", label = "Library", glyph = "▦"),
            GlassNavItem(id = "discover", label = "Discover", glyph = "⌕"),
            GlassNavItem(id = "customize", label = "Customize", glyph = "✦"),
            GlassNavItem(id = "settings", label = "Settings", glyph = "⚙")
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        DecorativeBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                when (selectedIndex) {
                    0 -> HomePage(onPlay = onPlay, onOpenUpstream = onOpenUpstream)
                    1 -> LibraryPage(onOpenUpstream = onOpenUpstream)
                    2 -> DiscoverPage(onOpenUpstream = onOpenUpstream)
                    3 -> CustomizePage()
                    else -> SettingsPage(onOpenUpstream = onOpenUpstream)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
        ) {
            GlassNavigation(
                items = navItems,
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it },
                showLabels = showLabels
            )
        }
    }
}

/** Gradasi + blob warna lembut di belakang permukaan kaca. */
@Composable
private fun DecorativeBackground() {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tokens.background,
                        tokens.primary.copy(alpha = 0.16f),
                        tokens.background
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 90.dp, y = (-70).dp)
                .size(280.dp)
                .glassBlur()
                .clip(CircleShape)
                .background(tokens.accent.copy(alpha = 0.20f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-110).dp, y = 90.dp)
                .size(300.dp)
                .glassBlur()
                .clip(CircleShape)
                .background(tokens.primary.copy(alpha = 0.18f))
        )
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
            fontWeight = FontWeight.SemiBold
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
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

// ---------------------------------------------------------------- Home

@Composable
private fun HomePage(onPlay: () -> Unit, onOpenUpstream: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val account by AccountsManager.currentAccountFlow.collectAsState()
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    val isRefreshing by VersionsManager.isRefreshing.collectAsState()

    PageHeader(
        title = "ZENITH AETHER",
        subtitle = "Launcher Minecraft Java dengan tampilan Liquid Glass."
    )

    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = when {
                    isRefreshing -> "Memuat daftar versi…"
                    currentVersion != null -> currentVersion!!.getVersionName()
                    else -> "Belum ada versi terpilih"
                },
                color = tokens.textPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    account == null ->
                        "Belum ada akun aktif. Tambahkan atau pilih akun di layar upstream sebelum bermain."
                    currentVersion == null && !isRefreshing ->
                        "Akun aktif: ${account!!.username}. Pilih versi di Library atau unduh versi baru di layar upstream."
                    else ->
                        "Akun aktif: ${account!!.username}. Siap bermain dengan versi terpilih."
                },
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(20.dp))
            // Tombol selalu aktif: bila akun/versi kosong, dialog resmi
            // LaunchGameOperation (NoAccount/NoVersion) yang menjelaskan
            // dan menawarkan jalan ke layar upstream.
            GlassButton(
                text = "Main",
                glyph = "▶",
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        StatusRow(
            label = "Akun aktif",
            value = account?.username ?: "Belum ada"
        )
        Spacer(modifier = Modifier.height(10.dp))
        StatusRow(
            label = "Versi terpilih",
            value = currentVersion?.getVersionName()
                ?: if (isRefreshing) "Memuat…" else "Belum dipilih"
        )
        Spacer(modifier = Modifier.height(10.dp))
        StatusRow(
            label = "Status daftar versi",
            value = if (isRefreshing) "Sedang dimuat ulang" else "Siap"
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    SecondaryButton(
        text = "Buka layar upstream",
        onClick = onOpenUpstream,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Pengaturan lengkap, akun, dan unduhan saat ini dibuka di layar " +
            "utama upstream ZalithLauncher.",
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodySmall
    )
}

// ------------------------------------------------------------- Library

@Composable
private fun LibraryPage(onOpenUpstream: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val versions by VersionsManager.versions.collectAsState()
    val currentVersion by VersionsManager.currentVersion.collectAsState()
    val isRefreshing by VersionsManager.isRefreshing.collectAsState()

    PageHeader(
        title = "Library",
        subtitle = "Versi Minecraft yang terinstal. Ketuk versi untuk menjadikannya versi terpilih."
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
                    text = "Unduh versi Minecraft pertama lewat layar upstream, " +
                        "lalu kembali ke sini untuk memilihnya.",
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                GlassButton(
                    text = "Unduh versi di layar upstream",
                    onClick = onOpenUpstream,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        else -> {
            versions.forEach { version ->
                VersionCard(
                    version = version,
                    isSelected = version.getVersionName() ==
                        currentVersion?.getVersionName()
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun VersionCard(version: Version, isSelected: Boolean) {
    val tokens = LocalGlassTokens.current
    val isValid = version.isValid()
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
                            "Versi ini tidak valid (folder atau konfigurasi bermasalah). Perbaiki di layar upstream."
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
    }
}

// ------------------------------------------------------------ Discover

private data class DiscoverCategory(
    val glyph: String,
    val title: String,
    val description: String
)

@Composable
private fun DiscoverPage(onOpenUpstream: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val categories = remember {
        listOf(
            DiscoverCategory("◆", "Mod", "Tambahan fitur dan konten untuk permainan."),
            DiscoverCategory("▦", "Modpack", "Paket mod siap main dalam satu unduhan."),
            DiscoverCategory("◐", "Resource Pack", "Tekstur dan tampilan dunia yang berbeda."),
            DiscoverCategory("☀", "Shader", "Pencahayaan dan efek visual yang lebih hidup.")
        )
    }

    PageHeader(
        title = "Discover",
        subtitle = "Jelajahi konten tambahan untuk Minecraft."
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Katalog dibuka di layar upstream",
            color = tokens.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pencarian dan unduhan Mod, Modpack, Resource Pack, dan Shader " +
                "saat ini memakai katalog upstream ZalithLauncher. Ketuk kategori " +
                "di bawah untuk membukanya; belum ada katalog bawaan di shell ini.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    categories.chunked(2).forEach { rowCategories ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowCategories.forEach { category ->
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onOpenUpstream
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
                        text = "Buka di upstream ›",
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
        title = "Customize",
        subtitle = "Tema kaca diterapkan langsung dan tersimpan otomatis."
    )

    SectionTitle("Preset tema (${GlassPresets.all.size})")

    GlassPresets.all.chunked(2).forEach { rowPresets ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowPresets.forEach { preset ->
                PresetCard(
                    preset = preset,
                    isSelected = preset.name == currentPresetName,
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
        onClick = { ZenithSettings.themePreset.save(preset.name) }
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
private fun SettingsPage(onOpenUpstream: () -> Unit) {
    val tokens = LocalGlassTokens.current
    val currentPresetName = ZenithSettings.themePreset.state
    val currentQuality = ZenithSettings.qualityFromName(
        ZenithSettings.glassQuality.state
    )

    PageHeader(
        title = "Settings",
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

    Spacer(modifier = Modifier.height(16.dp))
    SectionTitle("Upstream ZalithLauncher")

    SecondaryButton(
        text = "Pengaturan upstream",
        onClick = onOpenUpstream,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))
    SecondaryButton(
        text = "Akun upstream",
        onClick = onOpenUpstream,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Kedua tombol membuka layar utama upstream; pilih menu Pengaturan " +
            "atau Akun di sana. Navigasi langsung ke sub-layar upstream belum " +
            "dihubungkan di shell ini.",
        color = tokens.textSecondary,
        style = MaterialTheme.typography.bodySmall
    )

    Spacer(modifier = Modifier.height(20.dp))
    SectionTitle("Tema")

    SecondaryButton(
        text = "Reset tema ke bawaan",
        onClick = {
            ZenithSettings.themePreset.save(GlassPresets.default.name)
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
