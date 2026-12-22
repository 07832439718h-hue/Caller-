package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Peer
import com.example.offgrid.mesh.CallState
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.MeshEmerald
import com.example.ui.theme.MeshEmeraldContainer
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoTimerStyle
import com.example.ui.theme.SignalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun PeerCard(
    peer: Peer,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleOnline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isSelected) SignalSky else MaterialTheme.colorScheme.outlineVariant
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val statusColor = if (peer.online) MeshEmerald else HoldAmber
    val transportIcon = when {
        peer.transport.contains("Wi-Fi", ignoreCase = true) -> Icons.Outlined.Wifi
        peer.transport.contains("BLE", ignoreCase = true) -> Icons.Outlined.Bluetooth
        else -> Icons.Outlined.Hub
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("peer_card_${peer.id}"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(statusColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = transportIcon,
                            contentDescription = peer.transport,
                            tint = statusColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = peer.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${stringResource(R.string.peer_hops_label)} ${peer.hops}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                            Text(text = "•", color = TextMuted, fontSize = 11.sp)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "${peer.rssi} dBm",
                                    style = MonoBadgeStyle.copy(fontSize = 11.sp),
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = if (peer.online) stringResource(R.string.peer_online) else stringResource(R.string.peer_offline),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColor,
                        )
                    }
                    RssiSignalBars(rssi = peer.rssi, online = peer.online)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp),
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = peer.fingerprint,
                                style = MonoBadgeStyle.copy(fontSize = 11.sp),
                                color = TextSecondary,
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onToggleOnline,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_peer_${peer.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PowerSettingsNew,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_toggle_connectivity),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun RssiSignalBars(
    rssi: Int,
    online: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeBars = when {
        !online -> 0
        rssi >= -58 -> 4
        rssi >= -70 -> 3
        rssi >= -80 -> 2
        else -> 1
    }
    val cd = stringResource(R.string.cd_signal_strength)
    val barActiveColor = if (online) MeshEmerald else TextMuted
    val barInactiveColor = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier.semantics { contentDescription = "$cd $rssi dBm" },
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val heights = listOf(6.dp, 9.dp, 12.dp, 15.dp)
        heights.forEachIndexed { index, h ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < activeBars) barActiveColor else barInactiveColor),
            )
        }
    }
}

