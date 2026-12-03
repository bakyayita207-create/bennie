package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.UiState
import com.example.data.model.AiAssistant
import com.example.data.model.AudienceVisibility
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.ChatRoom
import com.example.data.model.ChatType
import com.example.data.model.PrivacyVisibility
import com.example.data.model.PublicUserProfile
import com.example.data.model.UserContact
import com.example.data.model.UserNote
import com.example.ui.theme.CallAcceptGreen
import com.example.ui.theme.StoryCloseFriendsStar
import com.example.ui.viewmodel.MainViewModel

private enum class HomeDestination {
    CHATS,
    STORIES,
    COMMUNITIES,
    CALLS,
    PROFILE
}

private enum class ActiveOverlayScreen {
    NONE,
    CHAT_DETAIL,
    MR_BENNIE,
    CONTACTS,
    SETTINGS,
    PRIVACY,
    APP_LOCK,
    PREMIUM
}

private enum class ChatFilterChip(val label: String) {
    ALL("All"),
    GROUPS("Groups"),
    CONTACTS("Contacts")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val myChatsState by viewModel.myChatsState.collectAsStateWithLifecycle()
    val publicGroupsState by viewModel.publicGroupsState.collectAsStateWithLifecycle()
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val communitiesState by viewModel.communitiesState.collectAsStateWithLifecycle()
    val storiesState by viewModel.storiesState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val callsState by viewModel.callsState.collectAsStateWithLifecycle()
    val selectedChatId by viewModel.selectedChatId.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCallSession.collectAsStateWithLifecycle()
    val bennieHistory by viewModel.bennieDirectMessages.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var activeOverlay by remember { mutableStateOf(ActiveOverlayScreen.NONE) }
    var spotlightAssistant by remember { mutableStateOf<AiAssistant?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(ChatFilterChip.ALL) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showNewGroupDialog by remember { mutableStateOf(false) }
    var showNewCommunityDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val allUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data.orEmpty()
    val privateInfo = (privateInfoState as? UiState.Success)?.data
    val blockedUids = privateInfo?.blockedUids.orEmpty()
    val myChats = (myChatsState as? UiState.Success)?.data.orEmpty()
    val allCalls = (callsState as? UiState.Success)?.data.orEmpty()
    val incomingRingingCall = allCalls.firstOrNull {
        it.calleeId == viewModel.currentUserId &&
            it.status == CallStatus.RINGING.name &&
            it.callerId !in blockedUids
    }

    val myDisplayName = allUsers
        .firstOrNull { it.userId == viewModel.currentUserId }
        ?.displayName
        ?.takeIf { it.isNotBlank() }
        ?: viewModel.currentUserName

    activeCall?.let { call ->
        ActiveCallScreen(
            call = call,
            viewModel = viewModel,
            onHangUp = { viewModel.endActiveCall(call) }
        )
        return
    }

    spotlightAssistant?.let { chosen ->
        AssistantSpotlightOverlay(
            initialAssistant = chosen,
            userName = myDisplayName,
            onStartChat = { picked ->
                spotlightAssistant = null
                viewModel.selectAssistant(picked)
                activeOverlay = ActiveOverlayScreen.MR_BENNIE
            },
            onStartCall = { picked ->
                spotlightAssistant = null
                viewModel.selectAssistant(picked)
                viewModel.startCall(
                    calleeId = picked.callId,
                    calleeName = "${picked.displayName} AI",
                    callType = CallType.AUDIO
                )
            },
            onDismiss = { spotlightAssistant = null }
        )
        return
    }

    when (activeOverlay) {
        ActiveOverlayScreen.MR_BENNIE -> {
            MrBennieScreen(
                viewModel = viewModel,
                onBack = { activeOverlay = ActiveOverlayScreen.NONE },
                onInspectAssistant = { spotlightAssistant = it }
            )
            return
        }
        ActiveOverlayScreen.CONTACTS -> {
            ContactsScreen(
                viewModel = viewModel,
                onBack = { activeOverlay = ActiveOverlayScreen.NONE },
                onOpenChat = { chatId ->
                    viewModel.selectChat(chatId)
                    activeOverlay = ActiveOverlayScreen.CHAT_DETAIL
                },
                onOpenMrBennie = { activeOverlay = ActiveOverlayScreen.MR_BENNIE },
                onInspectAssistant = { spotlightAssistant = it },
                onCreateGroup = { showNewGroupDialog = true },
                onCreateCommunity = { showNewCommunityDialog = true }
            )
            return
        }
        ActiveOverlayScreen.SETTINGS -> {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { activeOverlay = ActiveOverlayScreen.NONE },
                onOpenPrivacy = { activeOverlay = ActiveOverlayScreen.PRIVACY },
                onOpenAppLock = { activeOverlay = ActiveOverlayScreen.APP_LOCK },
                onOpenContacts = { activeOverlay = ActiveOverlayScreen.CONTACTS },
                onOpenMrBennie = { activeOverlay = ActiveOverlayScreen.MR_BENNIE },
                onOpenPremium = { activeOverlay = ActiveOverlayScreen.PREMIUM }
            )
            return
        }
        ActiveOverlayScreen.PREMIUM -> {
            PremiumSettingsScreen(
                viewModel = viewModel,
                onBack = {
                    activeOverlay = if (currentTab == HomeDestination.PROFILE.ordinal) {
                        ActiveOverlayScreen.NONE
                    } else {
                        ActiveOverlayScreen.SETTINGS
                    }
                }
            )
            return
        }
        ActiveOverlayScreen.PRIVACY -> {
            PrivacySettingsScreen(
                viewModel = viewModel,
                onBack = {
                    activeOverlay = if (currentTab == HomeDestination.PROFILE.ordinal) {
                        ActiveOverlayScreen.NONE
                    } else {
                        ActiveOverlayScreen.SETTINGS
                    }
                },
                onOpenAppLock = { activeOverlay = ActiveOverlayScreen.APP_LOCK }
            )
            return
        }
        ActiveOverlayScreen.APP_LOCK -> {
            AppLockSettingsScreen(
                viewModel = viewModel,
                onBack = {
                    activeOverlay = if (currentTab == HomeDestination.PROFILE.ordinal) {
                        ActiveOverlayScreen.NONE
                    } else {
                        ActiveOverlayScreen.SETTINGS
                    }
                }
            )
            return
        }
        ActiveOverlayScreen.CHAT_DETAIL -> {
            val activeChat = myChats.firstOrNull { it.id == selectedChatId }
            if (activeChat != null) {
                ChatDetailScreen(
                    chat = activeChat,
                    users = allUsers,
                    viewModel = viewModel,
                    onBack = {
                        activeOverlay = ActiveOverlayScreen.NONE
                        viewModel.selectChat(null)
                    }
                )
                return
            }
        }
        ActiveOverlayScreen.NONE -> Unit
    }

