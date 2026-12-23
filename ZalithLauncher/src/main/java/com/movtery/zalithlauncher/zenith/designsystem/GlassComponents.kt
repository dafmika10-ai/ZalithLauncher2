package com.movtery.zalithlauncher.zenith.designsystem

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/*
 * Backdrop blur/refraksi nyata memakai Haze (dev.chrisbanes.haze,
 * terpin) lewat glassSurface; latar shell adalah hazeSource.
 * Kualitas Low = fallback translusen tanpa backdrop blur untuk
 * perangkat lemah. Modifier.blur bawaan hanya untuk konten dekoratif.
 */

/**
 * Blur untuk konten dekoratif di belakang permukaan kaca.
 * Hanya aktif di API 31+ (RenderEffect) dan bila radius > 0.
 */
fun Modifier.glassBlur(radius: Dp): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radius > 0.dp) {
        this.blur(radius)
    } else {
        this
    }

/** [glassBlur] dengan radius dari token aktif. */
@Composable
fun Modifier.glassBlur(): Modifier = glassBlur(LocalGlassTokens.current.blurRadius)

/**
 * Permukaan kaca Liquid Glass.
 *
 * Bila [LocalGlassHazeState] tersedia dan kualitas bukan Low, memakai
 * Haze Glass (backdrop blur + refraksi + highlight nyata dari konten
 * di belakang permukaan, mis. wallpaper anime bergerak). Kualitas Low
 * atau tanpa Haze state jatuh ke permukaan translusen berlapis +
 * border + highlight tepi atas (fallback perangkat lemah, tetap
 * terbaca). [alphaScale] mengatur transparansi tambahan (navigasi).
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.glassSurface(
    tokens: GlassTokens,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    strong: Boolean = false,
    alphaScale: Float = 1f
): Modifier {
    val hazeState = LocalGlassHazeState.current
    val surface = if (strong) tokens.surfaceStrong else tokens.surface
    val scaledSurface = surface.copy(
        alpha = (surface.alpha * alphaScale.coerceIn(0f, 1f))
            .coerceIn(0f, 1f)
    )
    val base = if (hazeState != null && tokens.quality != GlassQuality.Low) {
        val tintAlpha = (if (strong) 0.50f else 0.38f) *
            alphaScale.coerceIn(0f, 1f)
        this.hazeGlass(
            input = HazeInput.Sources(hazeState),
            style = GlassStyle.regular.then {
                shape(shape)
                tint(surface.copy(alpha = tintAlpha))
            }
        )
    } else {
        this
            .clip(shape)
            .background(scaledSurface, shape)
    }
    return base
        .border(width = 1.dp, color = tokens.border, shape = shape)
        .drawWithContent {
            drawContent()
            // Highlight tepi atas: garis tipis di dalam border.
            val inset = size.height.coerceAtMost(28.dp.toPx())
            drawLine(
                color = tokens.highlight,
                start = Offset(inset, 1.dp.toPx()),
                end = Offset(size.width - inset, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
            // Refleksi lembut diagonal di sudut kiri atas.
            drawLine(
                color = tokens.highlight.copy(alpha = 0.35f),
                start = Offset(2.dp.toPx(), size.height * 0.45f),
                end = Offset(size.width * 0.35f, 2.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
}

/** [glassSurface] dengan token aktif. */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.glassSurface(
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    strong: Boolean = false
): Modifier = glassSurface(LocalGlassTokens.current, shape, strong)

