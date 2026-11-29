package com.example.ime

import android.view.KeyEvent

enum class NidaLayer {
    NORMAL,
    SHIFT,
    ALT_GR
}

enum class KeyCategory {
    CONSONANT,
    VOWEL,
    INDEPENDENT_VOWEL,
    COENG,
    DIACRITIC,
    NUMBER,
    PUNCTUATION
}

data class NidaKeySpec(
    val keyCode: Int,
    val qwertyLabel: String,
    val normal: String,
    val shift: String,
    val altGr: String? = null,
    val category: KeyCategory = KeyCategory.CONSONANT,
    val noteKm: String = "",
    val noteEn: String = ""
) {
    fun valueFor(layer: NidaLayer): String = when (layer) {
        NidaLayer.NORMAL -> normal
        NidaLayer.SHIFT -> shift
        NidaLayer.ALT_GR -> altGr ?: normal
    }

    fun unicodeDisplay(layer: NidaLayer): String {
        val text = valueFor(layer)
        if (text.isEmpty()) return "—"
        return text.map { ch ->
            "U+" + ch.code.toString(16).uppercase().padStart(4, '0')
        }.joinToString(" + ")
    }
}

/**
 * Official Khmer Unicode (NiDA Standard) keyboard mapping for US-QWERTY physical/Bluetooth
 * keyboards and touch keyboards.
 *
 * Includes all 33 Khmer consonants, all dependent vowels, multi-codepoint vowel clusters
 * (ាំ, ោះ, េះ, ុំ, ុះ), all independent vowels, Coeng (្), diacritics, Khmer numerals, and signs.
 */
object KhmerNidaKeyMap {

    const val COENG = "\u17D2" // ្
    const val ZWSP = "\u200B"  // Zero-Width Space

    val rowNumbers: List<NidaKeySpec> = listOf(
        NidaKeySpec(KeyEvent.KEYCODE_GRAVE, "`", "«", "»", "~", KeyCategory.PUNCTUATION, "សញ្ញាអញ្ញប្រកាស", "Guillemets"),
        NidaKeySpec(KeyEvent.KEYCODE_1, "1", "១", "!", "1", KeyCategory.NUMBER, "លេខ ១ / សញ្ញាឧទាន", "Digit 1 / Exclamation"),
        NidaKeySpec(KeyEvent.KEYCODE_2, "2", "២", "ៗ", "2", KeyCategory.NUMBER, "លេខ ២ / លេខទោ", "Digit 2 / Lek Too"),
        NidaKeySpec(KeyEvent.KEYCODE_3, "3", "៣", "\"", "3", KeyCategory.NUMBER, "លេខ ៣ / សញ្ញាសម្រង់", "Digit 3 / Quote"),
        NidaKeySpec(KeyEvent.KEYCODE_4, "4", "៤", "៛", "4", KeyCategory.NUMBER, "លេខ ៤ / សញ្ញារៀល", "Digit 4 / Riel Currency"),
        NidaKeySpec(KeyEvent.KEYCODE_5, "5", "៥", "%", "5", KeyCategory.NUMBER, "លេខ ៥ / ភាគរយ", "Digit 5 / Percent"),
        NidaKeySpec(KeyEvent.KEYCODE_6, "6", "៦", "៍", "៙", KeyCategory.NUMBER, "លេខ ៦ / ទណ្ឌឃាដ", "Digit 6 / Toandakhiat"),
        NidaKeySpec(KeyEvent.KEYCODE_7, "7", "៧", "័", "៚", KeyCategory.NUMBER, "លេខ ៧ / សំយោគសញ្ញា", "Digit 7 / Samyok Sannya"),
        NidaKeySpec(KeyEvent.KEYCODE_8, "8", "៨", "៏", "8", KeyCategory.NUMBER, "លេខ ៨ / អស្តា", "Digit 8 / Ahsda"),
        NidaKeySpec(KeyEvent.KEYCODE_9, "9", "៩", "(", "9", KeyCategory.NUMBER, "លេខ ៩ / វង់ក្រចកបើក", "Digit 9 / Open Paren"),
        NidaKeySpec(KeyEvent.KEYCODE_0, "0", "០", ")", "0", KeyCategory.NUMBER, "លេខ ០ / វង់ក្រចកបិទ", "Digit 0 / Close Paren"),
        NidaKeySpec(KeyEvent.KEYCODE_MINUS, "-", "ឥ", "៌", "×", KeyCategory.INDEPENDENT_VOWEL, "ស្រៈពេញតួ ឥ / របាទ ៌", "Indep. Vowel Qi / Robat"),
        NidaKeySpec(KeyEvent.KEYCODE_EQUALS, "=", "ឲ", "=", "៎", KeyCategory.INDEPENDENT_VOWEL, "ស្រៈពេញតួ ឲ / កាកបាទ ៎", "Indep. Vowel Qoo / Kakabat")
    )

