package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import com.example.ai.configureAppCheck
import com.example.ui.OndiScreen
import com.example.ui.OndiViewModel
import com.example.ui.screens.AllChatsScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageSearchScreen
import com.example.ui.screens.TalkScreen
import com.example.ui.studio.StudioScreen
import com.example.ui.theme.OndiTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: OndiViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            OndiTheme(darkTheme = settings.isDarkTheme) {
                OndiAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun OndiAppRoot(viewModel: OndiViewModel) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            if (msg == "Chat deleted") {
                val result = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                }
            } else {
                snackbarHostState.showSnackbar(
                    message = msg,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is OndiScreen.Studio || targetState is OndiScreen.Home) {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 6 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 5 })
                } else {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 5 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 })
                }
            },
            label = "ondi_navigation"
        ) { current ->
            when (current) {
                is OndiScreen.Studio -> {
                    StudioScreen(
                        onOpenRealOndiApp = viewModel::navigateToHome,
                        onOpenLivePrompt = { prompt ->
                            viewModel.startNewChat(initialPrompt = prompt.ifBlank { null })
                        },
                        onOpenLiveTalk = viewModel::navigateToTalk,
                        onOpenLiveImageSearch = viewModel::navigateToImageSearch,
                        onShowMessage = { msg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(msg)
                            }
                        }
                    )
                }

                is OndiScreen.Home -> {
                    BackHandler { viewModel.navigateToStudio() }
                    HomeScreen(
                        userName = settings.userName,
                        selectedModel = settings.selectedModel,
                        isDarkTheme = settings.isDarkTheme,
                        sessions = sessions,
                        onSelectModel = viewModel::selectModel,
                        onUpdateUserName = viewModel::updateUserName,
                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                        onTalkClick = viewModel::navigateToTalk,
                        onNewChatClick = { viewModel.startNewChat() },
                        onImageSearchClick = viewModel::navigateToImageSearch,
                        onSeeAllClick = viewModel::navigateToAllChats,
                        onOpenSession = viewModel::openSession,
                        onSendPrompt = { prompt -> viewModel.startNewChat(initialPrompt = prompt) },
                        onRenameSession = viewModel::renameSession,
                        onTogglePin = viewModel::togglePin,
                        onDeleteSession = viewModel::deleteSession
                    )
                }

                is OndiScreen.Chat -> {
                    val activeSession = sessions.firstOrNull { it.id == current.sessionId }
                    ChatScreen(
                        session = activeSession,
                        selectedModel = settings.selectedModel,
                        messages = activeMessages,
                        generationState = generationState,
                        onBack = viewModel::navigateToHome,
                        onSendMessage = { text, img -> viewModel.sendMessage(text, img) },
                        onRenameSession = viewModel::renameSession,
                        onDeleteSession = viewModel::deleteSession,
                        onCopiedToast = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Copied to clipboard")
                            }
                        }
                    )
                }

                is OndiScreen.Talk -> {
                    TalkScreen(
                        voiceState = voiceState,
                        onBack = viewModel::navigateToHome,
                        onUpdateListening = viewModel::updateVoiceListening,
                        onUpdateTranscript = viewModel::updateVoiceTranscript,
                        onUpdateSpeaking = viewModel::updateVoiceSpeaking,
                        onUpdateError = viewModel::updateVoiceError,
                        onSubmitQuery = viewModel::submitVoiceQuery,
                        onContinueInChat = viewModel::continueVoiceInChat
                    )
                }

                is OndiScreen.ImageSearch -> {
                    ImageSearchScreen(
                        onBack = viewModel::navigateToHome,
                        onAnalyzeImage = { prompt, uri ->
                            viewModel.startNewChat(initialPrompt = prompt, imageUri = uri)
                        }
                    )
                }

                is OndiScreen.AllChats -> {
                    AllChatsScreen(
                        sessions = sessions,
                        onBack = viewModel::navigateToHome,
                        onOpenSession = viewModel::openSession,
                        onRenameSession = viewModel::renameSession,
                        onTogglePin = viewModel::togglePin,
                        onDeleteSession = viewModel::deleteSession
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        )
    }
}
