package com.clone.facetime.core.webrtc

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.util.Log
import com.clone.facetime.model.SignalingMessage
import com.clone.facetime.model.VideoQualityPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoCapturer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.audio.JavaAudioDeviceModule
import java.nio.ByteBuffer

class WebRtcEngine(
    private val context: Context,
    private val onLocalSignal: (SignalingMessage) -> Unit,
    private val onDataChannelText: (String) -> Unit
) {
    val eglBase: EglBase = EglBase.create()

    private var factory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var cameraCapturer: CameraVideoCapturer? = null
    private var screenCapturer: VideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null
    private var videoSource: VideoSource? = null
    private var audioSource: AudioSource? = null
    private var dataChannel: DataChannel? = null

    private val _localVideoTrack = MutableStateFlow<VideoTrack?>(null)
    val localVideoTrack: StateFlow<VideoTrack?> = _localVideoTrack

    private val _remoteVideoTrack = MutableStateFlow<VideoTrack?>(null)
    val remoteVideoTrack: StateFlow<VideoTrack?> = _remoteVideoTrack

    private var localAudioTrack: AudioTrack? = null
    private var currentRoomId: String = ""
    private var currentSender: String = ""
    private var activeQuality: VideoQualityPreset = VideoQualityPreset.HD_1080_60
    private var isFrontActive: Boolean = true
    private var isStarted: Boolean = false

    fun initialize() {
        if (factory != null) return
        val initOptions = PeerConnectionFactory.InitializationOptions.builder(context)
            .setEnableInternalTracer(false)
            .createInitializationOptions()
        PeerConnectionFactory.initialize(initOptions)

        val audioModule = JavaAudioDeviceModule.builder(context)
            .setUseHardwareAcousticEchoCanceler(true)
            .setUseHardwareNoiseSuppressor(true)
            .createAudioDeviceModule()

        // Hardware H.264/VP8 encoding accelerates smoothly on Snapdragon 8 Elite Gen 5
        val encoderFactory = DefaultVideoEncoderFactory(
            eglBase.eglBaseContext,
            true,
            true
        )
        val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)

        factory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(audioModule)
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()

        audioModule.release()
    }

    fun startLocalMedia(
        quality: VideoQualityPreset = VideoQualityPreset.HD_1080_60,
        enableVideo: Boolean = true,
        frontCamera: Boolean = true
    ) {
        initialize()
        activeQuality = quality
        isFrontActive = frontCamera
        val pcf = factory ?: return

        if (localAudioTrack == null) {
            val audioConstraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googHighpassFilter", "true"))
            }
            audioSource = pcf.createAudioSource(audioConstraints)
            localAudioTrack = pcf.createAudioTrack("FT_AUDIO_0", audioSource)
            localAudioTrack?.setEnabled(true)
        }

        if (enableVideo && cameraCapturer == null) {
            cameraCapturer = createCameraCapturer(frontCamera)
            surfaceTextureHelper = SurfaceTextureHelper.create("FaceTimeCamThread", eglBase.eglBaseContext)
            videoSource = pcf.createVideoSource(cameraCapturer?.isScreencast ?: false)
            cameraCapturer?.initialize(surfaceTextureHelper, context, videoSource?.capturerObserver)
            runCatching {
                cameraCapturer?.startCapture(quality.width, quality.height, quality.fps)
            }.onFailure {
                // Fallback gracefully to 1280x720@30 if sensor rejects 1080p60/1440p
                cameraCapturer?.startCapture(1280, 720, 30)
            }
            val track = pcf.createVideoTrack("FT_VIDEO_0", videoSource)
            track.setEnabled(true)
            _localVideoTrack.value = track
        }
        isStarted = true
    }

    private fun createCameraCapturer(preferFront: Boolean): CameraVideoCapturer? {
        val enumerator = Camera2Enumerator(context)
        val devices = enumerator.deviceNames
        val chosen = devices.firstOrNull {
            if (preferFront) enumerator.isFrontFacing(it) else enumerator.isBackFacing(it)
        } ?: devices.firstOrNull()
        return chosen?.let { enumerator.createCapturer(it, null) }
    }

    fun switchCamera() {
        cameraCapturer?.switchCamera(object : CameraVideoCapturer.CameraSwitchHandler {
            override fun onCameraSwitchDone(isFrontCamera: Boolean) {
                isFrontActive = isFrontCamera
            }

            override fun onCameraSwitchError(errorDescription: String?) {
                Log.w(TAG, "Camera switch error: $errorDescription")
            }
        })
    }

    fun setMicEnabled(enabled: Boolean) {
        localAudioTrack?.setEnabled(enabled)
    }

    fun setCameraEnabled(enabled: Boolean) {
        _localVideoTrack.value?.setEnabled(enabled)
    }

    fun startScreenShare(permissionResultData: Intent) {
        val pcf = factory ?: return
        runCatching { cameraCapturer?.stopCapture() }
        screenCapturer = ScreenCapturerAndroid(
            permissionResultData,
            object : MediaProjection.Callback() {
                override fun onStop() {
                    stopScreenShare()
                }
            }
        )
        val helper = surfaceTextureHelper
            ?: SurfaceTextureHelper.create("FaceTimeScreenThread", eglBase.eglBaseContext).also {
                surfaceTextureHelper = it
            }
        val vs = videoSource ?: pcf.createVideoSource(true).also { videoSource = it }
        screenCapturer?.initialize(helper, context, vs.capturerObserver)
        // Conservative 720p@15fps baseline recommended for cellular stability
        screenCapturer?.startCapture(720, 1280, 15)
    }

    fun stopScreenShare() {
        runCatching {
            screenCapturer?.stopCapture()
            screenCapturer?.dispose()
        }
        screenCapturer = null
        runCatching {
            cameraCapturer?.startCapture(activeQuality.width, activeQuality.height, activeQuality.fps)
        }
    }

    fun createPeerConnection(roomId: String, senderName: String) {
        currentRoomId = roomId
        currentSender = senderName
        val pcf = factory ?: return
        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
        )
        val config = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }

        peerConnection = pcf.createPeerConnection(config, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {}
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {}
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onRenegotiationNeeded() {}

            override fun onIceCandidate(candidate: IceCandidate) {
                onLocalSignal(
                    SignalingMessage(
                        type = "ice",
                        roomId = currentRoomId,
                        senderName = currentSender,
                        candidate = candidate.sdp,
                        sdpMid = candidate.sdpMid,
                        sdpMLineIndex = candidate.sdpMLineIndex
                    )
                )
            }

            override fun onAddTrack(receiver: RtpReceiver, streams: Array<out MediaStream>) {
                val track = receiver.track()
                if (track is VideoTrack) {
                    _remoteVideoTrack.value = track
                }
            }

            override fun onDataChannel(dc: DataChannel) {
                attachDataChannelObserver(dc)
            }
        })

        localAudioTrack?.let { peerConnection?.addTrack(it, listOf("FT_STREAM")) }
        _localVideoTrack.value?.let { peerConnection?.addTrack(it, listOf("FT_STREAM")) }

        val init = DataChannel.Init()
        peerConnection?.createDataChannel("facetime_events", init)?.let {
            dataChannel = it
            attachDataChannelObserver(it)
        }
    }

    private fun attachDataChannelObserver(dc: DataChannel) {
        dc.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(previousAmount: Long) {}
            override fun onStateChange() {}
            override fun onMessage(buffer: DataChannel.Buffer) {
                val bytes = ByteArray(buffer.data.remaining())
                buffer.data.get(bytes)
                onDataChannelText(String(bytes, Charsets.UTF_8))
            }
        })
    }

    fun sendDataChannelEvent(jsonText: String) {
        val buf = ByteBuffer.wrap(jsonText.toByteArray(Charsets.UTF_8))
        dataChannel?.send(DataChannel.Buffer(buf, false))
    }

    fun createOffer() {
        val pc = peerConnection ?: return
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
        }
        pc.createOffer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(desc: SessionDescription) {
                pc.setLocalDescription(SimpleSdpObserver(), desc)
                onLocalSignal(
                    SignalingMessage(
                        type = "offer",
                        roomId = currentRoomId,
                        senderName = currentSender,
                        sdp = desc.description,
                        sdpType = desc.type.canonicalForm()
                    )
                )
            }
        }, constraints)
    }

    fun handleRemoteSignal(msg: SignalingMessage) {
        val pc = peerConnection ?: return
        when (msg.type) {
            "offer" -> {
                val desc = SessionDescription(SessionDescription.Type.OFFER, msg.sdp.orEmpty())
                pc.setRemoteDescription(SimpleSdpObserver(), desc)
                pc.createAnswer(object : SimpleSdpObserver() {
                    override fun onCreateSuccess(answer: SessionDescription) {
                        pc.setLocalDescription(SimpleSdpObserver(), answer)
                        onLocalSignal(
                            SignalingMessage(
                                type = "answer",
                                roomId = currentRoomId,
                                senderName = currentSender,
                                sdp = answer.description,
                                sdpType = answer.type.canonicalForm()
                            )
                        )
                    }
                }, MediaConstraints())
            }
            "answer" -> {
                val desc = SessionDescription(SessionDescription.Type.ANSWER, msg.sdp.orEmpty())
                pc.setRemoteDescription(SimpleSdpObserver(), desc)
            }
            "ice" -> {
                val candidate = IceCandidate(
                    msg.sdpMid.orEmpty(),
                    msg.sdpMLineIndex ?: 0,
                    msg.candidate.orEmpty()
                )
                pc.addIceCandidate(candidate)
            }
        }
    }

    fun stopMedia() {
        runCatching {
            screenCapturer?.stopCapture()
            screenCapturer?.dispose()
        }
        screenCapturer = null
        runCatching {
            cameraCapturer?.stopCapture()
            cameraCapturer?.dispose()
        }
        cameraCapturer = null
        runCatching { dataChannel?.dispose() }
        dataChannel = null
        runCatching { peerConnection?.close() }
        peerConnection = null
        _localVideoTrack.value = null
        _remoteVideoTrack.value = null
        runCatching { surfaceTextureHelper?.dispose() }
        surfaceTextureHelper = null
        runCatching { videoSource?.dispose() }
        videoSource = null
        runCatching { audioSource?.dispose() }
        audioSource = null
        localAudioTrack = null
        isStarted = false
    }

    fun release() {
        stopMedia()
        runCatching { factory?.dispose() }
        factory = null
        runCatching { eglBase.release() }
    }

    private open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(p0: SessionDescription) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(p0: String?) {}
        override fun onSetFailure(p0: String?) {}
    }

    companion object {
        private const val TAG = "WebRtcEngine"
    }
}
