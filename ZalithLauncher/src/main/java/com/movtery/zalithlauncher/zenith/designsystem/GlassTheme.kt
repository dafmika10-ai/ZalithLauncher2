package com.movtery.zalithlauncher.zenith.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Satu preset tema kaca ZENITH AETHER.
 *
 * [glassAlpha] adalah alpha permukaan kaca (0..1), [blurDp] radius blur
 * dekoratif yang disarankan untuk konten di belakang permukaan kaca.
 * [isLight] hanya true untuk tiga preset terang.
 */
data class GlassPreset(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val glassAlpha: Float,
    val blurDp: Float,
    val accent: Color,
    val text: Color,
    val isLight: Boolean = false
)

/** 26 preset bawaan. Urutan sama dengan tabel spesifikasi. */
object GlassPresets {

    val ObsidianViolet = GlassPreset(
        name = "Obsidian Violet",
        primary = Color(0xFF8B5CF6), secondary = Color(0xFFC4B5FD),
        background = Color(0xFF0B0B10), glassAlpha = 0.62f, blurDp = 22f,
        accent = Color(0xFFA78BFA), text = Color(0xFFF5F3FF)
    )
    val LiquidAurora = GlassPreset(
        name = "Liquid Aurora",
        primary = Color(0xFF22D3EE), secondary = Color(0xFFA5F3FC),
        background = Color(0xFF06121A), glassAlpha = 0.58f, blurDp = 26f,
        accent = Color(0xFF67E8F9), text = Color(0xFFECFEFF)
    )
    val MidnightPurple = GlassPreset(
        name = "Midnight Purple",
        primary = Color(0xFF7C3AED), secondary = Color(0xFFDDD6FE),
        background = Color(0xFF120826), glassAlpha = 0.60f, blurDp = 24f,
        accent = Color(0xFFC4B5FD), text = Color(0xFFF5F3FF)
    )
    val ArcticSilver = GlassPreset(
        name = "Arctic Silver",
        primary = Color(0xFF94A3B8), secondary = Color(0xFFE2E8F0),
        background = Color(0xFF0F141B), glassAlpha = 0.55f, blurDp = 20f,
        accent = Color(0xFFCBD5E1), text = Color(0xFFF8FAFC)
    )
    val OceanDeep = GlassPreset(
        name = "Ocean Deep",
        primary = Color(0xFF0EA5E9), secondary = Color(0xFF7DD3FC),
        background = Color(0xFF04121F), glassAlpha = 0.60f, blurDp = 24f,
        accent = Color(0xFF38BDF8), text = Color(0xFFF0F9FF)
    )
    val RoseQuartz = GlassPreset(
        name = "Rose Quartz",
        primary = Color(0xFFF472B6), secondary = Color(0xFFFBCFE8),
        background = Color(0xFF1B0A14), glassAlpha = 0.58f, blurDp = 22f,
        accent = Color(0xFFF9A8D4), text = Color(0xFFFFF1F7)
    )
    val EmeraldNight = GlassPreset(
        name = "Emerald Night",
        primary = Color(0xFF10B981), secondary = Color(0xFFA7F3D0),
        background = Color(0xFF04150F), glassAlpha = 0.60f, blurDp = 22f,
        accent = Color(0xFF34D399), text = Color(0xFFECFDF5)
    )
    val SunsetGlow = GlassPreset(
        name = "Sunset Glow",
        primary = Color(0xFFF97316), secondary = Color(0xFFFDBA74),
        background = Color(0xFF1C0E04), glassAlpha = 0.58f, blurDp = 22f,
        accent = Color(0xFFFB923C), text = Color(0xFFFFF7ED)
    )
    val AmoledPure = GlassPreset(
        name = "AMOLED Pure",
        primary = Color(0xFFA78BFA), secondary = Color(0xFFEDE9FE),
        background = Color(0xFF000000), glassAlpha = 0.72f, blurDp = 14f,
        accent = Color(0xFFC4B5FD), text = Color(0xFFFFFFFF)
    )
    val GraphiteGlass = GlassPreset(
        name = "Graphite Glass",
        primary = Color(0xFF9CA3AF), secondary = Color(0xFFE5E7EB),
        background = Color(0xFF111113), glassAlpha = 0.60f, blurDp = 18f,
        accent = Color(0xFFD1D5DB), text = Color(0xFFFAFAFA)
    )
    val NebulaDrift = GlassPreset(
        name = "Nebula Drift",
        primary = Color(0xFF6366F1), secondary = Color(0xFFC7D2FE),
        background = Color(0xFF0A0A24), glassAlpha = 0.57f, blurDp = 26f,
        accent = Color(0xFF818CF8), text = Color(0xFFEEF2FF)
    )
    val SakuraMist = GlassPreset(
        name = "Sakura Mist",
        primary = Color(0xFFFB7185), secondary = Color(0xFFFFE4E6),
        background = Color(0xFF1F0B12), glassAlpha = 0.56f, blurDp = 24f,
        accent = Color(0xFFFDA4AF), text = Color(0xFFFFF1F2)
    )
    val ForestGlass = GlassPreset(
        name = "Forest Glass",
        primary = Color(0xFF22C55E), secondary = Color(0xFFBBF7D0),
        background = Color(0xFF06170C), glassAlpha = 0.60f, blurDp = 20f,
        accent = Color(0xFF4ADE80), text = Color(0xFFF0FDF4)
    )
    val GoldenHour = GlassPreset(
        name = "Golden Hour",
        primary = Color(0xFFF59E0B), secondary = Color(0xFFFDE68A),
        background = Color(0xFF1A1204), glassAlpha = 0.58f, blurDp = 22f,
        accent = Color(0xFFFBBF24), text = Color(0xFFFFFBEB)
    )
    val CrimsonDusk = GlassPreset(
        name = "Crimson Dusk",
        primary = Color(0xFFEF4444), secondary = Color(0xFFFECACA),
        background = Color(0xFF1C0505), glassAlpha = 0.60f, blurDp = 22f,
        accent = Color(0xFFF87171), text = Color(0xFFFEF2F2)
    )
    val IceCrystal = GlassPreset(
        name = "Ice Crystal",
        primary = Color(0xFF38BDF8), secondary = Color(0xFFE0F2FE),
        background = Color(0xFF07141D), glassAlpha = 0.52f, blurDp = 28f,
        accent = Color(0xFF7DD3FC), text = Color(0xFFF0F9FF)
    )
    val LavenderHaze = GlassPreset(
        name = "Lavender Haze",
        primary = Color(0xFFA78BFA), secondary = Color(0xFFEDE9FE),
        background = Color(0xFF14101F), glassAlpha = 0.55f, blurDp = 26f,
        accent = Color(0xFFC4B5FD), text = Color(0xFFFAF5FF)
    )
    val MintFrost = GlassPreset(
        name = "Mint Frost",
        primary = Color(0xFF2DD4BF), secondary = Color(0xFFCCFBF1),
        background = Color(0xFF041614), glassAlpha = 0.56f, blurDp = 24f,
        accent = Color(0xFF5EEAD4), text = Color(0xFFF0FDFA)
    )
    val RoyalIndigo = GlassPreset(
        name = "Royal Indigo",
        primary = Color(0xFF4F46E5), secondary = Color(0xFFC7D2FE),
        background = Color(0xFF0B0B2A), glassAlpha = 0.62f, blurDp = 22f,
        accent = Color(0xFF818CF8), text = Color(0xFFEEF2FF)
    )
    val PeachSorbet = GlassPreset(
        name = "Peach Sorbet",
        primary = Color(0xFFFB923C), secondary = Color(0xFFFFEDD5),
        background = Color(0xFF1E1006), glassAlpha = 0.56f, blurDp = 24f,
        accent = Color(0xFFFDBA74), text = Color(0xFFFFF7ED)
    )
    val Monochrome = GlassPreset(
        name = "Monochrome",
        primary = Color(0xFFE5E7EB), secondary = Color(0xFF9CA3AF),
        background = Color(0xFF0A0A0A), glassAlpha = 0.64f, blurDp = 16f,
        accent = Color(0xFFFFFFFF), text = Color(0xFFFAFAFA)
    )
    val CyberLime = GlassPreset(
        name = "Cyber Lime",
        primary = Color(0xFF84CC16), secondary = Color(0xFFD9F99D),
        background = Color(0xFF0E1604), glassAlpha = 0.60f, blurDp = 20f,
        accent = Color(0xFFA3E635), text = Color(0xFFF7FEE7)
    )
    val DeepSeaViolet = GlassPreset(
        name = "Deep Sea Violet",
        primary = Color(0xFF6D28D9), secondary = Color(0xFF67E8F9),
        background = Color(0xFF07051A), glassAlpha = 0.59f, blurDp = 25f,
        accent = Color(0xFF22D3EE), text = Color(0xFFF5F3FF)
    )
    val PearlLight = GlassPreset(
        name = "Pearl Light",
        primary = Color(0xFF8B5CF6), secondary = Color(0xFFC4B5FD),
        background = Color(0xFFF4F1FA), glassAlpha = 0.70f, blurDp = 24f,
        accent = Color(0xFF7C3AED), text = Color(0xFF17141F),
        isLight = true
    )
    val SnowGlass = GlassPreset(
        name = "Snow Glass",
        primary = Color(0xFF0EA5E9), secondary = Color(0xFFBAE6FD),
        background = Color(0xFFF2F7FB), glassAlpha = 0.68f, blurDp = 26f,
        accent = Color(0xFF0284C7), text = Color(0xFF0C1A24),
        isLight = true
    )
    val BlushLight = GlassPreset(
        name = "Blush Light",
        primary = Color(0xFFEC4899), secondary = Color(0xFFFBCFE8),
        background = Color(0xFFFBF2F7), glassAlpha = 0.68f, blurDp = 24f,
        accent = Color(0xFFDB2777), text = Color(0xFF241019),
        isLight = true
    )

