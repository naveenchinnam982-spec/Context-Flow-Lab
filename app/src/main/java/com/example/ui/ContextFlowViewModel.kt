package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExampleFlowsData
import com.example.engine.ContextFlowEngine
import com.example.model.ChatMessage
import com.example.model.ContextState
import com.example.model.ExampleFlow
import com.example.model.IntentRecord
import com.example.model.MessageRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ContextFlowUiState(
    val conversation: List<ChatMessage> = emptyList(),
    val currentContext: ContextState = ContextState(
        turnNumber = 0,
        activeTopic = "Idle — Ready for input",
        entitiesMentioned = emptyList(),
        lastUserIntent = "idle",
        unresolvedReferences = emptyList(),
        resolvedQuery = "",
        responseText = "",
        isClarification = false,
        explanation = "Context Flow Lab is standing by. Start a conversation or select a guided flow."
    ),
    val previousContext: ContextState? = null,
    val intentTimeline: List<IntentRecord> = emptyList(),
    val isGenerating: Boolean = false,
    val showInlineInterpretation: Boolean = true,
    val isDarkMode: Boolean = true,
    val showMobileContextDrawer: Boolean = false,
    val activeSimulationFlow: ExampleFlow? = null,
    val isSimulationPlaying: Boolean = false,
    val simulationStep: Int = 0,
    val totalSimulationSteps: Int = 0,
    val copiedMessageId: String? = null,
    val lastChangedFields: Set<String> = emptySet(),
    val userErrorMessage: String? = null
)

class ContextFlowViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = ContextFlowEngine()
    private val _uiState = MutableStateFlow(ContextFlowUiState())
    val uiState: StateFlow<ContextFlowUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null

    fun onInputTextChange(text: String) {
        // Managed locally or through UI state if needed
    }

    fun sendMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isBlank() || _uiState.value.isGenerating) return

        stopSimulation()

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.USER,
            rawText = trimmed,
            timestamp = System.currentTimeMillis()
        )

        val updatedConversation = _uiState.value.conversation + userMessage
        _uiState.update {
            it.copy(
                conversation = updatedConversation,
                isGenerating = true,
                userErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                processMessageTurn(trimmed, userMessage.id)
            } catch (e: Exception) {
                val errorMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = MessageRole.ASSISTANT,
                    rawText = "Failed to resolve context: ${e.localizedMessage ?: "Unknown error"}",
                    isError = true,
                    errorMessage = e.localizedMessage,
                    timestamp = System.currentTimeMillis()
                )
                _uiState.update {
                    it.copy(
                        conversation = it.conversation + errorMsg,
                        isGenerating = false,
                        userErrorMessage = "API error occurred. You can retry the message."
                    )
                }
            }
        }
    }

    private suspend fun processMessageTurn(userText: String, userMessageId: String) {
        val currentContext = _uiState.value.currentContext
        val conversation = _uiState.value.conversation

        val newContext = engine.processTurn(userText, currentContext, conversation)

        val changedFields = mutableSetOf<String>()
        if (newContext.activeTopic != currentContext.activeTopic) changedFields.add("active_topic")
        if (newContext.entitiesMentioned != currentContext.entitiesMentioned) changedFields.add("entities")
        if (newContext.lastUserIntent != currentContext.lastUserIntent) changedFields.add("intent")
        if (newContext.resolvedQuery != currentContext.resolvedQuery) changedFields.add("resolved_query")

        val newlyAddedEntities = newContext.entitiesMentioned - currentContext.entitiesMentioned.toSet()

        val assistantMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.ASSISTANT,
            rawText = newContext.responseText,
            resolvedQuery = newContext.resolvedQuery,
            intent = newContext.lastUserIntent,
            isClarification = newContext.isClarification,
            explanation = newContext.explanation,
            contextSnapshot = newContext,
            timestamp = System.currentTimeMillis(),
            newlyAddedEntities = newlyAddedEntities
        )

        val intentRecord = IntentRecord(
            turnNumber = newContext.turnNumber,
            intent = newContext.lastUserIntent,
            userSnippet = userText.take(45),
            activeTopic = newContext.activeTopic,
            resolvedQuery = newContext.resolvedQuery,
            isClarification = newContext.isClarification,
            timestamp = System.currentTimeMillis()
        )

        _uiState.update {
            it.copy(
                conversation = it.conversation + assistantMessage,
                previousContext = it.currentContext,
                currentContext = newContext,
                intentTimeline = it.intentTimeline + intentRecord,
                isGenerating = false,
                lastChangedFields = changedFields
            )
        }
    }

    fun retryMessage(messageId: String) {
        val conv = _uiState.value.conversation
        val failedIdx = conv.indexOfFirst { it.id == messageId }
        if (failedIdx == -1) return

        // Find preceding user message
        val userMsg = conv.take(failedIdx).lastOrNull { it.role == MessageRole.USER } ?: return

        // Clean up error message
        val cleaned = conv.filterNot { it.id == messageId }
        _uiState.update {
            it.copy(
                conversation = cleaned,
                isGenerating = true,
                userErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                processMessageTurn(userMsg.rawText, userMsg.id)
            } catch (e: Exception) {
                val errorMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = MessageRole.ASSISTANT,
                    rawText = "Failed to resolve context on retry: ${e.localizedMessage ?: "Unknown error"}",
                    isError = true,
                    errorMessage = e.localizedMessage,
                    timestamp = System.currentTimeMillis()
                )
                _uiState.update {
                    it.copy(
                        conversation = it.conversation + errorMsg,
                        isGenerating = false
                    )
                }
            }
        }
    }

    fun startGuidedFlow(flow: ExampleFlow) {
        resetConversation()
        _uiState.update {
            it.copy(
                activeSimulationFlow = flow,
                isSimulationPlaying = true,
                simulationStep = 0,
                totalSimulationSteps = flow.turns.size
            )
        }

        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            for ((index, turn) in flow.turns.withIndex()) {
                _uiState.update { it.copy(simulationStep = index + 1) }

                // Add user message
                val userMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = MessageRole.USER,
                    rawText = turn.userMessage,
                    timestamp = System.currentTimeMillis()
                )
                _uiState.update {
                    it.copy(
                        conversation = it.conversation + userMsg,
                        isGenerating = true
                    )
                }

                // Realistic typing/thinking pause
                delay(1200L)

                // Process turn
                val currentContext = _uiState.value.currentContext
                val newContext = engine.resolveOnDevice(turn.userMessage, currentContext, _uiState.value.conversation)

                val changedFields = mutableSetOf<String>()
                if (newContext.activeTopic != currentContext.activeTopic) changedFields.add("active_topic")
                if (newContext.entitiesMentioned != currentContext.entitiesMentioned) changedFields.add("entities")
                if (newContext.lastUserIntent != currentContext.lastUserIntent) changedFields.add("intent")
                if (newContext.resolvedQuery != currentContext.resolvedQuery) changedFields.add("resolved_query")

                val assistantMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = MessageRole.ASSISTANT,
                    rawText = newContext.responseText,
                    resolvedQuery = newContext.resolvedQuery,
                    intent = newContext.lastUserIntent,
                    isClarification = newContext.isClarification,
                    explanation = newContext.explanation,
                    contextSnapshot = newContext,
                    timestamp = System.currentTimeMillis(),
                    newlyAddedEntities = newContext.entitiesMentioned - currentContext.entitiesMentioned.toSet()
                )

                val intentRecord = IntentRecord(
                    turnNumber = newContext.turnNumber,
                    intent = newContext.lastUserIntent,
                    userSnippet = turn.userMessage.take(45),
                    activeTopic = newContext.activeTopic,
                    resolvedQuery = newContext.resolvedQuery,
                    isClarification = newContext.isClarification,
                    timestamp = System.currentTimeMillis()
                )

                _uiState.update {
                    it.copy(
                        conversation = it.conversation + assistantMsg,
                        previousContext = it.currentContext,
                        currentContext = newContext,
                        intentTimeline = it.intentTimeline + intentRecord,
                        isGenerating = false,
                        lastChangedFields = changedFields
                    )
                }

                // Natural pacing pause between turns if not last
                if (index < flow.turns.size - 1) {
                    delay(2200L)
                }
            }

            _uiState.update { it.copy(isSimulationPlaying = false) }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _uiState.update {
            it.copy(
                isSimulationPlaying = false,
                activeSimulationFlow = null,
                isGenerating = false
            )
        }
    }

    fun toggleInlineInterpretation() {
        _uiState.update { it.copy(showInlineInterpretation = !it.showInlineInterpretation) }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun toggleMobileContextDrawer() {
        _uiState.update { it.copy(showMobileContextDrawer = !it.showMobileContextDrawer) }
    }

    fun setMobileContextDrawer(isOpen: Boolean) {
        _uiState.update { it.copy(showMobileContextDrawer = isOpen) }
    }

    fun resetConversation() {
        stopSimulation()
        _uiState.update {
            it.copy(
                conversation = emptyList(),
                currentContext = ContextState(
                    turnNumber = 0,
                    activeTopic = "Idle — Ready for input",
                    entitiesMentioned = emptyList(),
                    lastUserIntent = "idle",
                    unresolvedReferences = emptyList(),
                    resolvedQuery = "",
                    responseText = "",
                    isClarification = false,
                    explanation = "Session reset. Ready for new context thread."
                ),
                previousContext = null,
                intentTimeline = emptyList(),
                isGenerating = false,
                activeSimulationFlow = null,
                lastChangedFields = emptySet(),
                userErrorMessage = null
            )
        }
    }

    fun copyToClipboard(text: String, messageId: String? = null) {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Context Flow Message", text)
        clipboard.setPrimaryClip(clip)

        if (messageId != null) {
            _uiState.update { it.copy(copiedMessageId = messageId) }
            viewModelScope.launch {
                delay(2000L)
                _uiState.update { if (it.copiedMessageId == messageId) it.copy(copiedMessageId = null) else it }
            }
        }
    }
}
