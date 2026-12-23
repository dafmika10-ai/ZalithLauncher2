package com.movtery.zalithlauncher.zenith.shell

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Animated ZENITH AETHER splash: lavender Z rises with a soft glow,
 * name fades in, then the whole overlay fades out. Total under a
 * second and never blocks startup work running underneath.
 * Respects the system animator duration scale (reduced motion):
 * when animations are disabled it shows briefly and statically.
 */
@Composable
fun ZenithSplashOverlay() {
    val context = LocalContext.current
    val animationsEnabled = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) > 0f
    }
    var visible by remember { mutableStateOf(true) }
    val progress = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val fadeOut = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        if (animationsEnabled) {
            progress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            delay(180)
            fadeOut.animateTo(0f, tween(260))
        } else {
            delay(350)
        }
        visible = false
    }
    if (!visible) return

    val p = progress.value
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fadeOut.value)
            .background(Color(0xFF050508)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .size(150.dp)
                    .scale(0.82f + 0.18f * p)
                    .alpha(p)
            ) {
                // soft violet glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7C5CFC).copy(alpha = 0.35f * p), Color.Transparent),
                        center = center, radius = size.minDimension * 0.55f
                    ),
                    radius = size.minDimension * 0.55f
                )
                val w = size.width; val h = size.height
                fun pt(x: Float, y: Float) = Offset(w * x, h * y)
                val z = Path().apply {
                    moveTo(pt(0.18f, 0.22f).x, pt(0.18f, 0.22f).y)
                    lineTo(pt(0.82f, 0.22f).x, pt(0.82f, 0.22f).y)
                    lineTo(pt(0.55f, 0.44f).x, pt(0.55f, 0.44f).y)
                    lineTo(pt(0.88f, 0.44f).x, pt(0.88f, 0.44f).y)
                    lineTo(pt(0.68f, 0.78f).x, pt(0.68f, 0.78f).y)
                    lineTo(pt(0.12f, 0.78f).x, pt(0.12f, 0.78f).y)
                    lineTo(pt(0.40f, 0.56f).x, pt(0.40f, 0.56f).y)
                    lineTo(pt(0.10f, 0.56f).x, pt(0.10f, 0.56f).y)
                    close()
                }
                drawPath(z, brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFD6C6FF), Color(0xFFA78BFA), Color(0xFF7C5CFC)),
                    start = Offset(0f, 0f), end = Offset(w, h)
                ))
                drawPath(z, color = Color(0xFFEDE9FE).copy(alpha = 0.8f), style = Stroke(width = 2.5f))
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "ZENITH AETHER",
                color = Color(0xFFF5F3FF),
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                letterSpacing = 6.sp,
                modifier = Modifier.alpha(p)
            )
            Text(
                text = "Listen deeper. Play deeper.",
                color = Color(0xFFC4B5FD),
                fontSize = 13.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.alpha(p * 0.9f)
            )
        }
    }
}
