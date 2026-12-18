package com.clone.facetime.core.webrtc

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import com.clone.facetime.model.AudioRoute

/**
 * Uses Android 12–17 setCommunicationDevice() instead of deprecated setSpeakerphoneOn().
 */
class AudioRoutingManager(context: Context) {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var previousMode: Int = AudioManager.MODE_NORMAL

    fun enterCallAudioMode(defaultRoute: AudioRoute = AudioRoute.SPEAKER) {
        audioManager?.let { am ->
            previousMode = am.mode
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            setRoute(defaultRoute)
        }
    }

    fun setRoute(route: AudioRoute) {
        val am = audioManager ?: return
        val devices = am.availableCommunicationDevices
        val target = when (route) {
            AudioRoute.SPEAKER -> devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            AudioRoute.EARPIECE -> devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
            AudioRoute.BLUETOOTH -> devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
            }
            AudioRoute.WIRED -> devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
            }
        }
        if (target != null) {
            am.setCommunicationDevice(target)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.clearCommunicationDevice()
        }
    }

    fun availableRoutes(): List<AudioRoute> {
        val am = audioManager ?: return listOf(AudioRoute.SPEAKER, AudioRoute.EARPIECE)
        val devices = am.availableCommunicationDevices
        val routes = mutableListOf(AudioRoute.SPEAKER, AudioRoute.EARPIECE)
        if (devices.any {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
            }
        ) {
            routes.add(AudioRoute.BLUETOOTH)
        }
        if (devices.any {
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
            }
        ) {
            routes.add(AudioRoute.WIRED)
        }
        return routes
    }

    fun release() {
        audioManager?.let { am ->
            am.clearCommunicationDevice()
            am.mode = previousMode
        }
    }
}
