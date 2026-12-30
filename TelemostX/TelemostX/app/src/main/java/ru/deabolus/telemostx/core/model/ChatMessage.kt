package ru.deabolus.telemostx.core.model

/**
 * Domain message model. A pending local message is not a server delivery.
 */
data class ChatMessage(
    val id: String,
    val chatId: String,
    val senderId: String,
    val text: String,
    val timestampMillis: Long,
    val senderName: String,
    val origin: MessageOrigin,
    val syncState: MessageSyncState
)

enum class MessageOrigin {
    DEMO,
    LOCAL,
    REMOTE
}

enum class MessageSyncState {
    NONE,
    PENDING,
    SENT,
    FAILED
}
