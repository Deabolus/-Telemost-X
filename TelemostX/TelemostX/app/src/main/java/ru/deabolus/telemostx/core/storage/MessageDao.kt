package ru.deabolus.telemostx.core.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.deabolus.telemostx.core.storage.entity.MessageEntity

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(messages: List<MessageEntity>): List<Long>

    @Insert
    suspend fun insert(message: MessageEntity)

    @Query(
        """
        SELECT * FROM messages
        WHERE chatId = :chatId
        ORDER BY timestampMillis ASC, id ASC
        """
    )
    fun observeForChat(chatId: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT * FROM messages
        WHERE origin = 'LOCAL' AND syncState = 'PENDING'
        ORDER BY timestampMillis ASC, id ASC
        """
    )
    fun observePending(): Flow<List<MessageEntity>>

    @Query(
        """
        UPDATE messages SET syncState = :syncState
        WHERE id = :messageId AND origin = 'LOCAL' AND :syncState != 'NONE'
        """
    )
    suspend fun updateSyncState(messageId: String, syncState: String): Int
}
