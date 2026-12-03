package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SecurityUtils
import com.example.core.UiState
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import com.example.data.model.PrivacyVisibility
import com.example.data.model.StoryVisibility
import com.example.data.repository.AuthRepository
import com.example.ui.theme.GoldenBatBrightGold
import com.example.ui.theme.GoldenBatDeepObsidian
import com.example.ui.theme.GoldenBatGold
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAppLock: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenMrBennie: () -> Unit,
    onOpenPremium: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) }
            )
        }
    ) { innerPadding ->
        ProfileSettingsContent(
            viewModel = viewModel,
            onOpenPrivacy = onOpenPrivacy,
            onOpenAppLock = onOpenAppLock,
            onOpenContacts = onOpenContacts,
            onOpenMrBennie = onOpenMrBennie,
            onOpenPremium = onOpenPremium,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
fun ProfileSettingsContent(
    viewModel: MainViewModel,
    onOpenPrivacy: () -> Unit,
    onOpenAppLock: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenMrBennie: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()

    val myPublic = (usersState as? UiState.Success)?.data
        ?.firstOrNull { it.userId == viewModel.currentUserId }
    val privateInfo = (privateInfoState as? UiState.Success)?.data

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePhoneDialog by remember { mutableStateOf(false) }

    val displayName = myPublic?.displayName ?: viewModel.currentUserName
    val aboutText = myPublic?.about ?: "Available on BatBuk"
    val linkedPhone = privateInfo?.phoneNumber.orEmpty()
    val appLockEnabled = privateInfo?.appLockEnabled == true
    val hasPremium = privateInfo?.hasActivePremium() == true
    val activePlan = privateInfo?.currentPlan()
    val ghostActive = hasPremium && privateInfo?.ghostModeEnabled == true

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                onClick = { showEditProfileDialog = true },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_profile_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        name = displayName,
                        photoUrl = myPublic?.photoUrl ?: viewModel.currentUserPhotoUrl,
                        sizeDp = 58
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (hasPremium || myPublic?.goldenBatBadge == true) {
                                Spacer(Modifier.width(8.dp))
                                GoldenBatBadge(compact = true)
                            }
                        }
                        Text(
                            text = aboutText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (linkedPhone.isNotBlank()) {
                            Text(
                                text = linkedPhone,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Edit profile",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Surface(
                onClick = onOpenPremium,
                color = GoldenBatDeepObsidian,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, GoldenBatGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_premium_row")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GoldenBatBrightGold
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BatBuk GoldenBat Premium",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldenBatBrightGold
                            )
                            if (ghostActive) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "👻 Ghost ON",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldenBatBrightGold
                                )
                            }
                        }
                        Text(
                            text = if (hasPremium) {
                                "${activePlan?.title ?: "GoldenBat"} • Themes, Ghost Mode & Stickers"
                            } else {
                                "1-month free trial, then $10/mo • Themes, Ghost Mode & Stickers"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE7D9A9),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(2.dp)) }

        item {
            SettingsRowItem(
                icon = Icons.Filled.Security,
                title = "Privacy",
                subtitle = "Last seen, profile photo, about, blocked contacts, read receipts",
                onClick = onOpenPrivacy,
                testTag = "settings_privacy_row"
            )
        }

        item {
            SettingsRowItem(
                icon = Icons.Filled.Lock,
                title = "App Password & Lock",
                subtitle = if (appLockEnabled) "Enabled • PIN protected" else "Off • Tap to set an app PIN",
                onClick = onOpenAppLock,
                testTag = "settings_app_lock_row"
            )
        }

        item {
            SettingsRowItem(
                icon = Icons.Filled.Phone,
                title = "Phone Number",
                subtitle = if (linkedPhone.isNotBlank()) "$linkedPhone • Tap to change" else "Link your phone number",
                onClick = { showChangePhoneDialog = true },
                testTag = "settings_phone_row"
            )
        }

        item {
            SettingsRowItem(
                icon = Icons.Filled.Contacts,
                title = "Contacts",
                subtitle = "Add phone contacts and invite friends",
                onClick = onOpenContacts,
                testTag = "settings_contacts_row"
            )
        }

        item {
            SettingsRowItem(
                icon = Icons.Filled.AutoAwesome,
                title = "Mr. Bennie AI",
                subtitle = "Chat directly, call aloud, or mention @MrBennie in groups",
                onClick = onOpenMrBennie,
                testTag = "settings_bennie_row"
            )
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Surface(
                onClick = { AuthRepository.signOut(credentialManager, scope) },
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_out_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Sign out",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var nameDraft by remember { mutableStateOf(displayName) }
        var aboutDraft by remember { mutableStateOf(aboutText) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = aboutDraft,
                        onValueChange = { aboutDraft = it },
                        label = { Text("About") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = nameDraft.isNotBlank(),
                    onClick = {
                        viewModel.updateProfile(nameDraft, aboutDraft) {
                            showEditProfileDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChangePhoneDialog) {
        var country by remember { mutableStateOf(SUPPORTED_COUNTRY_CODES.first()) }
        var phoneDraft by remember { mutableStateOf("") }
        var phoneError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showChangePhoneDialog = false },
            title = { Text("Update Phone Number") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (linkedPhone.isNotBlank()) {
                        Text(
                            text = "Current number: $linkedPhone",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = phoneDraft,
                        onValueChange = {
                            phoneDraft = it.filter { ch -> ch.isDigit() || ch == ' ' || ch == '-' || ch == '+' }
                            phoneError = null
                        },
                        label = { Text("New phone number (include +code)") },
                        placeholder = { Text("+1 555 234 5678") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (phoneError != null) {
                        Text(
                            text = phoneError.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val normalized = SecurityUtils.normalizePhoneNumber(country.code, phoneDraft)
                        if (!SecurityUtils.isValidPhoneDigits(normalized)) {
                            phoneError = "Enter a valid phone number (7–15 digits)."
                            return@TextButton
                        }
                        viewModel.completePhoneOnboarding(
                            normalizedPhone = normalized,
                            displayName = displayName,
                            about = aboutText,
                            onSuccess = { showChangePhoneDialog = false },
                            onError = { phoneError = it }
                        )
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showChangePhoneDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private enum class PrivacyFieldPicker {
    NONE,
    LAST_SEEN,
    PROFILE_PHOTO,
    ABOUT,
    STORIES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenAppLock: () -> Unit
) {
    BackHandler(onBack = onBack)

    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val allUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data.orEmpty()
    val myPublic = allUsers.firstOrNull { it.userId == viewModel.currentUserId }
    val privateInfo = (privateInfoState as? UiState.Success)?.data

    val lastSeen = PrivacyVisibility.fromRaw(myPublic?.lastSeenVisibility)
    val profilePhoto = PrivacyVisibility.fromRaw(myPublic?.profilePhotoVisibility)
    val aboutVis = PrivacyVisibility.fromRaw(myPublic?.aboutVisibility)
    val storyVis = StoryVisibility.fromRaw(privateInfo?.storyVisibility)
    val readReceipts = myPublic?.readReceiptsEnabled ?: true
    val blockedUids = privateInfo?.blockedUids.orEmpty()
    val closeFriendUids = privateInfo?.closeFriendUids.orEmpty()
    val appLockEnabled = privateInfo?.appLockEnabled == true

    var activePicker by remember { mutableStateOf(PrivacyFieldPicker.NONE) }
    var showBlockedDialog by remember { mutableStateOf(false) }
    var showCloseFriendsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Privacy", style = MaterialTheme.typography.titleLarge) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Text(
                    text = "Who can see my personal info",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Visibility,
                    title = "Last seen and online",
                    subtitle = lastSeen.label,
                    onClick = { activePicker = PrivacyFieldPicker.LAST_SEEN },
                    testTag = "privacy_last_seen_row"
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Visibility,
                    title = "Profile photo",
                    subtitle = profilePhoto.label,
                    onClick = { activePicker = PrivacyFieldPicker.PROFILE_PHOTO },
                    testTag = "privacy_photo_row"
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Visibility,
                    title = "About",
                    subtitle = aboutVis.label,
                    onClick = { activePicker = PrivacyFieldPicker.ABOUT },
                    testTag = "privacy_about_row"
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Visibility,
                    title = "Stories",
                    subtitle = storyVis.label,
                    onClick = { activePicker = PrivacyFieldPicker.STORIES },
                    testTag = "privacy_stories_row"
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Read receipts", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "If turned off, you won't send or receive blue read ticks in direct chats.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = readReceipts,
                            onCheckedChange = { checked ->
                                viewModel.updatePrivacySettings(
                                    lastSeen = lastSeen,
                                    profilePhoto = profilePhoto,
                                    about = aboutVis,
                                    story = storyVis,
                                    readReceipts = checked
                                )
                            },
                            modifier = Modifier.testTag("privacy_read_receipts_switch")
                        )
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SettingsRowItem(
                    icon = Icons.Filled.Star,
                    title = "Close Friends",
                    subtitle = if (closeFriendUids.isEmpty()) "None selected" else "${closeFriendUids.size} close friend(s)",
                    onClick = { showCloseFriendsDialog = true },
                    testTag = "privacy_close_friends_row"
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Block,
                    title = "Blocked contacts",
                    subtitle = if (blockedUids.isEmpty()) "None" else "${blockedUids.size} blocked",
                    onClick = { showBlockedDialog = true },
                    testTag = "privacy_blocked_row"
                )
            }

            item {
                SettingsRowItem(
                    icon = Icons.Filled.Lock,
                    title = "App lock",
                    subtitle = if (appLockEnabled) "Enabled" else "Disabled",
                    onClick = onOpenAppLock,
                    testTag = "privacy_app_lock_row"
                )
            }
        }
    }

    if (activePicker != PrivacyFieldPicker.NONE) {
        if (activePicker == PrivacyFieldPicker.STORIES) {
            AlertDialog(
                onDismissRequest = { activePicker = PrivacyFieldPicker.NONE },
                title = { Text("Stories visibility") },
                text = {
                    Column {
                        StoryVisibility.entries.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updatePrivacySettings(
                                            lastSeen = lastSeen,
                                            profilePhoto = profilePhoto,
                                            about = aboutVis,
                                            story = option,
                                            readReceipts = readReceipts
                                        )
                                        activePicker = PrivacyFieldPicker.NONE
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = storyVis == option,
                                    onClick = {
                                        viewModel.updatePrivacySettings(
                                            lastSeen = lastSeen,
                                            profilePhoto = profilePhoto,
                                            about = aboutVis,
                                            story = option,
                                            readReceipts = readReceipts
                                        )
                                        activePicker = PrivacyFieldPicker.NONE
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(option.label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePicker = PrivacyFieldPicker.NONE }) { Text("Close") }
                }
            )
        } else {
            val currentSelection = when (activePicker) {
                PrivacyFieldPicker.LAST_SEEN -> lastSeen
                PrivacyFieldPicker.PROFILE_PHOTO -> profilePhoto
                PrivacyFieldPicker.ABOUT -> aboutVis
                else -> PrivacyVisibility.EVERYONE
            }
            val dialogTitle = when (activePicker) {
                PrivacyFieldPicker.LAST_SEEN -> "Last seen and online"
                PrivacyFieldPicker.PROFILE_PHOTO -> "Profile photo"
                PrivacyFieldPicker.ABOUT -> "About"
                else -> "Privacy"
            }
            AlertDialog(
                onDismissRequest = { activePicker = PrivacyFieldPicker.NONE },
                title = { Text(dialogTitle) },
                text = {
                    Column {
                        PrivacyVisibility.entries.forEach { option ->
                            val applySelection = {
                                viewModel.updatePrivacySettings(
                                    lastSeen = if (activePicker == PrivacyFieldPicker.LAST_SEEN) option else lastSeen,
                                    profilePhoto = if (activePicker == PrivacyFieldPicker.PROFILE_PHOTO) option else profilePhoto,
                                    about = if (activePicker == PrivacyFieldPicker.ABOUT) option else aboutVis,
                                    story = storyVis,
                                    readReceipts = readReceipts
                                )
                                activePicker = PrivacyFieldPicker.NONE
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { applySelection() }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = currentSelection == option,
                                    onClick = applySelection
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(option.label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePicker = PrivacyFieldPicker.NONE }) { Text("Close") }
                }
            )
        }
    }

    if (showBlockedDialog) {
        AlertDialog(
            onDismissRequest = { showBlockedDialog = false },
            title = { Text("Blocked contacts") },
            text = {
                if (blockedUids.isEmpty()) {
                    Text(
                        text = "You haven't blocked anyone. Open any direct chat's Info menu to block or unblock a contact.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        blockedUids.forEach { uid ->
                            val profile = allUsers.firstOrNull { it.userId == uid }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    name = profile?.displayName ?: uid.take(8),
                                    photoUrl = profile?.photoUrl,
                                    sizeDp = 36
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = profile?.displayName ?: uid.take(12),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { viewModel.toggleBlockUser(uid) }) {
                                    Text("Unblock")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlockedDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCloseFriendsDialog) {
        CloseFriendsPickerDialog(
            contacts = savedContacts,
            closeFriendUids = closeFriendUids,
            onToggleCloseFriend = { uid -> viewModel.toggleCloseFriend(uid) },
            onDismiss = { showCloseFriendsDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockSettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val privateInfo = (privateInfoState as? UiState.Success)?.data
    val appLockEnabled = privateInfo?.appLockEnabled == true
    val timeoutSec = privateInfo?.appLockTimeoutSec ?: 0L

    var showSetPinDialog by remember { mutableStateOf(false) }
    var showVerifyDisableDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("app_lock_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("App Password & Lock", style = MaterialTheme.typography.titleLarge) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lock with App Password", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "When enabled, you'll need to enter your 4–6 digit PIN to open BatBuk.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Switch(
                            checked = appLockEnabled,
                            onCheckedChange = { wantEnabled ->
                                if (wantEnabled) {
                                    showSetPinDialog = true
                                } else {
                                    showVerifyDisableDialog = true
                                }
                            },
                            modifier = Modifier.testTag("app_lock_enable_switch")
                        )
                    }
                }
            }

            if (appLockEnabled) {
                item {
                    SettingsRowItem(
                        icon = Icons.Filled.Key,
                        title = "Change App Password",
                        subtitle = "Update your 4–6 digit unlock PIN",
                        onClick = { showSetPinDialog = true },
                        testTag = "change_app_pin_button"
                    )
                }

                item {
                    Text(
                        text = "Automatically lock",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                val timeoutOptions = listOf(
                    0L to "Immediately",
                    60L to "After 1 minute",
                    300L to "After 5 minutes"
                )
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            timeoutOptions.forEach { (sec, label) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.updateAppLockTimeout(sec) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = timeoutSec == sec,
                                        onClick = { viewModel.updateAppLockTimeout(sec) }
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(label, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.lockAppNow() },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lock_now_button")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Lock BatBuk Now")
                    }
                }
            }
        }
    }

    if (showSetPinDialog) {
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showSetPinDialog = false },
            title = { Text(if (appLockEnabled) "Change App Password" else "Set App Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { input ->
                            newPin = input.filter { it.isDigit() }.take(6)
                            pinError = null
                        },
                        label = { Text("Enter 4–6 digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("set_pin_input")
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { input ->
                            confirmPin = input.filter { it.isDigit() }.take(6)
                            pinError = null
                        },
                        label = { Text("Confirm PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_pin_input")
                    )
                    if (pinError != null) {
                        Text(
                            text = pinError.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            newPin.length !in 4..6 -> pinError = "PIN must be 4 to 6 digits."
                            newPin != confirmPin -> pinError = "PINs do not match."
                            else -> viewModel.enableAppLock(newPin, timeoutSec) {
                                showSetPinDialog = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("save_pin_button")
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSetPinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showVerifyDisableDialog) {
        var currentPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showVerifyDisableDialog = false },
            title = { Text("Turn off App Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter your current App Password to disable lock.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = {
                            currentPin = it.filter { ch -> ch.isDigit() }.take(6)
                            pinError = null
                        },
                        label = { Text("Current PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Text(
                            text = pinError.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (viewModel.verifyPin(currentPin)) {
                            viewModel.disableAppLock { showVerifyDisableDialog = false }
                        } else {
                            pinError = "Incorrect PIN."
                        }
                    }
                ) { Text("Turn Off") }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyDisableDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AppLockScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var enteredPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun handleDigit(digit: String) {
        if (enteredPin.length >= 6) return
        errorText = null
        val next = enteredPin + digit
        enteredPin = next
        if (next.length >= 4 && viewModel.unlockWithPin(next)) {
            enteredPin = ""
            errorText = null
        } else if (next.length == 6) {
            errorText = "Incorrect App Password. Try again."
            enteredPin = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "BatBuk locked",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BatBuk Locked",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Enter your App Password to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                val slotCount = maxOf(4, enteredPin.length)
                repeat(slotCount) { index ->
                    val filled = index < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                shape = CircleShape
                            )
                    )
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowDigits ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowDigits.forEach { digit ->
                            PinDigitButton(
                                label = digit,
                                onClick = { handleDigit(digit) }
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                                errorText = null
                            }
                        },
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("pin_backspace")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace")
                        }
                    }

                    PinDigitButton(
                        label = "0",
                        onClick = { handleDigit("0") }
                    )

                    Surface(
                        onClick = {
                            if (enteredPin.length < 4) {
                                errorText = "Enter at least 4 digits."
                            } else if (!viewModel.unlockWithPin(enteredPin)) {
                                errorText = "Incorrect App Password."
                                enteredPin = ""
                            }
                        },
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("pin_submit")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Unlock",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            TextButton(
                onClick = { AuthRepository.signOut(credentialManager, scope) }
            ) {
                Text("Forgot password? Sign out")
            }
        }
    }
}

@Composable
private fun PinDigitButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shape = CircleShape,
        modifier = Modifier
            .size(68.dp)
            .testTag("pin_key_$label")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
