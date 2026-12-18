package com.clone.facetime.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.clone.facetime.core.service.CallForegroundService
import com.clone.facetime.core.service.TelecomBridge
import com.clone.facetime.core.webrtc.AudioRoutingManager
import com.clone.facetime.core.webrtc.SignalingClient
import com.clone.facetime.core.webrtc.WebRtcEngine
import com.clone.facetime.model.ActiveCallState
import com.clone.facetime.model.AppSettings
import com.clone.facetime.model.AudioRoute
import com.clone.facetime.model.CallDirection
import com.clone.facetime.model.CallFilter
import com.clone.facetime.model.CallPhase
import com.clone.facetime.model.CallRecord
import com.clone.facetime.model.CallType
import com.clone.facetime.model.CaptionLine
import com.clone.facetime.model.ContactPoster
import com.clone.facetime.model.FloatingReaction
import com.clone.facetime.model.SampleData
import com.clone.facetime.model.SignalingMessage
import com.clone.facetime.model.VideoQualityPreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.webrtc.VideoTrack
import java.util.UUID
import kotlin.random.Random

class FaceTimeViewModel(application: Application) : AndroidViewModel(application) {

    private val ctx = application.applicationContext
    private val signaling = SignalingClient(viewModelScope)
    private val audioRouter = AudioRoutingManager(ctx)
    private val telecom = TelecomBridge(ctx)

    val webrtc = WebRtcEngine(
        context = ctx,
        onLocalSignal = { msg -> signaling.send(msg) },
        onDataChannelText = { text -> handleDataChannelEvent(text) }
    )

    val localVideoTrack: StateFlow<VideoTrack?> = webrtc.localVideoTrack
    val remoteVideoTrack: StateFlow<VideoTrack?> = webrtc.remoteVideoTrack

    private val _contacts = MutableStateFlow(SampleData.contacts)
    val contacts: StateFlow<List<ContactPoster>> = _contacts.asStateFlow()

    private val _history = MutableStateFlow(SampleData.initialHistory)
    val history: StateFlow<List<CallRecord>> = _history.asStateFlow()

    private val _activeFilter = MutableStateFlow(CallFilter.ALL)
    val activeFilter: StateFlow<CallFilter> = _activeFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _call = MutableStateFlow(ActiveCallState())
    val call: StateFlow<ActiveCallState> = _call.asStateFlow()

    private val _pendingIncomingTrigger = MutableStateFlow(false)
    val pendingIncomingTrigger: StateFlow<Boolean> = _pendingIncomingTrigger.asStateFlow()

    private val _lastCreatedLink = MutableStateFlow<String?>(null)
    val lastCreatedLink: StateFlow<String?> = _lastCreatedLink.asStateFlow()

    private var timerJob: Job? = null
    private var demoSubtitleJob: Job? = null

    init {
        viewModelScope.launch {
            signaling.messages.collect { msg -> handleIncomingSignal(msg) }
        }
    }

