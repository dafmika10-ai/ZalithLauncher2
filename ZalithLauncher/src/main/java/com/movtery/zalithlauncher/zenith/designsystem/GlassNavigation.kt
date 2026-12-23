package com.movtery.zalithlauncher.zenith.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Satu item navigasi kaca. [glyph] adalah teks/unicode sederhana
 * (mis. "⌂", "▶", "⚙") agar tidak butuh material-icons.
 */
data class GlassNavItem(
    val id: String,
    val label: String,
    val glyph: String
)

/**
 * Navigasi bawah kaca melayang.
 *
 * - Wadah kaca membulat dengan indikator kaca yang meluncur ke item aktif
 *   memakai spring (dampingRatio 0.7).
 * - Ketuk item untuk berpindah; geser (swipe) horizontal pada wadah untuk
 *   pindah ke item berikut/sebelumnya (geser kiri = berikutnya).
 * - Label item aktif selalu sinkron dengan [selectedIndex]; [showLabels]
 *   false menyembunyikan semua label (label tetap ada di semantics).
 *
 * Pemanggil menentukan posisi wadah (mis. align BottomCenter + padding);
 * komponen ini hanya mengisi lebar yang diberikan.
 */
@Composable
fun GlassNavigation(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    heightDp: Dp? = null,
    containerAlpha: Float = 1f
) {
    require(items.isNotEmpty()) { "GlassNavigation membutuhkan minimal satu item" }

    val tokens = LocalGlassTokens.current
    val selected = selectedIndex.coerceIn(0, items.lastIndex)
    val containerHeight = heightDp?.coerceIn(52.dp, 104.dp)
        ?: if (showLabels) 72.dp else 60.dp
    val containerShape = RoundedCornerShape(28.dp)
    val indicatorShape = RoundedCornerShape(22.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight)
            .shadow(elevation = 14.dp, shape = containerShape, clip = false)
            .glassSurface(tokens, containerShape, strong = true, alphaScale = containerAlpha)
            .selectableGroup()
            .pointerInput(items.size, selected) {
                var totalDrag = 0f
                val threshold = 48.dp.toPx()
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        val target = when {
                            totalDrag < -threshold -> selected + 1
                            totalDrag > threshold -> selected - 1
                            else -> selected
                        }.coerceIn(0, items.lastIndex)
                        if (target != selected) onSelect(target)
                        totalDrag = 0f
                    },
                    onDragCancel = { totalDrag = 0f }
                ) { change, dragAmount ->
                    totalDrag += dragAmount
                    change.consume()
                }
            }
    ) {
        val itemWidth = maxWidth / items.size

        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * selected,
            animationSpec = spring(
                dampingRatio = 0.7f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "glassNavIndicator"
        )

        // Indikator kaca di belakang item aktif.
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset + 6.dp, y = 6.dp)
                .width(if (itemWidth > 12.dp) itemWidth - 12.dp else itemWidth)
                .height(containerHeight - 12.dp)
                .clip(indicatorShape)
                .background(tokens.accent.copy(alpha = 0.22f), indicatorShape)
                .border(1.dp, tokens.accent.copy(alpha = 0.45f), indicatorShape)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selected
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        tokens.accent
                    } else {
                        tokens.textSecondary
                    },
                    label = "glassNavItemColor"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(indicatorShape)
                        .clickable { if (!isSelected) onSelect(index) }
                        .semantics {
                            contentDescription = item.label
                            role = Role.Tab
                            this.selected = isSelected
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.glyph,
                        color = contentColor,
                        fontSize = 20.sp,
                        fontWeight = if (isSelected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                    if (showLabels) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}


/**
 * Rail navigasi kaca vertikal untuk layar lebar (tablet landscape
 * >= 840dp): pengganti navigasi bawah, menempel di sisi kiri.
 * Indikator kaca meluncur vertikal dengan spring yang sama; ketuk
 * item untuk berpindah. [showLabels] dan [containerAlpha] mengikuti
 * kustomisasi navigasi yang sama dengan [GlassNavigation].
 */
@Composable
fun GlassNavigationRail(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    containerAlpha: Float = 1f
) {
    require(items.isNotEmpty()) { "GlassNavigationRail membutuhkan minimal satu item" }

    val tokens = LocalGlassTokens.current
    val selected = selectedIndex.coerceIn(0, items.lastIndex)
    val containerShape = RoundedCornerShape(28.dp)
    val indicatorShape = RoundedCornerShape(22.dp)
    val itemHeight = if (showLabels) 76.dp else 64.dp

    BoxWithConstraints(
        modifier = modifier
            .width(92.dp)
            .shadow(elevation = 14.dp, shape = containerShape, clip = false)
            .glassSurface(
                tokens, containerShape,
                strong = true, alphaScale = containerAlpha
            )
            .selectableGroup()
            .padding(vertical = 10.dp)
    ) {
        val indicatorOffset by animateDpAsState(
            targetValue = itemHeight * selected,
            animationSpec = spring(
                dampingRatio = 0.7f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "glassRailIndicator"
        )

        Box(
            modifier = Modifier
                .offset(x = 8.dp, y = indicatorOffset)
                .width(76.dp)
                .height(itemHeight)
                .clip(indicatorShape)
                .background(tokens.accent.copy(alpha = 0.22f), indicatorShape)
                .border(1.dp, tokens.accent.copy(alpha = 0.45f), indicatorShape)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selected
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        tokens.accent
                    } else {
                        tokens.textSecondary
                    },
                    label = "glassRailItemColor"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clip(indicatorShape)
                        .clickable { if (!isSelected) onSelect(index) }
                        .semantics {
                            contentDescription = item.label
                            role = Role.Tab
                            this.selected = isSelected
                        }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.glyph,
                        color = contentColor,
                        fontSize = 22.sp,
                        fontWeight = if (isSelected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                    if (showLabels) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.label,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
