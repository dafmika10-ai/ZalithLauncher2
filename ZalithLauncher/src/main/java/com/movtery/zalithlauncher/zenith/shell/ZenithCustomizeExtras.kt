package com.movtery.zalithlauncher.zenith.shell

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.zenith.designsystem.GlassButton
import com.movtery.zalithlauncher.zenith.designsystem.GlassCard
import com.movtery.zalithlauncher.zenith.designsystem.GlassPresets
import com.movtery.zalithlauncher.zenith.designsystem.GlassSlider
import com.movtery.zalithlauncher.zenith.designsystem.GlassSwitch
import com.movtery.zalithlauncher.zenith.designsystem.LocalGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


/**
 * Kontrak membuat dokumen JSON. Ditulis manual karena konstruktor
 * ActivityResultContracts.CreateDocument(mimeType) gagal dikompilasi
 * pada versi AndroidX Activity proyek ini (bisect Build CI #20-#22).
 */
private class CreateJsonDocumentContract :
    ActivityResultContract<String, Uri?>() {
    override fun createIntent(context: Context, input: String): Intent {
        return Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/json")
            .putExtra(Intent.EXTRA_TITLE, input)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        return if (resultCode == Activity.RESULT_OK) intent?.data else null
    }
}

/**
 * Bagian personalisasi lanjutan di halaman Sesuaikan: ikon launcher,
 * font TTF/OTF, wallpaper gambar + transparansi, latar anime
 * bergerak, ekspor/impor tema JSON, widget Beranda, dan ukuran/
 * transparansi navigasi. Semua pilihan persisten di [ZenithSettings]
 * dan diterapkan langsung oleh shell.
 */
