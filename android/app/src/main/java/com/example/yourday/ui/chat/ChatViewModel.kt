package com.example.yourday.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.yourday.audio.VoicePlayer
import com.example.yourday.audio.VoiceRecorder
import com.example.yourday.data.AgentMessageRequest
import com.example.yourday.data.ApiService
import com.example.yourday.data.AppPreferences
import com.example.yourday.data.CalendarProposalItem
import com.example.yourday.data.SttRequest
import com.example.yourday.data.TaskCreateRequest
import com.example.yourday.data.TaskItem
import com.example.yourday.data.TaskUpdateRequest
import com.example.yourday.data.TtsRequest
import com.example.yourday.data.conciseVoiceGreeting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ChatMessage(val id: String) {
    data class User(
        val messageId: String = UUID.randomUUID().toString(),
        val text: String
    ) : ChatMessage(messageId)

    data class Assistant(
        val messageId: String = UUID.randomUUID().toString(),
        val reply: String,
        val intent: String = "task_breakdown",
        val firstAction: String = "",
        val tasks: List<TaskItem> = emptyList(),
        val calendarProposals: List<CalendarProposalItem> = emptyList(),
        val persisted: Boolean = false
    ) : ChatMessage(messageId)
}

private val DEFAULT_SKETCH_TASKS = listOf(
    TaskItem(title = "Finish project proposal", estimated_minutes = 15, completed = false),
    TaskItem(title = "Reply to email", estimated_minutes = 10, completed = false),
    TaskItem(title = "Plan weekend trip to Kerala", estimated_minutes = 20, completed = false)
)

data class ChatUiState(
    val userName: String = "",
    val languageCode: String = "en-IN",
    val speakerId: String = "priya",
    val isVoiceMuted: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val messages: List<ChatMessage> = listOf(
        ChatMessage.Assistant(
            reply = "Hi! I'm Yourday, powered by Sarvam-105B. Tell me what you're putting off or what's due soon, and I'll break it into small, doable steps.",
            intent = "welcome",
            firstAction = "Share one task or deadline on your mind"
        )
    ),
    val draftInput: String = "",
    val isLoading: Boolean = false,
    val isRecording: Boolean = false,
    val isTranscribing: Boolean = false,
    val isSpeaking: Boolean = false,
    val speakingId: String? = null,
    val errorMessage: String? = null,
    val lastFailedMessage: String? = null,
    val savedTasks: List<TaskItem> = DEFAULT_SKETCH_TASKS,
    val savingTaskTitles: Set<String> = emptySet(),
    val suggestedPrompts: List<String> = listOf(
        "I have an assignment due tomorrow and feel overwhelmed",
        "Help me plan my next 2 hours",
        "Break my project into 10-minute steps",
        "I can't start — give me a 5-minute action"
    )
)