    val rowTop: List<NidaKeySpec> = listOf(
        NidaKeySpec(KeyEvent.KEYCODE_Q, "Q", "ឆ", "ឈ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ឆ / ឈ", "Consonant Cha / Cho"),
        NidaKeySpec(KeyEvent.KEYCODE_W, "W", "ឹ", "ឺ", null, KeyCategory.VOWEL, "ស្រៈ ឹ / ឺ", "Vowel Y / YY"),
        NidaKeySpec(KeyEvent.KEYCODE_E, "E", "េ", "ែ", "ឯ", KeyCategory.VOWEL, "ស្រៈ េ / ែ / ឯ", "Vowel E / AE / Indep. Qe"),
        NidaKeySpec(KeyEvent.KEYCODE_R, "R", "រ", "ឬ", "ឫ", KeyCategory.CONSONANT, "ព្យញ្ជនៈ រ / ស្រៈ ឬ ឫ", "Consonant Ro / Ryy / Ry"),
        NidaKeySpec(KeyEvent.KEYCODE_T, "T", "ត", "ទ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ត / ទ", "Consonant Ta / To"),
        NidaKeySpec(KeyEvent.KEYCODE_Y, "Y", "យ", "ួ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ យ / ស្រៈ ួ", "Consonant Yo / Vowel Ua"),
        NidaKeySpec(KeyEvent.KEYCODE_U, "U", "ុ", "ូ", null, KeyCategory.VOWEL, "ស្រៈ ុ / ូ", "Vowel U / UU"),
        NidaKeySpec(KeyEvent.KEYCODE_I, "I", "ិ", "ី", "ឦ", KeyCategory.VOWEL, "ស្រៈ ិ / ី / ឦ", "Vowel I / II / Indep. Qii"),
        NidaKeySpec(KeyEvent.KEYCODE_O, "O", "ោ", "ៅ", "ឱ", KeyCategory.VOWEL, "ស្រៈ ោ / ៅ / ឱ", "Vowel OO / AU / Indep. Qoo"),
        NidaKeySpec(KeyEvent.KEYCODE_P, "P", "ផ", "ភ", "ឰ", KeyCategory.CONSONANT, "ព្យញ្ជនៈ ផ / ភ / ឰ", "Consonant Pha / Pho / Qai"),
        NidaKeySpec(KeyEvent.KEYCODE_LEFT_BRACKET, "[", "ៀ", "ឿ", "ឩ", KeyCategory.VOWEL, "ស្រៈ ៀ / ឿ / ឩ", "Vowel IE / YA / Indep. Quu"),
        NidaKeySpec(KeyEvent.KEYCODE_RIGHT_BRACKET, "]", "ឪ", "ឧ", "ឳ", KeyCategory.INDEPENDENT_VOWEL, "ស្រៈពេញតួ ឪ / ឧ / ឳ", "Indep. Qau / Qu / Qav"),
        NidaKeySpec(KeyEvent.KEYCODE_BACKSLASH, "\\", "ឮ", "ឭ", "\\", KeyCategory.INDEPENDENT_VOWEL, "ស្រៈពេញតួ ឮ / ឭ", "Indep. Lyy / Ly")
    )

    val rowHome: List<NidaKeySpec> = listOf(
        NidaKeySpec(KeyEvent.KEYCODE_A, "A", "ា", "ាំ", null, KeyCategory.VOWEL, "ស្រៈ ា / ាំ (២ តួ)", "Vowel AA / AM Cluster"),
        NidaKeySpec(KeyEvent.KEYCODE_S, "S", "ស", "ៃ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ស / ស្រៈ ៃ", "Consonant Sa / Vowel AI"),
        NidaKeySpec(KeyEvent.KEYCODE_D, "D", "ដ", "ឌ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ដ / ឌ", "Consonant Da / Do"),
        NidaKeySpec(KeyEvent.KEYCODE_F, "F", "ថ", "ធ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ថ / ធ", "Consonant Tha / Tho"),
        NidaKeySpec(KeyEvent.KEYCODE_G, "G", "ង", "អ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ង / អ", "Consonant Ngo / Qa"),
        NidaKeySpec(KeyEvent.KEYCODE_H, "H", "ហ", "ះ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ហ / រះមុខ ះ", "Consonant Ha / Reahmuk"),
        NidaKeySpec(KeyEvent.KEYCODE_J, "J", COENG, "ញ", null, KeyCategory.COENG, "ជើងព្យញ្ជនៈ (្) / ញ", "Coeng Subscript / Nyo"),
        NidaKeySpec(KeyEvent.KEYCODE_K, "K", "ក", "គ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ក / គ", "Consonant Ka / Ko"),
        NidaKeySpec(KeyEvent.KEYCODE_L, "L", "ល", "ឡ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ល / ឡ", "Consonant Lo / La"),
        NidaKeySpec(KeyEvent.KEYCODE_SEMICOLON, ";", "ើ", "ោះ", "៖", KeyCategory.VOWEL, "ស្រៈ ើ / ោះ / ចំណុចពីរគូស ៖", "Vowel OE / AOH / Camnuc Pii Kuuh"),
        NidaKeySpec(KeyEvent.KEYCODE_APOSTROPHE, "'", "់", "៉", "ៈ", KeyCategory.DIACRITIC, "បន្តក់ ់ / មូសិកទន្ត ៉ / យុគលពិន្ទុ ៈ", "Bantoc / Musakatoan / Yuukaleapintu")
    )