    /** Semua preset, urutan sama dengan deklarasi di atas. */
    val all: List<GlassPreset> = listOf(
        ObsidianViolet, LiquidAurora, MidnightPurple, ArcticSilver,
        OceanDeep, RoseQuartz, EmeraldNight, SunsetGlow,
        AmoledPure, GraphiteGlass, NebulaDrift, SakuraMist,
        ForestGlass, GoldenHour, CrimsonDusk, IceCrystal,
        LavenderHaze, MintFrost, RoyalIndigo, PeachSorbet,
        Monochrome, CyberLime, DeepSeaViolet,
        PearlLight, SnowGlass, BlushLight
    )

    val default: GlassPreset = ObsidianViolet

    /** Cari preset berdasarkan nama; kembalikan [default] bila tidak ditemukan. */
    fun byName(name: String?): GlassPreset =
        all.firstOrNull { it.name == name } ?: default
}

/**
 * Kualitas efek kaca.
 * - [High]: alpha dan blur sesuai preset.
 * - [Medium]: permukaan sedikit lebih pekat, blur diperkecil.
 * - [Low]: permukaan jauh lebih pekat, tanpa blur (paling ringan).
 */
enum class GlassQuality { High, Medium, Low }

/**
 * Token turunan dari [GlassPreset] + [GlassQuality]; inilah yang dibaca
 * komponen lewat [LocalGlassTokens].
 */
