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
 * Kualitas kaca disimpan sebagai string, bukan enumSetting: dokumen API
 * membuktikan `enumSetting` ada, tetapi tipe return-nya tidak
 * terdokumentasi, jadi stringSetting (return StringSettingUnit terbukti)
 * dipilih agar compile-safe. Konversi ke [GlassQuality] lewat
 * [qualityFromName].
 */
object ZenithSettings : SettingsRegistry() {

    /** Nama preset tema aktif, mis. "Obsidian Violet" (lihat GlassPresets). */
    val themePreset = stringSetting("zenithThemePreset", "Obsidian Violet")

    /** Nama [GlassQuality] aktif: "High", "Medium", atau "Low". */
    val glassQuality = stringSetting("zenithGlassQuality", GlassQuality.High.name)

    /** Tampilkan label teks di navigasi bawah kaca. */
    val showNavLabels = boolSetting("zenithShowNavLabels", true)

    /** Parse nama kualitas tersimpan; nilai tak dikenal jatuh ke High. */
    fun qualityFromName(name: String?): GlassQuality = when (name) {
        GlassQuality.Medium.name -> GlassQuality.Medium
        GlassQuality.Low.name -> GlassQuality.Low
        else -> GlassQuality.High
    }
}
