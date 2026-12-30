package ru.deabolus.telemostx.core.demo

import ru.deabolus.telemostx.core.model.Chat
import ru.deabolus.telemostx.core.model.ChatKind
import ru.deabolus.telemostx.core.model.ChatMessage
import ru.deabolus.telemostx.core.model.MessageOrigin
import ru.deabolus.telemostx.core.model.MessageSyncState

data class DemoChatFixture(
    val chat: Chat,
    val messages: List<ChatMessage>
)

object DemoChatData {
    fun fixtures(): List<DemoChatFixture> {
        val teamMessages = listOf(
            demoMessage(
                "team-1", "demo-team", "alex", "Алекс",
                "Проверяем отображение списка и истории.", 25 * MINUTE
            ),
            demoMessage(
                "team-2", "demo-team", LOCAL_SENDER_ID, "Вы",
                "Это демонстрационная переписка.", 23 * MINUTE
            )
        )
        val planMessages = listOf(
            demoMessage(
                "plans-1",
                "demo-plans",
                "sam",
                "Сэм",
                "Здесь показан пример длинного сообщения, которое переносится по строкам.",
                4 * HOUR
            )
        )
        val noteMessages = listOf(
            demoMessage(
                "notes-1",
                "demo-notes",
                LOCAL_SENDER_ID,
                "Вы",
                "Все сообщения на экране — локальные примеры.",
                36 * HOUR
            )
        )

        return listOf(
            fixture("demo-team", "Демо: Команда", "К", teamMessages),
            fixture("demo-plans", "Демо: Планы", "П", planMessages),
            fixture("demo-notes", "Демо: Заметки", "З", noteMessages)
        )
    }

    private fun fixture(
        id: String,
        title: String,
        initials: String,
        messages: List<ChatMessage>
    ): DemoChatFixture {
        val timestamps = messages.map { it.timestampMillis }
        return DemoChatFixture(
            chat = Chat(
                id = id,
                title = title,
                initials = initials,
                kind = ChatKind.DEMO,
                createdAtMillis = timestamps.minOrNull() ?: System.currentTimeMillis(),
                updatedAtMillis = timestamps.maxOrNull() ?: System.currentTimeMillis()
            ),
            messages = messages
        )
    }

    private fun demoMessage(
        id: String,
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        ageMillis: Long
    ): ChatMessage {
        return ChatMessage(
            id = id,
            chatId = chatId,
            senderId = senderId,
            senderName = senderName,
            text = text,
            timestampMillis = System.currentTimeMillis() - ageMillis,
            origin = MessageOrigin.DEMO,
            syncState = MessageSyncState.NONE
        )
    }

    private const val LOCAL_SENDER_ID = "local-user"
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
}
