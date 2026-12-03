package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AiAssistant
import com.example.data.model.BatBukSticker
import com.example.data.model.UserContact
import com.example.ui.theme.GoldenBatBrightGold
import com.example.ui.theme.GoldenBatDeepObsidian
import com.example.ui.theme.GoldenBatGold
import com.example.ui.theme.IncomingBubbleDark
import com.example.ui.theme.IncomingBubbleLight
import com.example.ui.theme.StoryCloseFriendsStar
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GoldenBatBadge(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = GoldenBatDeepObsidian,
        border = BorderStroke(1.dp, GoldenBatGold),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 3.dp
            )
        ) {
            Text(
                text = "🦇",
                fontSize = if (compact) 10.sp else 12.sp
            )
            if (!compact) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "GoldenBat",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldenBatBrightGold
                )
            }
        }
    }
}

@Composable
fun StickerBubbleContent(
    sticker: BatBukSticker,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (sticker.premiumRequired) GoldenBatDeepObsidian else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                listOf(
                    if (sticker.premiumRequired) GoldenBatBrightGold else MaterialTheme.colorScheme.outline,
                    if (sticker.premiumRequired) GoldenBatGold else MaterialTheme.colorScheme.outline
                )
            )
        ),
        modifier = modifier.padding(vertical = 2.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = sticker.emoji,
                fontSize = 44.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = sticker.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (sticker.premiumRequired) GoldenBatBrightGold else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sticker.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (sticker.premiumRequired) GoldenBatBrightGold.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun UserAvatar(
    name: String,
    photoUrl: String? = null,
    emoji: String? = null,
    sizeDp: Int = 48,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        when {
            !photoUrl.isNullOrBlank() -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "$name avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(sizeDp.dp)
                )
            }
            !emoji.isNullOrBlank() -> {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            else -> {
                val initials = name.trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifEmpty { "B" }
                Text(
                    text = initials,
                    color = contentColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun assistantDrawableRes(assistant: AiAssistant): Int = when (assistant) {
    AiAssistant.MR_BENNIE -> R.drawable.img_mr_bennie_avatar
    AiAssistant.MR_TOMMIE -> R.drawable.img_mr_tommie_avatar
    AiAssistant.JANTIE -> R.drawable.img_jantie_avatar
    AiAssistant.DANNIELA -> R.drawable.img_danniela_avatar
}

@Composable
fun AssistantAvatar(
    assistant: AiAssistant,
    sizeDp: Int = 44,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = assistantDrawableRes(assistant)),
        contentDescription = assistant.displayName,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
    )
}

@Composable
fun AssistantTeamAvatarStack(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(84.dp)
            .height(44.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        AssistantAvatar(
            assistant = AiAssistant.MR_TOMMIE,
            sizeDp = 32,
            modifier = Modifier
                .offset(x = 48.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
        )
        AssistantAvatar(
            assistant = AiAssistant.DANNIELA,
            sizeDp = 32,
            modifier = Modifier
                .offset(x = 32.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
        )
        AssistantAvatar(
            assistant = AiAssistant.JANTIE,
            sizeDp = 34,
            modifier = Modifier
                .offset(x = 16.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
        )
        AssistantAvatar(
            assistant = AiAssistant.MR_BENNIE,
            sizeDp = 36,
            modifier = Modifier
                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
        )
    }
}

@Composable
fun VoiceNoteBubbleContent(
    messageId: String,
    durationMs: Long,
    waveformPeaks: List<Long>,
    isPlaying: Boolean,
    accentColor: Color,
    accentContentColor: Color = Color.White,
    textColor: Color,
    onTogglePlay: () -> Unit
) {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    val formatted = String.format(Locale.getDefault(), "%d:%02d", mins, secs)
    val bars = if (waveformPeaks.isEmpty()) {
        listOf(28L, 60L, 42L, 84L, 54L, 90L, 38L, 66L, 48L, 74L, 32L, 58L)
    } else {
        waveformPeaks.take(22)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .width(230.dp)
            .clickable(onClick = onTogglePlay)
            .padding(vertical = 2.dp)
            .testTag("voice_note_player_$messageId")
    ) {
        IconButton(
            onClick = onTogglePlay,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = accentColor,
                contentColor = accentContentColor
            ),
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause voice note" else "Play voice note"
            )
        }
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEach { peak ->
                val heightDp = (8 + (peak.coerceIn(10L, 100L) * 0.22f)).dp
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(heightDp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (isPlaying) accentColor else textColor.copy(alpha = 0.55f)
                        )
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelMedium,
            color = textColor.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun TypingIndicatorBubble(
    typerNames: List<String>,
    isGroup: Boolean,
    modifier: Modifier = Modifier
) {
    if (typerNames.isEmpty()) return
    val dark = isSystemInDarkTheme()
    val bubbleColor = if (dark) IncomingBubbleDark else IncomingBubbleLight
    val dotColor = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "typing_indicator")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "typing_phase"
    )

    val label = formatTypingLabel(typerNames = typerNames, isGroup = isGroup)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = bubbleColor,
            tonalElevation = 1.dp,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 4.dp,
                bottomEnd = 18.dp
            ),
            modifier = Modifier.testTag("chat_typing_indicator_bubble")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val wave = sin(phase - index * 0.9f).coerceAtLeast(0f)
                        val offsetY = (-4f * wave).dp
                        val alpha = 0.35f + 0.65f * wave
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .offset(y = offsetY)
                                .alpha(alpha)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun formatTypingLabel(typerNames: List<String>, isGroup: Boolean): String {
    val clean = typerNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    if (clean.isEmpty()) return "typing…"
    if (!isGroup && clean.size == 1) {
        return "${clean.first()} is typing…"
    }
    return when (clean.size) {
        1 -> "${clean[0]} is typing…"
        2 -> "${clean[0]} & ${clean[1]} are typing…"
        else -> "${clean[0]}, ${clean[1]} & ${clean.size - 2} more are typing…"
    }
}

@Composable
fun CloseFriendsPickerDialog(
    contacts: List<UserContact>,
    closeFriendUids: List<String>,
    onToggleCloseFriend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val registered = contacts.filter { it.registered && !it.matchedUserId.isNullOrBlank() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = StoryCloseFriendsStar,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Close Friends")
            }
        },
        text = {
            if (registered.isEmpty()) {
                Text(
                    text = "Add contacts by phone number first to include them in your Close Friends list.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Only selected friends can see stories or notes shared with Close Friends.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    registered.forEach { contact ->
                        val uid = contact.matchedUserId ?: return@forEach
                        val checked = uid in closeFriendUids
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCloseFriend(uid) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                name = contact.name,
                                photoUrl = contact.matchedPhotoUrl,
                                sizeDp = 36
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    contact.phoneNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleCloseFriend(uid) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

fun formatTimestampShort(ts: Timestamp?): String {
    if (ts == null) return "Now"
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(ts.toDate())
}

fun formatLastSeenLabel(ts: Timestamp?): String {
    if (ts == null) return "Offline"
    val diffMs = System.currentTimeMillis() - ts.toDate().time
    val mins = diffMs / 60_000L
    return when {
        mins < 1 -> "Last seen just now"
        mins < 60 -> "Last seen ${mins}m ago"
        else -> "Last seen at ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ts.toDate().time))}"
    }
}

fun formatExpiryRemaining(expiresAtMs: Long?): String {
    if (expiresAtMs == null || expiresAtMs <= 0L) return "24h"
    val remainingMs = (expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
    val hours = remainingMs / 3_600_000L
    val mins = (remainingMs % 3_600_000L) / 60_000L
    return when {
        hours >= 1L -> "${hours}h left"
        mins >= 1L -> "${mins}m left"
        else -> "Expiring soon"
    }
}

fun parseHexColorOrDefault(hex: String, fallback: Color = Color(0xFF000000)): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
