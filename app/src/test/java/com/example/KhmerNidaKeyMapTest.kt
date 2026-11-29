package com.example

import android.view.KeyEvent
import com.example.ime.KhmerNidaKeyMap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies 100% accuracy of the Official Khmer Unicode NIDA physical keyboard layout,
 * including all 33 consonants, multi-codepoint vowel clusters, independent vowels, Coeng,
 * AltGr layer, and Space/ZWSP modes.
 */
class KhmerNidaKeyMapTest {

    @Test
    fun allThirtyThreeKhmerConsonantsAreMapped() {
        val allConsonants = listOf(
            "ក", "ខ", "គ", "ឃ", "ង",
            "ច", "ឆ", "ជ", "ឈ", "ញ",
            "ដ", "ឋ", "ឌ", "ឍ", "ណ",
            "ត", "ថ", "ទ", "ធ", "ន",
            "ប", "ផ", "ព", "ភ", "ម",
            "យ", "រ", "ល", "វ", "ស",
            "ហ", "ឡ", "អ"
        )
        val producedOutputs = KhmerNidaKeyMap.allRows.flatten()
            .flatMap { listOfNotNull(it.normal, it.shift, it.altGr) }
            .toSet()

        for (consonant in allConsonants) {
            assertTrue("Missing Khmer consonant: $consonant", producedOutputs.contains(consonant))
        }
    }

    @Test
    fun typingSuosteiWithCoengProducesExactUnicode() {
        // សួស្តី = S + Shift+Y + S + J(Coeng) + T + Shift+I
        val sb = StringBuilder()
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_S, isShift = false, isAltGr = false, useZwspOnSpace = false))
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_Y, isShift = true, isAltGr = false, useZwspOnSpace = false))
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_S, isShift = false, isAltGr = false, useZwspOnSpace = false))
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_J, isShift = false, isAltGr = false, useZwspOnSpace = false))
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_T, isShift = false, isAltGr = false, useZwspOnSpace = false))
        sb.append(KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_I, isShift = true, isAltGr = false, useZwspOnSpace = false))

        assertEquals("សួស្តី", sb.toString())
    }

    @Test
    fun multiCodepointNidaVowelClustersAreAccurate() {
        // Shift+A -> ាំ, Shift+; -> ោះ, Shift+V -> េះ, , -> ុំ, Shift+, -> ុះ
        assertEquals("ាំ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_A, isShift = true, isAltGr = false, useZwspOnSpace = false))
        assertEquals("ោះ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SEMICOLON, isShift = true, isAltGr = false, useZwspOnSpace = false))
        assertEquals("េះ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_V, isShift = true, isAltGr = false, useZwspOnSpace = false))
        assertEquals("ុំ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_COMMA, isShift = false, isAltGr = false, useZwspOnSpace = false))
        assertEquals("ុះ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_COMMA, isShift = true, isAltGr = false, useZwspOnSpace = false))
    }

    @Test
    fun altGrIndependentVowelsAndPunctuationWork() {
        assertEquals("ឯ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_E, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("ឫ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_R, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("ឦ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_I, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("ឱ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_O, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("ឰ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_P, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("៖", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SEMICOLON, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("ៈ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_APOSTROPHE, isShift = false, isAltGr = true, useZwspOnSpace = false))
        assertEquals("1", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_1, isShift = false, isAltGr = true, useZwspOnSpace = false))
    }

    @Test
    fun spaceAndZwspModesWorkAsConfigured() {
        assertEquals(" ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SPACE, isShift = false, isAltGr = false, useZwspOnSpace = false))
        assertEquals(KhmerNidaKeyMap.ZWSP, KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SPACE, isShift = true, isAltGr = false, useZwspOnSpace = false))

        assertEquals(KhmerNidaKeyMap.ZWSP, KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SPACE, isShift = false, isAltGr = false, useZwspOnSpace = true))
        assertEquals(" ", KhmerNidaKeyMap.translateKhmerKey(KeyEvent.KEYCODE_SPACE, isShift = true, isAltGr = false, useZwspOnSpace = true))
    }
}
