package com.movtery.zalithlauncher.zenith.shell

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.movtery.guide.GuideHost
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.filemanager.FileManagerLauncher
import com.movtery.zalithlauncher.filemanager.events.FileManagerEvent
import com.movtery.zalithlauncher.filemanager.events.FileManagerEventRegistrar
import com.movtery.zalithlauncher.game.path.getVersionsHome
import com.movtery.zalithlauncher.game.plugin.PluginLoader
import com.movtery.zalithlauncher.game.renderer.Renderers
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.notification.NotificationManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.activities.MainActivity
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.ui.base.ObserveFullScreenSetting
import com.movtery.zalithlauncher.ui.guide.NextTipLabel
import com.movtery.zalithlauncher.ui.guide.rememberAppGuides
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.FirstLoginMenu
import com.movtery.zalithlauncher.ui.screens.content.elements.Background
import com.movtery.zalithlauncher.ui.screens.content.elements.LaunchGameOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.TitleTaskFlowDialog
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.screens.content.navigateToWeb
import com.movtery.zalithlauncher.ui.screens.main.MainScreen
import com.movtery.zalithlauncher.ui.theme.ZalithLauncherTheme
import com.movtery.zalithlauncher.ui.toAndroidString
import com.movtery.zalithlauncher.ui.vulkan_checker.VulkanChecker
import com.movtery.zalithlauncher.utils.device.VulkanCheckRequest
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.LaunchGameViewModel
import com.movtery.zalithlauncher.viewmodel.ModifyVersionOperation
import com.movtery.zalithlauncher.viewmodel.ModifyVersionViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackConfirmUseMobileDataOperation
import com.movtery.zalithlauncher.viewmodel.ModpackImportOperation
import com.movtery.zalithlauncher.viewmodel.ModpackImportViewModel
import com.movtery.zalithlauncher.viewmodel.ModpackVersionNameOperation
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.VulkanCheckerViewModel
import com.movtery.zalithlauncher.zenith.designsystem.GlassPresets
import com.movtery.zalithlauncher.zenith.designsystem.GlassThemeProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import kotlinx.coroutines.withContext

