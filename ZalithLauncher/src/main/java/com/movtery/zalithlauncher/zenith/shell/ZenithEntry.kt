package com.movtery.zalithlauncher.zenith.shell

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tombol entry melayang ZENITH AETHER di UI upstream. UI lama tetap
 * utuh sebagai fallback; tombol ini hanya membuka [ZenithActivity].
 */
@Composable
fun ZenithEntryButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 88.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF8B5CF6).copy(alpha = 0.82f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                .clickable {
                    context.startActivity(Intent(context, ZenithActivity::class.java))
                }
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .semantics {
                    contentDescription = "Buka ZENITH AETHER"
                    role = Role.Button
                }
        ) {
            Text(
                text = "✦ ZENITH",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
