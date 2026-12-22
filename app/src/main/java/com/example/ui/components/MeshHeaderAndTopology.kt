package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BatteryDuty
import com.example.model.MeshUiState
import com.example.model.Peer
import com.example.offgrid.mesh.CallState
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.MeshEmerald
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.SignalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun TacticalAppHeader(
    uiState: MeshUiState,
    modifier: Modifier = Modifier,
) {
    val dutyColor = if (uiState.batteryDuty == BatteryDuty.HIGH) MeshEmerald else SignalSky
    val dutyText = if (uiState.batteryDuty == BatteryDuty.HIGH) {
        stringResource(R.string.radio_mode_high)
    } else {
        stringResource(R.string.radio_mode_low)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_mesh_hero),
            contentDescription = stringResource(R.string.cd_hero_backdrop),
            contentScale = ContentScale.Crop,
            alpha = 0.42f,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.92f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .border(1.dp, MeshEmerald.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Hub,
                            contentDescription = null,
                            tint = MeshEmerald,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MeshEmerald.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MeshEmerald,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.badge_offline_e2ee),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MeshEmerald,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .border(1.dp, ObsidianOutline, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.label_local_identity),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = uiState.localId,
                            style = MonoBadgeStyle,
                            color = SignalSky,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .border(1.dp, dutyColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Sensors,
                        contentDescription = null,
                        tint = dutyColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = dutyText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = dutyColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun RadioStatsStrip(
    onlineCount: Int,
    heldCount: Int,
    deliveredCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatChipCard(
            value = onlineCount.toString(),
            label = stringResource(R.string.label_online_count),
            accent = MeshEmerald,
            modifier = Modifier.weight(1f),
        )
        StatChipCard(
            value = heldCount.toString(),
            label = stringResource(R.string.label_held_count),
            accent = if (heldCount > 0) HoldAmber else TextMuted,
            modifier = Modifier.weight(1f),
        )
        StatChipCard(
            value = deliveredCount.toString(),
            label = stringResource(R.string.label_delivered_count),
            accent = SignalSky,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatChipCard(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = value,
                    style = MonoBadgeStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }
        }
    }
}

@Composable
fun MeshTopologyCard(
    peers: List<Peer>,
    selectedPeerId: String,
    activeRelayPeerId: String?,
    callState: CallState,
    activeCallPeerId: String?,
    batteryDuty: BatteryDuty,
    onSelectPeer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (batteryDuty == BatteryDuty.HIGH) 2600 else 1400,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )
    val packetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "packet",
    )

    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val emeraldColor = MaterialTheme.colorScheme.secondary
    val amberColor = MaterialTheme.colorScheme.tertiary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mesh_topology_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, outlineColor),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_topology),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (callState == CallState.ACTIVE) "OPUS 16KBPS LIVE" else "BLE • WI-FI DIRECT",
                    style = MonoBadgeStyle.copy(fontSize = 10.sp),
                    color = if (callState == CallState.ACTIVE) emeraldColor else TextMuted,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(1.dp, outlineColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.54f)
                    val nodeOffsets = listOf(
                        Offset(size.width * 0.19f, size.height * 0.28f),
                        Offset(size.width * 0.81f, size.height * 0.30f),
                        Offset(size.width * 0.50f, size.height * 0.18f),
                    )
                    val maxRadius = size.minDimension * 0.55f

                    // Faint sonar grid circles
                    listOf(0.38f, 0.70f, 1.0f).forEach { factor ->
                        drawCircle(
                            color = outlineColor.copy(alpha = 0.35f),
                            radius = maxRadius * factor,
                            center = center,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }

                    // Active animated radar sweep pulse
                    val pulseColor = if (callState == CallState.ACTIVE) emeraldColor else primaryColor
                    drawCircle(
                        color = pulseColor.copy(alpha = (1f - pulseProgress) * 0.35f),
                        radius = maxRadius * (0.18f + pulseProgress * 0.88f),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )

                    // Links between local node and peers
                    peers.forEachIndexed { index, peer ->
                        val target = nodeOffsets.getOrElse(index) { Offset(size.width * 0.5f, size.height * 0.2f) }
                        val isSelected = peer.id == selectedPeerId
                        val isCalling = peer.id == activeCallPeerId && callState != CallState.IDLE
                        val isRelaying = peer.id == activeRelayPeerId

                        val linkColor = when {
                            isCalling -> emeraldColor
                            isRelaying -> primaryColor
                            !peer.online -> amberColor.copy(alpha = 0.42f)
                            isSelected -> primaryColor.copy(alpha = 0.85f)
                            else -> emeraldColor.copy(alpha = 0.45f)
                        }

                        drawLine(
                            color = linkColor,
                            start = center,
                            end = target,
                            strokeWidth = if (isSelected || isCalling || isRelaying) 2.5.dp.toPx() else 1.5.dp.toPx(),
                            pathEffect = if (!peer.online) {
                                PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            } else {
                                null
                            },
                        )

                        // Travelling packet/voice dot
                        if (isCalling || isRelaying) {
                            val px = center.x + (target.x - center.x) * packetProgress
                            val py = center.y + (target.y - center.y) * packetProgress
                            drawCircle(
                                color = if (isCalling) emeraldColor else primaryColor,
                                radius = 5.dp.toPx(),
                                center = Offset(px, py),
                            )
                        }
                    }

                    // Draw peer-to-peer relay edge (peer-a <-> peer-b)
                    if (peers.size >= 2 && peers[0].online && peers[1].online) {
                        drawLine(
                            color = outlineColor.copy(alpha = 0.55f),
                            start = nodeOffsets[0],
                            end = nodeOffsets[1],
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f),
                        )
                    }

                    // Center local node
                    drawCircle(color = primaryColor.copy(alpha = 0.18f), radius = 20.dp.toPx(), center = center)
                    drawCircle(color = primaryColor, radius = 9.dp.toPx(), center = center)
                }

                // Tappable node labels overlay
                val alignments = listOf(
                    Alignment.TopStart to Pair(10.dp, 10.dp),
                    Alignment.TopEnd to Pair(10.dp, 10.dp),
                    Alignment.TopCenter to Pair(0.dp, 6.dp),
                )
                peers.forEachIndexed { index, peer ->
                    val (alignment, pad) = alignments.getOrElse(index) { Alignment.TopCenter to Pair(0.dp, 6.dp) }
                    val isSelected = peer.id == selectedPeerId
                    val dotColor = if (peer.online) emeraldColor else amberColor
                    Surface(
                        modifier = Modifier
                            .align(alignment)
                            .padding(horizontal = pad.first, vertical = pad.second)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectPeer(peer.id) }
                            .testTag("topology_node_${peer.id}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) primaryColor else outlineColor,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                            Text(
                                text = peer.shortName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Local node caption at bottom center
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = "local-node-01 (أنت)",
                            style = MonoBadgeStyle.copy(fontSize = 10.sp),
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}