/**
 * Activity shell ZENITH AETHER (Compose).
 *
 * Jalur navigasi upstream yang terbukti dari source (MainActivity +
 * MainScreen + DownloadScreen), bukan intent/extra ke MainActivity:
 * Activity ini menampung host upstream yang sama persis —
 * [ScreenBackStackViewModel] + [MainScreen] di dalam
 * [ZalithLauncherTheme] + [GuideHost] + [Background] — dan shell
 * ZENITH tampil bergantian dengannya. Membuka layar upstream cukup
 * menavigasi stack yang sama seperti TopBar/LauncherScreen upstream:
 * - Discover: `screenBackStackModel.navigateToDownload(targetScreen)`
 *   (fungsi publik di DownloadScreen.kt, pola tombol Download TopBar).
 * - Settings: `mainScreen.removeAndNavigateTo(clearBeforeNavKeys,
 *   settingsScreen)` (pola tombol Settings TopBar).
 * - Akun: `mainScreen.navigateTo(NestedNavKey.AccountManager(menu),
 *   useClassEquality = true)` (pola toAccountManageScreen MainActivity).
 * - Detail versi: `mainScreen.navigateTo(
 *   NestedNavKey.VersionSettings(version), useClassEquality = true)`
 *   (pola navigateToVersions di NavigationUI MainScreen).
 *
 * Kembali ke shell: [BackHandler] di sini didaftarkan sebelum
 * MainScreen, jadi handler NavDisplay upstream (terdaftar sesudahnya)
 * menang selama stack masih bisa di-pop; di root LauncherMain handler
 * upstream nonaktif dan handler ini yang menutup host upstream.
 * Selain itu, bila stack kembali ke LauncherMain setelah sempat
 * membuka layar upstream (back dari Settings/Download/dll. atau
 * tombol Home TopBar), host upstream otomatis ditutup dan shell
 * tampil lagi — halaman shell yang terakhir dibuka dipertahankan.
 *
 * Wiring lain meniru MainActivity:
 * - Play: [LaunchGameViewModel.tryLaunch] + composable
 *   [LaunchGameOperation] dengan ensureVulkanSupported =
 *   [VulkanCheckerViewModel.ensureSupported] dan submitError =
 *   [ErrorViewModel.showError]; dialog progres [TitleTaskFlowDialog]
 *   dari launchFlow, batal via [LaunchGameViewModel.cancel].
 * - Kolektor [EventViewModel.events]: Launch.Game/PlayServer/
 *   PlaySave, OpenLink, KeepScreen, ShowToast (teks via
 *   `toAndroidString`), OpenFileManager ([FileManagerLauncher]),
 *   VulkanCheck ([VulkanCheckerViewModel.check] + dialog
 *   [VulkanChecker]). Cabang Key/Guide/Terracotta/CheckUpdate/
 *   ShowSponsors/LogShare/ImportControls/DownloadPlugins tidak
 *   ditangani di sini (tetap wilayah MainActivity); event itu hanya
 *   dikirim layar upstream tertentu dan tidak menghalangi alur di
 *   atas. Guide sendiri ditangani [GuideHost] + rememberAppGuides.
 * - Kolektor [ErrorViewModel.errorEvents] menampilkan
 *   [ErrorViewModel.showErrorDialog] seperti MainActivity.
 * - Operasi modpack import + modify version dipasang agar alur
 *   unduh/modifikasi dari layar upstream tidak berhenti di tengah.
 *
 * Belum ditiru dari MainActivity.onCreate: Renderers.init(),
 * PluginLoader, NotificationManager, cek update, sponsors, dan
 * import modpack/controls dari intent eksternal — itu tetap jalan
 * di MainActivity yang membuka Activity ini (entry melayang), dan
 * Splash tetap tujuan pertama aplikasi. Bila Activity ini kelak
 * jadi layar pertama, inisialisasi itu wajib dipastikan dulu.
 */
@AndroidEntryPoint
class ZenithActivity : BaseAppCompatActivity() {

    private val screenBackStackModel: ScreenBackStackViewModel by viewModels()
    private val launchGameViewModel: LaunchGameViewModel by viewModels()
    private val errorViewModel: ErrorViewModel by viewModels()
    private val eventViewModel: EventViewModel by viewModels()
    private val backgroundViewModel: BackgroundViewModel by viewModels()
    private val modpackImportViewModel: ModpackImportViewModel by viewModels()
    private val modifyVersionViewModel: ModifyVersionViewModel by viewModels()
    private val vulkanCheckerViewModel: VulkanCheckerViewModel by viewModels()

    override fun isIgnoreNotch(): Boolean =
        LauncherSettings.launcherFullScreen.getValue()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inisialisasi yang dulu hanya ada di MainActivity.onCreate;
        // sekarang Activity ini layar utama setelah splash, jadi
        // renderer/plugin/notifikasi/file-manager wajib disiapkan di
        // sini agar Play dan layar upstream berfungsi. Impor eksternal
        // tetap ditangani MainActivity (Splash meneruskannya ke sana).
        Renderers.init()
        PluginLoader.loadAllPlugins(this, false)
        refreshData()
        FileManagerEventRegistrar(this, ::onFileManagerEvent).also { it.start() }
        NotificationManager.initManager(this)

