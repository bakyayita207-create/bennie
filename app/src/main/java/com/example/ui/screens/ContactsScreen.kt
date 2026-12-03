package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.SecurityUtils
import com.example.core.UiState
import com.example.data.model.AiAssistant
import com.example.data.model.CallType
import com.example.data.model.PrivacyVisibility
import com.example.data.model.PublicUserProfile
import com.example.data.model.UserContact
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenMrBennie: () -> Unit,
    onInspectAssistant: (AiAssistant) -> Unit = {},
    onCreateGroup: () -> Unit,
    onCreateCommunity: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val blockedUids = (privateInfoState as? UiState.Success)?.data?.blockedUids.orEmpty()
    val allUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data.orEmpty()

    val registeredContacts = remember(savedContacts, searchQuery, blockedUids) {
        savedContacts.filter { contact ->
            contact.registered &&
                contact.matchedUserId !in blockedUids &&
                (searchQuery.isBlank() ||
                    contact.name.contains(searchQuery, ignoreCase = true) ||
                    contact.phoneNumber.contains(searchQuery, ignoreCase = true))
        }
    }

    val unregisteredContacts = remember(savedContacts, searchQuery) {
        savedContacts.filter { contact ->
            !contact.registered &&
                (searchQuery.isBlank() ||
                    contact.name.contains(searchQuery, ignoreCase = true) ||
                    contact.phoneNumber.contains(searchQuery, ignoreCase = true))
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
                        modifier = Modifier.testTag("contacts_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Select contact", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${registeredContacts.size} on BatBuk",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshAllUnregisteredContacts() },
                        modifier = Modifier.testTag("refresh_contacts_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh contacts")
                    }
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_contact_top_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Add contact")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search added contacts…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContactShortcutRow(
                        icon = Icons.Filled.PersonAdd,
                        title = "Add contact",
                        subtitle = "Enter a phone number to chat with someone",
                        onClick = { showAddDialog = true },
                        testTag = "contacts_new_contact"
                    )
                    ContactShortcutRow(
                        icon = Icons.Filled.GroupAdd,
                        title = "New group",
                        onClick = {
                            onBack()
                            onCreateGroup()
                        },
                        testTag = "contacts_new_group"
                    )
                    ContactShortcutRow(
                        icon = Icons.Filled.Groups,
                        title = "New community",
                        onClick = {
                            onBack()
                            onCreateCommunity()
                        },
                        testTag = "contacts_new_community"
                    )
                }
            }

            item {
                Surface(
                    onClick = {
                        onBack()
                        onOpenMrBennie()
                    },
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AssistantTeamAvatarStack()
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Mr. Bennie, Mr. Tommie, Jantie & Danniela",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Tap a character picture to preview or tap here to chat",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AiAssistant.entries.forEach { assistant ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onInspectAssistant(assistant) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("contacts_avatar_${assistant.name.lowercase()}")
                                ) {
                                    AssistantAvatar(
                                        assistant = assistant,
                                        sizeDp = 42,
                                        modifier = Modifier.border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline,
                                            CircleShape
                                        )
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = assistant.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (contactsState is UiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (contactsState is UiState.Success && registeredContacts.isEmpty() && unregisteredContacts.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Add a contact by phone number",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "To message or call someone on BatBuk, tap Add Contact and insert their phone number.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { showAddDialog = true }) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Add Contact")
                            }
                        }
                    }
                }
            }

            if (registeredContacts.isNotEmpty()) {
                item {
                    Text(
                        text = "Contacts on BatBuk",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(registeredContacts, key = { "reg_${it.id}" }) { contact ->
                    val peer = allUsers.firstOrNull { it.userId == contact.matchedUserId }
                    SavedContactRow(
                        contact = contact,
                        peerProfile = peer,
                        onChat = {
                            viewModel.startChatWithContact(contact) { chatId ->
                                onOpenChat(chatId)
                            }
                        },
                        onAudioCall = {
                            val uid = contact.matchedUserId ?: return@SavedContactRow
                            viewModel.startCall(uid, contact.name, CallType.AUDIO)
                        },
                        onVideoCall = {
                            val uid = contact.matchedUserId ?: return@SavedContactRow
                            viewModel.startCall(uid, contact.name, CallType.VIDEO)
                        },
                        onDelete = { viewModel.deleteContact(contact.id) }
                    )
                }
            }

            if (unregisteredContacts.isNotEmpty()) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "Invite to BatBuk",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(unregisteredContacts, key = { "unreg_${it.id}" }) { contact ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(name = contact.name, sizeDp = 42)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${contact.phoneNumber} • Not yet joined",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { viewModel.refreshContact(contact) }
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Check if joined")
                            }
                            TextButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join me on BatBuk! Sign in with your phone number ${contact.phoneNumber} so we can message and call."
                                        )
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Invite ${contact.name} to BatBuk")
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Invite")
                            }
                            IconButton(
                                onClick = { viewModel.deleteContact(contact.id) }
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete contact")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, countryCode, phone ->
                viewModel.addContact(name, countryCode, phone) { saved ->
                    showAddDialog = false
                    if (saved.registered && !saved.matchedUserId.isNullOrBlank()) {
                        viewModel.startChatWithContact(saved) { chatId ->
                            onOpenChat(chatId)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun ContactShortcutRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedContactRow(
    contact: UserContact,
    peerProfile: PublicUserProfile?,
    onChat: () -> Unit,
    onAudioCall: () -> Unit,
    onVideoCall: () -> Unit,
    onDelete: () -> Unit
) {
    val showPhoto = peerProfile?.profilePhotoVisibility != PrivacyVisibility.NOBODY.name
    val showAbout = peerProfile?.aboutVisibility != PrivacyVisibility.NOBODY.name

    Surface(
        onClick = onChat,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_row_${contact.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                name = contact.name,
                photoUrl = if (showPhoto) (peerProfile?.photoUrl ?: contact.matchedPhotoUrl) else null,
                sizeDp = 44
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (showAbout && !peerProfile?.about.isNullOrBlank()) {
                        "${peerProfile?.about} • ${contact.phoneNumber}"
                    } else {
                        contact.phoneNumber
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onAudioCall) {
                Icon(Icons.Filled.Call, contentDescription = "Audio call ${contact.name}")
            }
            IconButton(onClick = onVideoCall) {
                Icon(Icons.Filled.Videocam, contentDescription = "Video call ${contact.name}")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Remove contact",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, countryCode: String, rawPhone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(SUPPORTED_COUNTRY_CODES.first()) }
    var showCountryMenu by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = { Text("Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_contact_name_input")
                )
                Box {
                    OutlinedButton(
                        onClick = { showCountryMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedCountry.label, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select country code")
                    }
                    DropdownMenu(
                        expanded = showCountryMenu,
                        onDismissRequest = { showCountryMenu = false }
                    ) {
                        SUPPORTED_COUNTRY_CODES.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    selectedCountry = option
                                    showCountryMenu = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { ch -> ch.isDigit() || ch == ' ' || ch == '-' || ch == '+' }
                        error = null
                    },
                    label = { Text("Phone number") },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_contact_phone_input")
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val normalized = SecurityUtils.normalizePhoneNumber(selectedCountry.code, phone)
                    when {
                        name.isBlank() -> error = "Contact name is required."
                        !SecurityUtils.isValidPhoneDigits(normalized) -> error = "Enter a valid phone number."
                        else -> onSave(name.trim(), selectedCountry.code, phone)
                    }
                },
                modifier = Modifier.testTag("save_contact_button")
            ) {
                Text("Save & Chat")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
