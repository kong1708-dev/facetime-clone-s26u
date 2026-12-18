package com.clone.facetime.core.service

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.telecom.CallAttributesCompat
import androidx.core.telecom.CallsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Registers calls with Jetpack Core-Telecom (1.1.0) so calls integrate cleanly with
 * Samsung One UI call controls, Galaxy Buds / Bluetooth 6.0 headsets, and Galaxy Watch.
 */
class TelecomBridge(context: Context) {

    private val callsManager = CallsManager(context)
    private var registered = false

    fun registerIfNeeded() {
        if (registered) return
        runCatching {
            callsManager.registerAppWithTelecom(
                CallsManager.CAPABILITY_BASELINE or
                    CallsManager.CAPABILITY_SUPPORTS_VIDEO_CALLING
            )
            registered = true
        }.onFailure {
            Log.w(TAG, "Core-Telecom registration skipped: ${it.message}")
        }
    }

    fun announceCall(
        scope: CoroutineScope,
        displayName: String,
        handle: String,
        isVideo: Boolean,
        isOutgoing: Boolean,
        onAnswered: () -> Unit = {},
        onDisconnected: () -> Unit = {}
    ) {
        registerIfNeeded()
        val attributes = CallAttributesCompat(
            displayName = displayName,
            address = Uri.parse("facetimeclone://call/${Uri.encode(handle)}"),
            direction = if (isOutgoing) {
                CallAttributesCompat.DIRECTION_OUTGOING
            } else {
                CallAttributesCompat.DIRECTION_INCOMING
            },
            callType = if (isVideo) {
                CallAttributesCompat.CALL_TYPE_VIDEO_CALL
            } else {
                CallAttributesCompat.CALL_TYPE_AUDIO_CALL
            }
        )

        scope.launch {
            runCatching {
                callsManager.addCall(
                    callAttributes = attributes,
                    onAnswer = { _ -> onAnswered() },
                    onDisconnect = { _ -> onDisconnected() },
                    onSetActive = {},
                    onSetInactive = {}
                ) {
                    // Active Telecom CallControlScope hook
                }
            }.onFailure {
                Log.w(TAG, "Telecom addCall skipped: ${it.message}")
            }
        }
    }

    companion object {
        private const val TAG = "TelecomBridge"
    }
}
