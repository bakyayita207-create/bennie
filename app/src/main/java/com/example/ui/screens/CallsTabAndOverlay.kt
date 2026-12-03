package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.UiState
import com.example.data.model.AiAssistant
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.PublicUserProfile
import com.example.data.repository.ChatRepository
import com.example.ui.theme.CallAcceptGreen
import com.example.ui.theme.CallDeclineRed
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CallsTab(
    callsState: UiState<List<CallSession>>,
    usersState: UiState<List<PublicUserProfile>>,
    viewModel: MainViewModel,
    onInspectAssistant: (AiAssistant) -> Unit = {}
) {
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()
    val blockedUids = (privateInfoState as? UiState.Success)?.data?.blockedUids.orEmpty()
    val discoverableUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data
        .orEmpty()
        .filter { it.registered && !it.matchedUserId.isNullOrBlank() && it.matchedUserId !in blockedUids }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Call Your AI Assistants",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    AiAssistant.entries.forEach { assistant ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssistantAvatar(
                                assistant = assistant,
                                sizeDp = 44,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onInspectAssistant(assistant) }
                                    .testTag("calls_avatar_${assistant.name.lowercase()}")
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = assistant.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = assistant.roleTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.startCall(
                                        calleeId = assistant.callId,
                                        calleeName = "${assistant.displayName} AI",
                                        callType = CallType.AUDIO
                                    )
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag(
                                    if (assistant == AiAssistant.MR_BENNIE) "start_bennie_audio_call"
                                    else "start_${assistant.name.lowercase()}_audio_call"
                                )
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Audio call ${assistant.displayName}")
                            }
                            Spacer(Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    viewModel.startCall(
                                        calleeId = assistant.callId,
                                        calleeName = "${assistant.displayName} AI",
                                        callType = CallType.VIDEO
                                    )
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag(
                                    if (assistant == AiAssistant.MR_BENNIE) "start_bennie_video_call"
                                    else "start_${assistant.name.lowercase()}_video_call"
                                )
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = "Video call ${assistant.displayName}")
                            }
                        }
                    }
                }
            }
        }

        if (savedContacts.isNotEmpty()) {
            item {
                Text("Call a Contact", style = MaterialTheme.typography.titleMedium)
            }
            items(savedContacts, key = { "call_contact_${it.id}" }) { contact ->
                val targetUid = contact.matchedUserId ?: return@items
                val peer = discoverableUsers.firstOrNull { it.userId == targetUid }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            name = contact.name,
                            photoUrl = peer?.photoUrl ?: contact.matchedPhotoUrl,
                            sizeDp = 44
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                contact.phoneNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.startCall(targetUid, contact.name, CallType.AUDIO)
                            }
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Audio call ${contact.name}")
                        }
                        IconButton(
                            onClick = {
                                viewModel.startCall(targetUid, contact.name, CallType.VIDEO)
                            }
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Video call ${contact.name}")
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Add a contact by phone number from Chats to call them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text(
                text = "Recent Calls",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        when (callsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(callsState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val calls = callsState.data
                if (calls.isEmpty()) {
                    item {
                        Text(
                            text = "No calls yet. Start an audio or video call above!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(calls, key = { it.id }) { call ->
                        val outgoing = call.callerId == viewModel.currentUserId
                        val peerName = if (outgoing) call.calleeName else call.callerName
                        val isVideo = call.callType == CallType.VIDEO.name
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(name = peerName, sizeDp = 42)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(peerName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${if (outgoing) "Outgoing" else "Incoming"} • ${call.status.lowercase()} • ${formatTimestampShort(call.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val peerId = if (outgoing) call.calleeId else call.callerId
                                        viewModel.startCall(
                                            calleeId = peerId,
                                            calleeName = peerName,
                                            callType = if (isVideo) CallType.VIDEO else CallType.AUDIO,
                                            chatId = call.chatId
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isVideo) Icons.Filled.Videocam else Icons.Filled.Call,
                                        contentDescription = "Call back $peerName",
                                        tint = MaterialTheme.colorScheme.primary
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

@Composable
fun ActiveCallScreen(
    call: CallSession,
    viewModel: MainViewModel,
    onHangUp: () -> Unit
) {
    BackHandler(onBack = onHangUp)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isVideo = call.callType == CallType.VIDEO.name
    val isBennieCall = AiAssistant.isAiCallId(call.calleeId) ||
        AiAssistant.isAiCallId(call.callerId)
    val callAssistant = remember(call.calleeId, call.callerId) {
        if (AiAssistant.isAiCallId(call.calleeId)) AiAssistant.fromRaw(call.calleeId)
        else AiAssistant.fromRaw(call.callerId)
    }
    LaunchedEffect(isBennieCall, callAssistant) {
        if (isBennieCall) {
            viewModel.selectAssistant(callAssistant)
        }
    }
    val peerName = if (call.callerId == viewModel.currentUserId) call.calleeName else call.callerName

    var micMuted by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(isVideo || isBennieCall) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var bennieVoicePrompt by remember { mutableStateOf("") }
    val bennieMessages by viewModel.bennieDirectMessages.collectAsStateWithLifecycle()

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMicPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPerm = results[Manifest.permission.CAMERA] ?: hasCameraPerm
        hasMicPerm = results[Manifest.permission.RECORD_AUDIO] ?: hasMicPerm
    }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }

    LaunchedEffect(Unit) {
        val needed = buildList {
            if (!hasMicPerm) add(Manifest.permission.RECORD_AUDIO)
            if (isVideo && !hasCameraPerm) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    LaunchedEffect(speakerOn, micMuted) {
        audioManager?.let { am ->
            am.isMicrophoneMute = micMuted
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = speakerOn
        }
    }

    LaunchedEffect(call.id) {
        while (true) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
            audioManager?.let { am ->
                am.isMicrophoneMute = false
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141414), Color(0xFF000000))
                )
            )
            .safeDrawingPadding()
    ) {
        if (isVideo && hasCameraPerm) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                update = { previewView ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                    cameraProviderFuture.addListener({
                        val provider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val selector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        try {
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, selector, preview)
                        } catch (_: Exception) {
                        }
                    }, ContextCompat.getMainExecutor(context))
                },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(16.dp))
                if (isBennieCall) {
                    AssistantAvatar(assistant = callAssistant, sizeDp = 96)
                } else {
                    UserAvatar(name = peerName, sizeDp = 96)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = peerName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                val durationStr = String.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    elapsedSec / 60,
                    elapsedSec % 60
                )
                Text(
                    text = if (call.status == CallStatus.RINGING.name) {
                        "Ringing… ($durationStr)"
                    } else {
                        "${if (isVideo) "Video" else "Audio"} Call • $durationStr"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD4D4D4)
                )
            }

            if (isBennieCall) {
                Surface(
                    color = Color(0xCC161616),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val lastBennie = bennieMessages.lastOrNull { it.fromBennie && it.assistant == callAssistant }
                        Text(
                            text = lastBennie?.text?.ifBlank { "${callAssistant.displayName} is thinking…" }
                                ?: "Speak or type below — ${callAssistant.displayName} replies aloud!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = bennieVoicePrompt,
                                onValueChange = { bennieVoicePrompt = it },
                                placeholder = { Text("Ask ${callAssistant.displayName} on call…") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    val p = bennieVoicePrompt.trim()
                                    if (p.isNotEmpty()) {
                                        bennieVoicePrompt = ""
                                        viewModel.sendToMrBennieDirect(p, callAssistant) { reply ->
                                            if (ttsReady) {
                                                tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "call_bennie")
                                            }
                                        }
                                    }
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Ask on call")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { micMuted = !micMuted },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (micMuted) Color.White else Color.White.copy(alpha = 0.2f),
                        contentColor = if (micMuted) Color.Black else Color.White
                    ),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = "Toggle mute"
                    )
                }

                IconButton(
                    onClick = { speakerOn = !speakerOn },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (speakerOn) Color.White else Color.White.copy(alpha = 0.2f),
                        contentColor = if (speakerOn) Color.Black else Color.White
                    ),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Toggle speaker"
                    )
                }

                if (isVideo) {
                    IconButton(
                        onClick = { useFrontCamera = !useFrontCamera },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera")
                    }
                }

                IconButton(
                    onClick = onHangUp,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = CallDeclineRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("end_call_button")
                ) {
                    Icon(Icons.Filled.CallEnd, contentDescription = "End call")
                }
            }
        }
    }
}

@Composable
fun IncomingCallBanner(
    call: CallSession,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Surface(
        color = Color(0xFF121212),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(name = call.callerName, sizeDp = 44)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = call.callerName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Incoming ${call.callType.lowercase()} call…",
                    color = Color(0xFFD4D4D4),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            IconButton(
                onClick = onDecline,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = CallDeclineRed,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Filled.CallEnd, contentDescription = "Decline call")
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onAccept,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = CallAcceptGreen,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Filled.Call, contentDescription = "Accept call")
            }
        }
    }
}
