package ru.deabolus.telemostx.core.repository

import kotlinx.coroutines.flow.Flow
import ru.deabolus.telemostx.core.model.ChatMessage
import ru.deabolus.telemostx.core.model.ChatPreview
import ru.deabolus.telemostx.core.model.MessageSyncState

interface ChatRepository {
    fun observeChats(): Flow<List<ChatPreview>>
    fun observeMessages(chatId: String): Flow<List<ChatMessage>>
    fun observePendingMessages(): Flow<List<ChatMessage>>
    suspend fun ensureDemoData()
    suspend fun saveLocalMessage(chatId: String, text: String): ChatMessage
    suspend fun updateMessageSyncState(messageId: String, syncState: MessageSyncState)
}
