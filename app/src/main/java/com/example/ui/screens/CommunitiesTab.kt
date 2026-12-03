package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.model.ChatRoom
import com.example.data.model.Community
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunitiesTab(
    communitiesState: UiState<List<Community>>,
    publicGroupsState: UiState<List<ChatRoom>>,
    myChatsState: UiState<List<ChatRoom>>,
    viewModel: MainViewModel,
    onOpenChat: (String) -> Unit
) {
    var showCreateCommunity by remember { mutableStateOf(false) }
    var showCreateChannel by remember { mutableStateOf(false) }
    var selectedCommunity by remember { mutableStateOf<Community?>(null) }
    var showAddSubGroupForCommunity by remember { mutableStateOf<Community?>(null) }

    val allKnownChats = remember(myChatsState, publicGroupsState) {
        val mine = (myChatsState as? UiState.Success)?.data.orEmpty()
        val pub = (publicGroupsState as? UiState.Success)?.data.orEmpty()
        (mine + pub).distinctBy { it.id }
    }

    val channels = remember(allKnownChats) {
        allKnownChats.filter { chat ->
            chat.publicGroup &&
                (!chat.channelCategory.isNullOrBlank() ||
                    (chat.announcementOnly && chat.communityId.isNullOrBlank()))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Channels & Communities", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Follow broadcast channels or organize groups under a community hub.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showCreateChannel = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("create_channel_button")
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Channel")
                        }
                        OutlinedButton(
                            onClick = { showCreateCommunity = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("create_community_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Community")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Channels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (channels.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No channels yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Create a public broadcast channel for news, updates, or hobbies.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(channels, key = { "channel_${it.id}" }) { channel ->
                val isFollowing = viewModel.currentUserId in channel.memberUids
                Card(
                    onClick = {
                        if (isFollowing) {
                            viewModel.selectChat(channel.id)
                            onOpenChat(channel.id)
                        } else {
                            viewModel.joinPublicGroup(channel) {
                                viewModel.selectChat(channel.id)
                                onOpenChat(channel.id)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("channel_card_${channel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            name = channel.title,
                            emoji = channel.avatarEmoji ?: "📣",
                            sizeDp = 46
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = channel.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = buildString {
                                    channel.channelCategory?.let { append("$it • ") }
                                    append("${channel.memberUids.size} followers")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!channel.description.isNullOrBlank()) {
                                Text(
                                    text = channel.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isFollowing) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.selectChat(channel.id)
                                    onOpenChat(channel.id)
                                }
                            ) { Text("Open") }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.joinPublicGroup(channel) {
                                        viewModel.selectChat(channel.id)
                                        onOpenChat(channel.id)
                                    }
                                }
                            ) { Text("Follow") }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Communities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        when (communitiesState) {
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
                        text = communitiesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            is UiState.Success -> {
                val communities = communitiesState.data
                if (communities.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No communities yet", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Create a community to bring neighborhoods, teams, or clubs together.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(communities, key = { it.id }) { community ->
                        val isMember = viewModel.currentUserId in community.memberUids
                        val linkedGroups = allKnownChats.filter { it.communityId == community.id }
                        Card(
                            onClick = { selectedCommunity = community },
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    UserAvatar(
                                        name = community.name,
                                        emoji = community.iconEmoji,
                                        sizeDp = 48
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = community.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${community.memberUids.size} members • ${linkedGroups.size} groups",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!isMember) {
                                        FilledTonalButton(
                                            onClick = { viewModel.joinCommunity(community) }
                                        ) { Text("Join") }
                                    } else {
                                        OutlinedButton(
                                            onClick = { selectedCommunity = community }
                                        ) { Text("Open") }
                                    }
                                }
                                if (community.description.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = community.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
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

    if (showCreateChannel) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        val categories = listOf("General", "News", "Tech", "Sports", "Music")
        var selectedCategory by remember { mutableStateOf(categories.first()) }
        val emojis = listOf("📣", "🦇", "📰", "🎮", "🎵", "⚡")
        var selectedEmoji by remember { mutableStateOf(emojis.first()) }
        AlertDialog(
            onDismissRequest = { showCreateChannel = false },
            title = { Text("Create Channel") },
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
                                    .size(38.dp)
                                    .clickable { selectedEmoji = emoji }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Channel Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("channel_name_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.take(3).forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.trim().length >= 2,
                    onClick = {
                        viewModel.createChannel(
                            title = title,
                            description = description,
                            category = selectedCategory,
                            emoji = selectedEmoji
                        ) { chatId ->
                            showCreateChannel = false
                            onOpenChat(chatId)
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateChannel = false }) { Text("Cancel") }
            }
        )
    }

    if (showCreateCommunity) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        val emojis = listOf("🌐", "🚀", "🎨", "⚽", "📚", "🎵")
        var selectedEmoji by remember { mutableStateOf(emojis.first()) }
        AlertDialog(
            onDismissRequest = { showCreateCommunity = false },
            title = { Text("Create Community") },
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
                                    .size(40.dp)
                                    .clickable { selectedEmoji = emoji }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Community Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("community_name_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.trim().length >= 2,
                    onClick = {
                        viewModel.createCommunity(name, description, selectedEmoji) {
                            showCreateCommunity = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCommunity = false }) { Text("Cancel") }
            }
        )
    }

    selectedCommunity?.let { community ->
        val linkedGroups = allKnownChats.filter { it.communityId == community.id }
        AlertDialog(
            onDismissRequest = { selectedCommunity = null },
            title = { Text("${community.iconEmoji} ${community.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (community.description.isNotBlank()) {
                        Text(community.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                    Text("Groups in this community", style = MaterialTheme.typography.labelLarge)
                    if (linkedGroups.isEmpty()) {
                        Text(
                            "No groups linked yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        linkedGroups.forEach { grp ->
                            val isMember = viewModel.currentUserId in grp.memberUids
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isMember) {
                                            selectedCommunity = null
                                            viewModel.selectChat(grp.id)
                                            onOpenChat(grp.id)
                                        } else {
                                            viewModel.joinPublicGroup(grp) {
                                                selectedCommunity = null
                                                viewModel.selectChat(grp.id)
                                                onOpenChat(grp.id)
                                            }
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (grp.announcementOnly) {
                                            Icons.Filled.Campaign
                                        } else {
                                            Icons.Filled.Groups
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(grp.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            if (isMember) "Tap to open chat" else "Tap to join & open",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedCommunity = null
                        showAddSubGroupForCommunity = community
                    }
                ) { Text("Add Group") }
            },
            dismissButton = {
                TextButton(onClick = { selectedCommunity = null }) { Text("Close") }
            }
        )
    }

    showAddSubGroupForCommunity?.let { community ->
        var groupTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSubGroupForCommunity = null },
            title = { Text("Add Group to ${community.name}") },
            text = {
                OutlinedTextField(
                    value = groupTitle,
                    onValueChange = { groupTitle = it },
                    label = { Text("Group Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = groupTitle.isNotBlank(),
                    onClick = {
                        viewModel.createGroup(
                            title = groupTitle,
                            description = "Part of ${community.name}",
                            emoji = community.iconEmoji,
                            memberUids = community.memberUids,
                            communityId = community.id,
                            publicGroup = true
                        ) { chatId ->
                            showAddSubGroupForCommunity = null
                            onOpenChat(chatId)
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubGroupForCommunity = null }) { Text("Cancel") }
            }
        )
    }
}
