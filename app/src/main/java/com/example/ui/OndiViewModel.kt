package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.OndiAiService
import com.example.data.ChatRepository
import com.example.data.UserPrefs
import com.example.data.UserSettings
import com.example.data.local.ChatAccent
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.OndiDatabase
import com.example.data.local.OndiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OndiScreen {
    data object Studio : OndiScreen
    data object Home : OndiScreen
    data class Chat(val sessionId: String) : OndiScreen
    data object Talk : OndiScreen
    data object ImageSearch : OndiScreen
    data object AllChats : OndiScreen
}

sealed interface GenerationState {
    data object Idle : GenerationState
    data object WaitingForToken : GenerationState
    data class Streaming(val sessionId: String, val partialText: String) : GenerationState
    data class Error(val message: String) : GenerationState
}

data class VoiceUiState(
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val transcript: String = "",
    val lastReply: String = "",
    val statusText: String = "Tap the mic to speak with Ondi",
    val errorMessage: String? = null
)

class OndiViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = OndiDatabase.getInstance(application).ondiDao()
    private val repository = ChatRepository(dao)
    private val aiService = OndiAiService(application)
    private val userPrefs = UserPrefs(application)

    private val _currentScreen = MutableStateFlow<OndiScreen>(OndiScreen.Studio)
    val currentScreen: StateFlow<OndiScreen> = _currentScreen.asStateFlow()

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()

    private val _voiceState = MutableStateFlow(VoiceUiState())
    val voiceState: StateFlow<VoiceUiState> = _voiceState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private var lastDeletedSnapshot: Pair<ChatSessionEntity, List<ChatMessageEntity>>? = null

    val settings: StateFlow<UserSettings> = userPrefs.settings

    val sessions: StateFlow<List<ChatSessionEntity>> = repository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            OndiDatabase.seedStarterChatsIfEmpty(dao)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList()) else repository.observeMessages(sessionId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun navigateToStudio() {
        _currentScreen.value = OndiScreen.Studio
        _generationState.value = GenerationState.Idle
    }

    fun navigateToHome() {
        _currentScreen.value = OndiScreen.Home
        _generationState.value = GenerationState.Idle
    }

    fun navigateToAllChats() {
        _currentScreen.value = OndiScreen.AllChats
    }

    fun navigateToTalk() {
        _currentScreen.value = OndiScreen.Talk
    }

    fun navigateToImageSearch() {
        _currentScreen.value = OndiScreen.ImageSearch
    }

    fun openSession(sessionId: String) {
        _activeSessionId.value = sessionId
        _generationState.value = GenerationState.Idle
        _currentScreen.value = OndiScreen.Chat(sessionId)
    }

    fun startNewChat(initialPrompt: String? = null, imageUri: String? = null) {
        viewModelScope.launch {
            val accent = when ((sessions.value.size) % 3) {
                0 -> ChatAccent.PEACH
                1 -> ChatAccent.MINT
                else -> ChatAccent.CHARCOAL
            }
            val model = settings.value.selectedModel
            val session = repository.createSession(
                initialTitle = if (!initialPrompt.isNullOrBlank()) {
                    initialPrompt.trim().take(36)
                } else {
                    "New chat"
                },
                model = model,
                accent = accent,
                hasImage = !imageUri.isNullOrBlank()
            )
            _activeSessionId.value = session.id
            _currentScreen.value = OndiScreen.Chat(session.id)

            if (!initialPrompt.isNullOrBlank() || !imageUri.isNullOrBlank()) {
                sendMessageInternal(
                    sessionId = session.id,
                    text = initialPrompt.orEmpty(),
                    imageUri = imageUri,
                    isFirstMessage = true
                )
            }
        }
    }

    fun sendMessage(text: String, imageUri: String? = null) {
        val sessionId = _activeSessionId.value ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty() && imageUri.isNullOrBlank()) return
        val isFirst = activeMessages.value.isEmpty()
        viewModelScope.launch {
            sendMessageInternal(sessionId, trimmed, imageUri, isFirst)
        }
    }

    private suspend fun sendMessageInternal(
        sessionId: String,
        text: String,
        imageUri: String?,
        isFirstMessage: Boolean
    ) {
        val priorHistory = repository.getMessages(sessionId)
        val displayUserText = text.ifBlank { "Analyze this image" }

        repository.saveMessage(
            sessionId = sessionId,
            role = "user",
            text = displayUserText,
            imageUri = imageUri
        )

        _generationState.value = GenerationState.WaitingForToken

        if (isFirstMessage) {
            viewModelScope.launch {
                val smartTitle = aiService.generateTitle(displayUserText)
                repository.renameSession(sessionId, smartTitle)
            }
        }

        try {
            val replyText = aiService.streamReply(
                selectedModel = settings.value.selectedModel,
                historyMessages = priorHistory,
                userPrompt = displayUserText,
                imageUriString = imageUri,
                onPartialText = { partial ->
                    _generationState.value = GenerationState.Streaming(sessionId, partial)
                }
            )

            if (replyText.isNotBlank()) {
                repository.saveMessage(
                    sessionId = sessionId,
                    role = "model",
                    text = replyText
                )
                _generationState.value = GenerationState.Idle
            } else {
                val errMsg = "Ondi returned an empty response. Please try again."
                repository.saveMessage(
                    sessionId = sessionId,
                    role = "model",
                    text = errMsg,
                    isError = true
                )
                _generationState.value = GenerationState.Error(errMsg)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI generation timed out", e)
            val errMsg = "Request timed out. Please check your connection and try again."
            repository.saveMessage(
                sessionId = sessionId,
                role = "model",
                text = errMsg,
                isError = true
            )
            _generationState.value = GenerationState.Error(errMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI generation failed", e)
            val errMsg = e.localizedMessage ?: "Unable to reach Ondi right now."
            repository.saveMessage(
                sessionId = sessionId,
                role = "model",
                text = errMsg,
                isError = true
            )
            _generationState.value = GenerationState.Error(errMsg)
        }
    }

    fun submitVoiceQuery(spokenText: String, onSpeakReply: (String) -> Unit) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return

        _voiceState.value = _voiceState.value.copy(
            isListening = false,
            isThinking = true,
            transcript = clean,
            statusText = "Thinking...",
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                val reply = aiService.streamReply(
                    selectedModel = OndiModel.ONDI_FAST,
                    historyMessages = emptyList(),
                    userPrompt = "$clean\n\n(Respond conversationally in 2 to 4 concise sentences suitable for spoken audio.)",
                    onPartialText = { partial ->
                        _voiceState.value = _voiceState.value.copy(lastReply = partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _voiceState.value = _voiceState.value.copy(
                        isThinking = false,
                        lastReply = reply,
                        statusText = "Ready when you are"
                    )
                    onSpeakReply(reply)
                } else {
                    _voiceState.value = _voiceState.value.copy(
                        isThinking = false,
                        errorMessage = "Ondi returned an empty response.",
                        statusText = "Tap the mic to try again"
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice AI timed out", e)
                _voiceState.value = _voiceState.value.copy(
                    isThinking = false,
                    errorMessage = "Connection timed out. Please try again.",
                    statusText = "Tap the mic to try again"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice AI failed", e)
                _voiceState.value = _voiceState.value.copy(
                    isThinking = false,
                    errorMessage = e.localizedMessage ?: "Couldn't reach Ondi.",
                    statusText = "Tap the mic to try again"
                )
            }
        }
    }

    fun updateVoiceListening(isListening: Boolean, status: String) {
        _voiceState.value = _voiceState.value.copy(
            isListening = isListening,
            statusText = status,
            errorMessage = if (isListening) null else _voiceState.value.errorMessage
        )
    }

    fun updateVoiceTranscript(partial: String) {
        _voiceState.value = _voiceState.value.copy(transcript = partial)
    }

    fun updateVoiceSpeaking(isSpeaking: Boolean) {
        _voiceState.value = _voiceState.value.copy(isSpeaking = isSpeaking)
    }

    fun updateVoiceError(message: String) {
        _voiceState.value = _voiceState.value.copy(
            isListening = false,
            isThinking = false,
            errorMessage = message,
            statusText = "Tap the mic to try again"
        )
    }

    fun continueVoiceInChat() {
        val state = _voiceState.value
        if (state.transcript.isBlank()) {
            startNewChat()
            return
        }
        viewModelScope.launch {
            val session = repository.createSession(
                initialTitle = state.transcript.take(36),
                model = settings.value.selectedModel,
                accent = ChatAccent.MINT,
                isVoice = true
            )
            repository.saveMessage(session.id, "user", state.transcript)
            if (state.lastReply.isNotBlank()) {
                repository.saveMessage(session.id, "model", state.lastReply)
            }
            _activeSessionId.value = session.id
            _currentScreen.value = OndiScreen.Chat(session.id)
        }
    }

    fun selectModel(model: OndiModel) {
        userPrefs.setSelectedModel(model)
    }

    fun updateUserName(name: String) {
        userPrefs.setUserName(name)
        _snackbarMessage.tryEmit("Greeting updated")
    }

    fun toggleDarkTheme(enabled: Boolean) {
        userPrefs.setDarkTheme(enabled)
    }

    fun renameSession(sessionId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameSession(sessionId, newTitle)
            _snackbarMessage.tryEmit("Chat renamed")
        }
    }

    fun togglePin(session: ChatSessionEntity) {
        viewModelScope.launch {
            val next = !session.isPinned
            repository.setPinned(session.id, next)
            _snackbarMessage.tryEmit(if (next) "Chat pinned" else "Chat unpinned")
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            val session = repository.getSession(sessionId) ?: return@launch
            val messages = repository.getMessages(sessionId)
            lastDeletedSnapshot = session to messages
            repository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId && _currentScreen.value is OndiScreen.Chat) {
                _activeSessionId.value = null
                _currentScreen.value = OndiScreen.Home
            }
            _snackbarMessage.tryEmit("Chat deleted")
        }
    }

    fun undoDelete(): Boolean {
        val snapshot = lastDeletedSnapshot ?: return false
        lastDeletedSnapshot = null
        viewModelScope.launch {
            repository.restoreSession(snapshot.first, snapshot.second)
        }
        return true
    }

    fun clearError() {
        if (_generationState.value is GenerationState.Error) {
            _generationState.value = GenerationState.Idle
        }
    }

    companion object {
        private const val TAG = "OndiViewModel"
    }
}
