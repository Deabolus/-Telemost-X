package ru.deabolus.telemostx.core.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.deabolus.telemostx.core.storage.entity.ChatEntity

data class ChatPreviewRow(
    val id: String,
    val title: String,
    val initials: String,
    val kind: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val lastMessageId: String?,
    val lastMessageSenderId: String?,
    val lastMessageSenderName: String?,
    val lastMessageText: String?,
    val lastMessageTimestampMillis: Long?,
    val lastMessageOrigin: String?,
    val lastMessageSyncState: String?
)

@Dao
interface ChatDao {
    @Query(
        """
        SELECT
            c.id AS id,
            c.title AS title,
            c.initials AS initials,
            c.kind AS kind,
            c.createdAtMillis AS createdAtMillis,
            c.updatedAtMillis AS updatedAtMillis,
            m.id AS lastMessageId,
            m.senderId AS lastMessageSenderId,
            m.senderName AS lastMessageSenderName,
            m.text AS lastMessageText,
            m.timestampMillis AS lastMessageTimestampMillis,
            m.origin AS lastMessageOrigin,
            m.syncState AS lastMessageSyncState
        FROM chats AS c
        LEFT JOIN messages AS m ON m.id = (
            SELECT id FROM messages
            WHERE chatId = c.id
            ORDER BY timestampMillis DESC, id DESC
            LIMIT 1
        )
        ORDER BY COALESCE(m.timestampMillis, c.updatedAtMillis) DESC, c.id ASC
        """
    )
    fun observePreviews(): Flow<List<ChatPreviewRow>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(chat: ChatEntity): Long

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun findById(chatId: String): ChatEntity?

    @Query("UPDATE chats SET updatedAtMillis = :timestampMillis WHERE id = :chatId")
    suspend fun updateActivity(chatId: String, timestampMillis: Long): Int
}
