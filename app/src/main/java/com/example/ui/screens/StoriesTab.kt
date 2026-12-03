package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.UiState
import com.example.data.model.AudienceVisibility
import com.example.data.model.StoryKind
import com.example.data.model.StoryPost
import com.example.media.CompactVideoPayload
import com.example.media.ImageUtils
import com.example.ui.theme.StoryCloseFriendsStar
import com.example.ui.theme.StoryMaroonRing
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun StoriesTab(
    storiesState: UiState<List<StoryPost>>,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
    val contactsState by viewModel.contactsState.collectAsStateWithLifecycle()
    val privateInfo = (privateInfoState as? UiState.Success)?.data
    val blockedUids = privateInfo?.blockedUids.orEmpty()
    val closeFriendUids = privateInfo?.closeFriendUids.orEmpty()
    val savedContacts = (contactsState as? UiState.Success)?.data.orEmpty()

    var showTextStoryComposer by remember { mutableStateOf(false) }
    var showCloseFriendsDialog by remember { mutableStateOf(false) }
    var pendingPhotoBase64 by remember { mutableStateOf<String?>(null) }
    var photoCaption by remember { mutableStateOf("") }
    var pendingVideoPayload by remember { mutableStateOf<CompactVideoPayload?>(null) }
    var videoCaption by remember { mutableStateOf("") }
    var activeViewingStoryId by remember { mutableStateOf<String?>(null) }

    val photoStoryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = ImageUtils.uriToCompactBase64(context, uri)
                if (encoded != null) {
                    pendingPhotoBase64 = encoded
                } else {
                    viewModel.emitToast("Could not process selected photo.")
                }
            }
        }
    }

    val videoStoryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = ImageUtils.uriToCompactVideoBase64(context, uri)
                if (payload != null) {
                    pendingVideoPayload = payload
                } else {
                    viewModel.emitToast("Pick a short video clip under 320 KB for 24h stories.")
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Share a 24h Story",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            AssistChip(
                                onClick = { showCloseFriendsDialog = true },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = StoryCloseFriendsStar,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Close Friends (${closeFriendUids.size})") },
                                modifier = Modifier.testTag("stories_close_friends_chip")
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Share 24-hour text, photo, or video stories with everyone or your Close Friends.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showTextStoryComposer = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_text_story_button")
                            ) {
                                Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Text", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    photoStoryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_photo_story_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Photo", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    videoStoryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("post_video_story_button")
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Video", maxLines = 1)
                            }
                        }
                    }
                }
            }

            when (storiesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = storiesState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val stories = storiesState.data.filter { story ->
                        val allowedByAudience =
                            story.audience != AudienceVisibility.CLOSE_FRIENDS.name ||
                                story.authorId == viewModel.currentUserId ||
                                viewModel.currentUserId in story.allowedViewerUids
                        story.authorId !in blockedUids && allowedByAudience
                    }
                    if (stories.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = StoryMaroonRing,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("No 24h stories yet", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Share a text, photo, or video story above—updates disappear after 24 hours.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "Recent Updates",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(stories, key = { it.id }) { story ->
                                    val viewed = viewModel.currentUserId in story.viewerUids ||
                                        story.authorId == viewModel.currentUserId
                                    val isCloseFriends = story.audience == AudienceVisibility.CLOSE_FRIENDS.name
                                    val ringColor = if (viewed) {
                                        StoryMaroonRing.copy(alpha = 0.35f)
                                    } else {
                                        StoryMaroonRing
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(74.dp)
                                            .clickable {
                                                viewModel.markStoryViewed(story)
                                                activeViewingStoryId = story.id
                                            }
                                            .testTag("story_ring_${story.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.BottomEnd) {
                                            Box(
                                                modifier = Modifier
                                                    .size(66.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        width = 3.dp,
                                                        color = ringColor,
                                                        shape = CircleShape
                                                    )
                                                    .padding(4.dp)
                                            ) {
                                                UserAvatar(
                                                    name = story.authorName,
                                                    photoUrl = story.authorPhotoUrl,
                                                    sizeDp = 58
                                                )
                                            }
                                            if (isCloseFriends) {
                                                Surface(
                                                    color = StoryCloseFriendsStar,
                                                    shape = CircleShape,
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Filled.Star,
                                                            contentDescription = "Close Friends",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = story.authorName,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        items(stories, key = { "card_${it.id}" }) { story ->
                            val bg = parseHexColorOrDefault(story.backgroundHex)
                            val isLiked = viewModel.currentUserId in story.likedByUids
                            val isCloseFriends = story.audience == AudienceVisibility.CLOSE_FRIENDS.name
                            val isVideo = story.storyKind == StoryKind.VIDEO.name

                            Card(
                                onClick = {
                                    viewModel.markStoryViewed(story)
                                    activeViewingStoryId = story.id
                                },
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.5.dp,
                                        color = StoryMaroonRing.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(bg, bg.copy(alpha = 0.78f))
                                            )
                                        )
                                ) {
                                    if (story.storyKind == StoryKind.IMAGE.name || isVideo) {
                                        val bmp = remember(story.imageBase64) {
                                            ImageUtils.decodeBase64ToImageBitmap(story.imageBase64)
                                        }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = story.caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.35f))
                                            )
                                        }
                                    }
                                    if (isVideo) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(50.dp)
                                                .align(Alignment.Center)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Filled.PlayArrow,
                                                    contentDescription = "Play video story",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, StoryMaroonRing, CircleShape)
                                                    .padding(2.dp)
                                            ) {
                                                UserAvatar(
                                                    name = story.authorName,
                                                    photoUrl = story.authorPhotoUrl,
                                                    sizeDp = 34
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = story.authorName,
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                                Text(
                                                    text = "${formatTimestampShort(story.createdAt)} • ${formatExpiryRemaining(story.expiresAtMs)}",
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        if (isCloseFriends) {
                                            Surface(
                                                color = StoryCloseFriendsStar,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Star,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "Close Friends",
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = story.caption.ifBlank {
                                                if (isVideo) "Video story" else "Photo update"
                                            },
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleLarge,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            onClick = { viewModel.toggleLikeStory(story) },
                                            color = Color.Black.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier.testTag("story_like_button_${story.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                    contentDescription = "Like story",
                                                    tint = if (isLiked) Color(0xFFFF4D6D) else Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                if (story.likedByUids.isNotEmpty()) {
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = story.likedByUids.size.toString(),
                                                        color = Color.White,
                                                        style = MaterialTheme.typography.labelMedium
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
            }
        }
    }

    if (showCloseFriendsDialog) {
        CloseFriendsPickerDialog(
            contacts = savedContacts,
            closeFriendUids = closeFriendUids,
            onToggleCloseFriend = { uid -> viewModel.toggleCloseFriend(uid) },
            onDismiss = { showCloseFriendsDialog = false }
        )
    }

    if (showTextStoryComposer) {
        var caption by remember { mutableStateOf("") }
        val palette = listOf("#800020", "#0B6E5B", "#1A4D8F", "#7A3E9D", "#0F2E2B")
        var selectedHex by remember { mutableStateOf(palette.first()) }
        var closeFriendsOnly by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showTextStoryComposer = false },
            title = { Text("Create 24h Text Story") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("What's on your mind?") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_text_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        palette.forEach { hex ->
                            val c = parseHexColorOrDefault(hex)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (selectedHex == hex) 3.dp else 1.dp,
                                        color = if (selectedHex == hex) Color.White else Color.Gray,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedHex = hex }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Close Friends only", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = closeFriendsOnly, onCheckedChange = { closeFriendsOnly = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = caption.isNotBlank(),
                    onClick = {
                        viewModel.postTextStory(caption, selectedHex, closeFriendsOnly) {
                            showTextStoryComposer = false
                        }
                    }
                ) { Text("Post") }
            },
            dismissButton = {
                TextButton(onClick = { showTextStoryComposer = false }) { Text("Cancel") }
            }
        )
    }

    if (pendingPhotoBase64 != null) {
        var closeFriendsOnly by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                pendingPhotoBase64 = null
                photoCaption = ""
            },
            title = { Text("Post 24h Photo Story") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val bmp = remember(pendingPhotoBase64) {
                        ImageUtils.decodeBase64ToImageBitmap(pendingPhotoBase64)
                    }
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Selected story photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    OutlinedTextField(
                        value = photoCaption,
                        onValueChange = { photoCaption = it },
                        label = { Text("Add a caption (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Close Friends only", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = closeFriendsOnly, onCheckedChange = { closeFriendsOnly = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val img = pendingPhotoBase64 ?: return@TextButton
                        viewModel.postImageStory(img, photoCaption, closeFriendsOnly) {
                            pendingPhotoBase64 = null
                            photoCaption = ""
                        }
                    }
                ) { Text("Share") }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingPhotoBase64 = null
                    photoCaption = ""
                }) { Text("Cancel") }
            }
        )
    }

    if (pendingVideoPayload != null) {
        var closeFriendsOnly by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                pendingVideoPayload = null
                videoCaption = ""
            },
            title = { Text("Post 24h Video Story") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val thumbBmp = remember(pendingVideoPayload) {
                        ImageUtils.decodeBase64ToImageBitmap(pendingVideoPayload?.thumbnailBase64)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbBmp != null) {
                            Image(
                                bitmap = thumbBmp,
                                contentDescription = "Selected video preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = videoCaption,
                        onValueChange = { videoCaption = it },
                        label = { Text("Add a caption (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Close Friends only", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = closeFriendsOnly, onCheckedChange = { closeFriendsOnly = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val payload = pendingVideoPayload ?: return@TextButton
                        viewModel.postVideoStory(
                            videoBase64 = payload.videoBase64,
                            thumbnailBase64 = payload.thumbnailBase64,
                            caption = videoCaption,
                            closeFriendsOnly = closeFriendsOnly
                        ) {
                            pendingVideoPayload = null
                            videoCaption = ""
                        }
                    }
                ) { Text("Share Video") }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingVideoPayload = null
                    videoCaption = ""
                }) { Text("Cancel") }
            }
        )
    }

    val liveStories = (storiesState as? UiState.Success)?.data.orEmpty()
    val viewingStory = activeViewingStoryId?.let { id -> liveStories.firstOrNull { it.id == id } }
    viewingStory?.let { story ->
        val isLiked = viewModel.currentUserId in story.likedByUids
        Dialog(
            onDismissRequest = { activeViewingStoryId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val bg = parseHexColorOrDefault(story.backgroundHex)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bg)
            ) {
                when (StoryKind.fromRaw(story.storyKind)) {
                    StoryKind.VIDEO -> {
                        val videoFile = remember(story.id, story.videoBase64) {
                            ImageUtils.decodeBase64ToTempVideoFile(context, story.id, story.videoBase64)
                        }
                        if (videoFile != null) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        setVideoURI(Uri.fromFile(videoFile))
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            start()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    StoryKind.IMAGE -> {
                        val bmp = remember(story.imageBase64) {
                            ImageUtils.decodeBase64ToImageBitmap(story.imageBase64)
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = story.caption,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    StoryKind.TEXT -> Unit
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, StoryMaroonRing, CircleShape)
                                .padding(2.dp)
                        ) {
                            UserAvatar(name = story.authorName, photoUrl = story.authorPhotoUrl, sizeDp = 42)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(story.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${formatTimestampShort(story.createdAt)} • ${formatExpiryRemaining(story.expiresAtMs)}",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    IconButton(onClick = { activeViewingStoryId = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (story.caption.isNotBlank()) {
                        Text(
                            text = story.caption,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${story.viewerUids.size} views",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Surface(
                            onClick = { viewModel.toggleLikeStory(story) },
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("viewer_like_story_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Like story",
                                    tint = if (isLiked) Color(0xFFFF4D6D) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isLiked) "Liked (${story.likedByUids.size})" else "Like (${story.likedByUids.size})",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