data class GlassTokens(
    val preset: GlassPreset,
    val quality: GlassQuality,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    /** Permukaan kaca utama (sudah termasuk alpha). */
    val surface: Color,
    /** Permukaan kaca lebih pekat, untuk elemen yang harus lebih terbaca. */
    val surfaceStrong: Color,
    val border: Color,
    val highlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    /** Warna teks/ikon di atas [primary]. */
    val onPrimary: Color,
    /** Alpha efektif setelah penyesuaian kualitas. */
    val glassAlpha: Float,
    /** Radius blur efektif setelah penyesuaian kualitas. */
    val blurRadius: Dp,
    val isLight: Boolean
) {
    companion object {
        fun from(preset: GlassPreset, quality: GlassQuality): GlassTokens {
            val alpha = when (quality) {
                GlassQuality.High -> preset.glassAlpha
                GlassQuality.Medium -> (preset.glassAlpha + 0.08f).coerceAtMost(0.90f)
                GlassQuality.Low -> (preset.glassAlpha + 0.18f).coerceAtMost(0.95f)
            }.coerceIn(0f, 1f)

            val blur = when (quality) {
                GlassQuality.High -> preset.blurDp
                GlassQuality.Medium -> preset.blurDp * 0.55f
                GlassQuality.Low -> 0f
            }.dp

            // Dasar permukaan: background digeser sedikit ke arah warna teks
            // supaya kaca tetap terlihat di atas background polos, lalu diberi
            // alpha agar wallpaper/konten di belakangnya tetap tembus.
            val surfaceBase = lerp(
                preset.background,
                preset.text,
                if (preset.isLight) 0.02f else 0.10f
            )

            return GlassTokens(
                preset = preset,
                quality = quality,
                primary = preset.primary,
                secondary = preset.secondary,
                accent = preset.accent,
                background = preset.background,
                surface = surfaceBase.copy(alpha = alpha),
                surfaceStrong = surfaceBase.copy(
                    alpha = (alpha + 0.18f).coerceAtMost(0.94f)
                ),
                border = lerp(preset.text, preset.accent, 0.35f)
                    .copy(alpha = if (preset.isLight) 0.22f else 0.28f),
                highlight = Color.White.copy(
                    alpha = if (preset.isLight) 0.55f else 0.20f
                ),
                textPrimary = preset.text,
                textSecondary = preset.text.copy(alpha = 0.68f),
                onPrimary = contrastingOn(preset.primary),
                glassAlpha = alpha,
                blurRadius = blur,
                isLight = preset.isLight
            )
        }
    }
}

