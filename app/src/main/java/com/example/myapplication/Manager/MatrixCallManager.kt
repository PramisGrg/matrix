package com.example.myapplication.Manager

import android.content.Context
import android.util.Log
import org.matrix.rustcomponents.sdk.Room
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.webrtc.*
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

enum class CallState {
    IDLE,
    CALLING,
    CONNECTED,
    RINGING,
    ENDED,
    ERROR
}

data class CallInfo(
    val roomId: String,
    val callId: String,
    val isVideoCall: Boolean,
    val state: CallState = CallState.IDLE
)

class CallManager(private val context: Context) {

    private var peerConnectionFactory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var localVideoTrack: VideoTrack? = null
    private var localAudioTrack: AudioTrack? = null
    private var currentRoom: Room? = null

    private val _callState = MutableStateFlow<CallInfo?>(null)
    val callState: StateFlow<CallInfo?> = _callState

    init {
        initializePeerConnectionFactory()
    }

    private fun initializePeerConnectionFactory() {
        val initOptions = PeerConnectionFactory.InitializationOptions.builder(context)
            .setEnableInternalTracer(true)
            .createInitializationOptions()

        PeerConnectionFactory.initialize(initOptions)

        val options = PeerConnectionFactory.Options()
        peerConnectionFactory = PeerConnectionFactory.builder()
            .setOptions(options)
            .createPeerConnectionFactory()
    }

    suspend fun startAudioCall(room: Room) {
        startCall(room, isVideo = false)
    }

    suspend fun startVideoCall(room: Room) {
        startCall(room, isVideo = true)
    }

    private suspend fun startCall(room: Room, isVideo: Boolean) {
        try {
            val callId = UUID.randomUUID().toString()
            currentRoom = room

            _callState.value = CallInfo(
                roomId = room.id(),
                callId = callId,
                isVideoCall = isVideo,
                state = CallState.CALLING
            )

            createPeerConnection()
            addAudioTrack()

            if (isVideo) {
                addVideoTrack()
            }

            val offer = createOffer()
            sendCallInvite(room, callId, offer, isVideo)

            Log.d("CallManager", "Call initiated: $callId")

        } catch (e: Exception) {
            Log.e("CallManager", "Failed to start call", e)
            _callState.value = _callState.value?.copy(state = CallState.ERROR)
        }
    }

