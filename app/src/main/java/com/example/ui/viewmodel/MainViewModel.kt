package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AiResponseState
import com.example.core.SecurityUtils
import com.example.core.UiState
import com.example.data.model.AiAssistant
import com.example.data.model.AppThemeStyle
import com.example.data.model.AudienceVisibility
import com.example.data.model.BatBukSticker
import com.example.data.model.BennieLocalMessage
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.Community
import com.example.data.model.MessageKind
import com.example.data.model.PremiumPlan
import com.example.data.model.PrivacyVisibility
import com.example.data.model.PrivateUserInfo
import com.example.data.model.PublicUserProfile
import com.example.data.model.StoryKind
import com.example.data.model.StoryPost
import com.example.data.model.StoryVisibility
import com.example.data.model.TypingIndicator
import com.example.data.model.UserContact
import com.example.data.model.UserNote
import com.example.data.repository.ChatRepository
import com.example.data.repository.MrBennieAiRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val chatRepository: ChatRepository,
    private val aiRepository: MrBennieAiRepository,
    val currentUserId: String,
    val currentUserName: String,
    val currentUserPhotoUrl: String?
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tagLabel: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tagLabel", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $tagLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val privateInfoState: StateFlow<UiState<PrivateUserInfo?>> =
        chatRepository.observeMyPrivateInfo().toUiStateFlow("account")

    val contactsState: StateFlow<UiState<List<UserContact>>> =
        chatRepository.observeMyContacts().toUiStateFlow("saved contacts")

    val myChatsState: StateFlow<UiState<List<ChatRoom>>> =
        chatRepository.observeMyChats().toUiStateFlow("chats")

    val publicGroupsState: StateFlow<UiState<List<ChatRoom>>> =
        chatRepository.observePublicGroups().toUiStateFlow("public groups")

    val usersState: StateFlow<UiState<List<PublicUserProfile>>> =
        chatRepository.observeDiscoverableUsers().toUiStateFlow("contacts")

    val communitiesState: StateFlow<UiState<List<Community>>> =
        chatRepository.observeCommunities().toUiStateFlow("communities")

    val storiesState: StateFlow<UiState<List<StoryPost>>> =
        chatRepository.observeActiveStories().toUiStateFlow("stories")

    val notesState: StateFlow<UiState<List<UserNote>>> =
        chatRepository.observeActiveNotes().toUiStateFlow("notes")

    val callsState: StateFlow<UiState<List<CallSession>>> =
        chatRepository.observeCalls().toUiStateFlow("calls")

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _selectedChatId
            .flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    chatRepository.observeMessages(chatId)
                        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing messages for $chatId", rootError)
                            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load messages"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val activeTypingIndicatorsState: StateFlow<UiState<List<TypingIndicator>>> =
        _selectedChatId
            .flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    chatRepository.observeTypingIndicators(chatId)
                        .map<List<TypingIndicator>, UiState<List<TypingIndicator>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing typing indicators for $chatId", rootError)
                            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load typing indicators"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    private val _selectedAssistant = MutableStateFlow(AiAssistant.MR_BENNIE)
    val selectedAssistant: StateFlow<AiAssistant> = _selectedAssistant.asStateFlow()

    private val _assistantChats = MutableStateFlow(
        mapOf(
            AiAssistant.MR_BENNIE to listOf(
                BennieLocalMessage(
                    id = "welcome_bennie",
                    fromBennie = true,
                    text = "Hello $currentUserName! I'm Mr. Bennie, your BatBuk concierge. Welcome!\n\n" +
                        "As we get started, let me introduce my three amazing co-assistants:\n" +
                        "• Mr. Tommie — sharp with tech, planning, and fast problem-solving.\n" +
                        "• Jantie — warm, thoughtful, and creative for captions, advice, and heartfelt messages.\n" +
                        "• Danniela — brilliant, poised, and intellectual for deep research, study help, and sharp strategy.\n\n" +
                        "Tap any of us above to chat or voice-call, or tag @MrBennie, @MrTommie, @Jantie, or @Danniela in any group chat!",
                    timestampLabel = currentTimeLabel(),
                    assistant = AiAssistant.MR_BENNIE
                )
            ),
            AiAssistant.MR_TOMMIE to listOf(
                BennieLocalMessage(
                    id = "welcome_tommie",
                    fromBennie = true,
                    text = "Hey $currentUserName! I'm Mr. Tommie, working alongside Mr. Bennie, Jantie, and Danniela. Need help planning your week, solving tech questions, or brainstorming fast? I've got you!",
                    timestampLabel = currentTimeLabel(),
                    assistant = AiAssistant.MR_TOMMIE
                )
            ),
            AiAssistant.JANTIE to listOf(
                BennieLocalMessage(
                    id = "welcome_jantie",
                    fromBennie = true,
                    text = "As-salamu alaykum and hello, $currentUserName! I'm Jantie, part of Mr. Bennie's assistant team. Ask me for thoughtful advice, story captions, kind replies, or creative inspiration anytime.",
                    timestampLabel = currentTimeLabel(),
                    assistant = AiAssistant.JANTIE
                )
            ),
            AiAssistant.DANNIELA to listOf(
                BennieLocalMessage(
                    id = "welcome_danniela",
                    fromBennie = true,
                    text = "Hello $currentUserName! I'm Danniela, proud to collaborate with Mr. Bennie, Mr. Tommie, and Jantie. Whenever you want deep insights, clear breakdowns of complex ideas, research help, or sharp strategy, I'm right here.",
                    timestampLabel = currentTimeLabel(),
                    assistant = AiAssistant.DANNIELA
                )
            )
        )
    )

    val bennieDirectMessages: StateFlow<List<BennieLocalMessage>> = combine(
        _selectedAssistant,
        _assistantChats
    ) { assistant, chats ->
        chats[assistant].orEmpty()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = _assistantChats.value[AiAssistant.MR_BENNIE].orEmpty()
    )

    fun selectAssistant(assistant: AiAssistant) {
        _selectedAssistant.value = assistant
    }

    private val _activeCallSession = MutableStateFlow<CallSession?>(null)
    val activeCallSession: StateFlow<CallSession?> = _activeCallSession.asStateFlow()

    private val _isAppUnlocked = MutableStateFlow(false)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    private var lastBackgroundedAtMs: Long = 0L
    private var activeTypingTarget: Pair<String, List<String>>? = null
    private var lastTypingSentAtMs: Long = 0L
    private var lastTypingFlag: Boolean = false

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    fun selectChat(chatId: String?) {
        val prevTarget = activeTypingTarget
        if (prevTarget != null && prevTarget.first != chatId) {
            clearTypingTarget(prevTarget)
        }
        _selectedChatId.value = chatId
    }

    fun startDirectChat(otherUser: PublicUserProfile, onOpened: (String) -> Unit) {
        viewModelScope.launch {
            val currentList = (myChatsState.value as? UiState.Success)?.data.orEmpty()
            chatRepository.createDirectChat(otherUser, currentList)
                .onSuccess { chatId ->
                    _selectedChatId.value = chatId
                    onOpened(chatId)
                }
                .onFailure { emitError(it, "Could not start chat.") }
        }
    }

    fun createGroup(
        title: String,
        description: String,
        emoji: String,
        memberUids: List<String>,
        communityId: String? = null,
        publicGroup: Boolean = false,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            chatRepository.createGroupChat(
                title = title,
                description = description,
                emoji = emoji,
                selectedMemberUids = memberUids,
                communityId = communityId,
                publicGroup = publicGroup
            ).onSuccess { chatId ->
                _selectedChatId.value = chatId
                onCreated(chatId)
            }.onFailure { emitError(it, "Could not create group.") }
        }
    }

    fun createChannel(
        title: String,
        description: String,
        category: String,
        emoji: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            chatRepository.createGroupChat(
                title = title,
                description = description,
                emoji = emoji,
                selectedMemberUids = emptyList(),
                communityId = null,
                publicGroup = true,
                announcementOnly = true,
                channelCategory = category.ifBlank { "General" }
            ).onSuccess { chatId ->
                _toastEvents.tryEmit("Channel created!")
                _selectedChatId.value = chatId
                onCreated(chatId)
            }.onFailure { emitError(it, "Could not create channel.") }
        }
    }

    fun joinPublicGroup(chat: ChatRoom, onJoined: () -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.joinPublicGroup(chat)
                .onSuccess {
                    _toastEvents.tryEmit("Joined ${chat.title}")
                    onJoined()
                }
                .onFailure { emitError(it, "Could not join group.") }
        }
    }

    fun toggleGroupAi(chat: ChatRoom) {
        viewModelScope.launch {
            chatRepository.toggleGroupAi(chat, !chat.aiEnabled)
                .onSuccess {
                    val stateText = if (!chat.aiEnabled) "enabled" else "paused"
                    _toastEvents.tryEmit("Mr. Bennie $stateText in ${chat.title}")
                }
                .onFailure { emitError(it, "Unable to update AI setting.") }
        }
    }

    fun sendTextOrAiInChat(
        chat: ChatRoom,
        rawText: String,
        replyTo: ChatMessage? = null
    ) {
        val clean = rawText.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val result = chatRepository.sendMessage(
                chat = chat,
                senderDisplayName = currentUserName,
                kind = MessageKind.TEXT,
                text = clean,
                replyTo = replyTo
            )
            if (result.isFailure) {
                emitError(result.exceptionOrNull(), "Failed to send message.")
                return@launch
            }
            val targetAssistant = when {
                clean.contains("@MrTommie", ignoreCase = true) ||
                    clean.contains("@tommie", ignoreCase = true) ||
                    clean.startsWith("/tommie", ignoreCase = true) -> AiAssistant.MR_TOMMIE
                clean.contains("@Jantie", ignoreCase = true) ||
                    clean.contains("@jantie", ignoreCase = true) ||
                    clean.startsWith("/jantie", ignoreCase = true) -> AiAssistant.JANTIE
                clean.contains("@Danniela", ignoreCase = true) ||
                    clean.contains("@danniela", ignoreCase = true) ||
                    clean.startsWith("/danniela", ignoreCase = true) -> AiAssistant.DANNIELA
                clean.contains("@MrBennie", ignoreCase = true) ||
                    clean.contains("@bennie", ignoreCase = true) ||
                    clean.startsWith("/bennie", ignoreCase = true) -> AiAssistant.MR_BENNIE
                else -> null
            }
            if (chat.aiEnabled && targetAssistant != null) {
                val prompt = clean
                    .replace(
                        Regex(
                            "@MrBennie|@bennie|@MrTommie|@tommie|@Jantie|@jantie|@Danniela|@danniela",
                            RegexOption.IGNORE_CASE
                        ),
                        ""
                    )
                    .replace(Regex("^/(bennie|tommie|jantie|danniela)", RegexOption.IGNORE_CASE), "")
                    .trim()
                    .ifEmpty { "Summarize the recent messages and help out." }
                askMrBennieInChat(chat = chat, prompt = prompt, replyTo = replyTo, assistant = targetAssistant)
            }
        }
    }

    fun askMrBennieInChat(
        chat: ChatRoom,
        prompt: String,
        replyTo: ChatMessage? = null,
        assistant: AiAssistant = AiAssistant.MR_BENNIE
    ) {
        if (!chat.aiEnabled) {
            _toastEvents.tryEmit("AI assistants are disabled for this group.")
            return
        }
        viewModelScope.launch {
            val recentMessages = (activeMessagesState.value as? UiState.Success)?.data.orEmpty()
            _aiState.value = AiResponseState.Loading
            var finalReply = ""
            try {
                aiRepository.streamGroupReply(
                    chatTitle = chat.title,
                    userPrompt = prompt,
                    recentMessages = recentMessages,
                    assistant = assistant
                ).collect { accumulated ->
                    finalReply = accumulated
                    _aiState.value = AiResponseState.Streaming(accumulated, chat.id)
                }
                if (finalReply.isNotBlank()) {
                    chatRepository.sendMessage(
                        chat = chat,
                        senderDisplayName = assistant.displayName,
                        kind = MessageKind.AI_BENNIE,
                        text = finalReply,
                        replyTo = replyTo
                    ).onFailure { emitError(it, "${assistant.displayName} answered, but failed to post.") }
                    _aiState.value = AiResponseState.Success(finalReply)
                }
            } catch (e: TimeoutCancellationException) {
                _aiState.value = AiResponseState.Error("${assistant.displayName} timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.value = AiResponseState.Error(
                    e.localizedMessage ?: "${assistant.displayName} could not respond right now."
                )
            }
        }
    }

    fun sendVoiceNote(
        chat: ChatRoom,
        base64Audio: String,
        durationMs: Long,
        waveformPeaks: List<Long>,
        replyTo: ChatMessage? = null
    ) {
        viewModelScope.launch {
            chatRepository.sendMessage(
                chat = chat,
                senderDisplayName = currentUserName,
                kind = MessageKind.VOICE_NOTE,
                text = "Voice note (${(durationMs / 1000L).coerceAtLeast(1L)}s)",
                audioBase64 = base64Audio,
                audioDurationMs = durationMs,
                waveformPeaks = waveformPeaks,
                replyTo = replyTo
            ).onFailure { emitError(it, "Could not send voice note.") }
        }
    }

    fun sendImageMessage(
        chat: ChatRoom,
        imageBase64: String,
        caption: String,
        replyTo: ChatMessage? = null
    ) {
        viewModelScope.launch {
            chatRepository.sendMessage(
                chat = chat,
                senderDisplayName = currentUserName,
                kind = MessageKind.IMAGE,
                text = caption.ifBlank { "Photo" },
                imageBase64 = imageBase64,
                replyTo = replyTo
            ).onFailure { emitError(it, "Could not send photo.") }
        }
    }

    fun sendStickerMessage(
        chat: ChatRoom,
        sticker: BatBukSticker,
        replyTo: ChatMessage? = null
    ) {
        if (sticker.premiumRequired && !isPremiumActiveNow()) {
            _toastEvents.tryEmit("Unlock GoldenBat Stickers with your 1-Month Free Trial in Settings!")
            return
        }
        viewModelScope.launch {
            chatRepository.sendMessage(
                chat = chat,
                senderDisplayName = currentUserName,
                kind = MessageKind.TEXT,
                text = sticker.toMessageTag(),
                replyTo = replyTo
            ).onFailure { emitError(it, "Could not send sticker.") }
        }
    }

    fun isPremiumActiveNow(): Boolean {
        val info = (privateInfoState.value as? UiState.Success)?.data ?: return false
        return info.hasActivePremium()
    }

    fun isGhostModeActiveNow(): Boolean {
        val info = (privateInfoState.value as? UiState.Success)?.data ?: return false
        return info.hasActivePremium() && info.ghostModeEnabled
    }

    fun deleteMessage(chatId: String, messageId: String) {
        viewModelScope.launch {
            chatRepository.deleteMessage(chatId, messageId)
                .onFailure { emitError(it, "Could not delete message.") }
        }
    }

    fun sendToMrBennieDirect(
        prompt: String,
        assistant: AiAssistant = _selectedAssistant.value,
        onFinishedReply: (String) -> Unit = {}
    ) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        val userMsg = BennieLocalMessage(
            id = "u_${System.currentTimeMillis()}",
            fromBennie = false,
            text = clean,
            timestampLabel = currentTimeLabel(),
            assistant = assistant
        )
        val priorHistory = _assistantChats.value[assistant].orEmpty()
        val placeholderId = "b_${System.currentTimeMillis() + 1}"
        val updatedStart = priorHistory + userMsg + BennieLocalMessage(
            id = placeholderId,
            fromBennie = true,
            text = "",
            timestampLabel = currentTimeLabel(),
            streaming = true,
            assistant = assistant
        )
        _assistantChats.value = _assistantChats.value + (assistant to updatedStart)
        _aiState.value = AiResponseState.Loading

        viewModelScope.launch {
            var latestText = ""
            try {
                aiRepository.streamDirectReply(clean, priorHistory, assistant).collect { partial ->
                    latestText = partial
                    _aiState.value = AiResponseState.Streaming(partial, null)
                    val currentList = _assistantChats.value[assistant].orEmpty()
                    _assistantChats.value = _assistantChats.value + (
                        assistant to currentList.map { msg ->
                            if (msg.id == placeholderId) msg.copy(text = partial, streaming = true) else msg
                        }
                    )
                }
                val currentList = _assistantChats.value[assistant].orEmpty()
                _assistantChats.value = _assistantChats.value + (
                    assistant to currentList.map { msg ->
                        if (msg.id == placeholderId) msg.copy(text = latestText, streaming = false) else msg
                    }
                )
                _aiState.value = AiResponseState.Success(latestText)
                onFinishedReply(latestText)
            } catch (e: TimeoutCancellationException) {
                val msg = "Timed out waiting for ${assistant.displayName}. Please try again."
                replaceStreamingPlaceholderWithError(assistant, placeholderId, msg)
                _aiState.value = AiResponseState.Error(msg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "${assistant.displayName} is unavailable right now."
                replaceStreamingPlaceholderWithError(assistant, placeholderId, msg)
                _aiState.value = AiResponseState.Error(msg)
            }
        }
    }

    private fun replaceStreamingPlaceholderWithError(
        assistant: AiAssistant,
        placeholderId: String,
        errorText: String
    ) {
        val currentList = _assistantChats.value[assistant].orEmpty()
        _assistantChats.value = _assistantChats.value + (
            assistant to currentList.map { msg ->
                if (msg.id == placeholderId) {
                    msg.copy(text = "Sorry, I ran into an issue: $errorText", streaming = false)
                } else {
                    msg
                }
            }
        )
    }

    fun clearAiError() {
        _aiState.value = AiResponseState.Idle
    }

    fun createCommunity(name: String, description: String, emoji: String, onCreated: () -> Unit) {
        viewModelScope.launch {
            chatRepository.createCommunity(name, description, emoji)
                .onSuccess {
                    _toastEvents.tryEmit("Community \"$name\" created!")
                    onCreated()
                }
                .onFailure { emitError(it, "Could not create community.") }
        }
    }

    fun joinCommunity(community: Community) {
        viewModelScope.launch {
            chatRepository.joinCommunity(community)
                .onSuccess { _toastEvents.tryEmit("Joined ${community.name}") }
                .onFailure { emitError(it, "Could not join community.") }
        }
    }

    fun postTextStory(
        caption: String,
        backgroundHex: String,
        closeFriendsOnly: Boolean = false,
        onPosted: () -> Unit
    ) {
        val audience = if (closeFriendsOnly) AudienceVisibility.CLOSE_FRIENDS else AudienceVisibility.EVERYONE
        val closeFriends = if (closeFriendsOnly) {
            (privateInfoState.value as? UiState.Success)?.data?.closeFriendUids.orEmpty()
        } else {
            emptyList()
        }
        viewModelScope.launch {
            chatRepository.postStory(
                authorName = currentUserName,
                authorPhotoUrl = currentUserPhotoUrl,
                kind = StoryKind.TEXT,
                caption = caption,
                backgroundHex = backgroundHex,
                audience = audience,
                allowedViewerUids = closeFriends
            ).onSuccess {
                _toastEvents.tryEmit(if (closeFriendsOnly) "Close Friends story posted!" else "Story posted!")
                onPosted()
            }.onFailure { emitError(it, "Could not post story.") }
        }
    }

    fun postImageStory(
        imageBase64: String,
        caption: String,
        closeFriendsOnly: Boolean = false,
        onPosted: () -> Unit
    ) {
        val audience = if (closeFriendsOnly) AudienceVisibility.CLOSE_FRIENDS else AudienceVisibility.EVERYONE
        val closeFriends = if (closeFriendsOnly) {
            (privateInfoState.value as? UiState.Success)?.data?.closeFriendUids.orEmpty()
        } else {
            emptyList()
        }
        viewModelScope.launch {
            chatRepository.postStory(
                authorName = currentUserName,
                authorPhotoUrl = currentUserPhotoUrl,
                kind = StoryKind.IMAGE,
                caption = caption,
                backgroundHex = "#0B3B36",
                imageBase64 = imageBase64,
                audience = audience,
                allowedViewerUids = closeFriends
            ).onSuccess {
                _toastEvents.tryEmit("Photo story posted!")
                onPosted()
            }.onFailure { emitError(it, "Could not post photo story.") }
        }
    }

    fun postVideoStory(
        videoBase64: String,
        thumbnailBase64: String?,
        caption: String,
        closeFriendsOnly: Boolean = false,
        onPosted: () -> Unit
    ) {
        val audience = if (closeFriendsOnly) AudienceVisibility.CLOSE_FRIENDS else AudienceVisibility.EVERYONE
        val closeFriends = if (closeFriendsOnly) {
            (privateInfoState.value as? UiState.Success)?.data?.closeFriendUids.orEmpty()
        } else {
            emptyList()
        }
        viewModelScope.launch {
            chatRepository.postStory(
                authorName = currentUserName,
                authorPhotoUrl = currentUserPhotoUrl,
                kind = StoryKind.VIDEO,
                caption = caption,
                backgroundHex = "#1A0A10",
                imageBase64 = thumbnailBase64,
                videoBase64 = videoBase64,
                audience = audience,
                allowedViewerUids = closeFriends
            ).onSuccess {
                _toastEvents.tryEmit("Video story posted!")
                onPosted()
            }.onFailure { emitError(it, "Could not post video story.") }
        }
    }

    fun markStoryViewed(story: StoryPost) {
        if (isGhostModeActiveNow()) return
        viewModelScope.launch {
            chatRepository.markStoryViewed(story)
        }
    }

    fun toggleLikeStory(story: StoryPost) {
        viewModelScope.launch {
            chatRepository.toggleLikeStory(story)
                .onFailure { emitError(it, "Could not update story like.") }
        }
    }

    fun postNote(
        text: String,
        emoji: String,
        closeFriendsOnly: Boolean,
        onDone: () -> Unit = {}
    ) {
        val audience = if (closeFriendsOnly) AudienceVisibility.CLOSE_FRIENDS else AudienceVisibility.EVERYONE
        val closeFriends = if (closeFriendsOnly) {
            (privateInfoState.value as? UiState.Success)?.data?.closeFriendUids.orEmpty()
        } else {
            emptyList()
        }
        viewModelScope.launch {
            chatRepository.postNote(
                authorName = currentUserName,
                authorPhotoUrl = currentUserPhotoUrl,
                text = text,
                emoji = emoji,
                audience = audience,
                allowedViewerUids = closeFriends
            ).onSuccess {
                _toastEvents.tryEmit("Note shared for 24h")
                onDone()
            }.onFailure { emitError(it, "Could not share note.") }
        }
    }

    fun deleteMyNote(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.deleteMyNote()
                .onSuccess {
                    _toastEvents.tryEmit("Note cleared")
                    onDone()
                }
                .onFailure { emitError(it, "Could not clear note.") }
        }
    }

    fun toggleCloseFriend(targetUid: String) {
        val current = (privateInfoState.value as? UiState.Success)?.data?.closeFriendUids.orEmpty()
        val adding = targetUid !in current
        val updated = if (adding) {
            (current + targetUid).distinct().take(100)
        } else {
            current.filterNot { it == targetUid }
        }
        viewModelScope.launch {
            chatRepository.updateCloseFriends(updated)
                .onSuccess {
                    _toastEvents.tryEmit(if (adding) "Added to Close Friends" else "Removed from Close Friends")
                }
                .onFailure { emitError(it, "Could not update Close Friends.") }
        }
    }

    fun setPresenceOnline(online: Boolean) {
        val effectiveOnline = if (isGhostModeActiveNow()) false else online
        viewModelScope.launch {
            chatRepository.setPresenceOnline(effectiveOnline)
        }
    }

    fun setTyping(chat: ChatRoom, isTyping: Boolean) {
        setTyping(chat.id, chat.memberUids, isTyping)
    }

    fun setTyping(chatId: String, memberUids: List<String>, isTyping: Boolean) {
        val effectiveTyping = if (isGhostModeActiveNow()) false else isTyping
        val now = System.currentTimeMillis()
        if (effectiveTyping) {
            val sameChat = activeTypingTarget?.first == chatId
            if (sameChat && lastTypingFlag && (now - lastTypingSentAtMs) < TYPING_HEARTBEAT_THROTTLE_MS) {
                return
            }
            activeTypingTarget = chatId to memberUids
            lastTypingFlag = true
            lastTypingSentAtMs = now
        } else {
            val hadActiveForChat = activeTypingTarget?.first == chatId && lastTypingFlag
            if (!hadActiveForChat) {
                return
            }
            activeTypingTarget = null
            lastTypingFlag = false
            lastTypingSentAtMs = 0L
        }
        viewModelScope.launch {
            chatRepository.setTyping(
                chatId = chatId,
                memberUids = memberUids,
                displayName = currentUserName,
                isTyping = effectiveTyping
            )
        }
    }

    private fun clearTypingTarget(target: Pair<String, List<String>>) {
        activeTypingTarget = null
        lastTypingFlag = false
        lastTypingSentAtMs = 0L
        viewModelScope.launch {
            chatRepository.setTyping(
                chatId = target.first,
                memberUids = target.second,
                displayName = currentUserName,
                isTyping = false
            )
        }
    }

    fun activatePremiumPlan(plan: PremiumPlan) {
        val existingInfo = (privateInfoState.value as? UiState.Success)?.data
        val alreadyClaimedTrial = existingInfo?.trialClaimed == true
        if (plan == PremiumPlan.TRIAL_1M && alreadyClaimedTrial) {
            _toastEvents.tryEmit("Your 1-Month Free Trial was already used. Pick a plan below.")
            return
        }
        viewModelScope.launch {
            chatRepository.activatePremiumPlan(plan, alreadyClaimedTrial)
                .onSuccess {
                    val message = when (plan) {
                        PremiumPlan.FREE -> "Switched to Standard Free plan"
                        PremiumPlan.TRIAL_1M -> "1-Month Free Trial activated! Welcome to BatBuk GoldenBat."
                        PremiumPlan.MONTHLY_10 -> "Monthly GoldenBat ($10/mo) activated!"
                        PremiumPlan.QUARTER_50 -> "4-Month GoldenBat ($50) activated!"
                        PremiumPlan.YEARLY_150 -> "Annual GoldenBat ($150/yr) activated!"
                    }
                    _toastEvents.tryEmit(message)
                }
                .onFailure { emitError(it, "Could not update premium membership.") }
        }
    }

    fun selectThemeStyle(theme: AppThemeStyle) {
        if (theme.premiumRequired && !isPremiumActiveNow()) {
            _toastEvents.tryEmit("Start your 1-Month Free Trial to unlock ${theme.title}!")
            return
        }
        viewModelScope.launch {
            chatRepository.updateSelectedTheme(theme)
                .onSuccess { _toastEvents.tryEmit("${theme.title} applied") }
                .onFailure { emitError(it, "Could not change theme.") }
        }
    }

    fun toggleGhostMode(enabled: Boolean) {
        if (enabled && !isPremiumActiveNow()) {
            _toastEvents.tryEmit("Ghost Mode is a GoldenBat feature. Start your 1-Month Free Trial!")
            return
        }
        if (enabled) {
            activeTypingTarget?.let { clearTypingTarget(it) }
        }
        viewModelScope.launch {
            chatRepository.updateGhostMode(enabled)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (enabled) "Ghost Mode ON — online status, typing & story views hidden"
                        else "Ghost Mode OFF"
                    )
                }
                .onFailure { emitError(it, "Could not update Ghost Mode.") }
        }
    }

    fun setDisappearingMessages(chat: ChatRoom, hours: Long) {
        viewModelScope.launch {
            chatRepository.setDisappearingMessages(chat, hours)
                .onSuccess {
                    val label = when (hours) {
                        0L -> "Disappearing messages turned off"
                        24L -> "Messages will disappear after 24 hours"
                        168L -> "Messages will disappear after 7 days"
                        else -> "Disappearing timer updated (${hours}h)"
                    }
                    _toastEvents.tryEmit(label)
                }
                .onFailure { emitError(it, "Could not update disappearing messages.") }
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun startCall(
        calleeId: String,
        calleeName: String,
        callType: CallType,
        chatId: String? = null
    ) {
        viewModelScope.launch {
            chatRepository.startCall(calleeId, calleeName, callType, chatId)
                .onSuccess { session ->
                    _activeCallSession.value = session
                }
                .onFailure { emitError(it, "Could not start call.") }
        }
    }

    fun acceptIncomingCall(call: CallSession) {
        viewModelScope.launch {
            chatRepository.updateCallStatus(call.id, CallStatus.CONNECTED)
                .onSuccess {
                    _activeCallSession.value = call.copy(status = CallStatus.CONNECTED.name)
                }
                .onFailure { emitError(it, "Could not accept call.") }
        }
    }

    fun declineIncomingCall(call: CallSession) {
        viewModelScope.launch {
            chatRepository.updateCallStatus(call.id, CallStatus.DECLINED)
            if (_activeCallSession.value?.id == call.id) {
                _activeCallSession.value = null
            }
        }
    }

    fun endActiveCall(call: CallSession) {
        viewModelScope.launch {
            if (call.status == CallStatus.RINGING.name || call.status == CallStatus.CONNECTED.name) {
                chatRepository.updateCallStatus(call.id, CallStatus.ENDED)
            }
            _activeCallSession.value = null
        }
    }

    fun updateProfile(displayName: String, about: String, onDone: () -> Unit) {
        viewModelScope.launch {
            chatRepository.updateMyProfile(displayName, about)
                .onSuccess {
                    _toastEvents.tryEmit("Profile updated")
                    onDone()
                }
                .onFailure { emitError(it, "Failed to update profile.") }
        }
    }

    fun completePhoneOnboarding(
        normalizedPhone: String,
        displayName: String,
        about: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            chatRepository.registerPhoneNumber(normalizedPhone, displayName, about)
                .onSuccess {
                    _isAppUnlocked.value = true
                    _toastEvents.tryEmit("Phone number linked!")
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.localizedMessage ?: "Failed to link phone number.")
                }
        }
    }

    fun addContact(
        name: String,
        countryCode: String,
        rawPhone: String,
        onDone: (UserContact) -> Unit
    ) {
        val normalized = SecurityUtils.normalizePhoneNumber(countryCode, rawPhone)
        viewModelScope.launch {
            chatRepository.addOrUpdateContact(name, normalized)
                .onSuccess { saved ->
                    val statusMsg = if (saved.registered) {
                        "${saved.name} is on BatBuk!"
                    } else {
                        "${saved.name} saved. Invite them when ready."
                    }
                    _toastEvents.tryEmit(statusMsg)
                    onDone(saved)
                }
                .onFailure { emitError(it, "Could not save contact.") }
        }
    }

    fun refreshContact(contact: UserContact) {
        viewModelScope.launch {
            chatRepository.refreshContactRegistration(contact)
                .onSuccess { registered ->
                    _toastEvents.tryEmit(
                        if (registered) "${contact.name} joined BatBuk!"
                        else "${contact.name} has not joined yet."
                    )
                }
                .onFailure { emitError(it, "Failed to refresh contact.") }
        }
    }

    fun refreshAllUnregisteredContacts() {
        val contacts = (contactsState.value as? UiState.Success)?.data.orEmpty()
            .filter { !it.registered }
        if (contacts.isEmpty()) {
            _toastEvents.tryEmit("Contacts are up to date")
            return
        }
        viewModelScope.launch {
            var newlyFound = 0
            contacts.forEach { contact ->
                val res = chatRepository.refreshContactRegistration(contact)
                if (res.getOrDefault(false)) newlyFound += 1
            }
            _toastEvents.tryEmit(
                if (newlyFound > 0) "$newlyFound contact(s) found on BatBuk!"
                else "All contacts checked"
            )
        }
    }

    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            chatRepository.deleteContact(contactId)
                .onSuccess { _toastEvents.tryEmit("Contact removed") }
                .onFailure { emitError(it, "Could not remove contact.") }
        }
    }

    fun startChatWithContact(contact: UserContact, onOpened: (String) -> Unit) {
        val matchedUid = contact.matchedUserId
        if (matchedUid.isNullOrBlank()) {
            _toastEvents.tryEmit("${contact.name} is not registered on BatBuk yet.")
            return
        }
        val discoverable = (usersState.value as? UiState.Success)?.data.orEmpty()
        val peer = discoverable.firstOrNull { it.userId == matchedUid }
            ?: PublicUserProfile(
                userId = matchedUid,
                displayName = contact.name,
                photoUrl = contact.matchedPhotoUrl
            )
        startDirectChat(peer, onOpened)
    }

    fun updatePrivacySettings(
        lastSeen: PrivacyVisibility,
        profilePhoto: PrivacyVisibility,
        about: PrivacyVisibility,
        story: StoryVisibility,
        readReceipts: Boolean
    ) {
        viewModelScope.launch {
            chatRepository.updatePrivacySettings(lastSeen, profilePhoto, about, story, readReceipts)
                .onSuccess { _toastEvents.tryEmit("Privacy settings updated") }
                .onFailure { emitError(it, "Failed to save privacy settings.") }
        }
    }

    fun toggleBlockUser(targetUid: String) {
        val currentBlocked = (privateInfoState.value as? UiState.Success)?.data?.blockedUids.orEmpty()
        viewModelScope.launch {
            chatRepository.toggleBlockUser(targetUid, currentBlocked)
                .onSuccess { nowBlocked ->
                    _toastEvents.tryEmit(if (nowBlocked) "Contact blocked" else "Contact unblocked")
                }
                .onFailure { emitError(it, "Could not update block status.") }
        }
    }

    fun enableAppLock(pin: String, timeoutSec: Long, onDone: () -> Unit = {}) {
        val hash = SecurityUtils.hashAppPin(currentUserId, pin)
        viewModelScope.launch {
            chatRepository.updateAppLockSettings(enabled = true, pinHash = hash, timeoutSec = timeoutSec)
                .onSuccess {
                    _isAppUnlocked.value = true
                    _toastEvents.tryEmit("App Password enabled")
                    onDone()
                }
                .onFailure { emitError(it, "Could not enable App Password.") }
        }
    }

    fun updateAppLockTimeout(timeoutSec: Long) {
        val existingHash = (privateInfoState.value as? UiState.Success)?.data?.appPinHash
        viewModelScope.launch {
            chatRepository.updateAppLockSettings(
                enabled = true,
                pinHash = existingHash,
                timeoutSec = timeoutSec
            ).onSuccess {
                _toastEvents.tryEmit("Auto-lock timer updated")
            }.onFailure { emitError(it, "Failed to update timer.") }
        }
    }

    fun disableAppLock(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            chatRepository.updateAppLockSettings(enabled = false, pinHash = null, timeoutSec = 0L)
                .onSuccess {
                    _isAppUnlocked.value = true
                    _toastEvents.tryEmit("App Password turned off")
                    onDone()
                }
                .onFailure { emitError(it, "Could not disable App Password.") }
        }
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = (privateInfoState.value as? UiState.Success)?.data?.appPinHash ?: return false
        return SecurityUtils.hashAppPin(currentUserId, pin) == storedHash
    }

    fun unlockWithPin(pin: String): Boolean {
        val matches = verifyPin(pin)
        if (matches) {
            _isAppUnlocked.value = true
        }
        return matches
    }

    fun lockAppNow() {
        _isAppUnlocked.value = false
    }

    fun onAppBackgrounded() {
        lastBackgroundedAtMs = System.currentTimeMillis()
        activeTypingTarget?.let { clearTypingTarget(it) }
    }

    fun onAppResumed() {
        val info = (privateInfoState.value as? UiState.Success)?.data ?: return
        if (!info.appLockEnabled || info.appPinHash.isNullOrBlank()) return
        if (lastBackgroundedAtMs == 0L) return
        val elapsedMs = System.currentTimeMillis() - lastBackgroundedAtMs
        if (elapsedMs >= info.appLockTimeoutSec * 1000L) {
            _isAppUnlocked.value = false
        }
    }

    private fun emitError(throwable: Throwable?, fallback: String) {
        _toastEvents.tryEmit(throwable?.localizedMessage ?: fallback)
    }

    private fun currentTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val TYPING_HEARTBEAT_THROTTLE_MS = 2200L
    }
}
