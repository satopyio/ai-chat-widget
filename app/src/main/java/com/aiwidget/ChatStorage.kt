package com.aiwidget

import android.content.Context
import android.content.SharedPreferences

object ChatStorage {
    private const val PREFS_NAME = "ai_chat_widget"

    fun getMessage(context: Context, appWidgetId: Int): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("chat_$appWidgetId", "") ?: ""
    }

    fun saveMessage(context: Context, appWidgetId: Int, message: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("chat_$appWidgetId", message).apply()
    }
}
