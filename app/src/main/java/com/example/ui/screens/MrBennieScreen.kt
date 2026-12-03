package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AiResponseState
import com.example.data.model.AiAssistant
import com.example.data.model.CallType
import com.example.ui.theme.BennieBubbleDark
import com.example.ui.theme.BennieBubbleLight
import com.example.ui.viewmodel.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MrBennieScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onInspectAssistant: (AiAssistant) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val selectedAssistant by viewModel.selectedAssistant.collectAsStateWithLifecycle()
    val messages by viewModel.bennieDirectMessages.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    var voiceReplyEnabled by remember { mutableStateOf(false) }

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

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(selectedAssistant, messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("bennie_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssistantAvatar(
                                assistant = selectedAssistant,
                                sizeDp = 40,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { onInspectAssistant(selectedAssistant) }
                                    .testTag("bennie_header_avatar")
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = selectedAssistant.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedAssistant.roleTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                voiceReplyEnabled = !voiceReplyEnabled
                                if (!voiceReplyEnabled) tts.stop()
                            }
                        ) {
                            Icon(
                                imageVector = if (voiceReplyEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = "Toggle voice readout"
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.startCall(
                                    calleeId = selectedAssistant.callId,
                                    calleeName = "${selectedAssistant.displayName} AI",
                                    callType = CallType.AUDIO
                                )
                            },
                            modifier = Modifier.testTag("call_mr_bennie_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call ${selectedAssistant.displayName}")
                        }
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiAssistant.entries.forEach { assistant ->
                        val isSelected = assistant == selectedAssistant
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.selectAssistant(assistant) }
                                .testTag("assistant_pill_${assistant.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistantAvatar(
                                    assistant = assistant,
                                    sizeDp = 28,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            viewModel.selectAssistant(assistant)
                                            onInspectAssistant(assistant)
                                        }
                                        .testTag("assistant_avatar_${assistant.name.lowercase()}")
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = assistant.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val suggestions = when (selectedAssistant) {
                        AiAssistant.MR_BENNIE -> listOf(
                            "Introduce Mr. Tommie, Jantie & Danniela",
                            "Write a fun group welcome",
                            "Give me 3 weekend hangout ideas",
                            "Help me reply politely"
                        )
                        AiAssistant.MR_TOMMIE -> listOf(
                            "Plan my productive day",
                            "Explain an Android tech tip",
                            "Help brainstorm a project",
                            "Give me quick trivia"
                        )
                        AiAssistant.JANTIE -> listOf(
                            "Draft a poetic story caption",
                            "Write a kind message to a friend",
                            "Share thoughtful encouragement",
                            "Suggest a warm note status"
                        )
                        AiAssistant.DANNIELA -> listOf(
                            "Break down a complex topic simply",
                            "Help me analyze a big decision",
                            "Share a sharp strategic framework",
                            "Quiz me to sharpen my thinking"
                        )
                    }
                    suggestions.forEach { prompt ->
                        AssistChip(
                            onClick = {
                                viewModel.sendToMrBennieDirect(prompt, selectedAssistant) { reply ->
                                    if (voiceReplyEnabled && ttsReady) {
                                        tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "bennie")
                                    }
                                }
                            },
                            label = { Text(prompt) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Ask ${selectedAssistant.displayName} anything…") },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bennie_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val p = input.trim()
                            if (p.isNotEmpty()) {
                                input = ""
                                viewModel.sendToMrBennieDirect(p, selectedAssistant) { reply ->
                                    if (voiceReplyEnabled && ttsReady) {
                                        tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "bennie")
                                    }
                                }
                            }
                        },
                        enabled = input.isNotBlank() && aiState !is AiResponseState.Loading,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bennie_send_button")
                    ) {
                        if (aiState is AiResponseState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send to ${selectedAssistant.displayName}"
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val dark = isSystemInDarkTheme()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(messages, key = { it.id }) { msg ->
                    val bubbleBg = if (msg.fromBennie) {
                        if (dark) BennieBubbleDark else BennieBubbleLight
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    val bubbleTextColor = if (msg.fromBennie) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.fromBennie) Alignment.Start else Alignment.End
                    ) {
                        Surface(
                            color = bubbleBg,
                            tonalElevation = 2.dp,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (msg.fromBennie) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AssistantAvatar(assistant = msg.assistant, sizeDp = 20)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (msg.streaming) {
                                                "${msg.assistant.displayName} • typing…"
                                            } else {
                                                msg.assistant.displayName
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    text = msg.text.ifEmpty { "Thinking…" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = bubbleTextColor
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = msg.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleTextColor.copy(alpha = 0.65f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
