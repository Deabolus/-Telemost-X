package ru.deabolus.telemostx.core.repository

import androidx.room.withTransaction
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.deabolus.telemostx.core.demo.DemoChatData
import ru.deabolus.telemostx.core.model.Chat
import ru.deabolus.telemostx.core.model.ChatKind
import ru.deabolus.telemostx.core.model.ChatMessage
import ru.deabolus.telemostx.core.model.ChatPreview
import ru.deabolus.telemostx.core.model.MessageOrigin
import ru.deabolus.telemostx.core.model.MessageSyncState
import ru.deabolus.telemostx.core.storage.AppDatabase
import ru.deabolus.telemostx.core.storage.ChatPreviewRow
import ru.deabolus.telemostx.core.storage.entity.ChatEntity
import ru.deabolus.telemostx.core.storage.entity.MessageEntity

class RoomChatRepository(private val database: AppDatabase) : ChatRepository {
    private val chatDao = database.chatDao()
    private val messageDao = database.messageDao()

    override fun observeChats(): Flow<List<ChatPreview>> =
        chatDao.observePreviews().map { rows -> rows.map { it.toDomain() } }

    override fun observeMessages(chatId: String): Flow<List<ChatMessage>> =
        messageDao.observeForChat(chatId).map { messages -> messages.map { it.toDomain() } }

    override fun observePendingMessages(): Flow<List<ChatMessage>> =
        messageDao.observePending().map { messages -> messages.map { it.toDomain() } }

    override suspend fun ensureDemoData() {
        database.withTransaction {
            DemoChatData.fixtures().forEach { fixture ->
                chatDao.insertIfAbsent(fixture.chat.toEntity())
                messageDao.insertIfAbsent(fixture.messages.map { it.toEntity() })
            }
        }
    }

    override suspend fun saveLocalMessage(chatId: String, text: String): ChatMessage {
        val normalizedText = text.trim()
        require(normalizedText.isNotEmpty()) { "Message text must not be blank" }

        val timestamp = System.currentTimeMillis()
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = LOCAL_SENDER_ID,
            senderName = LOCAL_SENDER_NAME,
            text = normalizedText,
            timestampMillis = timestamp,
            origin = MessageOrigin.LOCAL,
            syncState = MessageSyncState.PENDING
        )

        database.withTransaction {
            require(chatDao.findById(chatId) != null) { "Unknown chat id: $chatId" }
            messageDao.insert(message.toEntity())
            check(chatDao.updateActivity(chatId, timestamp) == 1) {
                "Chat disappeared while saving message: $chatId"
            }
        }
        return message
    }

    override suspend fun updateMessageSyncState(messageId: String, syncState: MessageSyncState) {
        require(syncState != MessageSyncState.NONE) { "A sync state is required for local messages" }
        check(messageDao.updateSyncState(messageId, syncState.name) == 1) {
            "Unknown message id: $messageId"
        }
    }

    private fun Chat.toEntity() = ChatEntity(
        id = id,
        title = title,
        initials = initials,
        kind = kind.name,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun ChatMessage.toEntity() = MessageEntity(
        id = id,
        chatId = chatId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        timestampMillis = timestampMillis,
        origin = origin.name,
        syncState = syncState.name
    )

    private fun MessageEntity.toDomain() = ChatMessage(
        id = id,
        chatId = chatId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        timestampMillis = timestampMillis,
        origin = MessageOrigin.valueOf(origin),
        syncState = MessageSyncState.valueOf(syncState)
    )

    private fun ChatPreviewRow.toDomain(): ChatPreview {
        val chat = Chat(
            id = id,
            title = title,
            initials = initials,
            kind = ChatKind.valueOf(kind),
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
        val message = lastMessageId?.let {
            ChatMessage(
                id = it,
                chatId = id,
                senderId = checkNotNull(lastMessageSenderId),
                senderName = checkNotNull(lastMessageSenderName),
                text = checkNotNull(lastMessageText),
                timestampMillis = checkNotNull(lastMessageTimestampMillis),
                origin = MessageOrigin.valueOf(checkNotNull(lastMessageOrigin)),
                syncState = MessageSyncState.valueOf(checkNotNull(lastMessageSyncState))
            )
        }
        return ChatPreview(chat, message)
    }

    companion object {
        private const val LOCAL_SENDER_ID = "local-user"
        private const val LOCAL_SENDER_NAME = "Вы"
    }
}
