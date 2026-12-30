package ru.deabolus.telemostx.core.repository

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.deabolus.telemostx.core.model.ChatKind
import ru.deabolus.telemostx.core.model.MessageSyncState
import ru.deabolus.telemostx.core.storage.AppDatabase

@RunWith(AndroidJUnit4::class)
class RoomChatRepositoryTest {
    private lateinit var context: Context
    private lateinit var databaseName: String
    private lateinit var database: AppDatabase
    private lateinit var repository: RoomChatRepository

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        databaseName = "chat-test-${UUID.randomUUID()}.db"
        database = openDatabase()
        repository = RoomChatRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun demoSeedIsIdempotentAndPendingMessageSurvivesDatabaseReopen() = runBlocking {
        repository.ensureDemoData()
        val initialChats = repository.observeChats().first()
        assertEquals(3, initialChats.size)
        assertTrue(initialChats.all { it.chat.kind == ChatKind.DEMO })

        val saved = repository.saveLocalMessage("demo-team", "Сохранить локально")
        assertEquals(MessageSyncState.PENDING, saved.syncState)

        repository.ensureDemoData()
        val messagesBeforeReopen = repository.observeMessages("demo-team").first()
        assertEquals(1, messagesBeforeReopen.count { it.id == saved.id })
        assertEquals(saved, messagesBeforeReopen.single { it.id == saved.id })
        assertTrue(repository.observePendingMessages().first().any { it.id == saved.id })
        val teamPreview = repository.observeChats().first().single { it.chat.id == "demo-team" }
        assertEquals(saved.id, teamPreview.lastMessage?.id)
        assertEquals(saved.timestampMillis, teamPreview.chat.updatedAtMillis)

        database.close()
        database = openDatabase()
        repository = RoomChatRepository(database)

        val messagesAfterReopen = repository.observeMessages("demo-team").first()
        val persisted = messagesAfterReopen.firstOrNull { it.id == saved.id }
        assertNotNull(persisted)
        assertEquals("Сохранить локально", persisted?.text)
        assertEquals(MessageSyncState.PENDING, persisted?.syncState)
        assertEquals(3, repository.observeChats().first().size)
        assertTrue(repository.observePendingMessages().first().any { it.id == saved.id })
    }

    private fun openDatabase(): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, databaseName).build()
}
