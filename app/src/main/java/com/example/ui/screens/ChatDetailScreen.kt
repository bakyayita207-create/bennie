package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.AiResponseState
import com.example.core.UiState
import com.example.data.model.AiAssistant
import com.example.data.model.BatBukSticker
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.ChatType
import com.example.data.model.MessageKind
import com.example.data.model.PrivacyVisibility
import com.example.data.model.PublicUserProfile
import com.example.media.ImageUtils
import com.example.media.VoiceNotePlayer
import com.example.media.VoiceNoteRecorder
import com.example.ui.theme.BennieBubbleDark
import com.example.ui.theme.BennieBubbleLight
import com.example.ui.theme.GoldenBatBrightGold
import com.example.ui.theme.GoldenBatDeepObsidian
import com.example.ui.theme.GoldenBatGold
import com.example.ui.theme.IncomingBubbleDark
import com.example.ui.theme.IncomingBubbleLight
import com.example.ui.theme.OutgoingBubbleDark
import com.example.ui.theme.OutgoingBubbleLight
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatRoom,
    users: List<PublicUserProfile>,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val typingIndicatorsState by viewModel.activeTypingIndicatorsState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()

    var draftText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var showGroupInfo by remember { mutableStateOf(false) }
    var showAskBennieDialog by remember { mutableStateOf(false) }
    var showStickerPicker by remember { mutableStateOf(false) }
    var benniePrompt by remember { mutableStateOf("") }
    var playingMessageId by remember { mutableStateOf<String?>(null) }

    val voiceRecorder = remember { VoiceNoteRecorder(context) }
    val voicePlayer = remember { VoiceNotePlayer(context) }
    var isRecording by remember { mutableStateOf(false) }
    var currentAmplitude by remember { mutableLongStateOf(20L) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    DisposableEffect(chat.id) {
        val chatId = chat.id
        val memberUids = chat.memberUids
        onDispose {
            voiceRecorder.cancel()
            voicePlayer.stop()
            viewModel.setTyping(chatId, memberUids, false)
        }
    }

    LaunchedEffect(chat.id, draftText) {
        if (draftText.isNotBlank()) {
            viewModel.setTyping(chat.id, chat.memberUids, true)
            delay(3_000L)
            viewModel.setTyping(chat.id, chat.memberUids, true)
            delay(3_500L)
            viewModel.setTyping(chat.id, chat.memberUids, false)
        } else {
            viewModel.setTyping(chat.id, chat.memberUids, false)
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                currentAmplitude = voiceRecorder.sampleAmplitude()
                delay(250L)
            }
        }
    }

    var recordingElapsedSec by remember { mutableIntStateOf(0) }
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingElapsedSec = 0
            while (isRecording) {
                delay(1000L)
                recordingElapsedSec += 1
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (voiceRecorder.startRecording()) {
                isRecording = true
                statusNotice = null
            } else {
                statusNotice = "Could not access microphone."
            }
        } else {
            statusNotice = "Microphone permission is needed for voice notes."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val base64 = ImageUtils.uriToCompactBase64(context, uri)
                if (base64 != null) {
                    viewModel.sendImageMessage(
                        chat = chat,
                        imageBase64 = base64,
                        caption = draftText.trim(),
                        replyTo = replyTarget
                    )
                    draftText = ""
                    replyTarget = null
                } else {
                    statusNotice = "Unable to process selected photo."
                }
            }
        }
    }

    val blockedUids = (privateInfoState as? UiState.Success)?.data?.blockedUids.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data.orEmpty()
    val myPublicProfile = remember(users, viewModel.currentUserId) {
        users.firstOrNull { it.userId == viewModel.currentUserId }
    }

    val peerUid = remember(chat, viewModel.currentUserId) {
        if (chat.chatType == ChatType.DIRECT.name) {
            chat.memberUids.firstOrNull { it != viewModel.currentUserId }
        } else {
            null
        }
    }
    val otherDirectUser = remember(peerUid, users) {
        peerUid?.let { uid -> users.firstOrNull { it.userId == uid } }
    }
    val savedContact = remember(peerUid, savedContacts) {
        peerUid?.let { uid -> savedContacts.firstOrNull { it.matchedUserId == uid } }
    }
    val isPeerBlocked = peerUid != null && peerUid in blockedUids
    val isSavedContact = savedContact != null
    val showPeerPhoto = when (PrivacyVisibility.fromRaw(otherDirectUser?.profilePhotoVisibility)) {
        PrivacyVisibility.EVERYONE -> true
        PrivacyVisibility.CONTACTS -> isSavedContact
        PrivacyVisibility.NOBODY -> false
    }
    val showPeerLastSeen = when (PrivacyVisibility.fromRaw(otherDirectUser?.lastSeenVisibility)) {
        PrivacyVisibility.EVERYONE -> true
        PrivacyVisibility.CONTACTS -> isSavedContact
        PrivacyVisibility.NOBODY -> false
    }
    val showPeerAbout = when (PrivacyVisibility.fromRaw(otherDirectUser?.aboutVisibility)) {
        PrivacyVisibility.EVERYONE -> true
        PrivacyVisibility.CONTACTS -> isSavedContact
        PrivacyVisibility.NOBODY -> false
    }
    val myPrivateInfo = (privateInfoState as? UiState.Success)?.data
    val hasPremiumAccess = myPrivateInfo?.hasActivePremium() == true
    val ghostModeActive = hasPremiumAccess && myPrivateInfo?.ghostModeEnabled == true
    val showBlueReadTicks = !ghostModeActive &&
        (myPublicProfile?.readReceiptsEnabled != false) &&
        (otherDirectUser?.readReceiptsEnabled != false)

    val rawTypingIndicators = (typingIndicatorsState as? UiState.Success)?.data.orEmpty()
    val hasPossibleRemoteTypers = rawTypingIndicators.isNotEmpty() ||
        chat.typingUids.any { it != viewModel.currentUserId }
    var nowTickMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(hasPossibleRemoteTypers, rawTypingIndicators) {
        if (hasPossibleRemoteTypers) {
            nowTickMs = System.currentTimeMillis()
            while (true) {
                delay(1_500L)
                nowTickMs = System.currentTimeMillis()
            }
        }
    }

    val activeTyperNames = remember(
        rawTypingIndicators,
        chat.typingUids,
        nowTickMs,
        users,
        savedContacts,
        viewModel.currentUserId
    ) {
        val expiredSubUids = rawTypingIndicators
            .filter { it.expiresAtMs in 1..nowTickMs }
            .map { it.userId }
            .toSet()

        val activeFromSub = rawTypingIndicators.filter { indicator ->
            indicator.typing &&
                indicator.userId.isNotBlank() &&
                indicator.userId != viewModel.currentUserId &&
                (indicator.expiresAtMs == 0L || indicator.expiresAtMs > nowTickMs)
        }
        val subByUid = activeFromSub.associateBy { it.userId }

        val activeUids = (activeFromSub.map { it.userId } +
            chat.typingUids.filter { uid ->
                uid != viewModel.currentUserId && uid !in expiredSubUids
            }).distinct()

        activeUids.map { uid ->
            savedContacts.firstOrNull { it.matchedUserId == uid }?.name
                ?: users.firstOrNull { it.userId == uid }?.displayName
                ?: subByUid[uid]?.displayName
                ?: "Someone"
        }
    }

    val displayTitle = savedContact?.name ?: otherDirectUser?.displayName ?: chat.title
    val isGroupChat = chat.chatType == ChatType.GROUP.name
    val subtitle = when {
        activeTyperNames.isNotEmpty() -> formatTypingLabel(activeTyperNames, isGroup = isGroupChat)
        isGroupChat -> {
            buildString {
                if (!chat.channelCategory.isNullOrBlank()) {
                    append("${chat.channelCategory} channel • ${chat.memberUids.size} followers")
                } else {
                    append("${chat.memberUids.size} members")
                    if (chat.aiEnabled) append(" • Mr. Bennie active")
                }
                if (chat.disappearingHours > 0L) append(" • ⏱ ${chat.disappearingHours}h")
            }
        }
        isPeerBlocked -> "Blocked"
        showPeerLastSeen && otherDirectUser?.online == true -> "Online"
        showPeerLastSeen && otherDirectUser?.lastSeenAt != null -> formatLastSeenLabel(otherDirectUser.lastSeenAt)
        else -> "Tap for contact info"
    }

    val listState = rememberLazyListState()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size, activeTyperNames.isNotEmpty()) {
        val totalItems = messages.size + if (activeTyperNames.isNotEmpty()) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chats")
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showGroupInfo = true }
                    ) {
                        UserAvatar(
                            name = displayTitle,
                            photoUrl = if (showPeerPhoto) (otherDirectUser?.photoUrl ?: savedContact?.matchedPhotoUrl) else null,
                            emoji = if (chat.chatType == ChatType.GROUP.name) chat.avatarEmoji else null,
                            sizeDp = 40
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (otherDirectUser?.goldenBatBadge == true) {
                                    Spacer(Modifier.width(6.dp))
                                    GoldenBatBadge(compact = true)
                                }
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeTyperNames.isNotEmpty() || (showPeerLastSeen && otherDirectUser?.online == true && !isPeerBlocked)) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    val callTargetId = otherDirectUser?.userId ?: chat.id
                    val callTargetName = displayTitle
                    IconButton(
                        onClick = {
                            viewModel.startCall(
                                calleeId = callTargetId,
                                calleeName = callTargetName,
                                callType = CallType.AUDIO,
                                chatId = chat.id
                            )
                        },
                        modifier = Modifier.testTag("chat_audio_call_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Audio call")
                    }
                    IconButton(
                        onClick = {
                            viewModel.startCall(
                                calleeId = callTargetId,
                                calleeName = callTargetName,
                                callType = CallType.VIDEO,
                                chatId = chat.id
                            )
                        },
                        modifier = Modifier.testTag("chat_video_call_button")
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = "Video call")
                    }
                    if (chat.aiEnabled) {
                        IconButton(
                            onClick = { showAskBennieDialog = true },
                            modifier = Modifier.testTag("chat_ask_bennie_button")
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = "Ask Mr. Bennie",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    IconButton(onClick = { showGroupInfo = true }) {
                        Icon(Icons.Filled.Info, contentDescription = "Chat info")
                    }
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                if (statusNotice != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = statusNotice.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { statusNotice = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = replyTarget != null) {
                    replyTarget?.let { target ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Replying to ${target.senderName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = target.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Filled.Close, contentDescription = "Cancel reply")
                                }
                            }
                        }
                    }
                }

                val streamingForChat = aiState as? AiResponseState.Streaming
                if (aiState is AiResponseState.Loading || streamingForChat?.targetChatId == chat.id) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_mr_bennie_avatar),
                                contentDescription = "Mr. Bennie thinking",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mr. Bennie is replying…",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                if (streamingForChat != null && streamingForChat.text.isNotBlank()) {
                                    Text(
                                        text = streamingForChat.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (isPeerBlocked && peerUid != null) {
                    Surface(
                        onClick = { viewModel.toggleBlockUser(peerUid) },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("unblock_banner_button")
                    ) {
                        Text(
                            text = "You blocked this contact. Tap to unblock.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else if (isRecording) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "0:%02d",
                                        recordingElapsedSec
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.width(10.dp))
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val weights = listOf(0.45f, 0.7f, 1.0f, 0.6f, 0.9f, 0.55f, 0.8f, 0.65f, 0.95f, 0.5f)
                                    weights.forEachIndexed { idx, factor ->
                                        val amp = ((currentAmplitude.coerceIn(10L, 100L) * factor) +
                                            ((recordingElapsedSec + idx) % 3) * 4).toInt().coerceIn(6, 26)
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(amp.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(MaterialTheme.colorScheme.error)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                voiceRecorder.cancel()
                                isRecording = false
                            }
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Discard voice note")
                        }
                        IconButton(
                            onClick = {
                                isRecording = false
                                val recorded = voiceRecorder.stopAndEncode()
                                if (recorded != null) {
                                    viewModel.sendVoiceNote(
                                        chat = chat,
                                        base64Audio = recorded.base64Audio,
                                        durationMs = recorded.durationMs,
                                        waveformPeaks = recorded.waveformPeaks,
                                        replyTo = replyTarget
                                    )
                                    replyTarget = null
                                } else {
                                    statusNotice = "Recording was too short or failed to save."
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_voice_note_button")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = "Stop and send voice note")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showStickerPicker = true },
                            modifier = Modifier.testTag("chat_sticker_button")
                        ) {
                            Icon(Icons.Filled.EmojiEmotions, contentDescription = "Send BatBuk sticker")
                        }
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("attach_photo_button")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = "Attach photo")
                        }
                        OutlinedTextField(
                            value = draftText,
                            onValueChange = { draftText = it },
                            placeholder = {
                                Text(
                                    if (chat.aiEnabled) "Message or @MrBennie…" else "Message…",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        Spacer(Modifier.width(6.dp))
                        if (draftText.isBlank()) {
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        if (voiceRecorder.startRecording()) {
                                            isRecording = true
                                        } else {
                                            statusNotice = "Microphone unavailable right now."
                                        }
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("record_voice_note_button")
                            ) {
                                Icon(Icons.Filled.Mic, contentDescription = "Record voice note")
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    viewModel.sendTextOrAiInChat(chat, draftText, replyTarget)
                                    draftText = ""
                                    replyTarget = null
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("send_message_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (chat.disappearingHours > 0L) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Filled.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (chat.disappearingHours == 24L) {
                                "Disappearing messages are on (24 hours)"
                            } else {
                                "Disappearing messages are on (${chat.disappearingHours / 24} days)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val state = messagesState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is UiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Say hello in $displayTitle!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Send a text, record a voice note, or tag @MrBennie for smart help.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (chat.aiEnabled) {
                                Spacer(Modifier.height(12.dp))
                                AssistChip(
                                    onClick = {
                                        viewModel.sendTextOrAiInChat(
                                            chat,
                                            "@MrBennie introduce yourself to this chat!"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text("Summon @MrBennie") }
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeTyperNames.isNotEmpty()
                            ) {
                                TypingIndicatorBubble(
                                    typerNames = activeTyperNames,
                                    isGroup = isGroupChat
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.data, key = { it.id }) { msg ->
                                MessageBubbleItem(
                                    message = msg,
                                    isMine = msg.senderId == viewModel.currentUserId &&
                                        msg.messageKind != MessageKind.AI_BENNIE.name,
                                    showBlueReadTicks = showBlueReadTicks,
                                    isPlaying = playingMessageId == msg.id,
                                    onTogglePlayVoice = {
                                        val audio = msg.audioBase64
                                        if (audio.isNullOrBlank()) {
                                            statusNotice = "Voice note audio missing."
                                        } else if (playingMessageId == msg.id) {
                                            voicePlayer.stop()
                                            playingMessageId = null
                                        } else {
                                            val started = voicePlayer.play(
                                                messageId = msg.id,
                                                base64Audio = audio,
                                                onCompletion = { playingMessageId = null },
                                                onError = { err ->
                                                    playingMessageId = null
                                                    statusNotice = err
                                                }
                                            )
                                            if (started) playingMessageId = msg.id
                                        }
                                    },
                                    onReply = { replyTarget = msg },
                                    onDelete = if (msg.senderId == viewModel.currentUserId) {
                                        { viewModel.deleteMessage(chat.id, msg.id) }
                                    } else {
                                        null
                                    }
                                )
                            }
                            if (activeTyperNames.isNotEmpty()) {
                                item(key = "typing_indicator") {
                                    TypingIndicatorBubble(
                                        typerNames = activeTyperNames,
                                        isGroup = isGroupChat
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showAskBennieDialog) {
        var selectedChatAssistant by remember { mutableStateOf(AiAssistant.MR_BENNIE) }
        AlertDialog(
            onDismissRequest = { showAskBennieDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistantAvatar(assistant = selectedChatAssistant, sizeDp = 32)
                    Spacer(Modifier.width(10.dp))
                    Text("Ask ${selectedChatAssistant.displayName}")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        AiAssistant.entries.forEach { assistant ->
                            FilterChip(
                                selected = selectedChatAssistant == assistant,
                                onClick = { selectedChatAssistant = assistant },
                                label = { Text(assistant.displayName) }
                            )
                        }
                    }
                    Text(
                        text = "${selectedChatAssistant.displayName} will read recent messages in this chat for context and post a helpful reply.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = benniePrompt,
                        onValueChange = { benniePrompt = it },
                        label = { Text("What do you need?") },
                        placeholder = { Text("Summarize decisions, suggest ideas…") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = { benniePrompt = "Summarize the recent chat messages" },
                            label = { Text("Summarize") }
                        )
                        AssistChip(
                            onClick = { benniePrompt = "List action items from this chat" },
                            label = { Text("Action items") }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val p = benniePrompt.trim().ifEmpty { "Summarize the recent chat messages" }
                        benniePrompt = ""
                        showAskBennieDialog = false
                        viewModel.askMrBennieInChat(chat, p, replyTarget, selectedChatAssistant)
                    }
                ) {
                    Text("Ask")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAskBennieDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showGroupInfo) {
        val isAdmin = viewModel.currentUserId in chat.adminUids
        AlertDialog(
            onDismissRequest = { showGroupInfo = false },
            title = { Text(displayTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!chat.description.isNullOrBlank()) {
                        Text(chat.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mr. Bennie Assistant", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Allow @MrBennie in this chat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = chat.aiEnabled,
                            enabled = isAdmin,
                            onCheckedChange = { viewModel.toggleGroupAi(chat) }
                        )
                    }
                    HorizontalDivider()
                    val canChangeDisappearing = chat.chatType == ChatType.DIRECT.name || isAdmin
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Disappearing messages", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "New messages expire automatically after the chosen timer.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0L to "Off", 24L to "24h", 168L to "7 days").forEach { (hours, label) ->
                                FilterChip(
                                    selected = chat.disappearingHours == hours,
                                    enabled = canChangeDisappearing,
                                    onClick = { viewModel.setDisappearingMessages(chat, hours) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("disappearing_chip_$hours")
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                    if (chat.chatType == ChatType.DIRECT.name && peerUid != null) {
                        if (savedContact != null) {
                            Text(
                                text = "Phone: ${savedContact.phoneNumber}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (showPeerAbout && !otherDirectUser?.about.isNullOrBlank()) {
                            Text(
                                text = "About: ${otherDirectUser?.about}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider()
                        TextButton(
                            onClick = { viewModel.toggleBlockUser(peerUid) },
                            modifier = Modifier.testTag("toggle_block_contact_button")
                        ) {
                            Icon(
                                Icons.Filled.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isPeerBlocked) "Unblock $displayTitle" else "Block $displayTitle",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Text(
                            text = "Members (${chat.memberUids.size})",
                            style = MaterialTheme.typography.labelLarge
                        )
                        chat.memberUids.take(8).forEach { uid ->
                            val profile = users.firstOrNull { it.userId == uid }
                            Text(
                                text = "• ${profile?.displayName ?: if (uid == viewModel.currentUserId) viewModel.currentUserName else uid.take(10)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGroupInfo = false }) { Text("Close") }
            }
        )
    }

    if (showStickerPicker) {
        AlertDialog(
            onDismissRequest = { showStickerPicker = false },
            title = { Text("BatBuk Stickers") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (hasPremiumAccess) {
                            "GoldenBat sticker pack unlocked! Tap any sticker to send."
                        } else {
                            "Tap Night Bat to send free, or unlock GoldenBat stickers via Settings -> 1-Month Free Trial."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        items(BatBukSticker.entries, key = { it.id }) { sticker ->
                            val unlocked = !sticker.premiumRequired || hasPremiumAccess
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (sticker.premiumRequired) GoldenBatDeepObsidian else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (sticker.premiumRequired) GoldenBatGold else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showStickerPicker = false
                                        viewModel.sendStickerMessage(chat, sticker, replyTarget)
                                        replyTarget = null
                                    }
                                    .testTag("sticker_item_${sticker.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = sticker.emoji,
                                            fontSize = 30.sp,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "GoldenBat required",
                                                tint = GoldenBatBrightGold,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .align(Alignment.TopEnd)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = sticker.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sticker.premiumRequired) GoldenBatBrightGold else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStickerPicker = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MessageBubbleItem(
    message: ChatMessage,
    isMine: Boolean,
    showBlueReadTicks: Boolean,
    isPlaying: Boolean,
    onTogglePlayVoice: () -> Unit,
    onReply: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val isBennie = message.messageKind == MessageKind.AI_BENNIE.name
    val dark = isSystemInDarkTheme()
    val bubbleColor = when {
        isBennie -> if (dark) BennieBubbleDark else BennieBubbleLight
        isMine -> MaterialTheme.colorScheme.primary
        else -> if (dark) IncomingBubbleDark else IncomingBubbleLight
    }
    val textColor = when {
        isBennie -> MaterialTheme.colorScheme.onSurface
        isMine -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val alignment = if (isMine) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            tonalElevation = if (isBennie) 2.dp else 1.dp,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clickable(onClick = onReply)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (!isMine || isBennie) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isBennie) {
                            val speakerAssistant = AiAssistant.fromRaw(message.senderName)
                            AssistantAvatar(assistant = speakerAssistant, sizeDp = 18)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isBennie) "${message.senderName} AI" else message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isBennie) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                }

                if (!message.replyToPreview.isNullOrBlank()) {
                    Surface(
                        color = if (isMine && !isBennie) {
                            textColor.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(
                                text = message.replyToSenderName ?: "Reply",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMine && !isBennie) textColor else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = message.replyToPreview,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                when (MessageKind.fromRaw(message.messageKind)) {
                    MessageKind.VOICE_NOTE -> {
                        VoiceNoteBubbleContent(
                            messageId = message.id,
                            durationMs = message.audioDurationMs ?: 1000L,
                            waveformPeaks = message.waveformPeaks.orEmpty(),
                            isPlaying = isPlaying,
                            accentColor = if (isMine && !isBennie) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            accentContentColor = if (isMine && !isBennie) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
                            textColor = textColor,
                            onTogglePlay = onTogglePlayVoice
                        )
                    }
                    MessageKind.IMAGE -> {
                        val bitmap = remember(message.imageBase64) {
                            ImageUtils.decodeBase64ToImageBitmap(message.imageBase64)
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = message.text,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        if (message.text.isNotBlank() && message.text != "Photo") {
                            Text(text = message.text, style = MaterialTheme.typography.bodyLarge, color = textColor)
                        }
                    }
                    else -> {
                        val sticker = BatBukSticker.parseStickerTag(message.text)
                        if (sticker != null) {
                            StickerBubbleContent(sticker = sticker)
                        } else {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = textColor
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimestampShort(message.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.6f)
                    )
                    if (isMine) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.DoneAll,
                            contentDescription = if (showBlueReadTicks) "Read" else "Delivered",
                            tint = if (showBlueReadTicks) Color(0xFF34B7F1) else textColor.copy(alpha = 0.45f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    if (onDelete != null) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete message",
                            tint = textColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .size(14.dp)
                                .clickable(onClick = onDelete)
                        )
                    }
                }
            }
        }
    }
}
