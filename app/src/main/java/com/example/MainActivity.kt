package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ControlLayoutMode
import com.example.ui.player.PlayerScreen
import com.example.ui.screens.ControlsStudioScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.FlatVrTheme
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.LeftCyanContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg

enum class MainTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LIBRARY(
        route = "library",
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Rounded.ViewInAr,
        unselectedIcon = Icons.Outlined.ViewInAr,
        testTag = "nav_library"
    ),
    CONTROLS(
        route = "controls",
        labelRes = R.string.nav_controls,
        selectedIcon = Icons.Rounded.Gamepad,
        unselectedIcon = Icons.Outlined.Gamepad,
        testTag = "nav_controls"
    ),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
}

class MainActivity : ComponentActivity() {
    private val viewModel: FlatVrViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlatVrTheme {
                FlatVrAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun FlatVrAppRoot(viewModel: FlatVrViewModel) {
    val context = LocalContext.current
    val games by viewModel.games.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isImporting by viewModel.isImporting.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val udpPacketsCount by viewModel.udpPacketsCount.collectAsStateWithLifecycle()
    val udpStatusMessage by viewModel.udpStatusMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.LIBRARY) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Real Storage Access Framework APK Picker (zero broad storage permissions!)
    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.importApk(uri)
        }
    }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg.text)
            viewModel.consumeMessage()
        }
    }

    AnimatedContent(
        targetState = activeSession,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "session_transition"
    ) { session ->
        if (session != null) {
            val initialMode = remember(session) {
                val gameMode = session.gameId?.let { id ->
                    games.firstOrNull { it.id == id }?.preferredMode
                }
                ControlLayoutMode.fromStorageKey(gameMode ?: settings.defaultMode)
            }
            PlayerScreen(
                session = session,
                initialMode = initialMode,
                settings = settings,
                udpPacketsCount = udpPacketsCount,
                onModeChanged = { newMode ->
                    session.gameId?.let { id ->
                        viewModel.updateGameMode(id, newMode)
                    } ?: viewModel.updateSettings { it.copy(defaultMode = newMode.storageKey) }
                },
                onUpdateSettings = viewModel::updateSettings,
                onSendUdp = viewModel::sendUdpPacketIfEnabled,
                onBack = { viewModel.closeSession() }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MidnightSurface,
                                contentColor = LeftCyan,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = tab == currentTab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = LeftCyan,
                                            selectedTextColor = LeftCyan,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary,
                                            indicatorColor = LeftCyanContainer
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MidnightSurface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = tab == currentTab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = LeftCyan,
                                            selectedTextColor = LeftCyan,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary,
                                            indicatorColor = LeftCyanContainer
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        when (currentTab) {
                            MainTab.LIBRARY -> LibraryScreen(
                                games = games,
                                isImporting = isImporting,
                                onImportApkClick = {
                                    apkPickerLauncher.launch(
                                        arrayOf(
                                            "application/vnd.android.package-archive",
                                            "application/octet-stream",
                                            "*/*"
                                        )
                                    )
                                },
                                onOpenSandbox = { mode -> viewModel.startSandboxSession(mode) },
                                onPlayGame = { game -> viewModel.startGameSession(game) },
                                onLaunchInstalled = { pkg -> viewModel.tryLaunchInstalledPackage(pkg) },
                                onUpdateGameMode = viewModel::updateGameMode,
                                onDeleteGame = viewModel::deleteGame
                            )

                            MainTab.CONTROLS -> ControlsStudioScreen(
                                settings = settings,
                                onUpdateSettings = viewModel::updateSettings,
                                onTestInViewport = { mode -> viewModel.startSandboxSession(mode) }
                            )

                            MainTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                diagnostics = viewModel.diagnostics,
                                udpPacketsCount = udpPacketsCount,
                                udpStatusMessage = udpStatusMessage,
                                onUpdateSettings = viewModel::updateSettings,
                                onSendTestPacket = viewModel::sendUdpTestPacket
                            )
                        }
                    }
                }
            }
        }
    }
}
