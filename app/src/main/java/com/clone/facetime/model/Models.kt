package com.clone.facetime.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class CallType { VIDEO, AUDIO }

enum class CallDirection { INCOMING, OUTGOING, MISSED }

enum class CallFilter(val label: String) {
    ALL("All"),
    MISSED("Missed"),
    VIDEO("Video"),
    AUDIO("Audio"),
    UNKNOWN("Unknown Callers")
}

enum class AudioRoute(val label: String) {
    SPEAKER("Speaker"),
    EARPIECE("Phone"),
    BLUETOOTH("Bluetooth"),
    WIRED("USB-C Audio")
}

enum class VideoQualityPreset(val label: String, val width: Int, val height: Int, val fps: Int) {
    ADAPTIVE_720("720p30 (Battery)", 1280, 720, 30),
    HD_1080_60("1080p60 (S26 Ultra Smooth)", 1920, 1080, 60),
    HIGH_1440("1440p30 (QHD+ Crisp)", 2560, 1440, 30)
}

enum class CallPhase {
    IDLE,
    RINGING_OUTGOING,
    RINGING_INCOMING,
    WAITING_ROOM,
    CONNECTED,
    ENDED
}

data class ContactPoster(
    val id: String,
    val name: String,
    val handle: String,
    val initials: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentGlow: Color,
    val isUnknown: Boolean = false,
    val isOnline: Boolean = true,
    val hasVideoMessage: Boolean = false,
    val videoMessageDurationSec: Int = 0
)

data class CallRecord(
    val id: String,
    val contact: ContactPoster,
    val timestampLabel: String,
    val callType: CallType,
    val direction: CallDirection,
    val isGroup: Boolean = false,
    val participantCount: Int = 2,
    val linkRoomCode: String? = null
)

data class FloatingReaction(
    val id: Long,
    val emoji: String,
    val horizontalFraction: Float,
    val createdAtMs: Long
)

data class CaptionLine(
    val id: Long,
    val speaker: String,
    val originalText: String,
    val translatedText: String
)

data class ActiveCallState(
    val phase: CallPhase = CallPhase.IDLE,
    val peer: ContactPoster? = null,
    val callType: CallType = CallType.VIDEO,
    val roomCode: String = "",
    val elapsedSeconds: Long = 0L,
    val isMuted: Boolean = false,
    val isCameraOn: Boolean = true,
    val isFrontCamera: Boolean = true,
    val isPortraitBlurOn: Boolean = false,
    val isCenterStageOn: Boolean = true,
    val isScreenSharing: Boolean = false,
    val isSharePlayActive: Boolean = false,
    val isLiveTranslationOn: Boolean = false,
    val isSensitiveContentFrozen: Boolean = false,
    val isSpeakerRouteMenuOpen: Boolean = false,
    val audioRoute: AudioRoute = AudioRoute.SPEAKER,
    val statusText: String = "Connecting…",
    val isRemoteConnected: Boolean = false,
    val isDemoMode: Boolean = true,
    val sharePlayTitle: String? = null,
    val reactions: List<FloatingReaction> = emptyList(),
    val captions: List<CaptionLine> = emptyList()
)

data class AppSettings(
    val displayName: String = "Galaxy S26 Ultra",
    val signalingServerUrl: String = "ws://10.0.2.2:8080",
    val demoLoopbackMode: Boolean = true,
    val silenceUnknownCallers: Boolean = false,
    val sensitiveContentWarning: Boolean = true,
    val voiceIsolationUiEnabled: Boolean = true,
    val videoQuality: VideoQualityPreset = VideoQualityPreset.HD_1080_60,
    val translationTargetLang: String = "English"
)

@Serializable
data class SignalingMessage(
    val type: String, // join, peer_joined, offer, answer, ice, reaction, caption, leave, error
    val roomId: String = "",
    val senderName: String = "",
    val sdp: String? = null,
    val sdpType: String? = null,
    val candidate: String? = null,
    val sdpMid: String? = null,
    val sdpMLineIndex: Int? = null,
    val payload: String? = null
)

sealed interface AppRoute {
    data object Home : AppRoute
    data object NewCall : AppRoute
    data object IncomingCall : AppRoute
    data object ActiveCall : AppRoute
    data class LinkJoin(val rawLink: String) : AppRoute
}
