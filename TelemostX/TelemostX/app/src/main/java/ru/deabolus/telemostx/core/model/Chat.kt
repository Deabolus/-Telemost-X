package ru.deabolus.telemostx.core.model

enum class ChatKind {
    DEMO,
    LOCAL
}

data class Chat(
    val id: String,
    val title: String,
    val initials: String,
    val kind: ChatKind,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class ChatPreview(
    val chat: Chat,
    val lastMessage: ChatMessage?
)
