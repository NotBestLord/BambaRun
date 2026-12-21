package com.notlord.bambarun.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

class ScoreRepository(context: Context) {
    private val prefs = context.getSharedPreferences("high_scores", Context.MODE_PRIVATE)
    fun getAll(): List<Score> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i -> fromJson(arr.getJSONObject(i)) }
    }
    fun getTop(number: Int): List<Score> {
        val lst = getAll()
        return getAll().subList(0, number.coerceAtMost(lst.size))
    }
    fun add(score: Score) {
        val top = (getAll() + score)
            .sortedByDescending { it.score }
            .take(MAX)
        val arr = JSONArray()
        top.forEach { arr.put(toJson(it)) }
        prefs.edit { putString(KEY, arr.toString()) }
    }
    private fun toJson(s: Score) = JSONObject().apply {
        put("name", s.name)
        put("score", s.score)
        put("time", s.timestamp)
        s.lat?.let { put("lat", it) }     // כותבים רק אם יש ערך
        s.lng?.let { put("lng", it) }
    }
    private fun fromJson(o: JSONObject) = Score(
        name = if (o.has("name")) o.getString("name") else "Missing",
        score = o.getLong("score"),
        timestamp = o.getLong("time"),
        lat = if (o.has("lat")) o.getDouble("lat") else null,
        lng = if (o.has("lng")) o.getDouble("lng") else null
    )
    companion object {
        private const val KEY = "scores"
        const val MAX = 10
    }
}