    val destinations = HomeDestination.entries
    val selectedDestination = destinations[currentTab]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_bat_emblem),
                                contentDescription = "BatBuk logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .testTag("top_bat_logo")
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (selectedDestination) {
                                    HomeDestination.CHATS -> "BatBuk"
                                    HomeDestination.STORIES -> "Stories"
                                    HomeDestination.COMMUNITIES -> "Channels"
                                    HomeDestination.CALLS -> "Calls"
                                    HomeDestination.PROFILE -> "Profile"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { activeOverlay = ActiveOverlayScreen.MR_BENNIE },
                            modifier = Modifier.testTag("top_bennie_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_bat_emblem),
                                    contentDescription = "Open Mr. Bennie AI",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                        IconButton(
                            onClick = { activeOverlay = ActiveOverlayScreen.CONTACTS },
                            modifier = Modifier.testTag("top_contacts_button")
                        ) {
                            Icon(Icons.Filled.Contacts, contentDescription = "Add or select contact")
                        }
                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("top_more_menu_button")
                            ) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New group") },
                                    leadingIcon = { Icon(Icons.Filled.GroupAdd, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        showNewGroupDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("New community") },
                                    leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        showNewCommunityDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Add contact") },
                                    leadingIcon = { Icon(Icons.Filled.Contacts, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        activeOverlay = ActiveOverlayScreen.CONTACTS
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Privacy") },
                                    leadingIcon = { Icon(Icons.Filled.Security, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        activeOverlay = ActiveOverlayScreen.PRIVACY
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("App password") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        activeOverlay = ActiveOverlayScreen.APP_LOCK
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("BatBuk GoldenBat") },
                                    leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        activeOverlay = ActiveOverlayScreen.PREMIUM
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                    onClick = {
                                        showOverflowMenu = false
                                        activeOverlay = ActiveOverlayScreen.SETTINGS
                                    }
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        destinations.forEachIndexed { idx, dest ->
                            val isSelected = currentTab == idx
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentTab = idx },
                                icon = { NavDestinationIcon(dest = dest, selected = isSelected) },
                                label = {
                                    Text(
                                        text = navLabel(dest),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(
                                    if (dest == HomeDestination.PROFILE) "profile_button"
                                    else "nav_tab_${dest.name.lowercase()}"
                                )
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (selectedDestination == HomeDestination.CHATS) {
                    FloatingActionButton(
                        onClick = { activeOverlay = ActiveOverlayScreen.CONTACTS },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("new_chat_fab")
                    ) {
                        Icon(Icons.Filled.AddComment, contentDescription = "Add contact to chat")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        destinations.forEachIndexed { idx, dest ->
                            val isSelected = currentTab == idx
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { currentTab = idx },
                                icon = { NavDestinationIcon(dest = dest, selected = isSelected) },
                                label = { Text(navLabel(dest)) },
                                modifier = Modifier.testTag(
                                    if (dest == HomeDestination.PROFILE) "profile_button"
                                    else "nav_rail_${dest.name.lowercase()}"
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (incomingRingingCall != null) {
                        IncomingCallBanner(
                            call = incomingRingingCall,
                            onAccept = { viewModel.acceptIncomingCall(incomingRingingCall) },
                            onDecline = { viewModel.declineIncomingCall(incomingRingingCall) }
                        )
                    }

                    when (selectedDestination) {
                        HomeDestination.CHATS -> {
                            val activeNotes = (notesState as? UiState.Success)?.data.orEmpty()
                            ChatsListTab(
                                chatsState = myChatsState,
                                users = allUsers,
                                savedContacts = savedContacts,
                                notes = activeNotes,
                                blockedUids = blockedUids,
                                currentUserId = viewModel.currentUserId,
                                currentUserName = viewModel.currentUserName,
                                currentUserPhotoUrl = viewModel.currentUserPhotoUrl,
                                searchQuery = searchQuery,
                                onSearchChange = { searchQuery = it },
                                selectedFilter = selectedFilter,
                                onSelectFilter = { selectedFilter = it },
                                latestBenniePreview = bennieHistory.lastOrNull()?.text.orEmpty(),
                                onOpenMrBennie = { activeOverlay = ActiveOverlayScreen.MR_BENNIE },
                                onInspectAssistant = { spotlightAssistant = it },
                                onOpenChat = { chat ->
                                    viewModel.selectChat(chat.id)
                                    activeOverlay = ActiveOverlayScreen.CHAT_DETAIL
                                },
                                onPostNote = { text, emoji, closeFriendsOnly, onDone ->
                                    viewModel.postNote(text, emoji, closeFriendsOnly, onDone)
                                },
                                onDeleteMyNote = { onDone ->
                                    viewModel.deleteMyNote(onDone)
                                },
                                onStartDirectChatWithUid = { peerUid ->
                                    val peer = allUsers.firstOrNull { it.userId == peerUid }
                                        ?: PublicUserProfile(userId = peerUid, displayName = "Contact")
                                    viewModel.startDirectChat(peer) { chatId ->
                                        activeOverlay = ActiveOverlayScreen.CHAT_DETAIL
                                    }
                                },
                                onNewGroup = { showNewGroupDialog = true },
                                onOpenContacts = { activeOverlay = ActiveOverlayScreen.CONTACTS }
                            )
                        }
                        HomeDestination.STORIES -> {
                            StoriesTab(
                                storiesState = storiesState,
                                viewModel = viewModel
                            )
                        }
                        HomeDestination.COMMUNITIES -> {
                            CommunitiesTab(
                                communitiesState = communitiesState,
                                publicGroupsState = publicGroupsState,
                                myChatsState = myChatsState,
                                viewModel = viewModel,
                                onOpenChat = { chatId ->
                                    viewModel.selectChat(chatId)
                                    activeOverlay = ActiveOverlayScreen.CHAT_DETAIL
                                }
                            )
                        }
                        HomeDestination.CALLS -> {
                            CallsTab(
                                callsState = callsState,
                                usersState = usersState,
                                viewModel = viewModel,
                                onInspectAssistant = { spotlightAssistant = it }
                            )
                        }
                        HomeDestination.PROFILE -> {
                            ProfileSettingsContent(
                                viewModel = viewModel,
                                onOpenPrivacy = { activeOverlay = ActiveOverlayScreen.PRIVACY },
                                onOpenAppLock = { activeOverlay = ActiveOverlayScreen.APP_LOCK },
                                onOpenContacts = { activeOverlay = ActiveOverlayScreen.CONTACTS },
                                onOpenMrBennie = { activeOverlay = ActiveOverlayScreen.MR_BENNIE },
                                onOpenPremium = { activeOverlay = ActiveOverlayScreen.PREMIUM }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewGroupDialog) {
        var groupTitle by remember { mutableStateOf("") }
        var groupDesc by remember { mutableStateOf("") }
        var isPublicGroup by remember { mutableStateOf(false) }
        val selectedMembers = remember { mutableStateListOf<String>() }
        val eligibleContacts = savedContacts.filter {
            it.registered && !it.matchedUserId.isNullOrBlank() && it.matchedUserId !in blockedUids
        }

        AlertDialog(
            onDismissRequest = { showNewGroupDialog = false },
            title = { Text("Create Group") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = groupTitle,
                        onValueChange = { groupTitle = it },
                        label = { Text("Group Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("group_name_input")
                    )
                    OutlinedTextField(
                        value = groupDesc,
                        onValueChange = { groupDesc = it },
                        label = { Text("Description (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Discoverable public group", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isPublicGroup, onCheckedChange = { isPublicGroup = it })
                    }
                    if (eligibleContacts.isNotEmpty()) {
                        Text("Add Contacts", style = MaterialTheme.typography.labelLarge)
                        eligibleContacts.take(6).forEach { contact ->
                            val uid = contact.matchedUserId ?: return@forEach
                            val checked = uid in selectedMembers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedMembers.remove(uid)
                                        else selectedMembers.add(uid)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        if (it) selectedMembers.add(uid)
                                        else selectedMembers.remove(uid)
                                    }
                                )
                                Text(contact.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        Text(
                            text = "Add contacts by phone number first if you want to invite them directly.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = groupTitle.isNotBlank(),
                    onClick = {
                        viewModel.createGroup(
                            title = groupTitle,
                            description = groupDesc,
                            emoji = "👥",
                            memberUids = selectedMembers.toList(),
                            publicGroup = isPublicGroup
                        ) {
                            showNewGroupDialog = false
                            activeOverlay = ActiveOverlayScreen.CHAT_DETAIL
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewGroupDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showNewCommunityDialog) {
        var commName by remember { mutableStateOf("") }
        var commDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCommunityDialog = false },
            title = { Text("New Community") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = commName,
                        onValueChange = { commName = it },
                        label = { Text("Community Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = commDesc,
                        onValueChange = { commDesc = it },
                        label = { Text("Description") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = commName.trim().length >= 2,
                    onClick = {
                        viewModel.createCommunity(commName, commDesc, "🌐") {
                            showNewCommunityDialog = false
                            currentTab = HomeDestination.COMMUNITIES.ordinal
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCommunityDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun NavDestinationIcon(
    dest: HomeDestination,
    selected: Boolean
) {
    if (dest == HomeDestination.PROFILE) {
        Image(
            painter = painterResource(id = R.drawable.img_bat_emblem),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = CircleShape
                )
        )
    } else {
        Icon(
            imageVector = when (dest) {
                HomeDestination.CHATS -> if (selected) Icons.AutoMirrored.Filled.Chat else Icons.AutoMirrored.Outlined.Chat
                HomeDestination.STORIES -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
                HomeDestination.COMMUNITIES -> if (selected) Icons.Filled.Campaign else Icons.Outlined.Campaign
                HomeDestination.CALLS -> if (selected) Icons.Filled.Call else Icons.Outlined.Call
                HomeDestination.PROFILE -> Icons.Filled.Settings
            },
            contentDescription = navLabel(dest)
        )
    }
}

@Composable
private fun ChatsListTab(
    chatsState: UiState<List<ChatRoom>>,
    users: List<PublicUserProfile>,
    savedContacts: List<UserContact>,
    notes: List<UserNote>,
    blockedUids: List<String>,
    currentUserId: String,
    currentUserName: String,
    currentUserPhotoUrl: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedFilter: ChatFilterChip,
    onSelectFilter: (ChatFilterChip) -> Unit,
    latestBenniePreview: String,
    onOpenMrBennie: () -> Unit,
    onInspectAssistant: (AiAssistant) -> Unit,
    onOpenChat: (ChatRoom) -> Unit,
    onPostNote: (text: String, emoji: String, closeFriendsOnly: Boolean, onDone: () -> Unit) -> Unit,
    onDeleteMyNote: (onDone: () -> Unit) -> Unit,
    onStartDirectChatWithUid: (String) -> Unit,
    onNewGroup: () -> Unit,
    onOpenContacts: () -> Unit
) {
    val savedByUid = remember(savedContacts) {
        savedContacts.mapNotNull { c -> c.matchedUserId?.let { it to c } }.toMap()
    }
    var showNoteComposer by remember { mutableStateOf(false) }
    var viewingNote by remember { mutableStateOf<UserNote?>(null) }

    val myNote = remember(notes, currentUserId) {
        notes.firstOrNull { it.authorId == currentUserId }
    }
    val visibleOtherNotes = remember(notes, currentUserId, blockedUids, savedByUid) {
        notes.filter { note ->
            note.authorId != currentUserId &&
                note.authorId !in blockedUids &&
                (note.authorId in savedByUid) &&
                (note.audience != AudienceVisibility.CLOSE_FRIENDS.name ||
                    currentUserId in note.allowedViewerUids)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search chats, groups, or Mr. Bennie…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "my_note_item") {
                    NoteBubbleTile(
                        authorName = "Your note",
                        photoUrl = currentUserPhotoUrl,
                        note = myNote,
                        isMine = true,
                        onClick = { showNoteComposer = true }
                    )
                }
                items(visibleOtherNotes, key = { "note_${it.authorId}" }) { note ->
                    val label = savedByUid[note.authorId]?.name ?: note.authorName
                    NoteBubbleTile(
                        authorName = label,
                        photoUrl = note.authorPhotoUrl,
                        note = note,
                        isMine = false,
                        onClick = { viewingNote = note }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChatFilterChip.entries) { chip ->
                    FilterChip(
                        selected = selectedFilter == chip,
                        onClick = { onSelectFilter(chip) },
                        label = { Text(chip.label) }
                    )
                }
            }
        }

        item {
            Surface(
                onClick = onOpenMrBennie,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(18.dp),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mr_bennie_pinned_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssistantTeamAvatarStack()
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Mr. Bennie & Team",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "AI",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = latestBenniePreview.ifBlank { "Tap a character picture to preview or tap to chat" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AiAssistant.entries.forEach { assistant ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onInspectAssistant(assistant) }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                    .testTag("home_character_avatar_${assistant.name.lowercase()}")
                            ) {
                                AssistantAvatar(
                                    assistant = assistant,
                                    sizeDp = 46,
                                    modifier = Modifier.border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = assistant.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        when (chatsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = chatsState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            is UiState.Success -> {
                val filtered = chatsState.data.filter { room ->
                    val matchesFilter = when (selectedFilter) {
                        ChatFilterChip.ALL -> true
                        ChatFilterChip.GROUPS -> room.chatType == ChatType.GROUP.name
                        ChatFilterChip.CONTACTS -> {
                            room.chatType == ChatType.DIRECT.name &&
                                room.memberUids.any { it != currentUserId && it in savedByUid }
                        }
                    }
                    val peerUid = if (room.chatType == ChatType.DIRECT.name) {
                        room.memberUids.firstOrNull { it != currentUserId }
                    } else null
                    val savedName = peerUid?.let { savedByUid[it]?.name }.orEmpty()
                    val matchesSearch = searchQuery.isBlank() ||
                        room.title.contains(searchQuery, ignoreCase = true) ||
                        savedName.contains(searchQuery, ignoreCase = true) ||
                        room.lastMessageText.orEmpty().contains(searchQuery, ignoreCase = true)
                    matchesFilter && matchesSearch
                }
                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No conversations yet", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Go to Add Contact and enter a person's phone number to chat, create a group, or ask Mr. Bennie above.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = onOpenContacts) { Text("Add Contact") }
                                    TextButton(onClick = onNewGroup) { Text("New Group") }
                                }
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { room ->
                        val peerUid = if (room.chatType == ChatType.DIRECT.name) {
                            room.memberUids.firstOrNull { it != currentUserId }
                        } else {
                            null
                        }
                        val peerUser = peerUid?.let { uid -> users.firstOrNull { it.userId == uid } }
                        val savedContact = peerUid?.let { savedByUid[it] }
                        val title = savedContact?.name ?: peerUser?.displayName ?: room.title
                        val canShowPhoto = when (PrivacyVisibility.fromRaw(peerUser?.profilePhotoVisibility)) {
                            PrivacyVisibility.EVERYONE -> true
                            PrivacyVisibility.CONTACTS -> savedContact != null
                            PrivacyVisibility.NOBODY -> false
                        }
                        val canShowOnline = when (PrivacyVisibility.fromRaw(peerUser?.lastSeenVisibility)) {
                            PrivacyVisibility.EVERYONE -> true
                            PrivacyVisibility.CONTACTS -> savedContact != null
                            PrivacyVisibility.NOBODY -> false
                        }
                        val isPeerOnline = peerUser?.online == true && canShowOnline
                        val otherTyping = room.typingUids.filter { it != currentUserId }

                        Surface(
                            onClick = { onOpenChat(room) },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_row_${room.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    UserAvatar(
                                        name = title,
                                        photoUrl = if (canShowPhoto) (peerUser?.photoUrl ?: savedContact?.matchedPhotoUrl) else null,
                                        emoji = if (room.chatType == ChatType.GROUP.name) room.avatarEmoji else null,
                                        sizeDp = 48
                                    )
                                    if (isPeerOnline) {
                                        Box(
                                            modifier = Modifier
                                                .size(13.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(CallAcceptGreen)
                                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (peerUser?.goldenBatBadge == true) {
                                                Spacer(Modifier.width(6.dp))
                                                GoldenBatBadge(compact = true)
                                            }
                                            if (room.disappearingHours > 0L) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Filled.Timer,
                                                    contentDescription = "Disappearing messages on",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = formatTimestampShort(room.lastMessageAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    if (otherTyping.isNotEmpty()) {
                                        Text(
                                            text = "typing…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    } else {
                                        Text(
                                            text = room.lastMessageText ?: "No messages yet",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

    if (showNoteComposer) {
        var noteText by remember { mutableStateOf(myNote?.text.orEmpty()) }
        val emojis = listOf("💭", "🎧", "☕", "✨", "🔥", "🦇")
        var selectedEmoji by remember { mutableStateOf(myNote?.emoji ?: emojis.first()) }
        var closeFriendsOnly by remember {
            mutableStateOf(myNote?.audience == AudienceVisibility.CLOSE_FRIENDS.name)
        }
        AlertDialog(
            onDismissRequest = { showNoteComposer = false },
            title = { Text("Share a 24h Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        emojis.forEach { emoji ->
                            Surface(
                                color = if (selectedEmoji == emoji) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { selectedEmoji = emoji }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(60) },
                        label = { Text("Share a thought (max 60 chars)") },
                        placeholder = { Text("Listening to music, grabbing coffee…") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_text_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = StoryCloseFriendsStar,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Close Friends only", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = closeFriendsOnly,
                            onCheckedChange = { closeFriendsOnly = it }
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (myNote != null) {
                        TextButton(
                            onClick = { onDeleteMyNote { showNoteComposer = false } }
                        ) {
                            Text("Clear", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(
                        enabled = noteText.isNotBlank(),
                        onClick = {
                            onPostNote(noteText, selectedEmoji, closeFriendsOnly) {
                                showNoteComposer = false
                            }
                        },
                        modifier = Modifier.testTag("save_note_button")
                    ) { Text("Share") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteComposer = false }) { Text("Cancel") }
            }
        )
    }

    viewingNote?.let { note ->
        val displayAuthor = savedByUid[note.authorId]?.name ?: note.authorName
        AlertDialog(
            onDismissRequest = { viewingNote = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(name = displayAuthor, photoUrl = note.authorPhotoUrl, sizeDp = 38)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(displayAuthor, style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatExpiryRemaining(note.expiresAtMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${note.emoji} ${note.text}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uid = note.authorId
                        viewingNote = null
                        onStartDirectChatWithUid(uid)
                    }
                ) { Text("Message") }
            },
            dismissButton = {
                TextButton(onClick = { viewingNote = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun NoteBubbleTile(
    authorName: String,
    photoUrl: String?,
    note: UserNote?,
    isMine: Boolean,
    onClick: () -> Unit
) {
    val isCloseFriends = note?.audience == AudienceVisibility.CLOSE_FRIENDS.name
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick)
            .testTag(if (isMine) "my_note_tile" else "note_tile_${note?.authorId}")
    ) {
        Surface(
            color = if (isCloseFriends) {
                StoryCloseFriendsStar.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Text(
                    text = if (note != null) "${note.emoji} ${note.text}" else "+ Note",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (note != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(contentAlignment = Alignment.BottomEnd) {
            UserAvatar(
                name = authorName,
                photoUrl = photoUrl,
                sizeDp = 50
            )
            if (isMine && note == null) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier.size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Add note",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = authorName,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun navLabel(dest: HomeDestination) = when (dest) {
    HomeDestination.CHATS -> "Chats"
    HomeDestination.STORIES -> "Stories"
    HomeDestination.COMMUNITIES -> "Channels"
    HomeDestination.CALLS -> "Calls"
    HomeDestination.PROFILE -> "Profile"
}