class ChatViewModel(
    private val apiService: ApiService,
    private val prefs: AppPreferences,
    private val voicePlayer: VoicePlayer,
    private val voiceRecorder: VoiceRecorder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(
            userName = prefs.userName,
            languageCode = prefs.languageCode,
            speakerId = prefs.speakerId,
            isVoiceMuted = prefs.isVoiceMuted,
            onboardingCompleted = prefs.onboardingCompleted
        )
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var hasGreetedThisSession = false
    private val ttsCache = mutableMapOf<String, String>()

    init {
        refreshTasks()
    }

    fun completeOnboarding(name: String, languageCode: String) {
        val cleanName = name.trim().ifEmpty { "Friend" }
        prefs.userName = cleanName
        prefs.languageCode = languageCode
        prefs.onboardingCompleted = true
        _uiState.update {
            it.copy(
                userName = cleanName,
                languageCode = languageCode,
                onboardingCompleted = true
            )
        }
    }

    fun updateLanguage(languageCode: String) {
        prefs.languageCode = languageCode
        _uiState.update { it.copy(languageCode = languageCode) }
    }

    fun updateSpeaker(speakerId: String) {
        prefs.speakerId = speakerId
        _uiState.update { it.copy(speakerId = speakerId) }
    }

    fun toggleVoiceMute() {
        val nextMuted = !_uiState.value.isVoiceMuted
        prefs.isVoiceMuted = nextMuted
        if (nextMuted) {
            stopSpeaking()
        }
        _uiState.update { it.copy(isVoiceMuted = nextMuted) }
    }

    fun maybeGreetOnLaunch() {
        val state = _uiState.value
        if (hasGreetedThisSession || !state.onboardingCompleted || state.isVoiceMuted) return
        hasGreetedThisSession = true
        val pendingCount = state.savedTasks.count { !it.completed }
        val greeting = conciseVoiceGreeting(
            languageCode = state.languageCode,
            userName = state.userName,
            pendingCount = pendingCount
        )
        speakText(text = greeting, languageCode = state.languageCode, speakingId = "launch_greeting")
    }

    fun startVoiceInput() {
        if (_uiState.value.isRecording || _uiState.value.isTranscribing) return
        stopSpeaking()
        try {
            voiceRecorder.startRecording()
            _uiState.update { it.copy(isRecording = true, errorMessage = null) }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isRecording = false,
                    errorMessage = e.localizedMessage ?: "Could not start microphone"
                )
            }
        }
    }

    fun stopVoiceInputAndTranscribe(autoSend: Boolean = true) {
        if (!_uiState.value.isRecording) return
        val audioBase64 = voiceRecorder.stopAndReadBase64()
        if (audioBase64.isNullOrBlank()) {
            _uiState.update {
                it.copy(isRecording = false, errorMessage = "No audio captured. Try speaking again.")
            }
            return
        }

        _uiState.update { it.copy(isRecording = false, isTranscribing = true) }
        val lang = _uiState.value.languageCode
        viewModelScope.launch {
            try {
                val res = apiService.transcribeAudio(
                    SttRequest(audio_base64 = audioBase64, language_code = lang, audio_format = "wav")
                )
                val transcript = res.transcript.trim()
                _uiState.update { it.copy(isTranscribing = false) }
                if (transcript.isNotEmpty()) {
                    if (autoSend) {
                        sendMessage(transcript)
                    } else {
                        _uiState.update { it.copy(draftInput = transcript) }
                    }
                } else {
                    _uiState.update {
                        it.copy(errorMessage = "Could not hear speech clearly. Please try again.")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isTranscribing = false,
                        errorMessage = e.localizedMessage ?: "Voice transcription failed"
                    )
                }
            }
        }
    }

    fun updateUserName(name: String) {
        val clean = name.trim().ifEmpty { return }
        prefs.userName = clean
        _uiState.update { it.copy(userName = clean) }
    }

    fun reopenOnboarding() {
        _uiState.update { it.copy(onboardingCompleted = false) }
    }

    fun speakText(
        text: String,
        languageCode: String = _uiState.value.languageCode,
        speakingId: String = "tts"
    ) {
        if (text.isBlank()) return
        if (_uiState.value.isSpeaking && _uiState.value.speakingId == speakingId) {
            stopSpeaking()
            return
        }
        val speaker = _uiState.value.speakerId
        val cacheKey = "$languageCode|$speaker|$text"
        val cachedAudio = ttsCache[cacheKey]
        if (cachedAudio != null) {
            _uiState.update { it.copy(isSpeaking = true, speakingId = speakingId, errorMessage = null) }
            voicePlayer.playBase64Mp3(
                base64Audio = cachedAudio,
                onComplete = { _uiState.update { it.copy(isSpeaking = false, speakingId = null) } },
                onError = { err -> _uiState.update { it.copy(isSpeaking = false, speakingId = null, errorMessage = err) } }
            )
            return
        }

        _uiState.update { it.copy(isSpeaking = true, speakingId = speakingId, errorMessage = null) }
        viewModelScope.launch {
            try {
                val res = apiService.synthesizeSpeech(
                    TtsRequest(
                        text = text,
                        language_code = languageCode,
                        speaker = speaker
                    )
                )
                ttsCache[cacheKey] = res.audio_base64
                voicePlayer.playBase64Mp3(
                    base64Audio = res.audio_base64,
                    onComplete = {
                        _uiState.update { it.copy(isSpeaking = false, speakingId = null) }
                    },
                    onError = { err ->
                        _uiState.update {
                            it.copy(isSpeaking = false, speakingId = null, errorMessage = err)
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSpeaking = false,
                        speakingId = null,
                        errorMessage = e.localizedMessage ?: "Could not generate Sarvam voice"
                    )
                }
            }
        }
    }

    private fun prefetchTts(text: String, languageCode: String) {
        if (text.isBlank() || _uiState.value.isVoiceMuted) return
        val speaker = _uiState.value.speakerId
        val cacheKey = "$languageCode|$speaker|$text"
        if (ttsCache.containsKey(cacheKey)) return
        viewModelScope.launch {
            try {
                val res = apiService.synthesizeSpeech(
                    TtsRequest(text = text, language_code = languageCode, speaker = speaker)
                )
                ttsCache[cacheKey] = res.audio_base64
            } catch (_: Exception) {
            }
        }
    }

    fun stopSpeaking() {
        voicePlayer.stop()
        _uiState.update { it.copy(isSpeaking = false, speakingId = null) }
    }

    fun onDraftChange(newText: String) {
        _uiState.update { it.copy(draftInput = newText) }
    }

    fun sendMessage(overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.draftInput).trim()
        if (text.isEmpty() || _uiState.value.isLoading) return

        val userMsg = ChatMessage.User(text = text)
        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMsg,
                draftInput = if (overrideText == null) "" else state.draftInput,
                isLoading = true,
                errorMessage = null,
                lastFailedMessage = null
            )
        }

        requestAgentReply(text)
    }

    fun retryLastMessage() {
        val failedText = _uiState.value.lastFailedMessage ?: return
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                lastFailedMessage = null
            )
        }
        requestAgentReply(failedText)
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun requestAgentReply(messageText: String) {
        val stateSnapshot = _uiState.value
        viewModelScope.launch {
            try {
                val response = apiService.sendMessage(
                    AgentMessageRequest(
                        message = messageText,
                        language_code = stateSnapshot.languageCode,
                        user_name = stateSnapshot.userName.ifBlank { null }
                    )
                )
                val assistantMsg = ChatMessage.Assistant(
                    reply = response.reply,
                    intent = response.intent,
                    firstAction = response.first_action,
                    tasks = response.tasks,
                    calendarProposals = response.calendar_proposals,
                    persisted = response.persisted
                )

                _uiState.update { state ->
                    val mergedTasks = if (response.persisted) {
                        mergeTasks(state.savedTasks, response.tasks)
                    } else {
                        state.savedTasks
                    }
                    state.copy(
                        messages = state.messages + assistantMsg,
                        isLoading = false,
                        savedTasks = mergedTasks
                    )
                }
                prefetchTts(response.reply, stateSnapshot.languageCode)
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Could not reach the Yourday backend."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = reason,
                        lastFailedMessage = messageText
                    )
                }
            }
        }
    }

    fun saveTaskFromChat(task: TaskItem) {
        if (_uiState.value.savedTasks.any { it.title.equals(task.title, ignoreCase = true) }) {
            return
        }
        _uiState.update { it.copy(savingTaskTitles = it.savingTaskTitles + task.title) }

        viewModelScope.launch {
            val savedItem = try {
                val created = apiService.createTask(
                    TaskCreateRequest(
                        title = task.title,
                        estimated_minutes = task.estimated_minutes
                    )
                )
                TaskItem(
                    id = created.id,
                    title = created.title,
                    estimated_minutes = created.estimated_minutes,
                    completed = created.completed
                )
            } catch (_: Exception) {
                task
            }

            _uiState.update { state ->
                state.copy(
                    savedTasks = mergeTasks(state.savedTasks, listOf(savedItem)),
                    savingTaskTitles = state.savingTaskTitles - task.title
                )
            }
        }
    }

    fun addManualTask(title: String, estimatedMinutes: Int = 15) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            val item = try {
                val created = apiService.createTask(
                    TaskCreateRequest(title = trimmed, estimated_minutes = estimatedMinutes)
                )
                TaskItem(
                    id = created.id,
                    title = created.title,
                    estimated_minutes = created.estimated_minutes,
                    completed = created.completed
                )
            } catch (_: Exception) {
                TaskItem(title = trimmed, estimated_minutes = estimatedMinutes)
            }
            _uiState.update { state ->
                state.copy(savedTasks = listOf(item) + state.savedTasks)
            }
        }
    }

    fun toggleTaskCompleted(task: TaskItem) {
        val nextCompleted = !task.completed
        _uiState.update { state ->
            state.copy(
                savedTasks = state.savedTasks.map {
                    if (it == task) it.copy(completed = nextCompleted) else it
                }
            )
        }

        val taskId = task.id ?: return
        viewModelScope.launch {
            try {
                apiService.updateTask(taskId, TaskUpdateRequest(completed = nextCompleted))
            } catch (_: Exception) {
            }
        }
    }

    fun deleteTask(task: TaskItem) {
        _uiState.update { state ->
            state.copy(savedTasks = state.savedTasks.filterNot { it == task })
        }

        val taskId = task.id ?: return
        viewModelScope.launch {
            try {
                apiService.deleteTask(taskId)
            } catch (_: Exception) {
            }
        }
    }

    fun refreshTasks() {
        viewModelScope.launch {
            try {
                val remote = apiService.listTasks()
                if (remote.isNotEmpty()) {
                    val mapped = remote.map {
                        TaskItem(
                            id = it.id,
                            title = it.title,
                            estimated_minutes = it.estimated_minutes,
                            completed = it.completed
                        )
                    }
                    _uiState.update { state ->
                        state.copy(savedTasks = mergeTasks(mapped, state.savedTasks))
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun mergeTasks(existing: List<TaskItem>, incoming: List<TaskItem>): List<TaskItem> {
        val seen = existing.map { it.title.lowercase() }.toMutableSet()
        val additions = incoming.filter { seen.add(it.title.lowercase()) }
        return existing + additions
    }

    override fun onCleared() {
        voicePlayer.stop()
        voiceRecorder.stopSilently()
        super.onCleared()
    }

    class Factory(
        private val apiService: ApiService,
        private val prefs: AppPreferences,
        private val voicePlayer: VoicePlayer,
        private val voiceRecorder: VoiceRecorder
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChatViewModel(apiService, prefs, voicePlayer, voiceRecorder) as T
        }
    }
}
