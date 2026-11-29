package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shortcut
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shortcut
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ime.AppLanguage
import com.example.ui.AppDestination
import com.example.ui.KeymapPracticeScreen
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.SettingsScreen
import com.example.ui.SetupScreen
import com.example.ui.ShortcutsScreen
import com.example.ui.copyFor
import com.example.ui.theme.KhmerNidaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            KhmerNidaTheme(themeMode = uiState.settings.themeMode) {
                KhmerNidaCompanionApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KhmerNidaCompanionApp(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val copy = copyFor(uiState.settings.appLanguage)

    // Automatically refresh IME enabled/active & Bluetooth keyboard status whenever returning from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Back navigation returns from secondary tabs to Setup home
    BackHandler(enabled = uiState.destination != AppDestination.SETUP) {
        viewModel.selectDestination(AppDestination.SETUP)
    }

    val navItems = listOf(
        NavItemSpec(
            destination = AppDestination.SETUP,
            label = copy.navSetup,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_setup"
        ),
        NavItemSpec(
            destination = AppDestination.KEYMAP,
            label = copy.navKeymap,
            selectedIcon = Icons.Filled.Keyboard,
            unselectedIcon = Icons.Outlined.Keyboard,
            testTag = "nav_keymap"
        ),
        NavItemSpec(
            destination = AppDestination.SHORTCUTS,
            label = copy.navShortcuts,
            selectedIcon = Icons.Filled.Shortcut,
            unselectedIcon = Icons.Outlined.Shortcut,
            testTag = "nav_shortcuts"
        ),
        NavItemSpec(
            destination = AppDestination.SETTINGS,
            label = copy.navSettings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_settings"
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = copy.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = copy.appSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        if (uiState.connectedKeyboards.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BluetoothConnected,
                                        contentDescription = copy.btConnected,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "BT",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }

                        // Quick bilingual UI switcher (ខ្មែរ / EN)
                        FilledTonalButton(
                            onClick = {
                                val next = if (uiState.settings.appLanguage == AppLanguage.KHMER) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.KHMER
                                }
                                viewModel.setAppLanguage(next)
                            },
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("quick_ui_language_button")
                        ) {
                            Text(
                                text = if (uiState.settings.appLanguage == AppLanguage.KHMER) "EN" else "ខ្មែរ",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.testTag("bottom_navigation_bar")
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.destination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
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
                // Canonical Tablet NavigationRail for Huawei MatePad 11.5"S & foldables
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("tablet_navigation_rail")
                    ) {
                        Spacer(modifier = Modifier.weight(0.15f))
                        navItems.forEach { item ->
                            val selected = uiState.destination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.destination) {
                        AppDestination.SETUP -> SetupScreen(
                            uiState = uiState,
                            copy = copy,
                            isWideLayout = isWide,
                            onOpenInputMethodSettings = { openInputMethodSettings(context) },
                            onShowInputMethodPicker = { showInputMethodPicker(context) },
                            onOpenBluetoothSettings = { openBluetoothSettings(context) },
                            onOpenAppDetailsSettings = { openAppDetailsSettings(context) },
                            onRefreshStatus = { viewModel.refreshSystemStatus() },
                            onOpenKeymap = { viewModel.selectDestination(AppDestination.KEYMAP) }
                        )

                        AppDestination.KEYMAP -> KeymapPracticeScreen(
                            uiState = uiState,
                            copy = copy,
                            isWideLayout = isWide,
                            onSelectLayer = viewModel::selectLayer,
                            onInspectKey = viewModel::inspectKey,
                            onHighlightPhysicalKey = viewModel::highlightPhysicalKey,
                            onUpdateSandboxText = viewModel::updateSandboxText,
                            onAppendToSandbox = viewModel::appendToSandbox,
                            onBackspaceSandbox = viewModel::backspaceSandbox,
                            onClearSandbox = viewModel::clearSandbox,
                            onToggleBuiltInNida = viewModel::setSandboxBuiltInNida,
                            onToggleSandboxLanguage = viewModel::toggleSandboxLanguage
                        )

                        AppDestination.SHORTCUTS -> ShortcutsScreen(
                            uiState = uiState,
                            copy = copy,
                            isWideLayout = isWide,
                            onToggleCtrlSpace = viewModel::setShortcutCtrlSpace,
                            onToggleAltShift = viewModel::setShortcutAltShift,
                            onToggleShiftSpace = viewModel::setShortcutShiftSpace,
                            onToggleCapsLock = viewModel::setShortcutCapsLock
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            copy = copy,
                            onSetUseZwspSpace = viewModel::setUseZwspSpace,
                            onSetStartInKhmer = viewModel::setStartInKhmer,
                            onSetPhysicalBarMode = viewModel::setPhysicalBarMode,
                            onSetShowQwertyHints = viewModel::setShowQwertyHints,
                            onSetHapticFeedback = viewModel::setHapticFeedback,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetAppLanguage = viewModel::setAppLanguage
                        )
                    }
                }
            }
        }
    }
}

private fun openInputMethodSettings(context: Context) {
    val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun showInputMethodPicker(context: Context) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
    imm?.showInputMethodPicker()
}

private fun openBluetoothSettings(context: Context) {
    val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun openAppDetailsSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