@Composable
fun VoiceCallPanel(
    selectedPeer: Peer,
    activeCallPeer: Peer?,
    callState: CallState,
    callSeconds: Int,
    muted: Boolean,
    onStartCall: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetPeer = activeCallPeer ?: selectedPeer
    val borderAccent = when (callState) {
        CallState.ACTIVE -> MeshEmerald
        CallState.DIALING, CallState.RINGING_IN, CallState.CONNECTING_DIRECT -> SignalSky
        CallState.RECONNECTING -> HoldAmber
        CallState.ENDED -> AlertRose
        CallState.IDLE -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("voice_call_panel"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderAccent.copy(alpha = if (callState == CallState.IDLE) 1f else 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_call_state),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                    Text(
                        text = when (callState) {
                            CallState.IDLE -> targetPeer.name
                            CallState.DIALING -> stringResource(R.string.call_status_dialing)
                            CallState.RINGING_IN -> stringResource(R.string.call_status_ringing)
                            CallState.CONNECTING_DIRECT -> stringResource(R.string.call_status_connecting_direct)
                            CallState.ACTIVE -> stringResource(R.string.call_status_active)
                            CallState.RECONNECTING -> stringResource(R.string.call_status_reconnecting)
                            CallState.ENDED -> stringResource(R.string.call_status_ended)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = when (callState) {
                            CallState.ACTIVE -> MeshEmerald
                            CallState.RECONNECTING -> HoldAmber
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, borderAccent.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = if (callState == CallState.ACTIVE) {
                                formatCallDuration(callSeconds)
                            } else {
                                callState.name
                            },
                            style = MonoTimerStyle.copy(fontSize = 11.sp),
                            color = when (callState) {
                                CallState.ACTIVE -> MeshEmerald
                                CallState.RECONNECTING -> HoldAmber
                                else -> SignalSky
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = callState == CallState.ACTIVE ||
                    callState == CallState.DIALING ||
                    callState == CallState.CONNECTING_DIRECT ||
                    callState == CallState.RECONNECTING,
            ) {
                VoiceWaveformVisualizer(
                    isActive = callState == CallState.ACTIVE && !muted,
                    isDialing = callState == CallState.DIALING || callState == CallState.CONNECTING_DIRECT,
                    isReconnecting = callState == CallState.RECONNECTING,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                )
            }

            if (callState == CallState.IDLE) {
                Button(
                    onClick = onStartCall,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedPeer.online) MeshEmerald else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedPeer.online) MaterialTheme.colorScheme.onSecondary else TextSecondary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("start_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = stringResource(R.string.cd_start_call),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_start_call),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onToggleMute,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (muted) HoldAmber else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("mute_call_button"),
                    ) {
                        Icon(
                            imageVector = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.cd_toggle_mute),
                            tint = if (muted) HoldAmber else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (muted) stringResource(R.string.btn_unmute) else stringResource(R.string.btn_mute),
                            color = if (muted) HoldAmber else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = onEndCall,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlertRose,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("end_call_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = stringResource(R.string.cd_end_call),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_end_call),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCallBanner(
    peerName: String,
    callState: CallState,
    callSeconds: Int,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (callState) {
        CallState.ACTIVE -> MeshEmeraldContainer
        CallState.RECONNECTING -> MaterialTheme.colorScheme.tertiaryContainer
        CallState.ENDED -> AlertRoseContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val accent = when (callState) {
        CallState.ACTIVE -> MeshEmerald
        CallState.RECONNECTING -> HoldAmber
        CallState.ENDED -> AlertRose
        else -> SignalSky
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_call_banner"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = if (callState == CallState.ACTIVE) {
                                "OPUS • ${formatCallDuration(callSeconds)}"
                            } else {
                                callState.name
                            },
                            style = MonoBadgeStyle.copy(fontSize = 10.sp),
                            color = accent,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("banner_mute_button"),
                ) {
                    Icon(
                        imageVector = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = stringResource(R.string.cd_toggle_mute),
                        tint = if (muted) HoldAmber else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onEndCall,
                    modifier = Modifier.testTag("banner_end_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CallEnd,
                        contentDescription = stringResource(R.string.cd_end_call),
                        tint = AlertRose,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceWaveformVisualizer(
    isActive: Boolean,
    isDialing: Boolean,
    isReconnecting: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )
    val barColor = when {
        isActive -> MeshEmerald
        isReconnecting -> HoldAmber
        isDialing -> SignalSky
        else -> TextMuted
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        val barCount = 28
        val gap = 4.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(2.dp.toPx())
        val midY = size.height / 2f

        for (i in 0 until barCount) {
            val amplitude = when {
                isActive -> {
                    val wave = abs(sin(phase + i * 0.45f)) * 0.72f + abs(sin(phase * 1.7f - i * 0.28f)) * 0.28f
                    (wave * size.height).coerceAtLeast(4.dp.toPx())
                }
                isDialing || isReconnecting -> {
                    val pulse = abs(sin(phase + i * 0.2f)) * 0.35f + 0.1f
                    (pulse * size.height).coerceAtLeast(3.dp.toPx())
                }
                else -> 3.dp.toPx()
            }
            val left = i * (barWidth + gap)
            drawRoundRect(
                color = barColor.copy(alpha = if (isActive) 0.9f else 0.55f),
                topLeft = Offset(left, midY - amplitude / 2f),
                size = Size(barWidth, amplitude),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
    }
}

private fun formatCallDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
