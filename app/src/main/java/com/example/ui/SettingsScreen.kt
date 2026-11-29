package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ime.AppLanguage
import com.example.ime.KeyboardThemeMode
import com.example.ime.PhysicalBarMode

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    copy: BilingualCopy,
    onSetUseZwspSpace: (Boolean) -> Unit,
    onSetStartInKhmer: (Boolean) -> Unit,
    onSetPhysicalBarMode: (PhysicalBarMode) -> Unit,
    onSetShowQwertyHints: (Boolean) -> Unit,
    onSetHapticFeedback: (Boolean) -> Unit,
    onSetThemeMode: (KeyboardThemeMode) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit
) {
    val settings = uiState.settings

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = copy.settingsHeaderTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Group 1: Bluetooth / Physical Keyboard settings
            item {
                SettingsGroupCard(title = copy.settingsBluetoothGroup) {
                    SettingsSwitchRow(
                        title = copy.zwspTitle,
                        description = copy.zwspDesc,
                        checked = settings.useZwspSpace,
                        testTag = "switch_zwsp_space",
                        onCheckedChange = onSetUseZwspSpace
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsSwitchRow(
                        title = copy.startKhmerTitle,
                        description = copy.startKhmerDesc,
                        checked = settings.startInKhmer,
                        testTag = "switch_start_khmer",
                        onCheckedChange = onSetStartInKhmer
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = copy.physicalBarTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val modes = listOf(
                            PhysicalBarMode.SLIM_STATUS_BAR to copy.physicalBarSlim,
                            PhysicalBarMode.ALWAYS_FULL_KEYBOARD to copy.physicalBarFull,
                            PhysicalBarMode.AUTO_HIDE to copy.physicalBarHide
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("physical_bar_mode_selector")
                        ) {
                            modes.forEachIndexed { index, (mode, label) ->
                                SegmentedButton(
                                    selected = settings.physicalBarMode == mode,
                                    onClick = { onSetPhysicalBarMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                    modifier = Modifier.testTag("bar_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Group 2: Touch Keyboard settings
            item {
                SettingsGroupCard(title = copy.settingsTouchGroup) {
                    SettingsSwitchRow(
                        title = copy.qwertyHintsTitle,
                        description = copy.qwertyHintsDesc,
                        checked = settings.showQwertyHints,
                        testTag = "switch_qwerty_hints",
                        onCheckedChange = onSetShowQwertyHints
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsSwitchRow(
                        title = copy.hapticTitle,
                        description = copy.hapticDesc,
                        checked = settings.hapticFeedback,
                        testTag = "switch_haptic_feedback",
                        onCheckedChange = onSetHapticFeedback
                    )
                }
            }

            // Group 3: Appearance & App Language
            item {
                SettingsGroupCard(title = copy.settingsAppearanceGroup) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = copy.themeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val themes = listOf(
                            KeyboardThemeMode.SYSTEM to copy.themeSystem,
                            KeyboardThemeMode.DARK to copy.themeDark,
                            KeyboardThemeMode.LIGHT to copy.themeLight
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("theme_mode_selector")
                        ) {
                            themes.forEachIndexed { index, (mode, label) ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, themes.size),
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = copy.languageTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val languages = listOf(
                            AppLanguage.KHMER to "ភាសាខ្មែរ",
                            AppLanguage.ENGLISH to "English"
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("app_language_selector")
                        ) {
                            languages.forEachIndexed { index, (lang, label) ->
                                SegmentedButton(
                                    selected = settings.appLanguage == lang,
                                    onClick = { onSetAppLanguage(lang) },
                                    shape = SegmentedButtonDefaults.itemShape(index, languages.size),
                                    modifier = Modifier.testTag("lang_${lang.name.lowercase()}")
                                ) {
                                    Text(text = label, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
