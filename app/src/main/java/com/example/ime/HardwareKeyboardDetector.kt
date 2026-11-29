package com.example.ime

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.InputDevice
import android.view.inputmethod.InputMethodManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class ConnectedKeyboard(
    val id: Int,
    val name: String,
    val isExternal: Boolean,
    val vendorId: Int,
    val productId: Int
)

data class ImeStatus(
    val isEnabled: Boolean = false,
    val isSelected: Boolean = false,
    val activeImeId: String = ""
)

object HardwareKeyboardDetector {

    fun getConnectedPhysicalKeyboards(context: Context): List<ConnectedKeyboard> {
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
            ?: return emptyList()
        val result = mutableListOf<ConnectedKeyboard>()
        for (deviceId in inputManager.inputDeviceIds) {
            val device = inputManager.getInputDevice(deviceId) ?: continue
            if (isPhysicalAlphabeticKeyboard(device)) {
                val external = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    device.isExternal
                } else {
                    !device.isVirtual
                }
                result.add(
                    ConnectedKeyboard(
                        id = device.id,
                        name = device.name.ifBlank { "Bluetooth / Physical Keyboard" },
                        isExternal = external,
                        vendorId = device.vendorId,
                        productId = device.productId
                    )
                )
            }
        }
        return result
    }

    fun isPhysicalAlphabeticKeyboard(device: InputDevice): Boolean {
        if (device.isVirtual) return false
        val hasKeyboardSource = (device.sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD
        val isAlphabetic = device.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
        return hasKeyboardSource && isAlphabetic
    }

    fun observePhysicalKeyboards(context: Context): Flow<List<ConnectedKeyboard>> = callbackFlow {
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
        val handler = Handler(Looper.getMainLooper())

        trySend(getConnectedPhysicalKeyboards(context))

        val listener = object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) {
                trySend(getConnectedPhysicalKeyboards(context))
            }

            override fun onInputDeviceRemoved(deviceId: Int) {
                trySend(getConnectedPhysicalKeyboards(context))
            }

            override fun onInputDeviceChanged(deviceId: Int) {
                trySend(getConnectedPhysicalKeyboards(context))
            }
        }

        inputManager?.registerInputDeviceListener(listener, handler)
        awaitClose {
            inputManager?.unregisterInputDeviceListener(listener)
        }
    }

    fun checkImeStatus(context: Context): ImeStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val packageName = context.packageName
        val serviceClass = KhmerNidaImeService::class.java.name

        val enabledList = runCatching { imm?.enabledInputMethodList.orEmpty() }.getOrDefault(emptyList())
        val isEnabled = enabledList.any { info ->
            info.packageName == packageName || info.serviceName == serviceClass
        }

        val defaultIme = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty()
        }.getOrDefault("")

        val isSelected = defaultIme.contains(packageName, ignoreCase = true) &&
            defaultIme.contains("KhmerNidaImeService", ignoreCase = true)

        return ImeStatus(
            isEnabled = isEnabled,
            isSelected = isSelected,
            activeImeId = defaultIme
        )
    }

    fun isHuaweiOrHarmonyDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val display = Build.DISPLAY.orEmpty()
        return manufacturer.equals("HUAWEI", ignoreCase = true) ||
            brand.equals("HUAWEI", ignoreCase = true) ||
            display.contains("Harmony", ignoreCase = true)
    }
}
