package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.UiState
import com.example.core.configureAppCheck
import com.example.data.model.AppThemeStyle
import com.example.data.repository.AuthRepository
import com.example.data.repository.ChatRepository
import com.example.data.repository.MrBennieAiRepository
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BatBukSplashScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PhoneOnboardingScreen
import com.example.ui.theme.BennieChatTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    var activeThemeStyle by remember { mutableStateOf(AppThemeStyle.CLASSIC_BW) }

    BennieChatTheme(themeStyle = activeThemeStyle) {
        Box(modifier = Modifier.fillMaxSize()) {
            val user = currentUser
            if (user == null) {
                activeThemeStyle = AppThemeStyle.CLASSIC_BW
                AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
            } else {
                val uid = user.uid
                key(uid) {
                val viewModel: MainViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            MainViewModel(
                                chatRepository = ChatRepository(db),
                                aiRepository = MrBennieAiRepository(),
                                currentUserId = uid,
                                currentUserName = user.displayName?.takeIf { it.isNotBlank() }
                                    ?: user.email?.substringBefore("@")
                                    ?: "BatBuk User",
                                currentUserPhotoUrl = user.photoUrl?.toString()
                            )
                        }
                    }
                )

            val context = androidx.compose.ui.platform.LocalContext.current
            LaunchedEffect(uid) {
                val db = FirebaseFirestore.getInstance(
                    context.getString(R.string.firestore_database_id)
                )
                AuthRepository.syncSignedInUserProfile(db, user)
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            viewModel.onAppBackgrounded()
                            viewModel.setPresenceOnline(false)
                        }
                        Lifecycle.Event.ON_START -> {
                            viewModel.onAppResumed()
                            viewModel.setPresenceOnline(true)
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val privateInfoState by viewModel.privateInfoState.collectAsStateWithLifecycle()
            val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()

            LaunchedEffect(privateInfoState) {
                val info = (privateInfoState as? UiState.Success)?.data
                activeThemeStyle = info?.activeThemeStyle() ?: AppThemeStyle.CLASSIC_BW
            }

            when (val infoState = privateInfoState) {
                is UiState.Loading -> {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    PhoneOnboardingScreen(viewModel = viewModel)
                }
                is UiState.Success -> {
                    val info = infoState.data
                    when {
                        info == null || info.phoneNumber.isNullOrBlank() -> {
                            PhoneOnboardingScreen(viewModel = viewModel)
                        }
                        info.appLockEnabled && !info.appPinHash.isNullOrBlank() && !isAppUnlocked -> {
                            AppLockScreen(viewModel = viewModel)
                        }
                        else -> {
                            HomeScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
        }

            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BatBukSplashScreen(onFinished = { showSplash = false })
            }
        }
    }
}
