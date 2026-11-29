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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ime.AppLanguage
import com.example.ui.theme.KeycapMonoFontFamily

@Composable
fun ShortcutsScreen(
    uiState: MainUiState,
    copy: BilingualCopy,
    isWideLayout: Boolean,
    onToggleCtrlSpace: (Boolean) -> Unit,
    onToggleAltShift: (Boolean) -> Unit,
    onToggleShiftSpace: (Boolean) -> Unit,
    onToggleCapsLock: (Boolean) -> Unit
) {
    val settings = uiState.settings
    val isKhmerUi = settings.appLanguage == AppLanguage.KHMER

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = copy.shortcutsHeaderTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = copy.shortcutsHeaderDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShortcutTogglesGroup(
                                copy = copy,
                                ctrlSpace = settings.shortcutCtrlSpace,
                                altShift = settings.shortcutAltShift,
                                shiftSpace = settings.shortcutShiftSpace,
                                capsLock = settings.shortcutCapsLock,
                                onToggleCtrlSpace = onToggleCtrlSpace,
                                onToggleAltShift = onToggleAltShift,
                                onToggleShiftSpace = onToggleShiftSpace,
                                onToggleCapsLock = onToggleCapsLock
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NidaTypingCheatsheetCard(
                                title = copy.nidaCheatsheetTitle,
                                isKhmerUi = isKhmerUi
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ShortcutTogglesGroup(
                            copy = copy,
                            ctrlSpace = settings.shortcutCtrlSpace,
                            altShift = settings.shortcutAltShift,
                            shiftSpace = settings.shortcutShiftSpace,
                            capsLock = settings.shortcutCapsLock,
                            onToggleCtrlSpace = onToggleCtrlSpace,
                            onToggleAltShift = onToggleAltShift,
                            onToggleShiftSpace = onToggleShiftSpace,
                            onToggleCapsLock = onToggleCapsLock
                        )
                        NidaTypingCheatsheetCard(
                            title = copy.nidaCheatsheetTitle,
                            isKhmerUi = isKhmerUi
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ShortcutTogglesGroup(
    copy: BilingualCopy,
    ctrlSpace: Boolean,
    altShift: Boolean,
    shiftSpace: Boolean,
    capsLock: Boolean,
    onToggleCtrlSpace: (Boolean) -> Unit,
    onToggleAltShift: (Boolean) -> Unit,
    onToggleShiftSpace: (Boolean) -> Unit,
    onToggleCapsLock: (Boolean) -> Unit
) {
    ShortcutSwitchCard(
        keycaps = listOf("Ctrl", "Space"),
        title = copy.shortcutCtrlSpaceTitle,
        description = copy.shortcutCtrlSpaceDesc,
        checked = ctrlSpace,
        testTag = "switch_ctrl_space",
        onCheckedChange = onToggleCtrlSpace
    )
    ShortcutSwitchCard(
        keycaps = listOf("Alt", "Shift"),
        title = copy.shortcutAltShiftTitle,
        description = copy.shortcutAltShiftDesc,
        checked = altShift,
        testTag = "switch_alt_shift",
        onCheckedChange = onToggleAltShift
    )
    ShortcutSwitchCard(
        keycaps = listOf("Shift", "Space"),
        title = copy.shortcutShiftSpaceTitle,
        description = copy.shortcutShiftSpaceDesc,
        checked = shiftSpace,
        testTag = "switch_shift_space",
        onCheckedChange = onToggleShiftSpace
    )
    ShortcutSwitchCard(
        keycaps = listOf("Caps Lock"),
        title = copy.shortcutCapsLockTitle,
        description = copy.shortcutCapsLockDesc,
        checked = capsLock,
        testTag = "switch_caps_lock",
        onCheckedChange = onToggleCapsLock
    )

    // Always-on Globe key info card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(26.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = copy.globeKeyNoteTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = copy.globeKeyNoteDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ShortcutSwitchCard(
    keycaps: List<String>,
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    keycaps.forEachIndexed { idx, cap ->
                        KeycapPill(cap)
                        if (idx < keycaps.lastIndex) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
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
}

@Composable
private fun KeycapPill(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp
    ) {
        Text(
            text = label,
            fontFamily = KeycapMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun NidaTypingCheatsheetCard(
    title: String,
    isKhmerUi: Boolean
) {
    val rows = if (isKhmerUi) {
        listOf(
            Triple("ជើងព្យញ្ជនៈ (Coeng)", "K → J → M → E → G", "ក្មេង"),
            Triple("ស្រៈផ្សំ ២ តួ (Shift)", "Shift+A=ាំ · Shift+;=ោះ · Shift+V=េះ", "កាំ កោះ កេះ"),
            Triple("ស្រៈ ុំ និង ុះ", ", (ក្បៀស)=ុំ · Shift+, = ុះ", "កុំ កុះ"),
            Triple("ស្រៈពេញតួ (AltGr)", "Right-Alt ឬ Ctrl+Alt + E/I/O/P/R", "ឯ ឦ ឱ ឰ ឫ"),
            Triple("សញ្ញាខណ្ឌ និង រៀល", ". = ។ · Shift+. = ៕ · Shift+4 = ៛", "។ ៕ ៛"),
            Triple("លេខអារ៉ាប់ពេលនៅខ្មែរ", "Right-Alt ឬ Ctrl+Alt + 1..0", "1 2 3 4 5")
        )
    } else {
        listOf(
            Triple("Subscript (Coeng ្)", "K → J → M → E → G", "ក្មេង"),
            Triple("2-Char Vowel Clusters", "Shift+A=ាំ · Shift+;=ោះ · Shift+V=េះ", "កាំ កោះ កេះ"),
            Triple("OM & OH Vowels", ", (Comma)=ុំ · Shift+, = ុះ", "កុំ កុះ"),
            Triple("Independent Vowels", "Right-Alt or Ctrl+Alt + E/I/O/P/R", "ឯ ឦ ឱ ឰ ឫ"),
            Triple("Punctuation & Riel", ". = ។ · Shift+. = ៕ · Shift+4 = ៛", "។ ៕ ៛"),
            Triple("Latin Digits in Khmer", "Right-Alt or Ctrl+Alt + 1..0", "1 2 3 4 5")
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nida_cheatsheet_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            rows.forEachIndexed { idx, (label, formula, result) ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formula,
                            fontFamily = KeycapMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = result,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
