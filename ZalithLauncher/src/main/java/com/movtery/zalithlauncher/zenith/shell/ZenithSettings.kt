package com.movtery.zalithlauncher.zenith.shell

import com.movtery.zalithlauncher.setting.SettingsRegistry
import com.movtery.zalithlauncher.zenith.designsystem.GlassQuality

/**
 * Setting persisten ZENITH AETHER, mengikuti pola registry upstream
 * (object turunan [SettingsRegistry], key berprefix `zenith` agar tidak
 * tabrakan dengan key upstream di MMKV yang sama).
 *
 * Catatan integrasi: `loadAllSettings(...)` upstream hanya me-reload
 * registry yang terdaftar di SettingsInitializer, jadi registry ini
 * TIDAK ikut ter-reload otomatis. [ZenithActivity] memanggil
 * [reloadAll] sendiri di onResume.
 *
 * Semua nilai disimpan sebagai string/bool (tipe return
 * stringSetting/boolSetting terbukti dari kode yang sudah berjalan);
 * angka desimal disimpan sebagai string lalu di-parse + di-clamp lewat
 * [parseFloat] agar tidak bergantung pada signature floatSetting yang
 * belum terdokumentasi.
 */
object ZenithSettings : SettingsRegistry() {

    /** Nama preset tema aktif, mis. "Obsidian Violet" (lihat GlassPresets). */
    val themePreset = stringSetting("zenithThemePreset", "Obsidian Violet")

    /**
     * JSON tema kustom hasil impor (token GlassPreset). Kosong = pakai
     * [themePreset]. Memilih preset bawaan di Customize mengosongkan ini.
     */
    val customThemeJson = stringSetting("zenithCustomThemeJson", "")

    /** Nama [GlassQuality] aktif: "High", "Medium", atau "Low". */
    val glassQuality = stringSetting("zenithGlassQuality", GlassQuality.High.name)

    /** Tampilkan label teks di navigasi bawah kaca. */
    val showNavLabels = boolSetting("zenithShowNavLabels", true)

    /** Tinggi navigasi kaca dalam dp, sebagai string ("56".."96"). */
    val navHeightDp = stringSetting("zenithNavHeightDp", "72")

    /** Alpha permukaan navigasi kaca 0.3..1, sebagai string. */
    val navAlpha = stringSetting("zenithNavAlpha", "1.0")

    /** Nama file font kustom di filesDir/zenith, kosong = font bawaan. */
    val customFontName = stringSetting("zenithCustomFontName", "")

    /** Nama tampilan font kustom (nama file asal), untuk UI Customize. */
    val customFontLabel = stringSetting("zenithCustomFontLabel", "")

    /** Nama file wallpaper di filesDir/zenith, kosong = tanpa wallpaper. */
    val wallpaperName = stringSetting("zenithWallpaperName", "")

    /** Alpha wallpaper di belakang shell 0..1, sebagai string. */
    val wallpaperAlpha = stringSetting("zenithWallpaperAlpha", "0.85")

    /**
     * Urutan widget dashboard Home sebagai CSV id
     * (account,version,play,actions). Id tak dikenal diabaikan dan id
     * yang hilang ditambahkan di akhir oleh parser.
     */
    val homeWidgetOrder = stringSetting(
        "zenithHomeWidgetOrder", "account,photo1,version,photo2,play,actions"
    )

    /** Id widget Home yang disembunyikan, CSV (kosong = semua tampil). */
    val homeWidgetHidden = stringSetting("zenithHomeWidgetHidden", "")

    /** Nama file foto widget 1/2 di filesDir/zenith (lokal saja). */
    val photo1Name = stringSetting("zenithPhoto1Name", "")
    val photo2Name = stringSetting("zenithPhoto2Name", "")
    /** Posisi crop foto: center/top/bottom. */
    val photo1Align = stringSetting("zenithPhoto1Align", "center")
    val photo2Align = stringSetting("zenithPhoto2Align", "center")

    /** Animasi latar anime ungu bergerak (aurora/bintang/kelopak). */
    val animatedBackground = boolSetting("zenithAnimatedBackground", true)

    /** Parse nama kualitas tersimpan; nilai tak dikenal jatuh ke High. */
    fun qualityFromName(name: String?): GlassQuality = when (name) {
        GlassQuality.Medium.name -> GlassQuality.Medium
        GlassQuality.Low.name -> GlassQuality.Low
        else -> GlassQuality.High
    }

    /** Parse string angka tersimpan dengan clamp; rusak -> [default]. */
    fun parseFloat(
        raw: String?,
        default: Float,
        range: ClosedFloatingPointRange<Float>
    ): Float = raw?.toFloatOrNull()?.takeIf { it.isFinite() }
        ?.coerceIn(range) ?: default
}
