package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppTab
import com.example.model.MeshUiState
import com.example.offgrid.mesh.CallState
import com.example.ui.components.ActiveCallBanner
import com.example.ui.components.EmptyMessagesState
import com.example.ui.components.MeshTopologyCard
import com.example.ui.components.MessageCard
import com.example.ui.components.MessageComposerCard
import com.example.ui.components.PeerCard
import com.example.ui.components.ProtocolLogsCard
import com.example.ui.components.RadioStatsStrip
import com.example.ui.components.TacticalAppHeader
import com.example.ui.components.VoiceCallPanel
import com.example.ui.theme.MeshEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SignalSky
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch

@Composable
fun OffGridMeshApp(
    viewModel: MeshViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedToastMessage = stringResource(R.string.toast_logs_copied)

    var currentTab by rememberSaveable { mutableStateOf(AppTab.MESH) }

    BackHandler(enabled = currentTab != AppTab.MESH) {
        currentTab = AppTab.MESH
    }

    LaunchedEffect(uiState.statusNotice) {
        val notice = uiState.statusNotice ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(notice)
        viewModel.consumeStatusNotice()
    }

    val copyLogsToClipboard: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val logText = uiState.logs.joinToString("\n") { "[${it.timestamp}] [${it.tag}] ${it.message}" }
        clipboard.setPrimaryClip(ClipData.newPlainText("OffGrid Mesh Protocol Logs", logText))
        coroutineScope.launch {
            snackbarHostState.showSnackbar(copiedToastMessage)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianSurface.copy(alpha = 0.65f),
                        ObsidianBg,
                        ObsidianBg,
                    ),
                ),
            ),
    ) {
        val isExpanded = maxWidth >= 800.dp

        if (isExpanded) {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            ) { innerPadding ->
                ExpandedDashboardLayout(
                    uiState = uiState,
                    viewModel = viewModel,
                    onCopyLogs = copyLogsToClipboard,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                )
            }
        } else {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    CompactNavigationBar(
                        currentTab = currentTab,
                        heldCount = uiState.heldMessageCount,
                        logsCount = uiState.logs.size,
                        onSelectTab = { currentTab = it },
                    )
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding(),
                ) {
                    AnimatedVisibility(
                        visible = uiState.callState != CallState.IDLE && currentTab != AppTab.MESH,
                    ) {
                        ActiveCallBanner(
                            peerName = uiState.activeCallPeer?.name ?: uiState.selectedPeer.name,
                            callState = uiState.callState,
                            callSeconds = uiState.callSeconds,
                            muted = uiState.muted,
                            onToggleMute = viewModel::toggleMute,
                            onEndCall = viewModel::endCall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    when (currentTab) {
                        AppTab.MESH -> MeshOverviewTab(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f),
                        )
                        AppTab.MESSAGES -> MessagesTab(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f),
                        )
                        AppTab.LOGS -> LogsTab(
                            uiState = uiState,
                            viewModel = viewModel,
                            onCopyLogs = copyLogsToClipboard,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNavigationBar(
    currentTab: AppTab,
    heldCount: Int,
    logsCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = ObsidianSurface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        NavigationBarItem(
            selected = currentTab == AppTab.MESH,
            onClick = { onSelectTab(AppTab.MESH) },
            icon = {
                Icon(
                    imageVector = if (currentTab == AppTab.MESH) Icons.Filled.Hub else Icons.Outlined.Hub,
                    contentDescription = stringResource(R.string.nav_mesh),
                )
            },
            label = { Text(stringResource(R.string.nav_mesh)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SignalSky,
                selectedTextColor = SignalSky,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
            ),
            modifier = Modifier.testTag("nav_tab_mesh"),
        )
        NavigationBarItem(
            selected = currentTab == AppTab.MESSAGES,
            onClick = { onSelectTab(AppTab.MESSAGES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (heldCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ) {
                                Text(heldCount.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (currentTab == AppTab.MESSAGES) Icons.Filled.Forum else Icons.Outlined.Forum,
                        contentDescription = stringResource(R.string.nav_messages),
                    )
                }
            },
            label = { Text(stringResource(R.string.nav_messages)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SignalSky,
                selectedTextColor = SignalSky,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
            ),
            modifier = Modifier.testTag("nav_tab_messages"),
        )
        NavigationBarItem(
            selected = currentTab == AppTab.LOGS,
            onClick = { onSelectTab(AppTab.LOGS) },
            icon = {
                BadgedBox(
                    badge = {
                        if (logsCount > 0) {
                            Badge(
                                containerColor = MeshEmerald.copy(alpha = 0.25f),
                                contentColor = MeshEmerald,
                            ) {
                                Text(logsCount.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (currentTab == AppTab.LOGS) Icons.Filled.Terminal else Icons.Outlined.Terminal,
                        contentDescription = stringResource(R.string.nav_logs),
                    )
                }
            },
            label = { Text(stringResource(R.string.nav_logs)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SignalSky,
                selectedTextColor = SignalSky,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
            ),
            modifier = Modifier.testTag("nav_tab_logs"),
        )
    }
}

@Composable
private fun MeshOverviewTab(
    uiState: MeshUiState,
    viewModel: MeshViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TacticalAppHeader(uiState = uiState)
        }
        item {
            RadioStatsStrip(
                onlineCount = uiState.onlinePeerCount,
                heldCount = uiState.heldMessageCount,
                deliveredCount = uiState.deliveredMessageCount,
            )
        }
        item {
            MeshTopologyCard(
                peers = uiState.peers,
                selectedPeerId = uiState.selectedPeerId,
                activeRelayPeerId = uiState.activeRelayPeerId,
                callState = uiState.callState,
                activeCallPeerId = uiState.activeCallPeerId,
                batteryDuty = uiState.batteryDuty,
                onSelectPeer = viewModel::selectPeer,
            )
        }
        item {
            VoiceCallPanel(
                selectedPeer = uiState.selectedPeer,
                activeCallPeer = uiState.activeCallPeer,
                callState = uiState.callState,
                callSeconds = uiState.callSeconds,
                muted = uiState.muted,
                onStartCall = viewModel::startCall,
                onToggleMute = viewModel::toggleMute,
                onEndCall = viewModel::endCall,
            )
        }
        item {
            Text(
                text = stringResource(R.string.section_peers),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        items(items = uiState.peers, key = { it.id }) { peer ->
            PeerCard(
                peer = peer,
                isSelected = peer.id == uiState.selectedPeerId,
                onSelect = { viewModel.selectPeer(peer.id) },
                onToggleOnline = { viewModel.togglePeerOnline(peer.id) },
            )
        }
        item {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MessagesTab(
    uiState: MeshUiState,
    viewModel: MeshViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MessageComposerCard(
            selectedPeer = uiState.selectedPeer,
            inputText = uiState.inputText,
            onInputChange = viewModel::updateInput,
            onSend = viewModel::sendMessage,
        )

        if (uiState.messages.isEmpty()) {
            EmptyMessagesState()
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp),
            ) {
                items(items = uiState.messages, key = { it.msgId }) { message ->
                    MessageCard(
                        message = message,
                        onRetry = { viewModel.retryMessage(message.msgId) },
                        onSimulateDuplicate = { viewModel.simulateDuplicateFrame(message.msgId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LogsTab(
    uiState: MeshUiState,
    viewModel: MeshViewModel,
    onCopyLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioStatsStrip(
            onlineCount = uiState.onlinePeerCount,
            heldCount = uiState.heldMessageCount,
            deliveredCount = uiState.deliveredMessageCount,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${stringResource(R.string.label_dedup_seen)}: ${uiState.dedupTrackedCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MeshEmerald,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${stringResource(R.string.label_dedup_dropped)}: ${uiState.dedupDroppedCount}",
                style = MaterialTheme.typography.labelMedium,
                color = if (uiState.dedupDroppedCount > 0) MaterialTheme.colorScheme.tertiary else TextMuted,
            )
        }
        ProtocolLogsCard(
            logs = uiState.logs,
            activeFilter = uiState.logFilter,
            onSelectFilter = viewModel::setLogFilter,
            onCopyLogs = onCopyLogs,
            onClearLogs = viewModel::clearLogs,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ExpandedDashboardLayout(
    uiState: MeshUiState,
    viewModel: MeshViewModel,
    onCopyLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TacticalAppHeader(uiState = uiState)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Left column: Topology, Peers, Voice Call
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MeshTopologyCard(
                    peers = uiState.peers,
                    selectedPeerId = uiState.selectedPeerId,
                    activeRelayPeerId = uiState.activeRelayPeerId,
                    callState = uiState.callState,
                    activeCallPeerId = uiState.activeCallPeerId,
                    batteryDuty = uiState.batteryDuty,
                    onSelectPeer = viewModel::selectPeer,
                )
                Text(
                    text = stringResource(R.string.section_peers),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                uiState.peers.forEach { peer ->
                    PeerCard(
                        peer = peer,
                        isSelected = peer.id == uiState.selectedPeerId,
                        onSelect = { viewModel.selectPeer(peer.id) },
                        onToggleOnline = { viewModel.togglePeerOnline(peer.id) },
                    )
                }
                VoiceCallPanel(
                    selectedPeer = uiState.selectedPeer,
                    activeCallPeer = uiState.activeCallPeer,
                    callState = uiState.callState,
                    callSeconds = uiState.callSeconds,
                    muted = uiState.muted,
                    onStartCall = viewModel::startCall,
                    onToggleMute = viewModel::toggleMute,
                    onEndCall = viewModel::endCall,
                )
            }

            // Right column: Messages & Protocol Logs
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RadioStatsStrip(
                    onlineCount = uiState.onlinePeerCount,
                    heldCount = uiState.heldMessageCount,
                    deliveredCount = uiState.deliveredMessageCount,
                )
                MessageComposerCard(
                    selectedPeer = uiState.selectedPeer,
                    inputText = uiState.inputText,
                    onInputChange = viewModel::updateInput,
                    onSend = viewModel::sendMessage,
                )
                if (uiState.messages.isEmpty()) {
                    EmptyMessagesState(modifier = Modifier.weight(0.45f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(0.45f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(items = uiState.messages, key = { it.msgId }) { msg ->
                            MessageCard(
                                message = msg,
                                onRetry = { viewModel.retryMessage(msg.msgId) },
                                onSimulateDuplicate = { viewModel.simulateDuplicateFrame(msg.msgId) },
                            )
                        }
                    }
                }
                ProtocolLogsCard(
                    logs = uiState.logs,
                    activeFilter = uiState.logFilter,
                    onSelectFilter = viewModel::setLogFilter,
                    onCopyLogs = onCopyLogs,
                    onClearLogs = viewModel::clearLogs,
                    maxHeightDp = 210,
                )
            }
        }
    }
}
