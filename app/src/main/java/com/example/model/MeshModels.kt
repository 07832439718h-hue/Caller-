package com.example.model

import com.example.offgrid.mesh.CallState
import com.example.offgrid.mesh.DeliveryState
import com.example.offgrid.mesh.MeshFrame

enum class BatteryDuty {
    HIGH,
    LOW,
}

enum class LogCategory {
    SYSTEM,
    RADIO,
    MESSAGE,
    CALL,
}

enum class LogFilter {
    ALL,
    MESSAGE,
    CALL,
    RADIO,
}

enum class AppTab {
    MESH,
    MESSAGES,
    LOGS,
}

data class Peer(
    val id: String,
    val name: String,
    val shortName: String,
    val transport: String,
    val rssi: Int,
    val hops: Int,
    val fingerprint: String,
    val online: Boolean,
)

data class MeshMessage(
    val msgId: String,
    val senderId: String,
    val recipientId: String,
    val recipientName: String,
    val ttl: Int,
    val body: String,
    val timestamp: String,
    val state: DeliveryState,
    val relayedBy: List<String>,
    val frame: MeshFrame,
)

data class ProtocolLog(
    val id: Long,
    val timestamp: String,
    val tag: String,
    val message: String,
    val category: LogCategory,
)

data class MeshUiState(
    val localId: String = "local-node-01",
    val localKeyHash: String = "A41D-E90C",
    val peers: List<Peer> = INITIAL_PEERS,
    val selectedPeerId: String = "peer-a",
    val inputText: String = "",
    val messages: List<MeshMessage> = emptyList(),
    val callState: CallState = CallState.IDLE,
    val activeCallPeerId: String? = null,
    val callSeconds: Int = 0,
    val muted: Boolean = false,
    val batteryDuty: BatteryDuty = BatteryDuty.HIGH,
    val logs: List<ProtocolLog> = emptyList(),
    val logFilter: LogFilter = LogFilter.ALL,
    val activeRelayPeerId: String? = null,
    val statusNotice: String? = null,
    val dedupTrackedCount: Int = 0,
    val dedupDroppedCount: Int = 0,
) {
    val selectedPeer: Peer
        get() = peers.find { it.id == selectedPeerId } ?: peers.first()

    val activeCallPeer: Peer?
        get() = activeCallPeerId?.let { id -> peers.find { it.id == id } }

    val onlinePeerCount: Int
        get() = peers.count { it.online }

    val heldMessageCount: Int
        get() = messages.count { it.state == DeliveryState.QUEUED_LOCAL }

    val deliveredMessageCount: Int
        get() = messages.count { it.state == DeliveryState.DELIVERED_ACK }
}

val INITIAL_PEERS: List<Peer> = listOf(
    Peer(
        id = "peer-a",
        name = "جهاز أحمد (Wi-Fi Direct)",
        shortName = "أحمد",
        transport = "Wi-Fi Direct",
        rssi = -52,
        hops = 1,
        fingerprint = "9F4A-C108",
        online = true,
    ),
    Peer(
        id = "peer-b",
        name = "جهاز سارة (BLE Relay)",
        shortName = "سارة",
        transport = "BLE Relay",
        rssi = -74,
        hops = 2,
        fingerprint = "3E1B-88D2",
        online = true,
    ),
    Peer(
        id = "peer-c",
        name = "جهاز طوارئ #3",
        shortName = "طوارئ #3",
        transport = "Mesh Hop",
        rssi = -85,
        hops = 3,
        fingerprint = "7A09-55F1",
        online = false,
    ),
)