    fun setFilter(filter: CallFilter) {
        _activeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun filteredHistory(): List<CallRecord> {
        val filter = _activeFilter.value
        val q = _searchQuery.value.trim().lowercase()
        val s = _settings.value
        return _history.value.filter { rec ->
            val matchesFilter = when (filter) {
                CallFilter.ALL -> if (s.silenceUnknownCallers) !rec.contact.isUnknown else true
                CallFilter.MISSED -> rec.direction == CallDirection.MISSED
                CallFilter.VIDEO -> rec.callType == CallType.VIDEO
                CallFilter.AUDIO -> rec.callType == CallType.AUDIO
                CallFilter.UNKNOWN -> rec.contact.isUnknown
            }
            val matchesQuery = q.isEmpty() ||
                rec.contact.name.lowercase().contains(q) ||
                rec.contact.handle.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    fun createCallLink(): String {
        val code = UUID.randomUUID().toString().replace("-", "").take(10).uppercase()
        val url = "facetimeclone://join?room=$code"
        _lastCreatedLink.value = url
        return url
    }

    fun startOutgoingCall(contact: ContactPoster, type: CallType, roomCodeOverride: String? = null) {
        val room = roomCodeOverride ?: UUID.randomUUID().toString().take(8).uppercase()
        val currentSettings = _settings.value

        _history.update {
            listOf(
                CallRecord(
                    id = "r_${System.currentTimeMillis()}",
                    contact = contact,
                    timestampLabel = "Just now",
                    callType = type,
                    direction = CallDirection.OUTGOING,
                    linkRoomCode = room
                )
            ) + it
        }

        _call.value = ActiveCallState(
            phase = CallPhase.RINGING_OUTGOING,
            peer = contact,
            callType = type,
            roomCode = room,
            isCameraOn = type == CallType.VIDEO,
            isDemoMode = currentSettings.demoLoopbackMode,
            statusText = "Calling…"
        )

        audioRouter.enterCallAudioMode(
            if (type == CallType.VIDEO) AudioRoute.SPEAKER else AudioRoute.EARPIECE
        )
        runCatching { CallForegroundService.start(ctx, contact.name, type == CallType.VIDEO) }
        telecom.announceCall(
            scope = viewModelScope,
            displayName = contact.name,
            handle = contact.handle,
            isVideo = type == CallType.VIDEO,
            isOutgoing = true,
            onDisconnected = { endCall() }
        )

        webrtc.startLocalMedia(
            quality = currentSettings.videoQuality,
            enableVideo = type == CallType.VIDEO,
            frontCamera = true
        )

        if (currentSettings.demoLoopbackMode) {
            viewModelScope.launch {
                delay(1400)
                if (_call.value.phase == CallPhase.RINGING_OUTGOING) {
                    markConnected("Connected (Demo Loopback)")
                }
            }
        } else {
            webrtc.createPeerConnection(room, currentSettings.displayName)
            signaling.connect(currentSettings.signalingServerUrl, room, currentSettings.displayName)
        }
    }

    fun prepareWaitingRoomPreview() {
        webrtc.startLocalMedia(
            quality = _settings.value.videoQuality,
            enableVideo = true,
            frontCamera = true
        )
        _call.update { it.copy(phase = CallPhase.WAITING_ROOM, isCameraOn = true) }
    }

    fun simulateIncomingCall(contact: ContactPoster = SampleData.contacts.first()) {
        if (_settings.value.silenceUnknownCallers && contact.isUnknown) {
            _history.update {
                listOf(
                    CallRecord(
                        id = "unk_${System.currentTimeMillis()}",
                        contact = contact,
                        timestampLabel = "Silenced now",
                        callType = CallType.VIDEO,
                        direction = CallDirection.MISSED
                    )
                ) + it
            }
            return
        }
        _call.value = ActiveCallState(
            phase = CallPhase.RINGING_INCOMING,
            peer = contact,
            callType = CallType.VIDEO,
            roomCode = UUID.randomUUID().toString().take(8).uppercase(),
            statusText = "FaceTime Video…",
            isDemoMode = _settings.value.demoLoopbackMode
        )
        _pendingIncomingTrigger.value = true
    }

    fun consumeIncomingTrigger() {
        _pendingIncomingTrigger.value = false
    }

    fun acceptIncomingCall() {
        val peer = _call.value.peer ?: return
        _pendingIncomingTrigger.value = false
        audioRouter.enterCallAudioMode(AudioRoute.SPEAKER)
        runCatching { CallForegroundService.start(ctx, peer.name, true) }
        webrtc.startLocalMedia(
            quality = _settings.value.videoQuality,
            enableVideo = _call.value.callType == CallType.VIDEO,
            frontCamera = true
        )
        markConnected("Connected")
    }

    private fun markConnected(label: String) {
        _call.update {
            it.copy(
                phase = CallPhase.CONNECTED,
                isRemoteConnected = true,
                statusText = label
            )
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_call.value.phase == CallPhase.CONNECTED) {
                delay(1000)
                _call.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    fun declineIncomingCall() {
        val peer = _call.value.peer
        if (peer != null) {
            _history.update {
                listOf(
                    CallRecord(
                        id = "dec_${System.currentTimeMillis()}",
                        contact = peer,
                        timestampLabel = "Just now",
                        callType = _call.value.callType,
                        direction = CallDirection.MISSED
                    )
                ) + it
            }
        }
        _pendingIncomingTrigger.value = false
        _call.value = ActiveCallState(phase = CallPhase.IDLE)
    }

    fun endCall() {
        timerJob?.cancel()
        demoSubtitleJob?.cancel()
        signaling.disconnect()
        webrtc.stopMedia()
        audioRouter.release()
        runCatching { CallForegroundService.stop(ctx) }
        _call.value = ActiveCallState(phase = CallPhase.ENDED)
        viewModelScope.launch {
            delay(150)
            _call.value = ActiveCallState(phase = CallPhase.IDLE)
        }
    }

    fun toggleMute() {
        val next = !_call.value.isMuted
        webrtc.setMicEnabled(!next)
        _call.update { it.copy(isMuted = next) }
    }

    fun toggleCamera() {
        val next = !_call.value.isCameraOn
        webrtc.setCameraEnabled(next)
        _call.update { it.copy(isCameraOn = next) }
    }

    fun flipCamera() {
        webrtc.switchCamera()
        _call.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun setAudioRoute(route: AudioRoute) {
        audioRouter.setRoute(route)
        _call.update { it.copy(audioRoute = route, isSpeakerRouteMenuOpen = false) }
    }

    fun availableAudioRoutes(): List<AudioRoute> = audioRouter.availableRoutes()

    fun togglePortraitBlur() {
        _call.update { it.copy(isPortraitBlurOn = !it.isPortraitBlurOn) }
    }

    fun toggleCenterStage() {
        _call.update { it.copy(isCenterStageOn = !it.isCenterStageOn) }
    }

    fun toggleSharePlay() {
        _call.update {
            val next = !it.isSharePlayActive
            it.copy(
                isSharePlayActive = next,
                sharePlayTitle = if (next) "Synced Session · Waiting for media" else null
            )
        }
    }

    fun toggleLiveTranslation() {
        val next = !_call.value.isLiveTranslationOn
        _call.update {
            it.copy(
                isLiveTranslationOn = next,
                captions = if (next) it.captions else emptyList()
            )
        }
        demoSubtitleJob?.cancel()
        if (next && _call.value.isDemoMode) {
            demoSubtitleJob = viewModelScope.launch {
                var idx = 0
                while (_call.value.isLiveTranslationOn && _call.value.phase == CallPhase.CONNECTED) {
                    val pair = SampleData.demoTranslationPairs[idx % SampleData.demoTranslationPairs.size]
                    pushCaption(_call.value.peer?.name ?: "Caller", pair.first, pair.second)
                    idx++
                    delay(4200)
                }
            }
        }
    }

    private fun pushCaption(speaker: String, orig: String, trans: String) {
        val line = CaptionLine(System.currentTimeMillis(), speaker, orig, trans)
        _call.update { state ->
            state.copy(captions = (state.captions + line).takeLast(2))
        }
    }

    fun triggerSensitiveContentWarning() {
        _call.update { it.copy(isSensitiveContentFrozen = true) }
    }

    fun resumeFromSensitiveContentWarning() {
        _call.update { it.copy(isSensitiveContentFrozen = false) }
    }

    fun sendReaction(emoji: String) {
        spawnReaction(emoji)
        if (!_call.value.isDemoMode) {
            signaling.send(
                SignalingMessage(
                    type = "reaction",
                    roomId = _call.value.roomCode,
                    senderName = _settings.value.displayName,
                    payload = emoji
                )
            )
            webrtc.sendDataChannelEvent("REACTION:$emoji")
        }
    }

    private fun spawnReaction(emoji: String) {
        val id = System.nanoTime()
        val rx = FloatingReaction(
            id = id,
            emoji = emoji,
            horizontalFraction = Random.nextFloat().coerceIn(0.15f, 0.85f),
            createdAtMs = System.currentTimeMillis()
        )
        _call.update { it.copy(reactions = it.reactions + rx) }
        viewModelScope.launch {
            delay(2600)
            _call.update { it.copy(reactions = it.reactions.filterNot { r -> r.id == id }) }
        }
    }

    fun onScreenSharePermissionGranted(resultData: Intent) {
        val peerName = _call.value.peer?.name ?: "FaceTime Call"
        runCatching { CallForegroundService.promoteForScreenShare(ctx, peerName) }
        webrtc.startScreenShare(resultData)
        _call.update { it.copy(isScreenSharing = true) }
    }

    fun stopScreenShare() {
        webrtc.stopScreenShare()
        _call.update { it.copy(isScreenSharing = false) }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.update(transform)
    }

    fun setVideoQuality(preset: VideoQualityPreset) {
        _settings.update { it.copy(videoQuality = preset) }
    }

    fun guestContactFromRoom(roomCode: String): ContactPoster = ContactPoster(
        id = "room_$roomCode",
        name = "Room $roomCode",
        handle = "facetimeclone://join?room=$roomCode",
        initials = roomCode.take(2).ifBlank { "FT" },
        gradientStart = Color(0xFF10B981),
        gradientEnd = Color(0xFF047857),
        accentGlow = Color(0xFF6EE7B7)
    )

    private fun handleIncomingSignal(msg: SignalingMessage) {
        when (msg.type) {
            "peer_joined" -> {
                markConnected("${msg.senderName.ifBlank { "Peer" }} joined")
                webrtc.createOffer()
            }
            "offer", "answer", "ice" -> {
                webrtc.handleRemoteSignal(msg)
                if (msg.type == "answer") markConnected("Connected")
            }
            "reaction" -> msg.payload?.let { spawnReaction(it) }
            "caption" -> msg.payload?.let { pushCaption(msg.senderName, it, it) }
            "leave" -> endCall()
        }
    }

    private fun handleDataChannelEvent(text: String) {
        if (text.startsWith("REACTION:")) {
            spawnReaction(text.removePrefix("REACTION:"))
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        demoSubtitleJob?.cancel()
        signaling.disconnect()
        webrtc.release()
        audioRouter.release()
    }
}