/** Hitam atau putih, mana yang lebih terbaca di atas [color]. */
internal fun contrastingOn(color: Color): Color =
    if (color.luminance() > 0.45f) Color(0xFF111116) else Color.White

/**
 * Token kaca aktif. Default-nya preset bawaan kualitas High supaya komponen
 * tetap bisa dipakai (mis. di preview) tanpa [GlassThemeProvider].
 */
val LocalGlassTokens = staticCompositionLocalOf<GlassTokens> {
    GlassTokens.from(GlassPresets.default, GlassQuality.High)
}

/**
 * State Haze untuk backdrop blur/refraksi nyata di belakang permukaan
 * kaca. Latar shell mendaftarkan diri dengan hazeSource(state ini);
 * [glassSurface] mengonsumsi. Null = fallback permukaan translusen.
 */
val LocalGlassHazeState = staticCompositionLocalOf<HazeState?> { null }

/** ColorScheme Material3 turunan preset, agar komponen M3 ikut bertema. */
fun GlassPreset.toColorScheme(): ColorScheme {
    val surface = lerp(background, text, if (isLight) 0.02f else 0.08f)
    val surfaceVariant = lerp(background, text, if (isLight) 0.06f else 0.14f)
    val outline = lerp(text, accent, 0.35f).copy(alpha = 0.45f)
    return if (isLight) {
        lightColorScheme(
            primary = primary,
            onPrimary = contrastingOn(primary),
            primaryContainer = lerp(background, primary, 0.18f),
            onPrimaryContainer = text,
            secondary = secondary,
            onSecondary = contrastingOn(secondary),
            secondaryContainer = lerp(background, secondary, 0.25f),
            onSecondaryContainer = text,
            tertiary = accent,
            onTertiary = contrastingOn(accent),
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = text.copy(alpha = 0.70f),
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.25f),
            surfaceDim = background,
            surfaceBright = lerp(background, text, 0.16f),
            surfaceContainerLowest = background,
            surfaceContainerLow = surface,
            surfaceContainer = lerp(background, primary, 0.10f),
            surfaceContainerHigh = lerp(background, primary, 0.16f),
            surfaceContainerHighest = lerp(background, primary, 0.22f),
            inverseSurface = text,
            inverseOnSurface = background,
            inversePrimary = primary,
            scrim = Color.Black.copy(alpha = 0.45f)
        )
    } else {
        darkColorScheme(
            primary = primary,
            onPrimary = contrastingOn(primary),
            primaryContainer = lerp(background, primary, 0.28f),
            onPrimaryContainer = text,
            secondary = secondary,
            onSecondary = contrastingOn(secondary),
            secondaryContainer = lerp(background, secondary, 0.22f),
            onSecondaryContainer = text,
            tertiary = accent,
            onTertiary = contrastingOn(accent),
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = text.copy(alpha = 0.70f),
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.25f),
            surfaceDim = background,
            surfaceBright = lerp(background, text, 0.18f),
            surfaceContainerLowest = background,
            surfaceContainerLow = surface,
            surfaceContainer = lerp(background, primary, 0.12f),
            surfaceContainerHigh = lerp(background, primary, 0.18f),
            surfaceContainerHighest = lerp(background, primary, 0.25f),
            inverseSurface = text,
            inverseOnSurface = background,
            inversePrimary = primary,
            scrim = Color.Black.copy(alpha = 0.55f)
        )
    }
}

