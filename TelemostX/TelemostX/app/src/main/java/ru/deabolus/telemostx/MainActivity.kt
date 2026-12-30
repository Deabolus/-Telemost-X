package ru.deabolus.telemostx

import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import ru.deabolus.telemostx.core.model.Chat
import ru.deabolus.telemostx.core.model.ChatPreview
import ru.deabolus.telemostx.core.repository.ChatRepository
import ru.deabolus.telemostx.core.repository.RoomChatRepository
import ru.deabolus.telemostx.core.storage.AppDatabase
import ru.deabolus.telemostx.ui.ChatListScreen
import ru.deabolus.telemostx.ui.ConversationScreen
import ru.deabolus.telemostx.ui.UiStyle

class MainActivity : ComponentActivity() {
    private val repository: ChatRepository by lazy {
        RoomChatRepository(AppDatabase.getInstance(this))
    }

    private var selectedChatId: String? = null
    private var chatPreviews: List<ChatPreview> = emptyList()
    private var activeConversation: ConversationScreen? = null
    private var conversationJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = UiStyle.background
        window.navigationBarColor = UiStyle.background
        window.decorView.systemUiVisibility = 0
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    repository.ensureDemoData()
                    repository.observeChats().collect { previews ->
                        chatPreviews = previews
                        if (selectedChatId != null && previews.none { it.chat.id == selectedChatId }) {
                            clearSelectedChat()
                        }
                        render()
                    }
                } catch (error: SQLiteException) {
                    showStorageError("Не удалось открыть локальную базу чатов")
                }
            }
        }
    }

    private fun render() {
        val isWide = resources.configuration.screenWidthDp >= 600
        val selectedChat = chatPreviews.firstOrNull { it.chat.id == selectedChatId }?.chat

        if (selectedChat != null && activeConversation?.chat?.id != selectedChat.id) {
            activeConversation = createConversation(selectedChat, showBack = !isWide)
            observeMessages(selectedChat.id)
        }

        if (isWide) {
            val root = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(UiStyle.background)
            }
            root.addView(
                ChatListScreen(
                    context = this,
                    chats = chatPreviews,
                    selectedChatId = selectedChatId,
                    onChatSelected = { selectChat(it.chat) }
                ),
                LinearLayout.LayoutParams(
                    UiStyle.dp(
                        this,
                        (resources.configuration.screenWidthDp * 0.36f).toInt().coerceIn(280, 420)
                    ),
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            )
            root.addView(
                View(this).apply { setBackgroundColor(UiStyle.divider) },
                LinearLayout.LayoutParams(UiStyle.dp(this, 1), LinearLayout.LayoutParams.MATCH_PARENT)
            )
            val detail = selectedChat?.let { activeConversation } ?: emptyDetail()
            detachFromParent(detail)
            root.addView(detail, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
            setContentView(root)
            return
        }

        if (selectedChat == null) {
            activeConversation = null
            setContentView(
                ChatListScreen(
                    context = this,
                    chats = chatPreviews,
                    selectedChatId = null,
                    onChatSelected = { selectChat(it.chat) }
                )
            )
        } else {
            val screen = checkNotNull(activeConversation)
            detachFromParent(screen)
            setContentView(screen)
        }
    }

    private fun createConversation(chat: Chat, showBack: Boolean): ConversationScreen =
        ConversationScreen(
            context = this,
            chat = chat,
            messages = emptyList(),
            showBack = showBack,
            onBack = { clearSelectedChat() },
            onSend = { text ->
                lifecycleScope.launch {
                    try {
                        repository.saveLocalMessage(chat.id, text)
                        activeConversation?.takeIf { it.chat.id == chat.id }?.clearComposer()
                    } catch (error: IllegalArgumentException) {
                        showStorageError(error.message ?: "Не удалось сохранить сообщение")
                    } catch (error: SQLiteException) {
                        showStorageError("Не удалось сохранить сообщение на устройстве")
                    }
                }
            }
        )

    private fun observeMessages(chatId: String) {
        conversationJob?.cancel()
        conversationJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.observeMessages(chatId).collect { messages ->
                    if (selectedChatId == chatId) activeConversation?.setMessages(messages)
                }
            }
        }
    }

    private fun selectChat(chat: Chat) {
        selectedChatId = chat.id
        render()
    }

    private fun clearSelectedChat() {
        selectedChatId = null
        activeConversation = null
        conversationJob?.cancel()
        conversationJob = null
        render()
    }

    private fun detachFromParent(view: View) {
        (view.parent as? ViewGroup)?.removeView(view)
    }

    private fun showStorageError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun emptyDetail(): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                UiStyle.dp(this@MainActivity, 24),
                UiStyle.dp(this@MainActivity, 24),
                UiStyle.dp(this@MainActivity, 24),
                UiStyle.dp(this@MainActivity, 24)
            )
            setBackgroundColor(UiStyle.background)
            addView(
                TextView(this@MainActivity).apply {
                    text = "Выберите локальную переписку"
                    textSize = 20f
                    setTextColor(UiStyle.textPrimary)
                    gravity = Gravity.CENTER
                }
            )
            addView(
                TextView(this@MainActivity).apply {
                    text = "Локальные записи сохраняются на устройстве и не отправляются на сервер."
                    textSize = 14f
                    setTextColor(UiStyle.textMuted)
                    gravity = Gravity.CENTER
                    setPadding(0, UiStyle.dp(this@MainActivity, 8), 0, 0)
                }
            )
        }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (selectedChatId != null) {
            clearSelectedChat()
        } else {
            super.onBackPressed()
        }
    }
}
