package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LogCategory
import com.example.model.LogFilter
import com.example.model.MeshMessage
import com.example.model.Peer
import com.example.model.ProtocolLog
import com.example.offgrid.mesh.DeliveryState
import com.example.ui.theme.AlertRose
import com.example.ui.theme.HoldAmber
import com.example.ui.theme.MeshEmerald
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.SignalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun MessageComposerCard(
    selectedPeer: Peer,
    inputText: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_messages),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selectedPeer.online) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selectedPeer.online) MeshEmerald else HoldAmber),
                        )
                        Text(
                            text = selectedPeer.shortName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selectedPeer.online) MeshEmerald else HoldAmber,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_message_input),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalSky,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_input"),
                )

                Button(
                    onClick = onSend,
                    enabled = inputText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalSky,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = TextMuted,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("send_message_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_send),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun MessageCard(
    message: MeshMessage,
    onRetry: () -> Unit,
    onSimulateDuplicate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFrameDetails by remember { mutableStateOf(false) }
    val (stateLabel, stateColor, stateIcon) = when (message.state) {
        DeliveryState.QUEUED_LOCAL -> Triple(
            stringResource(R.string.state_queued),
            HoldAmber,
            Icons.Outlined.Schedule,
        )
        DeliveryState.RELAYING -> Triple(
            stringResource(R.string.state_relaying),
            SignalSky,
            Icons.Outlined.SwapHoriz,
        )
        DeliveryState.DELIVERED_ACK -> Triple(
            stringResource(R.string.state_delivered),
            MeshEmerald,
            Icons.Outlined.CheckCircle,
        )
        DeliveryState.EXPIRED -> Triple(
            stringResource(R.string.state_expired),
            AlertRose,
            Icons.Outlined.Schedule,
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("message_card_${message.msgId}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (message.state == DeliveryState.RELAYING) {
                SignalSky.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = message.msgId,
                            style = MonoBadgeStyle.copy(fontSize = 10.sp),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = "TTL=${message.ttl}",
                                style = MonoBadgeStyle.copy(fontSize = 10.sp),
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = message.timestamp,
                        style = MonoBadgeStyle.copy(fontSize = 10.sp),
                        color = TextMuted,
                    )
                }
            }

            Text(
                text = message.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Delivery state & recipient pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(stateColor.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = stateIcon,
                        contentDescription = null,
                        tint = stateColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = stateColor,
                    )
                }

                Text(
                    text = "إلى: ${message.recipientName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
            }

            // Route hop path & optional retry
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = stringResource(R.string.label_route),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = message.relayedBy.joinToString(" → "),
                            style = MonoBadgeStyle.copy(fontSize = 10.sp),
                            color = SignalSky,
                            maxLines = 1,
                        )
                    }
                }
                if (message.state == DeliveryState.QUEUED_LOCAL) {
                    TextButton(
                        onClick = onRetry,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = HoldAmber,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.btn_retry_send),
                            style = MaterialTheme.typography.labelMedium,
                            color = HoldAmber,
                        )
                    }
                }
            }

            // Frame inspector & Dedup replay test bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { showFrameDetails = !showFrameDetails },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("inspect_frame_${message.msgId}"),
                ) {
                    Text(
                        text = if (showFrameDetails) {
                            stringResource(R.string.btn_hide_frame)
                        } else {
                            stringResource(R.string.btn_inspect_frame)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalSky,
                    )
                }

                TextButton(
                    onClick = onSimulateDuplicate,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("replay_test_${message.msgId}"),
                ) {
                    Text(
                        text = stringResource(R.string.btn_replay_test),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
            }

            AnimatedVisibility(visible = showFrameDetails) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.dp, SignalSky.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "type: ${message.frame.type}   ttl: ${message.frame.ttl}",
                            style = MonoBodyStyle,
                            color = SignalSky,
                        )
                        Text(
                            text = "from: ${message.frame.senderKeyHash} -> to: ${message.frame.recipientKeyHash}",
                            style = MonoBodyStyle,
                            color = MeshEmerald,
                        )
                        Text(
                            text = "cipher: ${message.frame.ciphertextBase64}",
                            style = MonoBodyStyle,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "sig: ${message.frame.signatureBase64}",
                            style = MonoBodyStyle,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyMessagesState(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Forum,
                    contentDescription = null,
                    tint = SignalSky,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = stringResource(R.string.empty_messages_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.empty_messages_desc),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ProtocolLogsCard(
    logs: List<ProtocolLog>,
    activeFilter: LogFilter,
    onSelectFilter: (LogFilter) -> Unit,
    onCopyLogs: () -> Unit,
    onClearLogs: () -> Unit,
    maxHeightDp: Int? = null,
    modifier: Modifier = Modifier,
) {
    val filteredLogs = when (activeFilter) {
        LogFilter.ALL -> logs
        LogFilter.MESSAGE -> logs.filter { it.category == LogCategory.MESSAGE }
        LogFilter.CALL -> logs.filter { it.category == LogCategory.CALL }
        LogFilter.RADIO -> logs.filter { it.category == LogCategory.RADIO || it.category == LogCategory.SYSTEM }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("protocol_logs_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Terminal,
                        contentDescription = null,
                        tint = MeshEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.section_logs),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopyLogs,
                        modifier = Modifier.testTag("copy_logs_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_logs),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("clear_logs_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_clear_logs),
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LogFilter.entries.forEach { filter ->
                    val labelRes = when (filter) {
                        LogFilter.ALL -> R.string.filter_all
                        LogFilter.MESSAGE -> R.string.filter_messages
                        LogFilter.CALL -> R.string.filter_calls
                        LogFilter.RADIO -> R.string.filter_radio
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = SignalSky,
                            labelColor = TextSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = activeFilter == filter,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = SignalSky.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.testTag("log_filter_${filter.name.lowercase()}"),
                    )
                }
            }

            val listModifier = if (maxHeightDp != null) {
                Modifier
                    .fillMaxWidth()
                    .height(maxHeightDp.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                LazyColumn(
                    modifier = listModifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    items(items = filteredLogs, key = { it.id }) { log ->
                        val tagColor: Color = when {
                            log.tag.startsWith("ACK") || log.tag == "MEDIA_UP" || log.tag == "DEDUP" -> MeshEmerald
                            log.tag.startsWith("CALL_FAIL") || log.tag.startsWith("CALL_DROP") ||
                                log.tag == "DEDUP_DROP" || log.tag == "EXPIRED" -> AlertRose
                            log.tag.startsWith("HOLD") || log.tag == "AUDIO_MUTE" ||
                                log.tag == "RETRY" || log.tag == "RECONNECT" -> HoldAmber
                            log.tag.startsWith("RELAY") || log.tag == "SIGNALING" ||
                                log.tag == "QUEUE" || log.tag == "DIRECT_UDP" -> SignalSky
                            else -> TextSecondary
                        }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = TextMuted)) {
                                    append("[${log.timestamp}] ")
                                }
                                withStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.Bold)) {
                                    append("[${log.tag}] ")
                                }
                                withStyle(SpanStyle(color = MeshEmerald.copy(alpha = 0.92f))) {
                                    append(log.message)
                                }
                            },
                            style = MonoBodyStyle,
                        )
                    }
                }
            }
        }
    }
}
