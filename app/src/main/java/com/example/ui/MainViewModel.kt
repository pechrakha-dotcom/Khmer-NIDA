package com.example.ui

import android.app.Application
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ime.AppLanguage
import com.example.ime.ConnectedKeyboard
import com.example.ime.HardwareKeyboardDetector
import com.example.ime.ImeStatus
import com.example.ime.KeyboardPreferencesRepository
import com.example.ime.KeyboardSettings
import com.example.ime.KeyboardThemeMode
import com.example.ime.KhmerNidaKeyMap
import com.example.ime.NidaKeySpec
import com.example.ime.NidaLayer
import com.example.ime.PhysicalBarMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
    SETUP,
    KEYMAP,
    SHORTCUTS,
    SETTINGS
}

data class MainUiState(
    val destination: AppDestination = AppDestination.SETUP,
    val settings: KeyboardSettings = KeyboardSettings(),
    val imeStatus: ImeStatus = ImeStatus(),
    val connectedKeyboards: List<ConnectedKeyboard> = emptyList(),
    val isHuaweiDevice: Boolean = false,
    val selectedLayer: NidaLayer = NidaLayer.NORMAL,
    val inspectedKey: NidaKeySpec? = KhmerNidaKeyMap.byKeyCode[KeyEvent.KEYCODE_J],
    val lastPressedKeyCode: Int? = null,
    val sandboxText: String = "",
    val sandboxBuiltInNida: Boolean = true,
    val sandboxKhmerActive: Boolean = true
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = KeyboardPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            imeStatus = HardwareKeyboardDetector.checkImeStatus(application.applicationContext),
            connectedKeyboards = HardwareKeyboardDetector.getConnectedPhysicalKeyboards(application.applicationContext),
            isHuaweiDevice = HardwareKeyboardDetector.isHuaweiOrHarmonyDevice()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect { updated ->
                _uiState.update { it.copy(settings = updated) }
            }
        }
        viewModelScope.launch {
            HardwareKeyboardDetector.observePhysicalKeyboards(application.applicationContext)
                .collect { keyboards ->
                    _uiState.update { it.copy(connectedKeyboards = keyboards) }
                }
        }
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>().applicationContext
        _uiState.update {
            it.copy(
                imeStatus = HardwareKeyboardDetector.checkImeStatus(ctx),
                connectedKeyboards = HardwareKeyboardDetector.getConnectedPhysicalKeyboards(ctx)
            )
        }
    }

    fun selectDestination(dest: AppDestination) {
        _uiState.update { it.copy(destination = dest) }
    }

    fun selectLayer(layer: NidaLayer) {
        _uiState.update { it.copy(selectedLayer = layer) }
    }

    fun inspectKey(spec: NidaKeySpec) {
        _uiState.update { it.copy(inspectedKey = spec, lastPressedKeyCode = spec.keyCode) }
    }

    fun highlightPhysicalKey(keyCode: Int, isShift: Boolean, isAltGr: Boolean) {
        val spec = KhmerNidaKeyMap.byKeyCode[keyCode]
        val layer = when {
            isAltGr -> NidaLayer.ALT_GR
            isShift -> NidaLayer.SHIFT
            else -> NidaLayer.NORMAL
        }
        _uiState.update {
            it.copy(
                lastPressedKeyCode = keyCode,
                inspectedKey = spec ?: it.inspectedKey,
                selectedLayer = layer
            )
        }
    }

    fun updateSandboxText(text: String) {
        _uiState.update { it.copy(sandboxText = text) }
    }

    fun appendToSandbox(text: String) {
        _uiState.update { it.copy(sandboxText = it.sandboxText + text) }
    }

    fun backspaceSandbox() {
        _uiState.update { state ->
            val current = state.sandboxText
            if (current.isEmpty()) state else state.copy(sandboxText = current.dropLast(1))
        }
    }

    fun clearSandbox() {
        _uiState.update { it.copy(sandboxText = "") }
    }

    fun setSandboxBuiltInNida(enabled: Boolean) {
        _uiState.update { it.copy(sandboxBuiltInNida = enabled) }
    }

    fun toggleSandboxLanguage() {
        _uiState.update { it.copy(sandboxKhmerActive = !it.sandboxKhmerActive) }
    }

    // ---- Persisted Settings Mutations ----

    fun setShortcutCtrlSpace(enabled: Boolean) = viewModelScope.launch {
        preferences.setShortcutCtrlSpace(enabled)
    }

    fun setShortcutAltShift(enabled: Boolean) = viewModelScope.launch {
        preferences.setShortcutAltShift(enabled)
    }

    fun setShortcutShiftSpace(enabled: Boolean) = viewModelScope.launch {
        preferences.setShortcutShiftSpace(enabled)
    }

    fun setShortcutCapsLock(enabled: Boolean) = viewModelScope.launch {
        preferences.setShortcutCapsLock(enabled)
    }

    fun setUseZwspSpace(enabled: Boolean) = viewModelScope.launch {
        preferences.setUseZwspSpace(enabled)
    }

    fun setPhysicalBarMode(mode: PhysicalBarMode) = viewModelScope.launch {
        preferences.setPhysicalBarMode(mode)
    }

    fun setShowQwertyHints(enabled: Boolean) = viewModelScope.launch {
        preferences.setShowQwertyHints(enabled)
    }

    fun setHapticFeedback(enabled: Boolean) = viewModelScope.launch {
        preferences.setHapticFeedback(enabled)
    }

    fun setStartInKhmer(enabled: Boolean) = viewModelScope.launch {
        preferences.setStartInKhmer(enabled)
    }

    fun setThemeMode(mode: KeyboardThemeMode) = viewModelScope.launch {
        preferences.setThemeMode(mode)
    }

    fun setAppLanguage(lang: AppLanguage) = viewModelScope.launch {
        preferences.setAppLanguage(lang)
    }
}
