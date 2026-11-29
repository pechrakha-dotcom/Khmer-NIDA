package com.example.ime

import android.content.Context
import android.content.Intent
import android.hardware.input.InputManager
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodSubtype
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Khmer NIDA InputMethodService engineered for Bluetooth / Huawei Smart Magnetic Keyboards
 * on Huawei MatePad 11.5"S (China version / HarmonyOS) and Android tablets/phones.
 *
 * Directly intercepts physical KeyEvents in [onKeyDown] / [onKeyUp] to guarantee 100% authentic
 * Khmer Unicode NIDA typing (including multi-codepoint vowel clusters and AltGr) even on
 * HarmonyOS China ROMs that ignore custom system `.kcm` physical layouts.
 */
class KhmerNidaImeService : InputMethodService(), TouchKeyboardListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var preferencesRepository: KeyboardPreferencesRepository

    @Volatile
    private var settings: KeyboardSettings = KeyboardSettings()

    private var keyboardView: KhmerTouchKeyboardView? = null
    private var isKhmerMode: Boolean = true
    private var isTouchShiftOn: Boolean = false
    private var isTouchShiftLocked: Boolean = false
    private var isTouchAltGrOn: Boolean = false
    private var isHardwareShiftDown: Boolean = false
    private var isHardwareAltGrDown: Boolean = false
    private var isCoengPending: Boolean = false
    private var isTouchExpandedOverride: Boolean? = null
    private var currentImeAction: Int = EditorInfo.IME_ACTION_NONE

    // Track Alt+Shift combo cleanly without triggering on Alt+Shift+Tab
    private var altShiftComboArmed: Boolean = false

    // Track hardware keyCodes consumed on ACTION_DOWN so matching ACTION_UP is also consumed
    private val consumedHardwareKeys = mutableSetOf<Int>()

    private var connectedKeyboards: List<ConnectedKeyboard> = emptyList()
    private var inputManager: InputManager? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private val inputDeviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshConnectedKeyboards()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshConnectedKeyboards()
        override fun onInputDeviceChanged(deviceId: Int) = refreshConnectedKeyboards()
    }

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = KeyboardPreferencesRepository(applicationContext)
        inputManager = getSystemService(Context.INPUT_SERVICE) as? InputManager
        inputManager?.registerInputDeviceListener(inputDeviceListener, mainHandler)
        refreshConnectedKeyboards()

        serviceScope.launch {
            var firstEmission = true
            preferencesRepository.settingsFlow.collect { updated ->
                settings = updated
                if (firstEmission) {
                    isKhmerMode = updated.startInKhmer
                    firstEmission = false
                }
                syncViewState()
                updateInputViewShown()
            }
        }
    }

    override fun onDestroy() {
        inputManager?.unregisterInputDeviceListener(inputDeviceListener)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onCreateInputView(): View {
        val view = KhmerTouchKeyboardView(this, this)
        keyboardView = view
        syncViewState()
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        currentImeAction = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        isTouchExpandedOverride = null
        refreshConnectedKeyboards()
        syncViewState()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        currentImeAction = (attribute?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        consumedHardwareKeys.clear()
        isCoengPending = false
        refreshConnectedKeyboards()
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        val locale = newSubtype?.locale.orEmpty()
        if (locale.startsWith("km", ignoreCase = true)) {
            isKhmerMode = true
        } else if (locale.startsWith("en", ignoreCase = true)) {
            isKhmerMode = false
        }
        isCoengPending = false
        syncViewState()
    }

    /**
     * Critical for Huawei MatePad 11.5"S with Bluetooth / Magnetic Keyboard:
     * Keeps the slim status bar visible when [PhysicalBarMode.SLIM_STATUS_BAR] is selected
     * so the user can always see KH/EN state and modifiers while typing physically!
     */
    override fun onEvaluateInputViewShown(): Boolean {
        val defaultShown = super.onEvaluateInputViewShown()
        val hasPhysical = connectedKeyboards.isNotEmpty()
        return if (hasPhysical) {
            when (settings.physicalBarMode) {
                PhysicalBarMode.SLIM_STATUS_BAR -> true
                PhysicalBarMode.ALWAYS_FULL_KEYBOARD -> true
                PhysicalBarMode.AUTO_HIDE -> false
            }
        } else {
            defaultShown || true
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event == null || currentInputConnection == null) {
            return super.onKeyDown(keyCode, event)
        }

        // Ignore virtual keyboard events originating from our own touch keyboard
        if (event.deviceId == android.view.KeyCharacterMap.VIRTUAL_KEYBOARD) {
            return super.onKeyDown(keyCode, event)
        }

        // Update live modifier indicators for the MatePad status bar
        updateHardwareModifierIndicators(keyCode, event, isDown = true)

        // 1. Hardware Globe / Language Switch key (Huawei Smart Magnetic Keyboard & BT keyboards)
        if (keyCode == KeyEvent.KEYCODE_LANGUAGE_SWITCH) {
            if (event.repeatCount == 0) {
                toggleLanguage()
            }
            consumedHardwareKeys.add(keyCode)
            return true
        }

        // 2. Caps Lock as optional KH/EN switcher
        if (keyCode == KeyEvent.KEYCODE_CAPS_LOCK && settings.shortcutCapsLock) {
            if (event.repeatCount == 0) {
                toggleLanguage()
            }
            consumedHardwareKeys.add(keyCode)
            return true
        }

        // 3. Alt + Shift arming (trigger cleanly on release if no other key pressed)
        if (settings.shortcutAltShift && isAltOrShiftKey(keyCode)) {
            val altHeld = event.isAltPressed || keyCode == KeyEvent.KEYCODE_ALT_LEFT || keyCode == KeyEvent.KEYCODE_ALT_RIGHT
            val shiftHeld = event.isShiftPressed || keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT
            if (altHeld && shiftHeld) {
                altShiftComboArmed = true
            }
            return super.onKeyDown(keyCode, event)
        } else if (altShiftComboArmed) {
            // Another key was pressed (e.g. Alt+Shift+Tab), disarm combo
            altShiftComboArmed = false
        }

        // 4. Ctrl + Space language toggle
        if (keyCode == KeyEvent.KEYCODE_SPACE && event.isCtrlPressed && !event.isAltPressed && settings.shortcutCtrlSpace) {
            if (event.repeatCount == 0) {
                toggleLanguage()
            }
            consumedHardwareKeys.add(keyCode)
            return true
        }

        // 5. Shift + Space language toggle (when enabled)
        if (keyCode == KeyEvent.KEYCODE_SPACE && event.isShiftPressed && !event.isCtrlPressed && !event.isAltPressed && settings.shortcutShiftSpace) {
            if (event.repeatCount == 0) {
                toggleLanguage()
            }
            consumedHardwareKeys.add(keyCode)
            return true
        }

        // 6. If English mode is active, let the OS/Bluetooth keyboard type native English QWERTY!
        if (!isKhmerMode) {
            return super.onKeyDown(keyCode, event)
        }

        // 7. Never hijack Meta/Cmd shortcuts or standard Ctrl shortcuts (Ctrl+C/V/X/A/Z/F/S)
        //    UNLESS it is Ctrl+Alt (which acts as AltGr on Windows/Huawei Bluetooth keyboards!).
        if (event.isMetaPressed) {
            return super.onKeyDown(keyCode, event)
        }
        val isAltGr = isAltGrActive(event)
        if (event.isCtrlPressed && !isAltGr) {
            return super.onKeyDown(keyCode, event)
        }
        // Preserve Left-Alt system shortcuts (e.g. Alt+Tab, Alt+F4) when not AltGr
        if (event.isAltPressed && !isAltGr) {
            return super.onKeyDown(keyCode, event)
        }

        // 8. Handle Backspace cleanly (reset Coeng indicator)
        if (keyCode == KeyEvent.KEYCODE_DEL) {
            isCoengPending = false
            syncViewState()
            return super.onKeyDown(keyCode, event)
        }

        // 9. Translate physical key via Official Khmer NIDA KeyMap!
        val isShift = event.isShiftPressed || isTouchShiftOn || isTouchShiftLocked
        val translated = KhmerNidaKeyMap.translateKhmerKey(
            keyCode = keyCode,
            isShift = isShift,
            isAltGr = isAltGr || isTouchAltGrOn,
            useZwspOnSpace = settings.useZwspSpace
        )

        if (translated != null) {
            currentInputConnection?.commitText(translated, 1)
            isCoengPending = (translated == KhmerNidaKeyMap.COENG)
            if (isTouchShiftOn && !isTouchShiftLocked) {
                isTouchShiftOn = false
            }
            if (isTouchAltGrOn) {
                isTouchAltGrOn = false
            }
            syncViewState()
            consumedHardwareKeys.add(keyCode)
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (event != null) {
            updateHardwareModifierIndicators(keyCode, event, isDown = false)
        }

        if (settings.shortcutAltShift && altShiftComboArmed && isAltOrShiftKey(keyCode)) {
            altShiftComboArmed = false
            toggleLanguage()
        }

        if (consumedHardwareKeys.remove(keyCode)) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun isAltGrActive(event: KeyEvent): Boolean {
        val rightAlt = (event.metaState and KeyEvent.META_ALT_RIGHT_ON) != 0
        val ctrlPlusAlt = event.isCtrlPressed && event.isAltPressed
        return rightAlt || ctrlPlusAlt
    }

    private fun isAltOrShiftKey(keyCode: Int): Boolean {
        return keyCode == KeyEvent.KEYCODE_ALT_LEFT ||
            keyCode == KeyEvent.KEYCODE_ALT_RIGHT ||
            keyCode == KeyEvent.KEYCODE_SHIFT_LEFT ||
            keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT
    }

    private fun updateHardwareModifierIndicators(keyCode: Int, event: KeyEvent, isDown: Boolean) {
        var changed = false
        if (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            val newShift = isDown || event.isShiftPressed
            if (newShift != isHardwareShiftDown) {
                isHardwareShiftDown = newShift
                changed = true
            }
        }
        if (keyCode == KeyEvent.KEYCODE_ALT_RIGHT || keyCode == KeyEvent.KEYCODE_ALT_LEFT ||
            keyCode == KeyEvent.KEYCODE_CTRL_LEFT || keyCode == KeyEvent.KEYCODE_CTRL_RIGHT
        ) {
            val newAltGr = isDown && isAltGrActive(event)
            if (newAltGr != isHardwareAltGrDown) {
                isHardwareAltGrDown = newAltGr
                changed = true
            }
        }
        if (changed) {
            syncViewState()
        }
    }

    private fun toggleLanguage() {
        isKhmerMode = !isKhmerMode
        isCoengPending = false
        isTouchShiftOn = false
        isTouchShiftLocked = false
        isTouchAltGrOn = false
        syncViewState()
    }

    // ---- TouchKeyboardListener callbacks ----

    override fun onCommitText(text: String) {
        performKeyHaptic()
        currentInputConnection?.commitText(text, 1)
        isCoengPending = (text == KhmerNidaKeyMap.COENG)
        if (isTouchShiftOn && !isTouchShiftLocked) {
            isTouchShiftOn = false
        }
        if (isTouchAltGrOn && isKhmerMode) {
            isTouchAltGrOn = false
        }
        syncViewState()
    }

    override fun onBackspace() {
        performKeyHaptic()
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
        isCoengPending = false
        syncViewState()
    }

    override fun onEnter() {
        performKeyHaptic()
        val ic = currentInputConnection ?: return
        val handled = when (currentImeAction) {
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_NEXT,
            EditorInfo.IME_ACTION_DONE -> ic.performEditorAction(currentImeAction)
            else -> false
        }
        if (!handled) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
        isCoengPending = false
        syncViewState()
    }

    override fun onSpace(isLongPress: Boolean) {
        performKeyHaptic()
        val text = if (!isKhmerMode) {
            " "
        } else if (isLongPress) {
            // Long-press space inserts the opposite of current ZWSP setting
            if (settings.useZwspSpace) " " else KhmerNidaKeyMap.ZWSP
        } else {
            if (settings.useZwspSpace) KhmerNidaKeyMap.ZWSP else " "
        }
        currentInputConnection?.commitText(text, 1)
        isCoengPending = false
        syncViewState()
    }

    override fun onToggleLanguage() {
        performKeyHaptic()
        toggleLanguage()
    }

    override fun onToggleShift(locked: Boolean) {
        performKeyHaptic()
        if (locked) {
            isTouchShiftOn = true
            isTouchShiftLocked = true
        } else if (isTouchShiftLocked || isTouchShiftOn) {
            isTouchShiftOn = false
            isTouchShiftLocked = false
        } else {
            isTouchShiftOn = true
            isTouchShiftLocked = false
        }
        isTouchAltGrOn = false
        syncViewState()
    }

    override fun onToggleAltGr() {
        performKeyHaptic()
        isTouchAltGrOn = !isTouchAltGrOn
        if (isTouchAltGrOn) {
            isTouchShiftOn = false
            isTouchShiftLocked = false
        }
        syncViewState()
    }

    override fun onToggleZwspQuick() {
        performKeyHaptic()
        serviceScope.launch {
            preferencesRepository.setUseZwspSpace(!settings.useZwspSpace)
        }
    }

    override fun onToggleFullKeyboardExpanded() {
        performKeyHaptic()
        val currentExpanded = computeTouchExpanded()
        isTouchExpandedOverride = !currentExpanded
        syncViewState()
    }

    override fun onOpenSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { startActivity(intent) }
    }

    private fun refreshConnectedKeyboards() {
        connectedKeyboards = HardwareKeyboardDetector.getConnectedPhysicalKeyboards(this)
        syncViewState()
        updateInputViewShown()
    }

    private fun computeTouchExpanded(): Boolean {
        isTouchExpandedOverride?.let { return it }
        val hasPhysical = connectedKeyboards.isNotEmpty()
        return if (hasPhysical) {
            settings.physicalBarMode == PhysicalBarMode.ALWAYS_FULL_KEYBOARD
        } else {
            true
        }
    }

    private fun syncViewState() {
        keyboardView?.updateState(
            isKhmer = isKhmerMode,
            shiftOn = isTouchShiftOn || isHardwareShiftDown,
            shiftLocked = isTouchShiftLocked,
            altGrOn = isTouchAltGrOn || isHardwareAltGrDown,
            coengPending = isCoengPending,
            physicalConnected = connectedKeyboards.isNotEmpty(),
            keyboardName = connectedKeyboards.firstOrNull()?.name.orEmpty(),
            touchExpanded = computeTouchExpanded(),
            keyboardSettings = settings,
            editorImeAction = currentImeAction
        )
    }

    private fun performKeyHaptic() {
        if (!settings.hapticFeedback) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(VibrationEffect.createOneShot(14L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(14L)
            }
        }
    }
}
