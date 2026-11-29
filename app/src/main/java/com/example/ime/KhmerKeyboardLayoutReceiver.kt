package com.example.ime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver queried by Android / HarmonyOS InputManager for
 * android.hardware.input.action.QUERY_KEYBOARD_LAYOUTS.
 * Metadata is declared statically in AndroidManifest.xml -> @xml/keyboard_layouts.
 */
class KhmerKeyboardLayoutReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // System reads @xml/keyboard_layouts metadata directly from AndroidManifest.xml.
    }
}
