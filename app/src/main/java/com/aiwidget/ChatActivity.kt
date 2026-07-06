package com.aiwidget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val conversationView = findViewById<TextView>(R.id.conversation_view)
        val inputMessage = findViewById<EditText>(R.id.input_message)
        val btnSend = findViewById<MaterialButton>(R.id.btn_send)

        // Load existing history
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val history = ChatStorage.getMessage(this, appWidgetId)
            conversationView.text = history.ifBlank { getString(R.string.tap_to_chat) }
        }

        // Send on Enter
        inputMessage.setOnEditorActionListener { _, _, _ ->
            sendMessage(inputMessage, conversationView)
            true
        }

        btnSend.setOnClickListener {
            sendMessage(inputMessage, conversationView)
        }
    }

    private fun sendMessage(input: EditText, conversationView: TextView) {
        val msg = input.text.toString().trim()
        if (msg.isEmpty()) return

        input.text.clear()
        conversationView.append("\nYou: $msg")

        // Show loading
        conversationView.append("\nAI: ...")

        lifecycleScope.launch {
            try {
                val reply = AiService.getReply(this@ChatActivity, msg)
                // Replace "AI: ..." with actual reply
                val text = conversationView.text.toString()
                conversationView.text = text.removeSuffix("AI: ...") + "AI: $reply"

                // Update widget
                updateWidget(msg, reply)
            } catch (e: Exception) {
                val text = conversationView.text.toString()
                conversationView.text = text.removeSuffix("AI: ...") + "AI: (Error: ${e.message})"
                Toast.makeText(this@ChatActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateWidget(message: String, reply: String) {
        val intent = Intent(this, ChatWidget::class.java).apply {
            action = ChatWidget.ACTION_UPDATE_CHAT
            putExtra(ChatWidget.EXTRA_MESSAGE, message)
            putExtra(ChatWidget.EXTRA_REPLY, reply)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        sendBroadcast(intent)
    }
}
