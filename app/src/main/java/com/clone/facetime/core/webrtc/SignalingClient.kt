package com.clone.facetime.core.webrtc

import android.util.Log
import com.clone.facetime.model.SignalingMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class SignalingClient(
    private val scope: CoroutineScope
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var currentUrl: String = ""
    private var currentRoom: String = ""
    private var currentName: String = ""
    private var shouldReconnect = false
    private var reconnectJob: Job? = null

    private val _messages = MutableSharedFlow<SignalingMessage>(extraBufferCapacity = 64)
    val messages: SharedFlow<SignalingMessage> = _messages

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    fun connect(serverUrl: String, roomId: String, displayName: String) {
        currentUrl = serverUrl.trim()
        currentRoom = roomId
        currentName = displayName
        shouldReconnect = true
        openSocket()
    }

    private fun openSocket() {
        webSocket?.cancel()
        val request = try {
            Request.Builder().url(currentUrl).build()
        } catch (e: Exception) {
            Log.w(TAG, "Invalid signaling URL: $currentUrl", e)
            _isConnected.value = false
            return
        }

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _isConnected.value = true
                send(
                    SignalingMessage(
                        type = "join",
                        roomId = currentRoom,
                        senderName = currentName
                    )
                )
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val decoded = json.decodeFromString<SignalingMessage>(text)
                    _messages.tryEmit(decoded)
                } catch (e: Exception) {
                    Log.w(TAG, "Malformed signaling frame", e)
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _isConnected.value = false
                scheduleReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w(TAG, "Signaling failure: ${t.message}")
                _isConnected.value = false
                scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        if (!shouldReconnect) return
        reconnectJob?.cancel()
        reconnectJob = scope.launch(Dispatchers.IO) {
            delay(2500)
            if (shouldReconnect) openSocket()
        }
    }

    fun send(message: SignalingMessage) {
        val text = json.encodeToString(message)
        webSocket?.send(text)
    }

    fun disconnect() {
        shouldReconnect = false
        reconnectJob?.cancel()
        runCatching {
            if (currentRoom.isNotBlank()) {
                send(SignalingMessage(type = "leave", roomId = currentRoom, senderName = currentName))
            }
        }
        webSocket?.close(1000, "Call ended")
        webSocket = null
        _isConnected.value = false
    }

    companion object {
        private const val TAG = "SignalingClient"
    }
}
