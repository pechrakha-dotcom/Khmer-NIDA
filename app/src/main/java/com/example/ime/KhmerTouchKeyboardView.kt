package com.example.ime

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.example.R

interface TouchKeyboardListener {
    fun onCommitText(text: String)
    fun onBackspace()
    fun onEnter()
    fun onSpace(isLongPress: Boolean)
    fun onToggleLanguage()
    fun onToggleShift(locked: Boolean)
    fun onToggleAltGr()
    fun onToggleZwspQuick()
    fun onToggleFullKeyboardExpanded()
    fun onOpenSettings()
}

private data class KeyboardPalette(
    val background: Int,
    val statusBarBg: Int,
    val keyBg: Int,
    val keyPressedBg: Int,
    val specialKeyBg: Int,
    val specialKeyPressedBg: Int,
    val accentBg: Int,
    val accentPressedBg: Int,
    val keyText: Int,
    val hintText: Int,
    val accentText: Int,
    val coengBg: Int,
    val coengText: Int,
    val borderColor: Int,
    val badgeActiveBg: Int,
    val badgeActiveText: Int,
    val badgeInactiveBg: Int,
    val badgeInactiveText: Int
)

/**
 * High-performance native View-based IME keyboard supporting both:
 * 1. Compact Bluetooth/Physical Keyboard Status Bar (ideal for Huawei MatePad 11.5"S)
 * 2. Full 5-row Official Khmer NIDA + English QWERTY touch keyboard with dual keycap hints.
 */
