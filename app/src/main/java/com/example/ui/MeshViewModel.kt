package com.example.ui

import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.BatteryDuty
import com.example.model.LogCategory
import com.example.model.LogFilter
import com.example.model.MeshMessage
import com.example.model.MeshUiState
import com.example.model.ProtocolLog
import com.example.offgrid.mesh.CallState
import com.example.offgrid.mesh.Deduplicator
import com.example.offgrid.mesh.DeliveryState
import com.example.offgrid.mesh.MeshFrame
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MeshViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MeshUiState())
    val uiState: StateFlow<MeshUiState> = _uiState.asStateFlow()

    private val deduplicator = Deduplicator()
    private var logIdCounter = 0L
    private var callTimerJob: Job? = null
    private var callTransitionJob: Job? = null
    private var reconnectJob: Job? = null

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("ar", "IQ"))

    init {
        val bootLogs = listOf(
            ProtocolLog(
                id = ++logIdCounter,
                timestamp = currentTime(),
                tag = "DEDUP",
                message = "Replay protection active (24h window, TTL>0 check).",
                category = LogCategory.SYSTEM,
            ),
            ProtocolLog(
                id = ++logIdCounter,
                timestamp = currentTime(),
                tag = "RADIO",
                message = "Discovery plane listening (BLE + Wi-Fi Direct simulation).",
                category = LogCategory.RADIO,
            ),
            ProtocolLog(
                id = ++logIdCounter,
                timestamp = currentTime(),
                tag = "BOOT",
                message = "Ed25519/X25519 local identity initialized (${_uiState.value.localKeyHash}).",
                category = LogCategory.SYSTEM,
            ),
        )
        _uiState.update { it.copy(logs = bootLogs) }
    }

    fun selectPeer(peerId: String) {
        _uiState.update { it.copy(selectedPeerId = peerId) }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun setLogFilter(filter: LogFilter) {
        _uiState.update { it.copy(logFilter = filter) }
    }

    fun consumeStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    fun clearLogs() {
        _uiState.update {
            it.copy(
                logs = listOf(
                    ProtocolLog(
                        id = ++logIdCounter,
                        timestamp = currentTime(),
                        tag = "SYSTEM",
                        message = "Protocol log buffer cleared by operator.",
                        category = LogCategory.SYSTEM,
                    ),
                ),
            )
        }
    }

    fun sendMessage() {
        val snapshot = _uiState.value
        val text = snapshot.inputText.trim()
        if (text.isEmpty()) return

        val targetPeer = snapshot.selectedPeer
        val suffix = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val msgId = "msg-${System.currentTimeMillis().toString(36)}-$suffix"
        val nowMs = System.currentTimeMillis()

        val frame = buildMeshFrame(
            msgId = msgId,
            senderKeyHash = snapshot.localKeyHash,
            recipientKeyHash = targetPeer.fingerprint,
            ttl = 5,
            createdAtMs = nowMs,
            type = "TEXT",
            payload = text,
        )

        if (!deduplicator.shouldAccept(frame, nowMs)) {
            _uiState.update { it.copy(dedupDroppedCount = it.dedupDroppedCount + 1) }
            pushLog("DEDUP_DROP", "$msgId rejected (duplicate/expired)", LogCategory.MESSAGE)
            return
        }

        val newMsg = MeshMessage(
            msgId = msgId,
            senderId = snapshot.localId,
            recipientId = targetPeer.id,
            recipientName = targetPeer.shortName,
            ttl = frame.ttl,
            body = text,
            timestamp = currentTime(),
            state = DeliveryState.QUEUED_LOCAL,
            relayedBy = listOf(snapshot.localId),
            frame = frame,
        )

        _uiState.update { state ->
            state.copy(
                inputText = "",
                messages = listOf(newMsg) + state.messages,
                dedupTrackedCount = deduplicator.trackedCount,
            )
        }
        pushLog(
            "QUEUE",
            "$msgId [TEXT] ${frame.senderKeyHash}->${frame.recipientKeyHash} (TTL=${frame.ttl})",
            LogCategory.MESSAGE,
        )
        scheduleRelayAndDelivery(msgId, targetPeer.id)
    }

    fun simulateDuplicateFrame(msgId: String) {
        val msg = _uiState.value.messages.find { it.msgId == msgId } ?: return
        val accepted = deduplicator.shouldAccept(msg.frame)
        if (!accepted) {
            _uiState.update {
                it.copy(
                    dedupDroppedCount = it.dedupDroppedCount + 1,
                    dedupTrackedCount = deduplicator.trackedCount,
                    statusNotice = "رفض مانع التكرار الإطار المكرر ($msgId)",
                )
            }
            pushLog(
                "DEDUP_DROP",
                "$msgId [${msg.frame.type}] dropped by Deduplicator (already seen)",
                LogCategory.MESSAGE,
            )
        }
    }

    fun retryMessage(msgId: String) {
        val msg = _uiState.value.messages.find { it.msgId == msgId } ?: return
        if (msg.state != DeliveryState.QUEUED_LOCAL) return
        if (msg.frame.ttl <= 0) {
            _uiState.update { state ->
                state.copy(
                    messages = state.messages.map {
                        if (it.msgId == msgId) it.copy(state = DeliveryState.EXPIRED) else it
                    },
                )
            }
            pushLog("EXPIRED", "$msgId dropped (TTL=0)", LogCategory.MESSAGE)
            return
        }
        pushLog("RETRY", "$msgId re-entered Store-and-Forward queue", LogCategory.MESSAGE)
        scheduleRelayAndDelivery(msgId, msg.recipientId)
    }

    private fun scheduleRelayAndDelivery(msgId: String, recipientId: String) {
        viewModelScope.launch {
            delay(650L)
            val relayNode = if (recipientId == "peer-b") "peer-a" else "peer-b"
            _uiState.update { state ->
                val updated = state.messages.map { m ->
                    if (m.msgId == msgId && m.state == DeliveryState.QUEUED_LOCAL) {
                        val nextTtl = (m.ttl - 1).coerceAtLeast(1)
                        val nextRoute = if (m.relayedBy.contains(relayNode)) {
                            m.relayedBy
                        } else {
                            m.relayedBy + relayNode
                        }
                        m.copy(
                            state = DeliveryState.RELAYING,
                            ttl = nextTtl,
                            relayedBy = nextRoute,
                            frame = m.frame.copy(ttl = nextTtl),
                        )
                    } else {
                        m
                    }
                }
                state.copy(messages = updated, activeRelayPeerId = recipientId)
            }
            pushLog("RELAY", "$msgId via $relayNode (Store-and-Forward)", LogCategory.MESSAGE)

            delay(850L)
            val livePeer = _uiState.value.peers.find { it.id == recipientId }
            val isDelivered = livePeer?.online == true

            if (isDelivered && livePeer != null) {
                val ackId = "ack-${msgId.removePrefix("msg-")}"
                val ackFrame = buildMeshFrame(
                    msgId = ackId,
                    senderKeyHash = livePeer.fingerprint,
                    recipientKeyHash = _uiState.value.localKeyHash,
                    ttl = 4,
                    createdAtMs = System.currentTimeMillis(),
                    type = "ACK",
                    payload = "ACK:$msgId",
                )
                deduplicator.shouldAccept(ackFrame)
            }

            _uiState.update { state ->
                val updated = state.messages.map { m ->
                    if (m.msgId == msgId) {
                        if (isDelivered) {
                            val nextTtl = (m.ttl - 1).coerceAtLeast(1)
                            val finalRoute = if (m.relayedBy.contains(recipientId)) {
                                m.relayedBy
                            } else {
                                m.relayedBy + recipientId
                            }
                            m.copy(
                                state = DeliveryState.DELIVERED_ACK,
                                ttl = nextTtl,
                                relayedBy = finalRoute,
                                frame = m.frame.copy(ttl = nextTtl),
                            )
                        } else {
                            m.copy(state = DeliveryState.QUEUED_LOCAL)
                        }
                    } else {
                        m
                    }
                }
                state.copy(
                    messages = updated,
                    activeRelayPeerId = if (state.activeRelayPeerId == recipientId) null else state.activeRelayPeerId,
                    dedupTrackedCount = deduplicator.trackedCount,
                )
            }

            if (isDelivered && livePeer != null) {
                pushLog("ACK", "$msgId [ACK] delivered to ${livePeer.fingerprint}", LogCategory.MESSAGE)
            } else {
                pushLog(
                    "HOLD",
                    "$msgId in Store-and-Forward buffer (peer offline)",
                    LogCategory.MESSAGE,
                )
            }
        }
    }

    fun togglePeerOnline(peerId: String) {
        var nowOnline = false
        var peerName = peerId
        _uiState.update { state ->
            val updatedPeers = state.peers.map { p ->
                if (p.id == peerId) {
                    nowOnline = !p.online
                    peerName = p.shortName
                    p.copy(online = nowOnline)
                } else {
                    p
                }
            }
            state.copy(peers = updatedPeers)
        }

        val statusLabel = if (nowOnline) "ONLINE" else "OFFLINE"
        pushLog("PEER", "$peerId ($peerName) [CONTROL] -> $statusLabel", LogCategory.RADIO)

        val current = _uiState.value
        if (current.activeCallPeerId == peerId) {
            when {
                !nowOnline && (current.callState == CallState.ACTIVE ||
                    current.callState == CallState.DIALING ||
                    current.callState == CallState.CONNECTING_DIRECT) -> {
                    enterReconnectingState(peerId)
                }
                nowOnline && current.callState == CallState.RECONNECTING -> {
                    reconnectJob?.cancel()
                    reconnectJob = null
                    _uiState.update { it.copy(callState = CallState.ACTIVE) }
                    pushLog("MEDIA_UP", "Direct UDP link restored with $peerId.", LogCategory.CALL)
                    startCallTimer()
                }
            }
        }

        if (nowOnline) {
            val held = _uiState.value.messages.filter {
                it.recipientId == peerId && it.state == DeliveryState.QUEUED_LOCAL
            }
            if (held.isNotEmpty()) {
                pushLog(
                    "FLUSH",
                    "Forwarding ${held.size} buffered msg(s) to $peerId",
                    LogCategory.MESSAGE,
                )
                held.forEach { msg ->
                    scheduleRelayAndDelivery(msg.msgId, peerId)
                }
            }
        }
    }

    private fun enterReconnectingState(peerId: String) {
        callTimerJob?.cancel()
        callTransitionJob?.cancel()
        reconnectJob?.cancel()

        _uiState.update { it.copy(callState = CallState.RECONNECTING) }
        pushLog("RECONNECT", "Link interrupted for $peerId; retrying direct UDP (3s)…", LogCategory.CALL)

        reconnectJob = viewModelScope.launch {
            delay(3000L)
            val stillOffline = _uiState.value.peers.find { it.id == peerId }?.online != true
            if (stillOffline && _uiState.value.callState == CallState.RECONNECTING) {
                pushLog("CALL_DROP", "Reconnect timeout: $peerId still offline.", LogCategory.CALL)
                endCall()
            }
        }
    }

    fun startCall() {
        val state = _uiState.value
        if (state.callState != CallState.IDLE) return
        val peer = state.selectedPeer

        if (!peer.online) {
            pushLog("CALL_FAIL", "${peer.name} is offline.", LogCategory.CALL)
            _uiState.update { it.copy(statusNotice = "تعذّر الاتصال: ${peer.name} غير متاح حالياً") }
            return
        }

        callTransitionJob?.cancel()
        callTimerJob?.cancel()
        reconnectJob?.cancel()

        val sigId = "sig-${System.currentTimeMillis().toString(36)}"
        val signalFrame = buildMeshFrame(
            msgId = sigId,
            senderKeyHash = state.localKeyHash,
            recipientKeyHash = peer.fingerprint,
            ttl = 2,
            createdAtMs = System.currentTimeMillis(),
            type = "CALL_SIGNAL",
            payload = "INVITE:${peer.id}",
        )
        deduplicator.shouldAccept(signalFrame)

        _uiState.update {
            it.copy(
                callState = CallState.DIALING,
                activeCallPeerId = peer.id,
                callSeconds = 0,
                muted = false,
                batteryDuty = BatteryDuty.LOW,
                dedupTrackedCount = deduplicator.trackedCount,
            )
        }
        pushLog("SIGNALING", "$sigId [CALL_SIGNAL] -> ${peer.name}", LogCategory.CALL)

        callTransitionJob = viewModelScope.launch {
            delay(650L)
            val onlineForDirect = _uiState.value.peers.find { it.id == peer.id }?.online == true
            if (!onlineForDirect) {
                pushLog("CALL_FAIL", "${peer.name} dropped during signaling.", LogCategory.CALL)
                resetCallState()
                return@launch
            }

            _uiState.update { it.copy(callState = CallState.CONNECTING_DIRECT) }
            pushLog("DIRECT_UDP", "Negotiating direct peer socket to ${peer.fingerprint}", LogCategory.CALL)

            delay(700L)
            val stillOnline = _uiState.value.peers.find { it.id == peer.id }?.online == true
            if (!stillOnline) {
                enterReconnectingState(peer.id)
                return@launch
            }

            _uiState.update { it.copy(callState = CallState.ACTIVE) }
            pushLog("MEDIA_UP", "Opus 16kbps direct link established.", LogCategory.CALL)
            startCallTimer()
        }
    }

    private fun startCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(callSeconds = it.callSeconds + 1) }
            }
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.muted
        _uiState.update { it.copy(muted = nextMuted) }
        val tag = if (nextMuted) "AUDIO_MUTE" else "AUDIO_LIVE"
        pushLog(tag, if (nextMuted) "Microphone muted." else "Microphone unmuted.", LogCategory.CALL)
    }

    fun endCall() {
        val seconds = _uiState.value.callSeconds
        callTransitionJob?.cancel()
        callTimerJob?.cancel()
        reconnectJob?.cancel()
        callTransitionJob = null
        callTimerJob = null
        reconnectJob = null

        _uiState.update { it.copy(callState = CallState.ENDED) }
        pushLog("CALL_ENDED", "(${seconds}s). Ephemeral keys wiped.", LogCategory.CALL)

        callTransitionJob = viewModelScope.launch {
            delay(700L)
            resetCallState()
        }
    }

    private fun resetCallState() {
        _uiState.update {
            it.copy(
                callState = CallState.IDLE,
                activeCallPeerId = null,
                callSeconds = 0,
                muted = false,
                batteryDuty = BatteryDuty.HIGH,
            )
        }
    }

    private fun buildMeshFrame(
        msgId: String,
        senderKeyHash: String,
        recipientKeyHash: String,
        ttl: Int,
        createdAtMs: Long,
        type: String,
        payload: String,
    ): MeshFrame {
        val ciphertext = Base64.encodeToString(
            "e2ee:$payload".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP,
        )
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$msgId|$senderKeyHash|$recipientKeyHash|$ciphertext".toByteArray(Charsets.UTF_8))
        val signature = Base64.encodeToString(digest.copyOf(16), Base64.NO_WRAP)
        return MeshFrame(
            msgId = msgId,
            senderKeyHash = senderKeyHash,
            recipientKeyHash = recipientKeyHash,
            ttl = ttl,
            createdAtMs = createdAtMs,
            type = type,
            ciphertextBase64 = ciphertext,
            signatureBase64 = signature,
        )
    }

    private fun pushLog(tag: String, message: String, category: LogCategory) {
        val entry = ProtocolLog(
            id = ++logIdCounter,
            timestamp = currentTime(),
            tag = tag,
            message = message,
            category = category,
        )
        _uiState.update { state ->
            state.copy(logs = listOf(entry) + state.logs.take(39))
        }
    }

    private fun currentTime(): String = timeFormat.format(Date())

    override fun onCleared() {
        super.onCleared()
        callTimerJob?.cancel()
        callTransitionJob?.cancel()
        reconnectJob?.cancel()
    }
}
