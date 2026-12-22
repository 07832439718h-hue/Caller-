package com.example.offgrid.mesh

import java.util.concurrent.ConcurrentHashMap

enum class DeliveryState {
    QUEUED_LOCAL,
    RELAYING,
    DELIVERED_ACK,
    EXPIRED,
}

enum class CallState {
    IDLE,
    DIALING,
    RINGING_IN,
    CONNECTING_DIRECT,
    ACTIVE,
    RECONNECTING,
    ENDED,
}

data class MeshFrame(
    val msgId: String,
    val senderKeyHash: String,
    val recipientKeyHash: String,
    val ttl: Int,
    val createdAtMs: Long,
    val type: String, // TEXT, ACK, CONTROL, CALL_SIGNAL
    val ciphertextBase64: String,
    val signatureBase64: String,
)

class Deduplicator(private val windowMs: Long = 24 * 60 * 60 * 1000L) {
    private val seen = ConcurrentHashMap<String, Long>()

    val trackedCount: Int
        get() = seen.size

    fun shouldAccept(frame: MeshFrame, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (frame.ttl <= 0) return false
        if (nowMs - frame.createdAtMs > windowMs) return false
        val previous = seen.putIfAbsent(frame.msgId, nowMs)
        return previous == null
    }

    fun pruneExpired(nowMs: Long = System.currentTimeMillis()) {
        seen.entries.removeIf { (_, seenAt) -> nowMs - seenAt > windowMs }
    }
}
