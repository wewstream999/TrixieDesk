package io.trixiedesk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.trixiedesk.app.model.AppLanguage
import io.trixiedesk.app.ui.components.TerminalLogSheet
import io.trixiedesk.app.ui.screens.DesktopScreen
import io.trixiedesk.app.ui.screens.DriversScreen
import io.trixiedesk.app.ui.screens.HomeScreen
import io.trixiedesk.app.ui.screens.SettingsScreen
import io.trixiedesk.app.ui.screens.SetupScreen
import io.trixiedesk.app.ui.theme.TrixieDeskTheme
import io.trixiedesk.app.vm.MainViewModel

private enum class AppTab(
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector
) {
    HOME("الرئيسية", "Home", Icons.Rounded.Home),
    DRIVERS("التعريفات", "Drivers", Icons.Rounded.Tune),
    DESKTOP("سطح المكتب", "Desktop", Icons.Rounded.DesktopWindows),
    SETUP("التثبيت", "Setup", Icons.Rounded.RocketLaunch),
    SETTINGS("الإعدادات", "Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrixieDeskRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrixieDeskRoot(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val isAr = state.prefs.language == AppLanguage.AR
    var activeTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val snackHost = remember { SnackbarHostState() }

    LaunchedEffect(state.snackMessage) {
        val msg = state.snackMessage ?: return@LaunchedEffect
        snackHost.showSnackbar(msg)
        vm.dismissSnack()
    }

    TrixieDeskTheme(
        language = state.prefs.language,
        themeMode = state.prefs.themeMode,
        dynamicColor = state.prefs.dynamicColor
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackHost) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Text(
                            text = if (activeTab == AppTab.HOME) {
                                if (isAr) "تريكسي ديسك" else "TrixieDesk"
                            } else {
                                if (isAr) activeTab.titleAr else activeTab.titleEn
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        Surface(
                            onClick = vm::toggleLanguage,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = if (isAr) "EN" else "عربي",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(onClick = { vm.setTerminalVisible(true) }) {
                            Icon(Icons.Rounded.Terminal, contentDescription = "Console")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 0.dp
                ) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(if (isAr) tab.titleAr else tab.titleEn) },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        ) { innerPadding: PaddingValues ->
            val contentModifier = Modifier.padding(innerPadding)
            when (activeTab) {
                AppTab.HOME -> HomeScreen(
                    state = state,
                    onLaunchToggle = vm::launchOrStopSession,
                    onOpenDrivers = { activeTab = AppTab.DRIVERS },
                    onOpenDesktop = { activeTab = AppTab.DESKTOP },
                    onOpenSetup = { activeTab = AppTab.SETUP },
                    onOpenConsole = { vm.setTerminalVisible(true) },
                    onInstallCompanion = vm::installCompanion,
                    modifier = contentModifier
                )
                AppTab.DRIVERS -> DriversScreen(
                    state = state,
                    onSelectDriver = vm::selectDriver,
                    onToggleNoConform = vm::setTuNoConform,
                    onToggleSysmem = vm::setTuSysmem,
                    onToggleWsiSw = vm::setTuWsiSw,
                    onToggleOverlay = vm::setTuOverlay,
                    onSelectPanDebug = vm::setPanDebugMode,
                    onApplyDriver = { vm.runStep("gpu") },
                    onVerifyDriver = vm::runDriverDiagnostics,
                    onCopyCommand = vm::copyCurrentDriverCommand,
                    onRefreshProbe = vm::refreshHardware,
                    modifier = contentModifier
                )
                AppTab.DESKTOP -> DesktopScreen(
                    state = state,
                    onSetStyle = vm::setWin11Style,
                    onSetAlign = vm::setTaskbarAlign,
                    onSetResolution = vm::setResolution,
                    onToggleAudio = vm::setAudioEnabled,
                    onApplyTheme = { vm.runStep("xfce") },
                    modifier = contentModifier
                )
                AppTab.SETUP -> SetupScreen(
                    state = state,
                    onRunStep = vm::runStep,
                    onOpenConsole = { vm.setTerminalVisible(true) },
                    modifier = contentModifier
                )
                AppTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onSetLanguage = vm::setLanguage,
                    onSetThemeMode = vm::setThemeMode,
                    onSetDynamicColor = vm::setDynamicColor,
                    modifier = contentModifier
                )
            }
        }

        if (state.showTerminalSheet) {
            TerminalLogSheet(
                logs = state.logs,
                isArabic = isAr,
                onClear = vm::clearLogs,
                onDismiss = { vm.setTerminalVisible(false) }
            )
        }
    }
}