    private fun createPeerConnection() {
        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
        )

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }

        val observer = object : PeerConnection.Observer {

            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate?.let { sendIceCandidate(it) }
            }

            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {
                Log.d("CallManager", "ICE candidates removed: ${candidates?.size}")
            }

            override fun onIceConnectionReceivingChange(receiving: Boolean) {
                Log.d("CallManager", "ICE receiving: $receiving")
            }

            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                Log.d("CallManager", "ICE Connection State: $state")
                when (state) {
                    PeerConnection.IceConnectionState.CONNECTED -> {
                        _callState.value = _callState.value?.copy(state = CallState.CONNECTED)
                    }
                    PeerConnection.IceConnectionState.DISCONNECTED,
                    PeerConnection.IceConnectionState.FAILED -> {
                        _callState.value = _callState.value?.copy(state = CallState.ERROR)
                    }
                    else -> {}
                }
            }

            override fun onAddStream(stream: MediaStream?) {
                Log.d("CallManager", "Remote stream added")
            }

            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(channel: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
        }

        peerConnection = peerConnectionFactory?.createPeerConnection(rtcConfig, observer)
    }

    private fun addAudioTrack() {
        val audioSource = peerConnectionFactory?.createAudioSource(MediaConstraints())
        localAudioTrack = peerConnectionFactory?.createAudioTrack("audio1", audioSource)
        peerConnection?.addTrack(localAudioTrack, listOf("stream1"))
    }

    private fun addVideoTrack() {
        val videoCapturer = createVideoCapturer()
        val videoSource = peerConnectionFactory?.createVideoSource(videoCapturer?.isScreencast ?: false)

        videoCapturer?.initialize(
            SurfaceTextureHelper.create("CaptureThread", EglBase.create().eglBaseContext),
            context,
            videoSource?.capturerObserver
        )

        videoCapturer?.startCapture(1280, 720, 30)

        localVideoTrack = peerConnectionFactory?.createVideoTrack("video1", videoSource)
        peerConnection?.addTrack(localVideoTrack, listOf("stream1"))
    }

    private fun createVideoCapturer(): CameraVideoCapturer? {
        val enumerator = Camera2Enumerator(context)

        for (deviceName in enumerator.deviceNames) {
            if (enumerator.isFrontFacing(deviceName)) {
                return enumerator.createCapturer(deviceName, null)
            }
        }

        for (deviceName in enumerator.deviceNames) {
            return enumerator.createCapturer(deviceName, null)
        }

        return null
    }

    private suspend fun createOffer(): SessionDescription {
        return suspendCoroutine { continuation ->
            val constraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo",
                    if (_callState.value?.isVideoCall == true) "true" else "false"))
            }

            peerConnection?.createOffer(object : SdpObserver {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    sdp?.let {
                        peerConnection?.setLocalDescription(object : SdpObserver {
                            override fun onSetSuccess() {
                                continuation.resume(it)
                            }
                            override fun onSetFailure(error: String?) {
                                continuation.resumeWithException(Exception(error))
                            }
                            override fun onCreateSuccess(p0: SessionDescription?) {}
                            override fun onCreateFailure(p0: String?) {}
                        }, it)
                    }
                }

                override fun onCreateFailure(error: String?) {
                    continuation.resumeWithException(Exception(error))
                }

                override fun onSetSuccess() {}
                override fun onSetFailure(error: String?) {}
            }, constraints)
        }
    }

    private suspend fun sendCallInvite(
        room: Room,
        callId: String,
        offer: SessionDescription,
        isVideo: Boolean
    ) {
        val content = JSONObject().apply {
            put("call_id", callId)
            put("version", 1)
            put("lifetime", 60000)
            put("offer", JSONObject().apply {
                put("type", offer.type.canonicalForm())
                put("sdp", offer.description)
            })
        }

        room.sendRaw("m.call.invite", content.toString())
    }

    private fun sendIceCandidate(candidate: IceCandidate) {
        GlobalScope.launch {
            currentRoom?.let { room ->
                _callState.value?.callId?.let { callId ->
                    val content = JSONObject().apply {
                        put("call_id", callId)
                        put("version", 1)
                        put("candidates", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("sdpMid", candidate.sdpMid)
                                put("sdpMLineIndex", candidate.sdpMLineIndex)
                                put("candidate", candidate.sdp)
                            })
                        })
                    }

                    room.sendRaw("m.call.candidates", content.toString())
                }
            }
        }
    }

    suspend fun answerCall(room: Room, callId: String, offer: String) {
        try {
            currentRoom = room
            _callState.value = CallInfo(
                roomId = room.id(),
                callId = callId,
                isVideoCall = _callState.value?.isVideoCall ?: false,
                state = CallState.CONNECTED
            )

            createPeerConnection()
            addAudioTrack()

            if (_callState.value?.isVideoCall == true) {
                addVideoTrack()
            }

            val remoteDescription = SessionDescription(
                SessionDescription.Type.OFFER,
                offer
            )

            suspendCoroutine<Unit> { continuation ->
                peerConnection?.setRemoteDescription(object : SdpObserver {
                    override fun onSetSuccess() {
                        continuation.resume(Unit)
                    }

                    override fun onSetFailure(error: String?) {
                        Log.e("CallManager", "Failed to set remote description: $error")
                        continuation.resumeWithException(Exception(error))
                    }

                    override fun onCreateSuccess(p0: SessionDescription?) {}
                    override fun onCreateFailure(p0: String?) {}
                }, remoteDescription)
            }

            val answer = createAnswer()
            sendCallAnswer(room, callId, answer)

        } catch (e: Exception) {
            Log.e("CallManager", "Failed to answer call", e)
            _callState.value = _callState.value?.copy(state = CallState.ERROR)
        }
    }

    private suspend fun createAnswer(): SessionDescription {
        return suspendCoroutine { continuation ->
            peerConnection?.createAnswer(object : SdpObserver {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    sdp?.let {
                        peerConnection?.setLocalDescription(object : SdpObserver {
                            override fun onSetSuccess() {
                                continuation.resume(it)
                            }

                            override fun onSetFailure(error: String?) {
                                continuation.resumeWithException(Exception(error))
                            }

                            override fun onCreateSuccess(p0: SessionDescription?) {}
                            override fun onCreateFailure(p0: String?) {}
                        }, it)
                    }
                }

                override fun onCreateFailure(error: String?) {
                    continuation.resumeWithException(Exception(error))
                }

                override fun onSetSuccess() {}
                override fun onSetFailure(error: String?) {}
            }, MediaConstraints())
        }
    }

    private suspend fun sendCallAnswer(room: Room, callId: String, answer: SessionDescription) {
        val content = JSONObject().apply {
            put("call_id", callId)
            put("version", 1)
            put("answer", JSONObject().apply {
                put("type", answer.type.canonicalForm())
                put("sdp", answer.description)
            })
        }

        room.sendRaw("m.call.answer", content.toString())
    }

    fun endCall() {
        peerConnection?.close()
        peerConnection = null

        localAudioTrack?.dispose()
        localVideoTrack?.dispose()
        localAudioTrack = null
        localVideoTrack = null

        _callState.value = _callState.value?.copy(state = CallState.ENDED)

        Log.d("CallManager", "Call ended")
    }

    fun toggleMute(): Boolean {
        val enabled = localAudioTrack?.enabled() ?: return false
        localAudioTrack?.setEnabled(!enabled)
        return !enabled
    }

    fun toggleVideo(): Boolean {
        val enabled = localVideoTrack?.enabled() ?: return false
        localVideoTrack?.setEnabled(!enabled)
        return !enabled
    }

    fun cleanup() {
        endCall()
        peerConnectionFactory?.dispose()
        peerConnectionFactory = null
    }
}