        // Error dari layar upstream / launch ditampilkan seperti MainActivity.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                errorViewModel.errorEvents.collect { tm ->
                    errorViewModel.showErrorDialog(
                        context = this@ZenithActivity,
                        tm = tm
                    )
                }
            }
        }

        // Event hilang bila tidak ada kolektor aktif
        // (extraBufferCapacity = 1), jadi kolektor dipasang selalu.
        lifecycleScope.launch {
            eventViewModel.events.collect { event -> handleEvent(event) }
        }

        setContent {
            val presetName = ZenithSettings.themePreset.state
            val qualityName = ZenithSettings.glassQuality.state
            val customThemeJson = ZenithSettings.customThemeJson.state
            val preset = ZenithPersonalization.presetFromJson(customThemeJson)
                ?: GlassPresets.byName(presetName)
            val quality = ZenithSettings.qualityFromName(qualityName)
            val fontName = ZenithSettings.customFontName.state
            val context = LocalContext.current
            val fontFamily = remember(fontName) {
                ZenithPersonalization.fileIn(context, fontName)?.let { file ->
                    runCatching { FontFamily(Font(file)) }.getOrNull()
                }
            }

            var upstreamVisible by remember { mutableStateOf(false) }
            var seenUpstreamScreen by remember { mutableStateOf(false) }
            var shellPageIndex by remember { mutableStateOf(0) }

            // Navigasi dulu di stack upstream, baru tampilkan host-nya,
            // agar frame pertama yang terlihat sudah layar tujuan.
            fun openUpstream(navigate: () -> Unit) {
                navigate()
                seenUpstreamScreen = false
                upstreamVisible = true
            }

            // Stack kembali ke LauncherMain setelah membuka layar
            // upstream -> tutup host, kembali ke shell.
            val currentKey = screenBackStackModel.mainScreen.currentKey
            LaunchedEffect(upstreamVisible, currentKey) {
                if (!upstreamVisible) return@LaunchedEffect
                when {
                    currentKey != null &&
                        currentKey !is NormalNavKey.LauncherMain ->
                        seenUpstreamScreen = true
                    seenUpstreamScreen &&
                        currentKey is NormalNavKey.LauncherMain -> {
                        upstreamVisible = false
                        seenUpstreamScreen = false
                    }
                }
            }

            GlassThemeProvider(preset = preset, quality = quality, fontFamily = fontFamily) {
                if (upstreamVisible) {
                    // Didaftarkan sebelum MainScreen: handler back
                    // NavDisplay upstream menang selama stack bisa
                    // di-pop; di root handler ini menutup host.
                    BackHandler { upstreamVisible = false }

                    ZalithLauncherTheme(
                        backgroundViewModel = backgroundViewModel
                    ) {
                        ObserveFullScreenSetting(
                            LauncherSettings.launcherFullScreen.state
                        )
                        val guides = rememberAppGuides(eventViewModel)
                        GuideHost(
                            guides.mainScreen,
                            nextTip = { NextTipLabel(it) }
                        ) {
                            Background(
                                modifier = Modifier.fillMaxSize(),
                                viewModel = backgroundViewModel
                            )
                            MainScreen(
                                screenBackStackModel = screenBackStackModel,
                                eventViewModel = eventViewModel,
                                modpackImportViewModel = modpackImportViewModel,
                                modifyVersionViewModel = modifyVersionViewModel,
                                submitError = { errorViewModel.showError(it) }
                            )
                        }
                        UpstreamOverlays(
                            openUpstream = ::openUpstream
                        )
                    }
                } else {
                    ZenithShell(
                        onPlay = { launchGameViewModel.tryLaunch(null) },
                        onOpenUpstream = {
                            openUpstream {
                                screenBackStackModel.mainScreen.clearWith(
                                    NormalNavKey.LauncherMain
                                )
                            }
                        },
                        onOpenDiscover = { category ->
                            openUpstream {
                                screenBackStackModel.navigateToDownload(
                                    targetScreen = discoverTarget(category)
                                )
                            }
                        },
                        onOpenSettings = {
                            openUpstream {
                                screenBackStackModel.mainScreen
                                    .removeAndNavigateTo(
                                        removes = screenBackStackModel
                                            .clearBeforeNavKeys,
                                        screenKey = screenBackStackModel
                                            .settingsScreen
                                    )
                            }
                        },
                        onOpenAccount = {
                            openUpstream {
                                screenBackStackModel.mainScreen.navigateTo(
                                    screenKey = NestedNavKey.AccountManager(
                                        FirstLoginMenu.NONE
                                    ),
                                    useClassEquality = true
                                )
                            }
                        },
                        onOpenVersionSettings = { version ->
                            openUpstream {
                                screenBackStackModel.mainScreen.navigateTo(
                                    screenKey = NestedNavKey
                                        .VersionSettings(version),
                                    useClassEquality = true
                                )
                            }
                        },
                        selectedPageIndex = shellPageIndex,
                        onSelectPage = { shellPageIndex = it },
                        onOpenUpstreamFull = {
                            startActivity(
                                Intent(
                                    this@ZenithActivity,
                                    MainActivity::class.java
                                )
                            )
                        },
                        onOpenSettingsPage = { page ->
                            openUpstream {
                                screenBackStackModel.mainScreen
                                    .removeAndNavigateTo(
                                        removes = screenBackStackModel
                                            .clearBeforeNavKeys,
                                        screenKey = screenBackStackModel
                                            .settingsScreen
                                    )
                                screenBackStackModel.settingsScreen
                                    .clearWith(settingsPageKey(page))
                            }
                        },
                        onOpenFileManager = {
                            FileManagerLauncher.launch(
                                context = this@ZenithActivity,
                                rootPath = getVersionsHome(),
                                currentPath = getVersionsHome(),
                                logsDir = PathManager
                                    .getLauncherLogsDir(this@ZenithActivity)
                                    .absolutePath
                            )
                        },
                        onOpenSkin = {
                            val account = AccountsManager
                                .currentAccountFlow.value
                            if (account == null) {
                                Toast.makeText(
                                    this@ZenithActivity,
                                    "Tambahkan akun dulu untuk membuka skin",
                                    Toast.LENGTH_SHORT
                                ).show()
                                openUpstream {
                                    screenBackStackModel.mainScreen
                                        .navigateTo(
                                            screenKey = NestedNavKey
                                                .AccountManager(
                                                    FirstLoginMenu.NONE
                                                ),
                                            useClassEquality = true
                                        )
                                }
                            } else {
                                openUpstream {
                                    val accountKey = NestedNavKey
                                        .AccountManager(FirstLoginMenu.NONE)
                                    accountKey.navigateTo(
                                        NormalNavKey.AccountManager.Wardrobe(
                                            account.uniqueUUID
                                        )
                                    )
                                    screenBackStackModel.mainScreen
                                        .navigateTo(
                                            screenKey = accountKey,
                                            useClassEquality = true
                                        )
                                }
                            }
                        },
                        onOpenMultiplayer = {
                            openUpstream {
                                screenBackStackModel.mainScreen.navigateTo(
                                    NormalNavKey.Multiplayer
                                )
                            }
                        }
                    )
                    UpstreamOverlays(
                        openUpstream = ::openUpstream
                    )
                }
            }
        }
    }

    /** Sama seperti MainActivity: perubahan folder versi -> refresh. */
    private fun onFileManagerEvent(event: FileManagerEvent) {
        val versionsHome = File(getVersionsHome()).absolutePath
        val touchesVersions = event.changedDirs.any { dir ->
            val normalized = File(dir).absolutePath
            normalized == versionsHome ||
                normalized.startsWith("$versionsHome${File.separator}")
        }
        if (touchesVersions) {
            VersionsManager.refresh("[FileManager] ${event.type.name}")
        }
    }

    override fun onResume() {
        super.onResume()
        // Registry ZENITH tidak terdaftar di loadAllSettings upstream,
        // jadi reload sendiri agar nilai tidak basi setelah kembali
        // dari layar upstream / proses lain.
        ZenithSettings.reloadAll()
    }

    /** Halaman pengaturan ZENITH -> key pengaturan upstream. */
    private fun settingsPageKey(page: ZenithSettingsPage) = when (page) {
        ZenithSettingsPage.Renderer -> NormalNavKey.Settings.Renderer
        ZenithSettingsPage.Game -> NormalNavKey.Settings.Game
        ZenithSettingsPage.Control -> NormalNavKey.Settings.Control
        ZenithSettingsPage.Gamepad -> NormalNavKey.Settings.Gamepad
        ZenithSettingsPage.Launcher -> NormalNavKey.Settings.Launcher
        ZenithSettingsPage.Java -> NormalNavKey.Settings.JavaManager
        ZenithSettingsPage.ControlManager ->
            NormalNavKey.Settings.ControlManager
        ZenithSettingsPage.About -> NormalNavKey.Settings.AboutInfo
    }

    /** Kategori Discover shell -> key kategori katalog upstream. */
    private fun discoverTarget(category: ZenithDiscoverCategory) =
        when (category) {
            ZenithDiscoverCategory.Game ->
                screenBackStackModel.downloadGameScreen
            ZenithDiscoverCategory.Modpack ->
                screenBackStackModel.downloadModPackScreen
            ZenithDiscoverCategory.Mod ->
                screenBackStackModel.downloadModScreen
            ZenithDiscoverCategory.ResourcePack ->
                screenBackStackModel.downloadResourcePackScreen
            ZenithDiscoverCategory.Saves ->
                screenBackStackModel.downloadSavesScreen
            ZenithDiscoverCategory.Shaders ->
                screenBackStackModel.downloadShadersScreen
            ZenithDiscoverCategory.SearchById -> NormalNavKey.SearchId
            ZenithDiscoverCategory.Favorites ->
                screenBackStackModel.downloadFavoritesScreen
        }

    /**
     * Dialog/operasi upstream yang harus selalu terpasang, baik saat
     * shell tampil (Play dari Home) maupun saat host upstream tampil:
     * LaunchGameOperation, progres launch, VulkanChecker, operasi
     * import modpack, dan operasi modifikasi versi. Wiring meniru
     * MainActivity.
     */
    @Composable
    private fun UpstreamOverlays(openUpstream: (() -> Unit) -> Unit) {
        LaunchGameOperation(
            activity = this@ZenithActivity,
            eventViewModel = eventViewModel,
            launchGameViewModel = launchGameViewModel,
            exitActivity = { finish() },
            ensureVulkanSupported = vulkanCheckerViewModel::ensureSupported,
            submitError = { errorViewModel.showError(it) },
            toAccountManageScreen = { menu ->
                openUpstream {
                    screenBackStackModel.mainScreen.navigateTo(
                        screenKey = NestedNavKey.AccountManager(menu),
                        useClassEquality = true
                    )
                }
            },
            toVersionManageScreen = {
                openUpstream {
                    screenBackStackModel.mainScreen.removeAndNavigateTo(
                        remove = NestedNavKey.VersionSettings::class,
                        screenKey = NormalNavKey.VersionsManager
                    )
                }
            },
            navigateToWeb = { url ->
                openUpstream {
                    screenBackStackModel.mainScreen.backStack
                        .navigateToWeb(url)
                }
            },
            backToMain = {
                screenBackStackModel.mainScreen.clearWith(
                    NormalNavKey.LauncherMain
                )
            },
            checkIfInWebScreen = {
                screenBackStackModel.mainScreen.backStack
                    .lastOrNull() is NormalNavKey.WebScreen
            }
        )

        val launchFlow by launchGameViewModel.launchFlow
            .collectAsStateWithLifecycle()
        val flow = launchFlow
        if (flow != null) {
            val launchTasks by flow.tasksFlow.collectAsStateWithLifecycle()
            TitleTaskFlowDialog(
                title = stringResource(R.string.main_launch_game),
                tasks = launchTasks,
                onCancel = { launchGameViewModel.cancel() }
            )
        }

        val vcOperation by vulkanCheckerViewModel.vcOperation
            .collectAsStateWithLifecycle()
        VulkanChecker(
            operation = vcOperation,
            onChange = { vulkanCheckerViewModel.changeOperation(it) },
            startCheck = { request ->
                eventViewModel.sendEvent(
                    EventViewModel.Event.VulkanCheck(request)
                )
            },
            confirmResult = { vulkanCheckerViewModel.resumeCont() }
        )

        ModpackImportOperation(
            operation = modpackImportViewModel.importOperation,
            changeOperation = { modpackImportViewModel.importOperation = it },
            importer = modpackImportViewModel.importer,
            onCancel = {
                modpackImportViewModel.cancel()
                keepScreen(false)
            }
        )
        ModpackVersionNameOperation(
            operation = modpackImportViewModel.versionNameOperation,
            onConfirmVersionName = { name ->
                modpackImportViewModel.confirmVersionName(name)
            },
            onCancel = { modpackImportViewModel.cancel() }
        )
        ModpackConfirmUseMobileDataOperation(
            operation = modpackImportViewModel.confirmMobileDataOperation,
            onConfirmUse = { use ->
                modpackImportViewModel.confirmUseMobileData(use)
            }
        )

        ModifyVersionOperation(
            operation = modifyVersionViewModel.installOperation,
            changeOperation = { modifyVersionViewModel.installOperation = it },
            installer = modifyVersionViewModel.installer,
            onModify = { payload ->
                modifyVersionViewModel.modify(this@ZenithActivity, payload)
                // Seperti MainActivity: langsung kembali ke layar
                // utama agar tidak tertinggal di layar versi yang
                // mungkin sudah tidak valid. Di shell, ini menutup
                // host upstream lewat pemantau currentKey.
                screenBackStackModel.mainScreen.clearWith(
                    NormalNavKey.LauncherMain
                )
            },
            onCancel = { modifyVersionViewModel.cancel() }
        )
    }

    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Tidak dapat membuka tautan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun keepScreen(on: Boolean) {
        if (on) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private suspend fun checkVulkan(request: VulkanCheckRequest) {
        withContext(Dispatchers.Main) {
            vulkanCheckerViewModel.changeOperation(
                vulkanCheckerViewModel.check(request)
            )
        }
    }

    private fun handleEvent(event: EventViewModel.Event) {
        when (event) {
            is EventViewModel.Event.Launch.Game ->
                launchGameViewModel.tryLaunch(event.version)
            is EventViewModel.Event.Launch.PlayServer ->
                launchGameViewModel.quickPlayServer(
                    event.version,
                    event.address
                )
            is EventViewModel.Event.Launch.PlaySave ->
                launchGameViewModel.quickPlaySave(
                    event.version,
                    event.saveName
                )
            is EventViewModel.Event.OpenLink -> openLink(event.url)
            is EventViewModel.Event.KeepScreen -> keepScreen(event.on)
            is EventViewModel.Event.ShowToast -> Toast.makeText(
                this,
                event.text.toAndroidString(this),
                event.duration
            ).show()
            is EventViewModel.Event.OpenFileManager ->
                FileManagerLauncher.launch(
                    context = this,
                    rootPath = event.rootPath,
                    currentPath = event.currentPath,
                    logsDir = PathManager.getLauncherLogsDir(this)
                        .absolutePath
                )
            is EventViewModel.Event.VulkanCheck -> lifecycleScope.launch {
                checkVulkan(event.request)
            }
            // Cabang lain (Key, Guide, Terracotta, CheckUpdate,
            // ShowSponsors, LogShare, ImportControls,
            // DownloadPlugins) tetap wilayah MainActivity.
            else -> Unit
        }
    }
}