    val rowBottom: List<NidaKeySpec> = listOf(
        NidaKeySpec(KeyEvent.KEYCODE_Z, "Z", "ឋ", "ឍ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ឋ / ឍ", "Consonant Ttha / Ttho"),
        NidaKeySpec(KeyEvent.KEYCODE_X, "X", "ខ", "ឃ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ខ / ឃ", "Consonant Kha / Kho"),
        NidaKeySpec(KeyEvent.KEYCODE_C, "C", "ច", "ជ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ច / ជ", "Consonant Ca / Co"),
        NidaKeySpec(KeyEvent.KEYCODE_V, "V", "វ", "េះ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ វ / ស្រៈ េះ", "Consonant Vo / EH Cluster"),
        NidaKeySpec(KeyEvent.KEYCODE_B, "B", "ប", "ព", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ប / ព", "Consonant Ba / Po"),
        NidaKeySpec(KeyEvent.KEYCODE_N, "N", "ន", "ណ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ន / ណ", "Consonant No / Nno"),
        NidaKeySpec(KeyEvent.KEYCODE_M, "M", "ម", "ំ", null, KeyCategory.CONSONANT, "ព្យញ្ជនៈ ម / និគ្គហិត ំ", "Consonant Mo / Nikahit"),
        NidaKeySpec(KeyEvent.KEYCODE_COMMA, ",", "ុំ", "ុះ", ",", KeyCategory.VOWEL, "ស្រៈ ុំ / ុះ / ក្បៀស ,", "Vowel OM / OH / Comma"),
        NidaKeySpec(KeyEvent.KEYCODE_PERIOD, ".", "។", "៕", ".", KeyCategory.PUNCTUATION, "ខណ្ឌ ។ / បរិយោសាន ៕", "Khan / Bariyoosan / Period"),
        NidaKeySpec(KeyEvent.KEYCODE_SLASH, "/", "៊", "?", "/", KeyCategory.DIACRITIC, "ត្រីស័ព្ទ ៊ / សញ្ញាសួរ ?", "Triisap / Question / Slash")
    )

    val allRows: List<List<NidaKeySpec>> = listOf(rowNumbers, rowTop, rowHome, rowBottom)

    val byKeyCode: Map<Int, NidaKeySpec> = allRows.flatten().associateBy { it.keyCode }

    /**
     * Translates a hardware Bluetooth/USB KeyEvent keyCode + modifier state into the exact
     * Khmer Unicode NIDA output string.
     * Returns null if the keyCode is not a printable NIDA key (e.g. arrows, Enter, Backspace).
     */
    fun translateKhmerKey(
        keyCode: Int,
        isShift: Boolean,
        isAltGr: Boolean,
        useZwspOnSpace: Boolean
    ): String? {
        if (keyCode == KeyEvent.KEYCODE_SPACE) {
            return if (useZwspOnSpace) {
                if (isShift) " " else ZWSP
            } else {
                if (isShift) ZWSP else " "
            }
        }
        val spec = byKeyCode[keyCode] ?: return null
        return when {
            isAltGr -> spec.altGr ?: if (isShift) spec.shift else spec.normal
            isShift -> spec.shift
            else -> spec.normal
        }
    }

    /**
     * Returns a readable display symbol for combining marks so they render nicely on keycaps
     * (prefixes dotted circle ◌ on standalone combining marks when helpful, or raw glyph).
     */
    fun displayGlyph(value: String): String = when (value) {
        COENG -> "្"
        ZWSP -> "ZWSP"
        else -> value
    }

    fun isStandaloneCombining(value: String): Boolean {
        if (value.isEmpty()) return false
        val cp = value.codePointAt(0)
        return cp in 0x17B6..0x17D3 || cp == 0x17DD
    }
}
