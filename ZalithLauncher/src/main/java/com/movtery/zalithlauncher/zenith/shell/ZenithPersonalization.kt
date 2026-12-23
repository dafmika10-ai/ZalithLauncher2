package com.movtery.zalithlauncher.zenith.shell

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.movtery.zalithlauncher.zenith.designsystem.GlassPreset
import java.io.File
import org.json.JSONObject

/**
 * Logika personalisasi ZENITH AETHER di luar composable: impor
 * font/wallpaper ke penyimpanan internal, ekspor/impor tema JSON,
 * saklar ikon launcher, dan urutan widget Home.
 *
 * Semua file impor disalin ke `filesDir/zenith/` (bukan dibaca terus
 * dari URI picker) agar tetap tersedia setelah izin URI picker
 * berakhir dan setelah aplikasi dimulai ulang. Nama file di disk
 * tetap (custom_font.*, wallpaper.*) sehingga impor baru menggantikan
 * yang lama dan tidak menumpuk sampah.
 */
object ZenithPersonalization {

    /** Alias launcher ZENITH AETHER (harus sama persis dengan Manifest). */
    const val ZENITH_ALIAS =
        "com.movtery.zalithlauncher.zenith.ZenithAetherLauncher"

    /** Alias launcher upstream (harus sama persis dengan Manifest). */
    const val UPSTREAM_ALIAS =
        "com.movtery.zalithlauncher.zenith.UpstreamLauncher"

    /** Id widget dashboard Home yang dikenal, urutan bawaan. */
    val HOME_WIDGET_IDS = listOf("account", "photo1", "version", "photo2", "play", "actions")

    private const val MAX_FONT_BYTES = 20L * 1024 * 1024
    private const val MAX_WALLPAPER_BYTES = 25L * 1024 * 1024
    const val MAX_THEME_JSON_BYTES = 64 * 1024

    fun dir(context: Context): File =
        File(context.filesDir, "zenith").apply { mkdirs() }

    fun fileIn(context: Context, name: String): File? =
        name.takeIf { it.isNotBlank() }
            ?.let { File(dir(context), File(it).name) }
            ?.takeIf { it.isFile }

