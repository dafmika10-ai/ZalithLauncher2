package com.movtery.zalithlauncher.zenith.shell

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.activities.MainActivity
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.ui.screens.content.elements.LaunchGameOperation
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LaunchGameViewModel
import com.movtery.zalithlauncher.zenith.designsystem.GlassButton
import com.movtery.zalithlauncher.zenith.designsystem.GlassDialog
import com.movtery.zalithlauncher.zenith.designsystem.GlassPresets
import com.movtery.zalithlauncher.zenith.designsystem.GlassThemeProvider
import com.movtery.zalithlauncher.zenith.designsystem.LocalGlassTokens
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity shell ZENITH AETHER (Compose).
 *
 * Wiring nyata:
 * - Turunan [BaseAppCompatActivity] agar refreshContext/loadAllSettings/
 *   refreshData upstream tetap jalan; [refreshData] dipanggil di onCreate
 *   seperti MainActivity.
 * - Tema dari [ZenithSettings] (reaktif lewat `.state`): mengubah preset
 *   atau kualitas di halaman Customize langsung menerapkan tema baru.
 * - Play lewat jalur resmi: ZenithShell -> onPlay ->
 *   [LaunchGameViewModel.tryLaunch] + composable [LaunchGameOperation]
 *   terpasang (dialog NoVersion/NoAccount/renderer/plugin/relogin dan
 *   pemanggilan start() ada di sana). Tanpa composable itu tryLaunch
 *   hanya mengubah state.
 * - Kolektor [EventViewModel.events] untuk cabang yang signature-nya
 *   terbukti: Launch.Game, OpenLink, KeepScreen.
 * - Dialog progres sederhana dari [LaunchGameViewModel.launchFlow]
 *   dengan tombol batal ([LaunchGameViewModel.cancel]).
 *
 * Scaffold / belum dihubungkan (jujur, lihat laporan):
 * - Activity ini belum didaftarkan di AndroidManifest dan belum jadi
 *   tujuan Splash; jangan jadikan MAIN/LAUNCHER sebelum Splash selesai.
 * - Renderers.init()/PluginLoader/NotificationManager.initManager yang
 *   dilakukan MainActivity.onCreate belum ditiru di sini (package-nya
 *   tidak terdokumentasi di dokumen API). Bila Activity ini jadi layar
 *   pertama, inisialisasi itu harus dipastikan jalan sebelum launch.
 * - ensureVulkanSupported selalu true (bukan VulkanCheckerViewModel
 *   upstream) dan submitError kosong (ErrorViewModel belum dihubungkan),
 *   sesuai spesifikasi tahap ini.
 * - Event ShowToast dan cabang lain (Key/Game/Terracotta/Guide/dll.)
 *   belum ditangani: cara me-render AndroidStringText tidak
 *   terdokumentasi, jadi tidak ditebak.
 * - Layar upstream dibuka dengan startActivity(MainActivity) apa adanya;
 *   navigasi spesifik (Settings/Akun/katalog) di dalam MainActivity
 *   belum dihubungkan.
 */
@AndroidEntryPoint
class ZenithActivity : BaseAppCompatActivity() {

    private val launchGameViewModel: LaunchGameViewModel by viewModels()
    private val eventViewModel: EventViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshData()
        setContent {
            val presetName = ZenithSettings.themePreset.state
            val qualityName = ZenithSettings.glassQuality.state
            val preset = GlassPresets.byName(presetName)
            val quality = ZenithSettings.qualityFromName(qualityName)

            // Event hilang bila tidak ada kolektor aktif
            // (extraBufferCapacity = 1), jadi kolektor dipasang selalu.
            LaunchedEffect(eventViewModel) {
                eventViewModel.events.collect { event -> handleEvent(event) }
            }

            val launchFlow by launchGameViewModel.launchFlow.collectAsState()

            GlassThemeProvider(preset = preset, quality = quality) {
                ZenithShell(
                    onPlay = { launchGameViewModel.tryLaunch(null) },
                    onOpenUpstream = { openUpstream() }
                )

                LaunchGameOperation(
                    activity = this@ZenithActivity,
                    eventViewModel = eventViewModel,
                    launchGameViewModel = launchGameViewModel,
                    exitActivity = { finish() },
                    ensureVulkanSupported = { _, _ -> true },
                    submitError = {},
                    toAccountManageScreen = { openUpstream() },
                    toVersionManageScreen = { openUpstream() },
                    navigateToWeb = { url -> openLink(url) }
                )

                if (launchFlow != null) {
                    val tokens = LocalGlassTokens.current
                    GlassDialog(
                        onDismissRequest = { launchGameViewModel.cancel() },
                        title = "Menyiapkan permainan"
                    ) {
                        Text(
                            text = "Memeriksa akun, berkas permainan, dan renderer. " +
                                "Jangan tutup aplikasi selama proses ini berjalan.",
                            color = tokens.textSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        GlassButton(
                            text = "Batalkan",
                            onClick = { launchGameViewModel.cancel() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Registry ZENITH tidak terdaftar di loadAllSettings upstream,
        // jadi reload sendiri agar nilai tidak basi setelah kembali
        // dari layar upstream / proses lain.
        ZenithSettings.reloadAll()
    }

    /** Buka UI upstream apa adanya; back dari sana kembali ke shell ini. */
    private fun openUpstream() {
        startActivity(Intent(this, MainActivity::class.java))
    }

    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleEvent(event: EventViewModel.Event) {
        when (event) {
            is EventViewModel.Event.Launch.Game ->
                launchGameViewModel.tryLaunch(event.version)
            is EventViewModel.Event.OpenLink -> openLink(event.url)
            is EventViewModel.Event.KeepScreen -> {
                if (event.on) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            // Cabang lain (ShowToast, Key, Game, Terracotta, Guide, ...)
            // belum ditangani di shell ini; lihat catatan kelas di atas.
            else -> Unit
        }
    }
}