/**
 * Provider tema kaca: memasang [LocalGlassTokens], [MaterialTheme] dengan
 * colorScheme turunan preset, dan background preset di belakang konten.
 *
 * Konten dekoratif (wallpaper/gradasi) yang ingin terlihat tembus kaca
 * sebaiknya digambar oleh pemanggil di dalam [content], di belakang
 * komponen kaca; provider ini hanya mengisi warna background dasar.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun GlassThemeProvider(
    preset: GlassPreset = GlassPresets.default,
    quality: GlassQuality = GlassQuality.High,
    fontFamily: FontFamily? = null,
    content: @Composable () -> Unit
) {
    val tokens = remember(preset, quality) { GlassTokens.from(preset, quality) }
    val colorScheme = remember(preset) { preset.toColorScheme() }
    // Font kustom (impor TTF/OTF) diterapkan ke semua gaya teks shell.
    // Layar upstream memasang ZalithLauncherTheme sendiri di dalam,
    // jadi font upstream tidak ikut berubah.
    val typography = remember(fontFamily) {
        if (fontFamily == null) {
            // Elegant serif display type (system serif, freely licensed)
            // for headings, clean sans for body: premium editorial feel.
            val base = Typography()
            Typography(
                displayLarge = base.displayLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                displayMedium = base.displayMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                displaySmall = base.displaySmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                headlineLarge = base.headlineLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                headlineMedium = base.headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                titleLarge = base.titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold),
                titleMedium = base.titleMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium)
            )
        } else {
            val base = Typography()
            fun TextStyle.withFont() = copy(fontFamily = fontFamily)
            Typography(
                displayLarge = base.displayLarge.withFont(),
                displayMedium = base.displayMedium.withFont(),
                displaySmall = base.displaySmall.withFont(),
                headlineLarge = base.headlineLarge.withFont(),
                headlineMedium = base.headlineMedium.withFont(),
                headlineSmall = base.headlineSmall.withFont(),
                titleLarge = base.titleLarge.withFont(),
                titleMedium = base.titleMedium.withFont(),
                titleSmall = base.titleSmall.withFont(),
                bodyLarge = base.bodyLarge.withFont(),
                bodyMedium = base.bodyMedium.withFont(),
                bodySmall = base.bodySmall.withFont(),
                labelLarge = base.labelLarge.withFont(),
                labelMedium = base.labelMedium.withFont(),
                labelSmall = base.labelSmall.withFont()
            )
        }
    }

    val hazeState = rememberHazeState()
    MaterialTheme(colorScheme = colorScheme, typography = typography) {
        CompositionLocalProvider(
            LocalGlassTokens provides tokens,
            LocalGlassHazeState provides hazeState
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(preset.background)
            ) {
                content()
            }
        }
    }
}