    /** Nama tampilan dokumen dari picker, untuk label di Customize. */
    fun displayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx)?.let { return it }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "file"
    }

    private fun copyToTemp(
        context: Context,
        uri: Uri,
        maxBytes: Long
    ): File? {
        val temp = File(dir(context), "import_tmp.bin")
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { stream ->
            temp.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val read = stream.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > maxBytes) {
                        temp.delete()
                        return null
                    }
                    out.write(buffer, 0, read)
                }
            }
        }
        return temp.takeIf { it.length() > 0 }
    }

    /**
     * Impor font TTF/OTF: validasi magic bytes + Typeface benar-benar
     * bisa dibuat dari file, lalu simpan sebagai custom_font.ttf/.otf.
     * Mengembalikan nama file tersimpan, atau null bila tidak valid.
     */
    fun importFont(context: Context, uri: Uri): String? {
        val temp = copyToTemp(context, uri, MAX_FONT_BYTES) ?: return null
        val magic = ByteArray(4)
        temp.inputStream().use { it.read(magic) }
        val isTtf = magic.contentEquals(
            byteArrayOf(0, 1, 0, 0)
        ) || String(magic, Charsets.US_ASCII) == "true"
        val isOtf = String(magic, Charsets.US_ASCII) == "OTTO"
        if (!isTtf && !isOtf) {
            temp.delete()
            return null
        }
        val valid = runCatching {
            Typeface.createFromFile(temp) != null
        }.getOrDefault(false)
        if (!valid) {
            temp.delete()
            return null
        }
        val ext = if (isOtf) "otf" else "ttf"
        listOf("ttf", "otf").forEach {
            File(dir(context), "custom_font.$it").delete()
        }
        val dest = File(dir(context), "custom_font.$ext")
        if (!temp.renameTo(dest)) {
            temp.copyTo(dest, overwrite = true)
            temp.delete()
        }
        return dest.name
    }

    fun deleteFont(context: Context) {
        listOf("ttf", "otf").forEach {
            File(dir(context), "custom_font.$it").delete()
        }
    }

    /**
     * Impor wallpaper gambar: validasi benar-benar gambar yang bisa
     * di-decode, simpan sebagai wallpaper.<ext>. Mengembalikan nama
     * file tersimpan, atau null bila tidak valid.
     */
    fun importWallpaper(context: Context, uri: Uri): String? {
        val temp = copyToTemp(context, uri, MAX_WALLPAPER_BYTES) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(temp.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            temp.delete()
            return null
        }
        val ext = when (bounds.outMimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        listOf("png", "jpg", "webp").forEach {
            File(dir(context), "wallpaper.$it").delete()
        }
        val dest = File(dir(context), "wallpaper.$ext")
        if (!temp.renameTo(dest)) {
            temp.copyTo(dest, overwrite = true)
            temp.delete()
        }
        return dest.name
    }

    /**
     * Impor foto widget dashboard (slot 1/2) ke penyimpanan internal
     * aplikasi saja. Foto pribadi pengguna tidak pernah diupload.
     */
    fun importPhoto(context: Context, uri: Uri, slot: Int): String? {
        val temp = copyToTemp(context, uri, MAX_WALLPAPER_BYTES) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(temp.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            temp.delete(); return null
        }
        val ext = when (bounds.outMimeType) {
            "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg"
        }
        listOf("png", "jpg", "webp").forEach {
            File(dir(context), "photo$slot.$it").delete()
        }
        val dest = File(dir(context), "photo$slot.$ext")
        if (!temp.renameTo(dest)) {
            temp.copyTo(dest, overwrite = true); temp.delete()
        }
        return dest.name
    }

    fun deletePhoto(context: Context, slot: Int) {
        listOf("png", "jpg", "webp").forEach {
            File(dir(context), "photo$slot.$it").delete()
        }
    }

    fun deleteWallpaper(context: Context) {
        listOf("png", "jpg", "webp").forEach {
            File(dir(context), "wallpaper.$it").delete()
        }
    }

    /** Decode bitmap dengan downsample agar gambar besar tidak OOM. */
    fun loadBitmap(file: File, maxDim: Int = 2048): ImageBitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim ||
            bounds.outHeight / (sample * 2) >= maxDim
        ) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(file.absolutePath, options)
            ?.asImageBitmap()
    }

    // ------------------------------------------------------ tema JSON

    private fun colorToHex(color: Color): String {
        val argb = (color.alpha * 255).toInt().coerceIn(0, 255) shl 24 or
            ((color.red * 255).toInt().coerceIn(0, 255) shl 16) or
            ((color.green * 255).toInt().coerceIn(0, 255) shl 8) or
            (color.blue * 255).toInt().coerceIn(0, 255)
        return "#%08X".format(argb)
    }

    private fun hexToColor(raw: String?): Color? {
        val hex = raw?.trim()?.removePrefix("#") ?: return null
        val value = hex.toLongOrNull(16) ?: return null
        return when (hex.length) {
            6 -> Color((0xFF000000L or value).toInt())
            8 -> Color(value.toInt())
            else -> null
        }
    }

    /** Serialisasi token [GlassPreset] ke JSON tema yang bisa dibagikan. */
    fun presetToJson(preset: GlassPreset): String = JSONObject().apply {
        put("format", "zenith-aether-theme")
        put("version", 1)
        put("name", preset.name)
        put("primary", colorToHex(preset.primary))
        put("secondary", colorToHex(preset.secondary))
        put("background", colorToHex(preset.background))
        put("accent", colorToHex(preset.accent))
        put("text", colorToHex(preset.text))
        put("glassAlpha", preset.glassAlpha.toDouble())
        put("blurDp", preset.blurDp.toDouble())
        put("isLight", preset.isLight)
    }.toString(2)

    /**
     * Parse + validasi JSON tema. Warna wajib valid; alpha/blur
     * di-clamp ke rentang aman; nama dibatasi 48 karakter. Null bila
     * JSON rusak atau field wajib hilang.
     */
    fun presetFromJson(json: String): GlassPreset? {
        if (json.length > MAX_THEME_JSON_BYTES) return null
        return runCatching {
            val obj = JSONObject(json)
            val primary = hexToColor(obj.optString("primary")) ?: return null
            val secondary = hexToColor(obj.optString("secondary")) ?: return null
            val background = hexToColor(obj.optString("background")) ?: return null
            val accent = hexToColor(obj.optString("accent")) ?: return null
            val text = hexToColor(obj.optString("text")) ?: return null
            GlassPreset(
                name = obj.optString("name", "Tema Kustom")
                    .trim().take(48).ifBlank { "Tema Kustom" },
                primary = primary,
                secondary = secondary,
                background = background,
                glassAlpha = obj.optDouble("glassAlpha", 0.62)
                    .takeIf { it.isFinite() }?.toFloat()
                    ?.coerceIn(0.05f, 0.95f) ?: 0.62f,
                blurDp = obj.optDouble("blurDp", 22.0)
                    .takeIf { it.isFinite() }?.toFloat()
                    ?.coerceIn(0f, 40f) ?: 22f,
                accent = accent,
                text = text,
                isLight = obj.optBoolean("isLight", false)
            )
        }.getOrNull()
    }

    // --------------------------------------------------------- ikon

    fun isZenithIconEnabled(context: Context): Boolean {
        val state = context.packageManager.getComponentEnabledSetting(
            ComponentName(context.packageName, ZENITH_ALIAS)
        )
        // DEFAULT mengikuti android:enabled="true" di Manifest.
        return state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED
    }

    /**
     * Tukar ikon/nama launcher. Alias tujuan diaktifkan DULU baru
     * alias lama dimatikan, agar tidak ada momen tanpa ikon launcher.
     * SplashActivity dan alias impor upstream tidak disentuh.
     */
    fun setZenithIcon(context: Context, zenith: Boolean) {
        val pm = context.packageManager
        val enable = if (zenith) ZENITH_ALIAS else UPSTREAM_ALIAS
        val disable = if (zenith) UPSTREAM_ALIAS else ZENITH_ALIAS
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, enable),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, disable),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }

    // -------------------------------------------------- widget Home

    /** Urutan widget valid: id dikenal saja, yang hilang di akhir. */
    fun parseWidgetOrder(csv: String?): List<String> {
        val parsed = csv.orEmpty().split(",")
            .map { it.trim() }
            .filter { it in HOME_WIDGET_IDS }
            .distinct()
        return parsed + HOME_WIDGET_IDS.filter { it !in parsed }
    }

    fun parseWidgetHidden(csv: String?): Set<String> =
        csv.orEmpty().split(",")
            .map { it.trim() }
            .filter { it in HOME_WIDGET_IDS }
            .toSet()
}