@Composable
fun ZenithCustomizeExtras() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = LocalGlassTokens.current

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // ------------------------------------------------------------ ikon
    SectionHeader("Ikon aplikasi")
    var zenithIcon by remember {
        mutableStateOf(ZenithPersonalization.isZenithIconEnabled(context))
    }
    ToggleRow(
        title = "Ikon ZENITH AETHER",
        description = "Logo Z ungu di layar utama. Matikan untuk kembali " +
            "ke ikon dan nama ZalithLauncher upstream. Atribusi upstream " +
            "tetap ada di Tentang. Launcher mungkin perlu beberapa saat " +
            "untuk memperbarui ikon.",
        checked = zenithIcon,
        onCheckedChange = { enabled ->
            runCatching {
                ZenithPersonalization.setZenithIcon(context, enabled)
            }.onSuccess {
                zenithIcon = enabled
                toast(
                    if (enabled) "Ikon ZENITH AETHER aktif"
                    else "Ikon upstream aktif"
                )
            }.onFailure {
                toast("Gagal mengganti ikon: ${it.message}")
            }
        }
    )

    // ------------------------------------------------------------ font
    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("Font kustom")
    val fontLabel = ZenithSettings.customFontLabel.state
    val fontPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val label = ZenithPersonalization.displayName(context, uri)
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    ZenithPersonalization.importFont(context, uri)
                }
                if (saved != null) {
                    ZenithSettings.customFontName.save(saved)
                    ZenithSettings.customFontLabel.save(label)
                    toast("Font diterapkan: $label")
                } else {
                    toast("File bukan font TTF/OTF yang valid")
                }
            }
        }
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (fontLabel.isBlank()) {
                "Font bawaan aplikasi"
            } else {
                "Font aktif: $fontLabel"
            },
            color = tokens.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Impor file .ttf atau .otf. Font disalin ke " +
                "penyimpanan internal dan diterapkan ke seluruh shell.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassButton(
                text = "Impor font",
                onClick = {
                    fontPicker.launch(
                        arrayOf(
                            "font/ttf", "font/otf",
                            "application/x-font-ttf",
                            "application/x-font-otf",
                            "application/octet-stream"
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            )
            if (fontLabel.isNotBlank()) {
                GlassButton(
                    text = "Reset font",
                    onClick = {
                        ZenithPersonalization.deleteFont(context)
                        ZenithSettings.customFontName.save("")
                        ZenithSettings.customFontLabel.save("")
                        toast("Font bawaan dipulihkan")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // ------------------------------------------------------- wallpaper
    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("Wallpaper")
    val wallpaperName = ZenithSettings.wallpaperName.state
    val wallpaperPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    ZenithPersonalization.importWallpaper(context, uri)
                }
                if (saved != null) {
                    ZenithSettings.wallpaperName.save(saved)
                    toast("Wallpaper diterapkan")
                } else {
                    toast("File bukan gambar yang valid")
                }
            }
        }
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (wallpaperName.isBlank()) {
                "Latar anime ungu bergerak bawaan"
            } else {
                "Wallpaper gambar kustom aktif"
            },
            color = tokens.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Impor gambar dari perangkat. Gambar disalin ke " +
                "penyimpanan internal dan tampil di belakang kaca shell.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassButton(
                text = "Impor wallpaper",
                onClick = { wallpaperPicker.launch(arrayOf("image/*")) },
                modifier = Modifier.weight(1f)
            )
            if (wallpaperName.isNotBlank()) {
                GlassButton(
                    text = "Hapus wallpaper",
                    onClick = {
                        ZenithPersonalization.deleteWallpaper(context)
                        ZenithSettings.wallpaperName.save("")
                        toast("Wallpaper dihapus")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        SliderRow(
            title = "Transparansi wallpaper",
            valueText = { "${(it * 100).toInt()}%" },
            initial = ZenithSettings.parseFloat(
                ZenithSettings.wallpaperAlpha.state, 0.85f, 0f..1f
            ),
            valueRange = 0f..1f,
            onValueChange = {
                ZenithSettings.wallpaperAlpha.save(it.toString())
            }
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    ToggleRow(
        title = "Animasi latar anime",
        description = "Aurora ungu, bintang, dan kelopak melayang. " +
            "Animasi berhenti otomatis saat aplikasi di latar belakang. " +
            "Matikan untuk menghemat baterai.",
        checked = ZenithSettings.animatedBackground.state,
        onCheckedChange = { ZenithSettings.animatedBackground.save(it) }
    )

    // ------------------------------------------------------ tema JSON
    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("Tema JSON")
    val customJson = ZenithSettings.customThemeJson.state
    val themeExporter = rememberLauncherForActivityResult(
        CreateJsonDocumentContract()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val preset = ZenithPersonalization.presetFromJson(customJson)
                    ?: GlassPresets.byName(ZenithSettings.themePreset.state)
                val json = ZenithPersonalization.presetToJson(preset)
                val ok: Boolean = withContext(Dispatchers.IO) {
                    try {
                        val out = context.contentResolver.openOutputStream(uri)
                        if (out == null) {
                            false
                        } else {
                            out.use { stream ->
                                stream.write(json.toByteArray(Charsets.UTF_8))
                            }
                            true
                        }
                    } catch (e: Exception) {
                        false
                    }
                }
                toast(if (ok) "Tema diekspor" else "Gagal mengekspor tema")
            }
        }
    }
    val themeImporter = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text: String? = withContext(Dispatchers.IO) {
                    try {
                        val input = context.contentResolver.openInputStream(uri)
                        if (input == null) {
                            null
                        } else {
                            input.use { stream ->
                                val bytes = stream.readBytes()
                                if (bytes.size >
                                    ZenithPersonalization.MAX_THEME_JSON_BYTES
                                ) {
                                    null
                                } else {
                                    String(bytes, Charsets.UTF_8)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                val preset = if (text == null) {
                    null
                } else {
                    ZenithPersonalization.presetFromJson(text)
                }
                if (preset != null) {
                    ZenithSettings.customThemeJson.save(
                        ZenithPersonalization.presetToJson(preset)
                    )
                    toast("Tema kustom diterapkan: ${preset.name}")
                } else {
                    toast("File tema JSON tidak valid")
                }
            }
        }
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (customJson.isBlank()) {
                "Belum ada tema kustom; preset bawaan yang aktif."
            } else {
                val name = ZenithPersonalization.presetFromJson(customJson)
                    ?.name ?: "Tema Kustom"
                "Tema kustom aktif: $name"
            },
            color = tokens.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ekspor tema aktif sebagai JSON untuk dibagikan, atau " +
                "impor JSON tema. Warna wajib valid; alpha dan blur " +
                "dibatasi ke rentang aman. Memilih preset bawaan di atas " +
                "menghapus tema kustom.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassButton(
                text = "Ekspor tema",
                onClick = { themeExporter.launch("zenith-aether-theme.json") },
                modifier = Modifier.weight(1f)
            )
            GlassButton(
                text = "Impor tema",
                onClick = {
                    themeImporter.launch(
                        arrayOf("application/json", "text/plain")
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // ---------------------------------------------------- widget Home
    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("Widget Beranda")
    val order = ZenithPersonalization.parseWidgetOrder(
        ZenithSettings.homeWidgetOrder.state
    )
    val hidden = ZenithPersonalization.parseWidgetHidden(
        ZenithSettings.homeWidgetHidden.state
    )
    val labels = mapOf(
        "account" to "Sambutan akun",
        "version" to "Versi terpilih",
        "play" to "Tombol Main",
        "actions" to "Aksi cepat"
    )
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Atur urutan dan tampil/sembunyi kartu dashboard Beranda.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(10.dp))
        order.forEachIndexed { index, id ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = labels[id] ?: id,
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                SmallActionButton(text = "↑", enabled = index > 0) {
                    val next = order.toMutableList()
                    val tmp = next[index - 1]
                    next[index - 1] = next[index]
                    next[index] = tmp
                    ZenithSettings.homeWidgetOrder.save(next.joinToString(","))
                }
                Spacer(modifier = Modifier.width(6.dp))
                SmallActionButton(
                    text = "↓",
                    enabled = index < order.lastIndex
                ) {
                    val next = order.toMutableList()
                    val tmp = next[index + 1]
                    next[index + 1] = next[index]
                    next[index] = tmp
                    ZenithSettings.homeWidgetOrder.save(next.joinToString(","))
                }
                Spacer(modifier = Modifier.width(10.dp))
                GlassSwitch(
                    checked = id !in hidden,
                    onCheckedChange = { visible ->
                        val next = if (visible) hidden - id else hidden + id
                        ZenithSettings.homeWidgetHidden.save(
                            next.joinToString(",")
                        )
                    }
                )
            }
            if (index < order.lastIndex) {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // -------------------------------------------------------- navigasi
    Spacer(modifier = Modifier.height(20.dp))
    SectionHeader("Ukuran & transparansi navigasi")
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        SliderRow(
            title = "Tinggi navigasi bawah",
            valueText = { "${it.toInt()} dp" },
            initial = ZenithSettings.parseFloat(
                ZenithSettings.navHeightDp.state, 72f, 56f..96f
            ),
            valueRange = 56f..96f,
            onValueChange = {
                ZenithSettings.navHeightDp.save(it.toInt().toString())
            }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SliderRow(
            title = "Transparansi navigasi",
            valueText = { "${(it * 100).toInt()}%" },
            initial = ZenithSettings.parseFloat(
                ZenithSettings.navAlpha.state, 1f, 0.3f..1f
            ),
            valueRange = 0.3f..1f,
            onValueChange = {
                ZenithSettings.navAlpha.save(it.toString())
            }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Di layar lebar (tablet landscape) navigasi berubah " +
                "menjadi sidebar kaca kiri; transparansi tetap berlaku.",
            color = tokens.textSecondary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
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
private fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = tokens.textSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            GlassSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueText: (Float) -> String,
    initial: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var value by remember(initial) { mutableFloatStateOf(initial) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText(value),
            color = tokens.accent,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
    GlassSlider(
        value = value,
        onValueChange = { next ->
            value = next
            onValueChange(next)
        },
        valueRange = valueRange,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SmallActionButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 12.dp, vertical = 8.dp
        ),
        onClick = if (enabled) onClick else null
    ) {
        Text(
            text = text,
            color = if (enabled) tokens.textPrimary else tokens.textSecondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