class KhmerTouchKeyboardView(
    context: Context,
    private val listener: TouchKeyboardListener
) : LinearLayout(context) {

    private val khmerTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.noto_sans_khmer) ?: Typeface.DEFAULT
    private val latinTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.DEFAULT

    private var isKhmerMode: Boolean = true
    private var isShiftOn: Boolean = false
    private var isShiftLocked: Boolean = false
    private var isAltGrOn: Boolean = false
    private var isCoengPending: Boolean = false
    private var isPhysicalKeyboardConnected: Boolean = false
    private var connectedKeyboardName: String = ""
    private var isTouchKeyboardExpanded: Boolean = true
    private var settings: KeyboardSettings = KeyboardSettings()
    private var imeAction: Int = EditorInfo.IME_ACTION_NONE
    private var lastShiftTapTime: Long = 0L

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var backspaceRepeater: Runnable? = null

    init {
        orientation = VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        rebuildUi()
    }

    fun updateState(
        isKhmer: Boolean = this.isKhmerMode,
        shiftOn: Boolean = this.isShiftOn,
        shiftLocked: Boolean = this.isShiftLocked,
        altGrOn: Boolean = this.isAltGrOn,
        coengPending: Boolean = this.isCoengPending,
        physicalConnected: Boolean = this.isPhysicalKeyboardConnected,
        keyboardName: String = this.connectedKeyboardName,
        touchExpanded: Boolean = this.isTouchKeyboardExpanded,
        keyboardSettings: KeyboardSettings = this.settings,
        editorImeAction: Int = this.imeAction
    ) {
        this.isKhmerMode = isKhmer
        this.isShiftOn = shiftOn
        this.isShiftLocked = shiftLocked
        this.isAltGrOn = altGrOn
        this.isCoengPending = coengPending
        this.isPhysicalKeyboardConnected = physicalConnected
        this.connectedKeyboardName = keyboardName
        this.isTouchKeyboardExpanded = touchExpanded
        this.settings = keyboardSettings
        this.imeAction = editorImeAction
        rebuildUi()
    }

    private fun resolvePalette(): KeyboardPalette {
        val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val useDark = when (settings.themeMode) {
            KeyboardThemeMode.DARK -> true
            KeyboardThemeMode.LIGHT -> false
            KeyboardThemeMode.SYSTEM -> isSystemDark
        }

        return if (useDark) {
            KeyboardPalette(
                background = Color.parseColor("#0E141F"),
                statusBarBg = Color.parseColor("#132036"),
                keyBg = Color.parseColor("#1B263B"),
                keyPressedBg = Color.parseColor("#2B3D5C"),
                specialKeyBg = Color.parseColor("#152033"),
                specialKeyPressedBg = Color.parseColor("#263854"),
                accentBg = Color.parseColor("#D99726"),
                accentPressedBg = Color.parseColor("#F3BA52"),
                keyText = Color.parseColor("#F4F6FA"),
                hintText = Color.parseColor("#8FA3C0"),
                accentText = Color.parseColor("#0E141F"),
                coengBg = Color.parseColor("#3B2C11"),
                coengText = Color.parseColor("#F5C25C"),
                borderColor = Color.parseColor("#273650"),
                badgeActiveBg = Color.parseColor("#D99726"),
                badgeActiveText = Color.parseColor("#0E141F"),
                badgeInactiveBg = Color.parseColor("#1E2C45"),
                badgeInactiveText = Color.parseColor("#B6C6DE")
            )
        } else {
            KeyboardPalette(
                background = Color.parseColor("#EDE9E0"),
                statusBarBg = Color.parseColor("#F7F4EC"),
                keyBg = Color.parseColor("#FFFFFF"),
                keyPressedBg = Color.parseColor("#E3DDD1"),
                specialKeyBg = Color.parseColor("#DFD9CC"),
                specialKeyPressedBg = Color.parseColor("#CFC7B7"),
                accentBg = Color.parseColor("#13294B"),
                accentPressedBg = Color.parseColor("#1E3E6F"),
                keyText = Color.parseColor("#132033"),
                hintText = Color.parseColor("#6B768A"),
                accentText = Color.parseColor("#FFFFFF"),
                coengBg = Color.parseColor("#FFF2D6"),
                coengText = Color.parseColor("#8C5700"),
                borderColor = Color.parseColor("#D3CBB9"),
                badgeActiveBg = Color.parseColor("#13294B"),
                badgeActiveText = Color.parseColor("#F5C25C"),
                badgeInactiveBg = Color.parseColor("#E4DED2"),
                badgeInactiveText = Color.parseColor("#334155")
            )
        }
    }

    private fun dp(value: Float): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value,
        context.resources.displayMetrics
    ).toInt()

    private fun isTabletWide(): Boolean {
        val widthDp = context.resources.configuration.screenWidthDp
        return widthDp >= 600
    }

    private fun rebuildUi() {
        removeAllViews()
        val palette = resolvePalette()
        setBackgroundColor(palette.background)

        // 1. Always show the sleek status/control bar (ideal for MatePad + Bluetooth keyboard)
        addView(buildStatusBar(palette))

        // 2. Render full touch keyboard if expanded
        if (isTouchKeyboardExpanded) {
            val keysWrapper = LinearLayout(context).apply {
                orientation = VERTICAL
                val horizontalPad = if (isTabletWide()) dp(16f) else dp(3f)
                setPadding(horizontalPad, dp(4f), horizontalPad, dp(8f))
            }

            if (isKhmerMode) {
                buildKhmerRows(keysWrapper, palette)
            } else {
                buildEnglishRows(keysWrapper, palette)
            }
            addView(keysWrapper)
        }
    }

    private fun buildStatusBar(palette: KeyboardPalette): View {
        val bar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(palette.statusBarBg)
            val hPad = if (isTabletWide()) dp(16f) else dp(8f)
            setPadding(hPad, dp(6f), hPad, dp(6f))
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }

        // Language pill toggle
        val langLabel = if (isKhmerMode) "ខ្មែរ NIDA" else "ENG (US)"
        bar.addView(
            makeChipButton(
                label = langLabel,
                bg = palette.badgeActiveBg,
                fg = palette.badgeActiveText,
                useKhmerFont = isKhmerMode,
                minTouchHeight = dp(34f),
                onClick = { listener.onToggleLanguage() }
            )
        )

        // Connected Bluetooth / Physical Keyboard status pill
        if (isPhysicalKeyboardConnected) {
            val shortName = connectedKeyboardName.take(18).ifBlank { "BT Keyboard" }
            bar.addView(makeSpacer(dp(6f)))
            bar.addView(
                makeStaticChip(
                    label = "BT · $shortName",
                    bg = palette.badgeInactiveBg,
                    fg = palette.badgeInactiveText
                )
            )
        }

        // Active state indicators: Shift / AltGr / Coeng
        if (isShiftOn || isShiftLocked) {
            bar.addView(makeSpacer(dp(6f)))
            bar.addView(
                makeStaticChip(
                    label = if (isShiftLocked) "CAPS" else "SHIFT",
                    bg = palette.accentBg,
                    fg = palette.accentText
                )
            )
        }
        if (isAltGrOn) {
            bar.addView(makeSpacer(dp(6f)))
            bar.addView(
                makeStaticChip(
                    label = "AltGr",
                    bg = palette.accentBg,
                    fg = palette.accentText
                )
            )
        }
        if (isKhmerMode && isCoengPending) {
            bar.addView(makeSpacer(dp(6f)))
            bar.addView(
                makeStaticChip(
                    label = "ជើង ្",
                    bg = palette.coengBg,
                    fg = palette.coengText,
                    useKhmerFont = true
                )
            )
        }

        // Flexible spacer
        bar.addView(
            View(context).apply {
                layoutParams = LayoutParams(0, 1, 1f)
            }
        )

        // Quick ZWSP / Space indicator toggle in Khmer mode
        if (isKhmerMode) {
            bar.addView(
                makeChipButton(
                    label = if (settings.useZwspSpace) "ZWSP" else "Space",
                    bg = palette.badgeInactiveBg,
                    fg = palette.badgeInactiveText,
                    useKhmerFont = false,
                    minTouchHeight = dp(32f),
                    onClick = { listener.onToggleZwspQuick() }
                )
            )
            bar.addView(makeSpacer(dp(6f)))
        }

        // Expand/collapse touch keyboard toggle (super handy with Bluetooth keyboard!)
        val toggleLabel = if (isTouchKeyboardExpanded) "▼ លាក់" else "▲ ក្តារចុច"
        bar.addView(
            makeChipButton(
                label = toggleLabel,
                bg = palette.badgeInactiveBg,
                fg = palette.badgeInactiveText,
                useKhmerFont = true,
                minTouchHeight = dp(32f),
                onClick = { listener.onToggleFullKeyboardExpanded() }
            )
        )

        bar.addView(makeSpacer(dp(6f)))

        // Settings gear chip
        bar.addView(
            makeChipButton(
                label = "⚙",
                bg = palette.badgeInactiveBg,
                fg = palette.badgeInactiveText,
                useKhmerFont = false,
                minTouchHeight = dp(32f),
                onClick = { listener.onOpenSettings() }
            )
        )

        return bar
    }

    private fun buildKhmerRows(container: LinearLayout, palette: KeyboardPalette) {
        val activeLayer = when {
            isAltGrOn -> NidaLayer.ALT_GR
            isShiftOn || isShiftLocked -> NidaLayer.SHIFT
            else -> NidaLayer.NORMAL
        }
        val keyHeight = if (isTabletWide()) dp(52f) else dp(44f)

        // Row 1: Numbers & top punctuation (1..0, -, =)
        val numberKeys = KhmerNidaKeyMap.rowNumbers.drop(1) // 1..0, -, = (12 crisp keys)
        container.addView(buildNidaRow(numberKeys, activeLayer, palette, keyHeight = dp(if (isTabletWide()) 44f else 38f)))

        // Row 2: Top letters (Q..P, [, ])
        val topKeys = KhmerNidaKeyMap.rowTop.take(12)
        container.addView(buildNidaRow(topKeys, activeLayer, palette, keyHeight = keyHeight))

        // Row 3: Home row (A..L, ;, ')
        container.addView(buildNidaRow(KhmerNidaKeyMap.rowHome, activeLayer, palette, keyHeight = keyHeight))

        // Row 4: Shift + Bottom row (Z..M, ,, ., /) + Backspace
        val row4 = makeKeyRow()
        row4.addView(
            makeActionKey(
                label = if (isShiftLocked) "⇪" else "⇧",
                weight = 1.4f,
                heightPx = keyHeight,
                bg = if (isShiftOn || isShiftLocked) palette.accentBg else palette.specialKeyBg,
                pressedBg = palette.accentPressedBg,
                fg = if (isShiftOn || isShiftLocked) palette.accentText else palette.keyText,
                palette = palette,
                onClick = {
                    val now = System.currentTimeMillis()
                    if (isShiftOn && !isShiftLocked && (now - lastShiftTapTime) < 350L) {
                        listener.onToggleShift(locked = true)
                    } else {
                        listener.onToggleShift(locked = false)
                    }
                    lastShiftTapTime = now
                }
            )
        )
        for (spec in KhmerNidaKeyMap.rowBottom) {
            row4.addView(makeNidaKeyButton(spec, activeLayer, palette, weight = 1f, heightPx = keyHeight))
        }
        row4.addView(
            makeBackspaceKey(weight = 1.4f, heightPx = keyHeight, palette = palette)
        )
        container.addView(row4)

        // Row 5: AltGr | Language | «/ឮ | Space | ។ | Enter
        container.addView(buildBottomActionRow(palette, keyHeight))
    }

    private fun buildEnglishRows(container: LinearLayout, palette: KeyboardPalette) {
        val keyHeight = if (isTabletWide()) dp(52f) else dp(44f)
        val upper = isShiftOn || isShiftLocked

        val numRow = if (isAltGrOn) {
            listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")", "_", "+")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=")
        }
        container.addView(buildSimpleTextRow(numRow, palette, dp(if (isTabletWide()) 44f else 38f)))

        val row1 = if (isAltGrOn) {
            listOf("~", "`", "|", "\\", "{", "}", "[", "]", "<", ">")
        } else {
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map { if (upper) it.uppercase() else it }
        }
        container.addView(buildSimpleTextRow(row1, palette, keyHeight))

        val row2 = if (isAltGrOn) {
            listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
        } else {
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { if (upper) it.uppercase() else it }
        }
        container.addView(buildSimpleTextRow(row2, palette, keyHeight))

        val row3 = makeKeyRow()
        row3.addView(
            makeActionKey(
                label = if (isShiftLocked) "⇪" else "⇧",
                weight = 1.5f,
                heightPx = keyHeight,
                bg = if (upper) palette.accentBg else palette.specialKeyBg,
                pressedBg = palette.accentPressedBg,
                fg = if (upper) palette.accentText else palette.keyText,
                palette = palette,
                onClick = {
                    val now = System.currentTimeMillis()
                    if (isShiftOn && !isShiftLocked && (now - lastShiftTapTime) < 350L) {
                        listener.onToggleShift(locked = true)
                    } else {
                        listener.onToggleShift(locked = false)
                    }
                    lastShiftTapTime = now
                }
            )
        )
        val letters3 = if (isAltGrOn) {
            listOf("*", "\"", "'", ":", ";", "!", "?")
        } else {
            listOf("z", "x", "c", "v", "b", "n", "m").map { if (upper) it.uppercase() else it }
        }
        for (ch in letters3) {
            row3.addView(makeSimpleKeyButton(ch, palette, weight = 1f, heightPx = keyHeight))
        }
        row3.addView(makeBackspaceKey(weight = 1.5f, heightPx = keyHeight, palette = palette))
        container.addView(row3)

        container.addView(buildBottomActionRow(palette, keyHeight))
    }

    private fun buildBottomActionRow(palette: KeyboardPalette, keyHeight: Int): View {
        val row = makeKeyRow()

        row.addView(
            makeActionKey(
                label = if (isKhmerMode) "AltGr" else if (isAltGrOn) "ABC" else "?123",
                weight = 1.45f,
                heightPx = keyHeight,
                bg = if (isAltGrOn) palette.accentBg else palette.specialKeyBg,
                pressedBg = palette.accentPressedBg,
                fg = if (isAltGrOn) palette.accentText else palette.keyText,
                palette = palette,
                onClick = { listener.onToggleAltGr() }
            )
        )

        row.addView(
            makeActionKey(
                label = if (isKhmerMode) "EN" else "ខ្មែរ",
                weight = 1.3f,
                heightPx = keyHeight,
                bg = palette.specialKeyBg,
                pressedBg = palette.specialKeyPressedBg,
                fg = palette.keyText,
                palette = palette,
                useKhmerFont = !isKhmerMode,
                onClick = { listener.onToggleLanguage() }
            )
        )

        // Extra symbol key (`«`/`ឮ` in Khmer, `,` in English)
        val leftExtra = if (isKhmerMode) {
            if (isShiftOn || isShiftLocked) "»" else "«"
        } else {
            ","
        }
        row.addView(
            makeSimpleKeyButton(leftExtra, palette, weight = 0.9f, heightPx = keyHeight, isSpecial = true)
        )

        // Spacebar
        val spaceLabel = when {
            isKhmerMode && settings.useZwspSpace -> "ខ្មែរ NIDA · ZWSP"
            isKhmerMode -> "ខ្មែរ NIDA"
            else -> "English (US)"
        }
        val spaceKey = makeActionKey(
            label = spaceLabel,
            weight = 4.2f,
            heightPx = keyHeight,
            bg = palette.keyBg,
            pressedBg = palette.keyPressedBg,
            fg = palette.hintText,
            palette = palette,
            useKhmerFont = isKhmerMode,
            textSizeSp = 13f,
            onClick = { listener.onSpace(isLongPress = false) }
        )
        spaceKey.setOnLongClickListener {
            listener.onSpace(isLongPress = true)
            true
        }
        row.addView(spaceKey)

        // Right extra key (`ឮ` in Khmer or `.` in English)
        val rightExtra = if (isKhmerMode) {
            if (isShiftOn || isShiftLocked) "ឭ" else "ឮ"
        } else {
            "."
        }
        row.addView(
            makeSimpleKeyButton(rightExtra, palette, weight = 0.9f, heightPx = keyHeight, isSpecial = true)
        )

        val enterLabel = when (imeAction) {
            EditorInfo.IME_ACTION_SEARCH -> "ស្វែងរក"
            EditorInfo.IME_ACTION_SEND -> "ផ្ញើ"
            EditorInfo.IME_ACTION_GO -> "ទៅ"
            EditorInfo.IME_ACTION_NEXT -> "បន្ទាប់"
            EditorInfo.IME_ACTION_DONE -> "រួចរាល់"
            else -> "↵"
        }
        row.addView(
            makeActionKey(
                label = enterLabel,
                weight = 1.75f,
                heightPx = keyHeight,
                bg = palette.accentBg,
                pressedBg = palette.accentPressedBg,
                fg = palette.accentText,
                palette = palette,
                useKhmerFont = enterLabel != "↵",
                textSizeSp = if (enterLabel == "↵") 19f else 13f,
                onClick = { listener.onEnter() }
            )
        )

        return row
    }

    private fun buildNidaRow(
        specs: List<NidaKeySpec>,
        layer: NidaLayer,
        palette: KeyboardPalette,
        keyHeight: Int
    ): View {
        val row = makeKeyRow()
        for (spec in specs) {
            row.addView(makeNidaKeyButton(spec, layer, palette, weight = 1f, heightPx = keyHeight))
        }
        return row
    }

    private fun buildSimpleTextRow(
        chars: List<String>,
        palette: KeyboardPalette,
        keyHeight: Int
    ): View {
        val row = makeKeyRow()
        for (ch in chars) {
            row.addView(makeSimpleKeyButton(ch, palette, weight = 1f, heightPx = keyHeight))
        }
        return row
    }

    private fun makeKeyRow(): LinearLayout = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(4f)
        }
    }

    private fun makeNidaKeyButton(
        spec: NidaKeySpec,
        layer: NidaLayer,
        palette: KeyboardPalette,
        weight: Float,
        heightPx: Int
    ): View {
        val output = spec.valueFor(layer)
        val isCoengKey = output == KhmerNidaKeyMap.COENG
        val bg = if (isCoengKey) palette.coengBg else palette.keyBg
        val fg = if (isCoengKey) palette.coengText else palette.keyText
        val keyContainer = FrameLayout(context).apply {
            layoutParams = LayoutParams(0, heightPx, weight).apply {
                val marginH = dp(if (isTabletWide()) 3f else 1.5f)
                setMargins(marginH, 0, marginH, 0)
            }
            background = makeKeyDrawable(bg, palette.keyPressedBg, palette.borderColor)
            isClickable = true
            isFocusable = false
            setOnClickListener {
                listener.onCommitText(output)
            }
        }

        // Main Khmer glyph
        val mainText = TextView(context).apply {
            text = if (isCoengKey) "ជើង\n្" else KhmerNidaKeyMap.displayGlyph(output)
            setTextColor(fg)
            typeface = khmerTypeface
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                when {
                    isCoengKey -> if (isTabletWide()) 13f else 11f
                    isTabletWide() -> 19f
                    else -> 16.5f
                }
            )
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        keyContainer.addView(mainText)

        // Optional subtle QWERTY keycap hint for physical keyboard muscle memory
        if (settings.showQwertyHints) {
            val hint = TextView(context).apply {
                text = spec.qwertyLabel
                setTextColor(palette.hintText)
                typeface = latinTypeface
                setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isTabletWide()) 10f else 8.5f)
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP or Gravity.END
                ).apply {
                    topMargin = dp(2f)
                    marginEnd = dp(4f)
                }
            }
            keyContainer.addView(hint)
        }

        return keyContainer
    }

    private fun makeSimpleKeyButton(
        textValue: String,
        palette: KeyboardPalette,
        weight: Float,
        heightPx: Int,
        isSpecial: Boolean = false
    ): View {
        return TextView(context).apply {
            text = textValue
            setTextColor(palette.keyText)
            typeface = if (isKhmerMode) khmerTypeface else latinTypeface
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (isTabletWide()) 18f else 16f)
            background = makeKeyDrawable(
                normalColor = if (isSpecial) palette.specialKeyBg else palette.keyBg,
                pressedColor = if (isSpecial) palette.specialKeyPressedBg else palette.keyPressedBg,
                borderColor = palette.borderColor
            )
            layoutParams = LayoutParams(0, heightPx, weight).apply {
                val marginH = dp(if (isTabletWide()) 3f else 1.5f)
                setMargins(marginH, 0, marginH, 0)
            }
            isClickable = true
            isFocusable = false
            setOnClickListener { listener.onCommitText(textValue) }
        }
    }

    private fun makeActionKey(
        label: String,
        weight: Float,
        heightPx: Int,
        bg: Int,
        pressedBg: Int,
        fg: Int,
        palette: KeyboardPalette,
        useKhmerFont: Boolean = false,
        textSizeSp: Float = 14f,
        onClick: () -> Unit
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(fg)
            typeface = if (useKhmerFont) khmerTypeface else latinTypeface
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            background = makeKeyDrawable(bg, pressedBg, palette.borderColor)
            layoutParams = LayoutParams(0, heightPx, weight).apply {
                val marginH = dp(if (isTabletWide()) 3f else 1.5f)
                setMargins(marginH, 0, marginH, 0)
            }
            isClickable = true
            isFocusable = false
            setOnClickListener { onClick() }
        }
    }

    private fun makeBackspaceKey(weight: Float, heightPx: Int, palette: KeyboardPalette): View {
        val btn = TextView(context).apply {
            text = "⌫"
            setTextColor(palette.keyText)
            typeface = latinTypeface
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            background = makeKeyDrawable(palette.specialKeyBg, palette.specialKeyPressedBg, palette.borderColor)
            layoutParams = LayoutParams(0, heightPx, weight).apply {
                val marginH = dp(if (isTabletWide()) 3f else 1.5f)
                setMargins(marginH, 0, marginH, 0)
            }
            isClickable = true
            isFocusable = false
        }
        btn.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.isPressed = true
                    listener.onBackspace()
                    stopBackspaceRepeat()
                    val repeater = object : Runnable {
                        override fun run() {
                            listener.onBackspace()
                            repeatHandler.postDelayed(this, 65L)
                        }
                    }
                    backspaceRepeater = repeater
                    repeatHandler.postDelayed(repeater, 420L)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.isPressed = false
                    stopBackspaceRepeat()
                    true
                }
                else -> false
            }
        }
        return btn
    }

    private fun stopBackspaceRepeat() {
        backspaceRepeater?.let { repeatHandler.removeCallbacks(it) }
        backspaceRepeater = null
    }

    private fun makeChipButton(
        label: String,
        bg: Int,
        fg: Int,
        useKhmerFont: Boolean,
        minTouchHeight: Int,
        onClick: () -> Unit
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(fg)
            typeface = if (useKhmerFont) khmerTypeface else latinTypeface
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dp(11f), dp(5f), dp(11f), dp(5f))
            minHeight = minTouchHeight
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18f).toFloat()
                setColor(bg)
            }
            isClickable = true
            setOnClickListener { onClick() }
        }
    }

    private fun makeStaticChip(
        label: String,
        bg: Int,
        fg: Int,
        useKhmerFont: Boolean = false
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(fg)
            typeface = if (useKhmerFont) khmerTypeface else latinTypeface
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setPadding(dp(9f), dp(4f), dp(9f), dp(4f))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(14f).toFloat()
                setColor(bg)
            }
        }
    }

    private fun makeSpacer(widthPx: Int): View = View(context).apply {
        layoutParams = LayoutParams(widthPx, 1)
    }

    private fun makeKeyDrawable(normalColor: Int, pressedColor: Int, borderColor: Int): StateListDrawable {
        val radius = dp(8f).toFloat()
        val normal = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(normalColor)
            setStroke(dp(0.8f).coerceAtLeast(1), borderColor)
        }
        val pressed = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(pressedColor)
            setStroke(dp(1f), borderColor)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    override fun onDetachedFromWindow() {
        stopBackspaceRepeat()
        super.onDetachedFromWindow()
    }
}
