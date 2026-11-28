package com.messageguardian.lab

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class LogEvent(
    val time: Long,
    val app: String,
    val title: String,
    val body: String,
    val kind: String
)

object EventStore {
    private const val PREFS = "guardian_events"
    private const val KEY = "items"
    private const val MAX_ITEMS = 500

    @Synchronized
    fun add(context: Context, event: LogEvent) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        val next = JSONArray()
        val start = (old.length() - MAX_ITEMS + 1).coerceAtLeast(0)
        for (i in start until old.length()) next.put(old.getJSONObject(i))
        next.put(JSONObject().apply {
            put("time", event.time)
            put("app", event.app)
            put("title", event.title)
            put("body", event.body)
            put("kind", event.kind)
        })
        prefs.edit().putString(KEY, next.toString()).apply()
    }

    @Synchronized
    fun all(context: Context): List<LogEvent> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            LogEvent(
                o.optLong("time"),
                o.optString("app"),
                o.optString("title"),
                o.optString("body"),
                o.optString("kind")
            )
        }.reversed()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }
}
