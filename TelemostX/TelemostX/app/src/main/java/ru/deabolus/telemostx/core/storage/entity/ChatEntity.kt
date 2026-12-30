package ru.deabolus.telemostx.core.storage.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val initials: String,
    val kind: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
