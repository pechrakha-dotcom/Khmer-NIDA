package com.example.ui

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ime.AppLanguage
import com.example.ime.KeyCategory
import com.example.ime.KhmerNidaKeyMap
import com.example.ime.NidaKeySpec
import com.example.ime.NidaLayer
import com.example.ui.theme.KeycapMonoFontFamily

@Composable
fun KeymapPracticeScreen(
    uiState: MainUiState,
    copy: BilingualCopy,
    isWideLayout: Boolean,
    onSelectLayer: (NidaLayer) -> Unit,
    onInspectKey: (NidaKeySpec) -> Unit,
    onHighlightPhysicalKey: (Int, Boolean, Boolean) -> Unit,
    onUpdateSandboxText: (String) -> Unit,
    onAppendToSandbox: (String) -> Unit,
    onBackspaceSandbox: () -> Unit,
    onClearSandbox: () -> Unit,
    onToggleBuiltInNida: (Boolean) -> Unit,
    onToggleSandboxLanguage: () -> Unit
) {
    val sampleWords = listOf(
        "សួស្តី",
        "កម្ពុជា",
        "ខ្មែរ NIDA",
        "ព្រះរាជាណាចក្រ",
        "សូមអរគុណ",
        "១២៣៤៥៦៧៨៩០"
    )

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
            // 1. Live Bluetooth Typing Sandbox Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("typing_sandbox_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Keyboard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = copy.sandboxTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (uiState.sandboxBuiltInNida) {
                                FilterChip(
                                    selected = uiState.sandboxKhmerActive,
                                    onClick = onToggleSandboxLanguage,
                                    label = {
                                        Text(if (uiState.sandboxKhmerActive) "ខ្មែរ NIDA" else "ENG")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Translate,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("sandbox_language_chip")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.sandboxText,
                            onValueChange = onUpdateSandboxText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sandbox_input_field")
                                .onPreviewKeyEvent { keyEvent ->
                                    val native = keyEvent.nativeKeyEvent
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        val isAltGr = ((native.metaState and AndroidKeyEvent.META_ALT_RIGHT_ON) != 0) ||
                                            (native.isCtrlPressed && native.isAltPressed)
                                        val isShift = native.isShiftPressed
                                        val keyCode = native.keyCode

                                        // Highlight pressed physical key live on the visual keyboard
                                        if (KhmerNidaKeyMap.byKeyCode.containsKey(keyCode)) {
                                            onHighlightPhysicalKey(keyCode, isShift, isAltGr)
                                        }

                                        // Support Ctrl+Space toggle in built-in preview sandbox
                                        if (uiState.sandboxBuiltInNida && !uiState.imeStatus.isSelected) {
                                            if (keyCode == AndroidKeyEvent.KEYCODE_SPACE && native.isCtrlPressed) {
                                                onToggleSandboxLanguage()
                                                return@onPreviewKeyEvent true
                                            }
                                            if (uiState.sandboxKhmerActive && !native.isMetaPressed && (!native.isCtrlPressed || isAltGr)) {
                                                if (keyCode == AndroidKeyEvent.KEYCODE_DEL) {
                                                    onBackspaceSandbox()
                                                    return@onPreviewKeyEvent true
                                                }
                                                val mapped = KhmerNidaKeyMap.translateKhmerKey(
                                                    keyCode = keyCode,
                                                    isShift = isShift,
                                                    isAltGr = isAltGr,
                                                    useZwspOnSpace = uiState.settings.useZwspSpace
                                                )
                                                if (mapped != null) {
                                                    onAppendToSandbox(mapped)
                                                    return@onPreviewKeyEvent true
                                                }
                                            }
                                        }
                                    }
                                    false
                                },
                            placeholder = {
                                Text(
                                    text = copy.sandboxHint,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            textStyle = MaterialTheme.typography.titleLarge,
                            minLines = 2,
                            maxLines = 4,
                            trailingIcon = {
                                if (uiState.sandboxText.isNotEmpty()) {
                                    IconButton(
                                        onClick = onClearSandbox,
                                        modifier = Modifier.testTag("clear_sandbox_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = copy.sandboxClear
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp)
                        )

                        // Quick sample chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = copy.sandboxSamplePrefix,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            sampleWords.forEach { word ->
                                AssistChip(
                                    onClick = { onAppendToSandbox("$word ") },
                                    label = { Text(word) },
                                    modifier = Modifier.testTag("sample_word_$word")
                                )
                            }
                        }

                        // Built-in preview engine switch (lets user test BT keyboard even before switching system IME)
                        if (!uiState.imeStatus.isSelected) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = copy.sandboxBuiltInToggle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = copy.sandboxBuiltInDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = uiState.sandboxBuiltInNida,
                                        onCheckedChange = onToggleBuiltInNida,
                                        modifier = Modifier.testTag("sandbox_builtin_nida_switch")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Layer Selector + Full Interactive Official Khmer NIDA Physical Keyboard Map
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("visual_keymap_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val layers = listOf(
                            NidaLayer.NORMAL to copy.layerNormal,
                            NidaLayer.SHIFT to copy.layerShift,
                            NidaLayer.ALT_GR to copy.layerAltGr
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("nida_layer_selector")
                        ) {
                            layers.forEachIndexed { index, (layer, label) ->
                                SegmentedButton(
                                    selected = uiState.selectedLayer == layer,
                                    onClick = { onSelectLayer(layer) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = layers.size
                                    ),
                                    modifier = Modifier.testTag("layer_tab_${layer.name.lowercase()}")
                                ) {
                                    Text(text = label, maxLines = 1)
                                }
                            }
                        }

                        // Horizontal scroll container for phones; fits comfortably full-width on MatePad 11.5"S!
                        val keyboardScroll = rememberScrollState()
                        val keyBoardModifier = if (isWideLayout) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier.horizontalScroll(keyboardScroll)
                        }

                        Column(
                            modifier = keyBoardModifier,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            KhmerNidaKeyMap.allRows.forEachIndexed { rowIndex, rowKeys ->
                                Row(
                                    modifier = if (isWideLayout) Modifier.fillMaxWidth() else Modifier,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    // Subtle stagger like a real physical Bluetooth keyboard
                                    if (rowIndex == 1) Spacer(modifier = Modifier.width(if (isWideLayout) 14.dp else 12.dp))
                                    if (rowIndex == 2) Spacer(modifier = Modifier.width(if (isWideLayout) 28.dp else 22.dp))
                                    if (rowIndex == 3) Spacer(modifier = Modifier.width(if (isWideLayout) 46.dp else 36.dp))

                                    rowKeys.forEach { spec ->
                                        val isSelected = uiState.inspectedKey?.keyCode == spec.keyCode
                                        val isLiveHighlight = uiState.lastPressedKeyCode == spec.keyCode
                                        VisualNidaKeycap(
                                            spec = spec,
                                            layer = uiState.selectedLayer,
                                            isSelected = isSelected || isLiveHighlight,
                                            modifier = if (isWideLayout) {
                                                Modifier.weight(1f)
                                            } else {
                                                Modifier.width(52.dp)
                                            },
                                            onClick = {
                                                onInspectKey(spec)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Legend
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryLegendDot(
                                label = if (uiState.settings.appLanguage == AppLanguage.KHMER) "ជើង ្ (Coeng)" else "Coeng (្)",
                                color = MaterialTheme.colorScheme.secondary
                            )
                            CategoryLegendDot(
                                label = if (uiState.settings.appLanguage == AppLanguage.KHMER) "ស្រៈ (Vowels)" else "Vowels",
                                color = MaterialTheme.colorScheme.primary
                            )
                            CategoryLegendDot(
                                label = if (uiState.settings.appLanguage == AppLanguage.KHMER) "ស្រៈពេញតួ" else "Indep. Vowels",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // 3. Key Inspector Card
            item {
                KeyInspectorCard(
                    spec = uiState.inspectedKey,
                    activeLayer = uiState.selectedLayer,
                    appLanguage = uiState.settings.appLanguage,
                    copy = copy,
                    onInsertValue = { onAppendToSandbox(it) }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun VisualNidaKeycap(
    spec: NidaKeySpec,
    layer: NidaLayer,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val activeChar = spec.valueFor(layer)
    val hasAltGrOnly = layer == NidaLayer.ALT_GR && spec.altGr == null
    val isCoeng = activeChar == KhmerNidaKeyMap.COENG

    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isCoeng -> MaterialTheme.colorScheme.secondaryContainer
        spec.category == KeyCategory.INDEPENDENT_VOWEL -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
        spec.category == KeyCategory.VOWEL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isCoeng -> MaterialTheme.colorScheme.onSecondaryContainer
        hasAltGrOnly -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("keymap_key_${spec.qwertyLabel}"),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isSelected) 3.dp else 0.5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            // Physical QWERTY label in top-left corner
            Text(
                text = spec.qwertyLabel,
                fontFamily = KeycapMonoFontFamily,
                fontSize = 9.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Secondary Shift preview in top-right when viewing Normal layer
            if (layer == NidaLayer.NORMAL) {
                Text(
                    text = spec.shift,
                    fontSize = 9.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.TopEnd),
                    maxLines = 1
                )
            }

            // Primary Khmer glyph
            Text(
                text = if (isCoeng) "្" else if (hasAltGrOnly) "·" else activeChar,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategoryLegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun KeyInspectorCard(
    spec: NidaKeySpec?,
    activeLayer: NidaLayer,
    appLanguage: AppLanguage,
    copy: BilingualCopy,
    onInsertValue: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("key_inspector_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = copy.inspectorTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (spec == null) {
                Text(
                    text = copy.inspectorPrompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Key: ${spec.qwertyLabel}",
                            fontFamily = KeycapMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = if (appLanguage == AppLanguage.KHMER) spec.noteKm else spec.noteEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InspectorLayerTile(
                        title = "Normal",
                        glyph = spec.normal,
                        unicode = spec.unicodeDisplay(NidaLayer.NORMAL),
                        highlighted = activeLayer == NidaLayer.NORMAL,
                        modifier = Modifier.weight(1f),
                        onClick = { onInsertValue(spec.normal) }
                    )
                    InspectorLayerTile(
                        title = "Shift",
                        glyph = spec.shift,
                        unicode = spec.unicodeDisplay(NidaLayer.SHIFT),
                        highlighted = activeLayer == NidaLayer.SHIFT,
                        modifier = Modifier.weight(1f),
                        onClick = { onInsertValue(spec.shift) }
                    )
                    InspectorLayerTile(
                        title = "AltGr",
                        glyph = spec.altGr ?: "—",
                        unicode = if (spec.altGr != null) spec.unicodeDisplay(NidaLayer.ALT_GR) else "—",
                        highlighted = activeLayer == NidaLayer.ALT_GR && spec.altGr != null,
                        modifier = Modifier.weight(1f),
                        onClick = { spec.altGr?.let(onInsertValue) }
                    )
                }

                Button(
                    onClick = { onInsertValue(spec.valueFor(activeLayer)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("inspector_insert_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "${copy.inspectorInsert}: ${spec.valueFor(activeLayer)}")
                }
            }
        }
    }
}

@Composable
private fun InspectorLayerTile(
    title: String,
    glyph: String,
    unicode: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = glyph != "—", onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = glyph,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = unicode,
                fontFamily = KeycapMonoFontFamily,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
