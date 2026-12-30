package ru.deabolus.telemostx.core.repository

import android.content.Context
import android.util.Log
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
        Log.i(TAG, "setUp: started")
        context = InstrumentationRegistry.getInstrumentation().targetContext
        Log.i(TAG, "setUp: target context resolved")
        databaseName = "chat-test-${UUID.randomUUID()}.db"
        Log.i(TAG, "setUp: creating Room builder")
        database = openDatabase()
        Log.i(TAG, "setUp: Room builder created")
        repository = RoomChatRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun demoSeedIsIdempotentAndPendingMessageSurvivesDatabaseReopen() = runBlocking<Unit> {
        Log.i(TAG, "test: started")
        repository.ensureDemoData()
        Log.i(TAG, "test: initial seed completed")
        val initialChats = repository.observeChats().first()
        assertEquals(3, initialChats.size)
        assertTrue(initialChats.all { it.chat.kind == ChatKind.DEMO })

        val saved = repository.saveLocalMessage("demo-team", "Сохранить локально")
        Log.i(TAG, "test: local message saved")
        assertEquals(MessageSyncState.PENDING, saved.syncState)

        repository.ensureDemoData()
        Log.i(TAG, "test: repeated seed completed")
        val messagesBeforeReopen = repository.observeMessages("demo-team").first()
        assertEquals(1, messagesBeforeReopen.count { it.id == saved.id })
        assertEquals(saved, messagesBeforeReopen.single { it.id == saved.id })
        assertTrue(repository.observePendingMessages().first().any { it.id == saved.id })
        val teamPreview = repository.observeChats().first().single { it.chat.id == "demo-team" }
        assertEquals(saved.id, teamPreview.lastMessage?.id)
        assertEquals(saved.timestampMillis, teamPreview.chat.updatedAtMillis)

        database.close()
        Log.i(TAG, "test: database closed before reopen")
        database = openDatabase()
        Log.i(TAG, "test: database reopened")
        repository = RoomChatRepository(database)

        val messagesAfterReopen = repository.observeMessages("demo-team").first()
        val persisted = messagesAfterReopen.firstOrNull { it.id == saved.id }
        assertNotNull(persisted)
        assertEquals("Сохранить локально", persisted?.text)
        assertEquals(MessageSyncState.PENDING, persisted?.syncState)
        assertEquals(3, repository.observeChats().first().size)
        assertTrue(repository.observePendingMessages().first().any { it.id == saved.id })
        Log.i(TAG, "test: persistence assertions completed")
    }

    private fun openDatabase(): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, databaseName).build()

    private companion object {
        const val TAG = "RoomChatRepositoryTest"
    }
}