/**
 * Kartu kaca. Bila [onClick] diisi, seluruh kartu bisa diketuk.
 * Konten disusun vertikal (Column).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    var cardModifier = modifier.glassSurface(tokens, shape, strong = strong)
    if (onClick != null) {
        cardModifier = cardModifier.clickable { onClick() }
    }
    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Panel kaca yang lebih besar/pekat dari [GlassCard], untuk wadah utama
 * layar atau sheet. Konten bebas (Box).
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = modifier
            .glassSurface(tokens, shape, strong = true)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Tombol utama berbentuk pil dengan gradasi primary -> accent.
 * [glyph] adalah teks/unicode sederhana (mis. "▶"), bukan ikon font.
 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glyph: String? = null
) {
    val tokens = LocalGlassTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "glassButtonScale"
    )
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(tokens.primary, tokens.accent)
                ),
                shape = shape
            )
            .border(1.dp, tokens.highlight.copy(alpha = 0.35f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) { onClick() }
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (glyph != null) {
                Text(
                    text = glyph,
                    color = tokens.onPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = tokens.onPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Tombol ikon kaca berbentuk lingkaran. Ikonnya [glyph] teks/unicode
 * sederhana (mis. "⚙", "＋", "←") agar tidak butuh material-icons.
 */
@Composable
fun GlassIconButton(
    glyph: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false
) {
    val tokens = LocalGlassTokens.current
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clip(shape)
            .background(
                color = if (selected) {
                    tokens.accent.copy(alpha = 0.30f)
                } else {
                    tokens.surface
                },
                shape = shape
            )
            .border(
                width = 1.dp,
                color = if (selected) tokens.accent.copy(alpha = 0.55f) else tokens.border,
                shape = shape
            )
            .clickable(enabled = enabled) { onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = if (selected) tokens.accent else tokens.textPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Kolom pencarian kaca. [onSearch] dipanggil saat tombol search di keyboard
 * ditekan. Tombol "×" muncul untuk menghapus teks.
 */
@Composable
fun GlassSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Cari",
    onSearch: (() -> Unit)? = null
) {
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(percent = 50)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .glassSurface(tokens, shape, strong = true),
        singleLine = true,
        textStyle = TextStyle(
            color = tokens.textPrimary,
            fontSize = 16.sp
        ),
        cursorBrush = SolidColor(tokens.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = { onSearch?.invoke() }
        ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⌕",
                    color = tokens.textSecondary,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = tokens.textSecondary,
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
                if (value.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { onValueChange("") }
                            .semantics { contentDescription = "Hapus pencarian" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "×",
                            color = tokens.textSecondary,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    )
}

/** Switch Material3 dengan warna tema kaca. */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val tokens = LocalGlassTokens.current
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = tokens.onPrimary,
            checkedTrackColor = tokens.primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = tokens.textSecondary,
            uncheckedTrackColor = tokens.surfaceStrong,
            uncheckedBorderColor = tokens.border,
            disabledCheckedThumbColor = tokens.onPrimary.copy(alpha = 0.6f),
            disabledCheckedTrackColor = tokens.primary.copy(alpha = 0.4f),
            disabledUncheckedThumbColor = tokens.textSecondary.copy(alpha = 0.6f),
            disabledUncheckedTrackColor = tokens.surfaceStrong.copy(alpha = 0.5f),
            disabledUncheckedBorderColor = tokens.border.copy(alpha = 0.5f)
        )
    )
}

/** Slider Material3 dengan warna tema kaca. */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val tokens = LocalGlassTokens.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = tokens.accent,
            activeTrackColor = tokens.primary,
            inactiveTrackColor = tokens.textPrimary.copy(alpha = 0.18f),
            disabledThumbColor = tokens.accent.copy(alpha = 0.4f),
            disabledActiveTrackColor = tokens.primary.copy(alpha = 0.4f),
            disabledInactiveTrackColor = tokens.textPrimary.copy(alpha = 0.10f)
        )
    )
}

/**
 * Bilah progres kaca. [progress] 0..1; perubahan nilai dianimasikan halus.
 */
@Composable
fun GlassProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val tokens = LocalGlassTokens.current
    val safeProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = spring(dampingRatio = 0.9f),
        label = "glassProgress"
    )
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(tokens.textPrimary.copy(alpha = 0.14f), shape)
            .border(1.dp, tokens.border, shape)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeProgress,
                    range = 0f..1f
                )
            }
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(tokens.primary, tokens.accent)
                        ),
                        shape = shape
                    )
            )
        }
    }
}

