package com.aiwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ChatWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE_CHAT) {
            val msg = intent.getStringExtra(EXTRA_MESSAGE) ?: return
            val reply = intent.getStringExtra(EXTRA_REPLY) ?: return
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

            val saved = ChatStorage.getMessage(context, appWidgetId)
            val newHistory = buildString {
                append(saved)
                append("\nYou: ").append(msg)
                append("\nAI: ").append(reply)
            }.trimStart('\n')

            ChatStorage.saveMessage(context, appWidgetId, newHistory)

            val views = createRemoteViews(context, newHistory)
            val manager = AppWidgetManager.getInstance(context)
            manager.updateAppWidget(appWidgetId, views)
        }
    }

    companion object {
        const val ACTION_UPDATE_CHAT = "com.aiwidget.UPDATE_CHAT"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_REPLY = "extra_reply"
    }
}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val history = ChatStorage.getMessage(context, appWidgetId)
    val views = createRemoteViews(context, history)
    appWidgetManager.updateAppWidget(appWidgetId, views)
}

internal fun createRemoteViews(context: Context, history: String): RemoteViews {
    val views = RemoteViews(context.packageName, R.layout.widget_layout)

    val displayText = if (history.isBlank()) {
        context.getString(R.string.tap_to_chat)
    } else {
        history
    }
    views.setTextViewText(R.id.chat_history, displayText)

    // Use appWidgetId=0 as default for initial tap; real ID passed via broadcast back
    val intent = Intent(context, ChatActivity::class.java).apply {
        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0)
    }
    val pi = PendingIntent.getActivity(
        context, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_container, pi)

    return views
}
