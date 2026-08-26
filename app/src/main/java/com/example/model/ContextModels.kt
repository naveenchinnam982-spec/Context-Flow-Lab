package com.example.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Structured Context State representing the dialogue state carried across turns.
 */
@JsonClass(generateAdapter = true)
data class ContextState(
    @Json(name = "turn_number")
    val turnNumber: Int = 0,

    @Json(name = "active_topic")
    val activeTopic: String = "Idle",

    @Json(name = "entities_mentioned")
    val entitiesMentioned: List<String> = emptyList(),

    @Json(name = "last_user_intent")
    val lastUserIntent: String = "ask_fact", // "ask_fact" | "compare" | "clarify" | "follow_up" | "change_topic"

    @Json(name = "unresolved_references")
    val unresolvedReferences: List<String> = emptyList(),

    @Json(name = "resolved_query")
    val resolvedQuery: String = "",

    @Json(name = "response_text")
    val responseText: String = "",

    @Json(name = "is_clarification")
    val isClarification: Boolean = false,

    @Json(name = "explanation")
    val explanation: String = ""
)

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val rawText: String,
    val resolvedQuery: String? = null,
    val intent: String? = null,
    val isClarification: Boolean = false,
    val explanation: String? = null,
    val contextSnapshot: ContextState? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val newlyAddedEntities: List<String> = emptyList()
)

data class IntentRecord(
    val turnNumber: Int,
    val intent: String,
    val userSnippet: String,
    val activeTopic: String,
    val resolvedQuery: String,
    val isClarification: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

enum class IntentType(val key: String, val label: String, val description: String) {
    ASK_FACT("ask_fact", "Direct Query", "Direct factual or initial question"),
    FOLLOW_UP("follow_up", "Follow-Up", "Continuation or elliptical elaboration"),
    COMPARE("compare", "Comparison", "Comparative evaluation between tracked entities"),
    CLARIFY("clarify", "Clarification", "Ambiguity resolution or clarification request"),
    CHANGE_TOPIC("change_topic", "Topic Shift", "Transitioning to a new subject");

    companion object {
        fun fromKey(key: String): IntentType {
            return entries.find { it.key.equals(key, ignoreCase = true) } ?: FOLLOW_UP
        }
    }
}

data class ExampleTurn(
    val userMessage: String,
    val expectedIntent: String,
    val expectedResolvedQuery: String,
    val delayMs: Long = 1800L
)

data class ExampleFlow(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val iconName: String,
    val description: String,
    val keyCapability: String,
    val turns: List<ExampleTurn>
)
