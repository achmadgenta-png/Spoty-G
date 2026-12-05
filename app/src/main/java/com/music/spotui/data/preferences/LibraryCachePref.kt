package com.music.spotui.data.preferences

import android.content.Context
import com.music.spotui.data.entity.ArtistsModel
import com.music.spotui.data.entity.LibraryEntry
import org.json.JSONArray
import org.json.JSONObject

private const val PREF = "LibraryCache"

fun cacheLibraryEntries(context: Context, entries: List<LibraryEntry>) {
    // Keep the timestamps already recorded for entries we have seen (a fresh
    // sync must not reset "added" to today); new entries get stamped now.
    val prev = getCachedLibraryEntries(context).associateBy { it.spotifyId }
    val now = System.currentTimeMillis()
    val json = JSONArray().apply {
        entries.forEach { e ->
            val old = prev[e.spotifyId]
            put(JSONObject().apply {
                put("spotifyId", e.spotifyId)
                put("name", e.name)
                put("subtitle", e.subtitle)
                put("coverUri", e.coverUri)
                put("isPlaylist", e.isPlaylist)
                put("artists", e.artists)
                put("addedTs", if (e.addedTs > 0) e.addedTs else old?.addedTs ?: now)
                put("lastPlayedTs", maxOf(e.lastPlayedTs, old?.lastPlayedTs ?: 0L))
            })
        }
    }.toString()
    context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        .edit().putString("entries", json).apply()
}

/** Stamp "last played" for a library entry (matched by id, else by name). */
fun touchLibraryEntryPlayed(context: Context, spotifyId: String, name: String = "") {
    val entries = getCachedLibraryEntries(context)
    val idx = entries.indexOfFirst {
        (spotifyId.isNotBlank() && it.spotifyId == spotifyId) ||
            (name.isNotBlank() && it.name.equals(name, ignoreCase = true))
    }
    if (idx < 0) return
    val now = System.currentTimeMillis()
    cacheLibraryEntries(context, entries.mapIndexed { i, e ->
        if (i == idx) e.copy(lastPlayedTs = now) else e
    })
}

fun getCachedLibraryEntries(context: Context): List<LibraryEntry> = runCatching {
    val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        .getString("entries", null) ?: return emptyList()
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        arr.getJSONObject(i).let { o ->
            LibraryEntry(
                spotifyId = o.getString("spotifyId"),
                name = o.getString("name"),
                subtitle = o.getString("subtitle"),
                coverUri = o.getString("coverUri"),
                isPlaylist = o.getBoolean("isPlaylist"),
                artists = o.optString("artists", ""),
                addedTs = o.optLong("addedTs", 0L),
                lastPlayedTs = o.optLong("lastPlayedTs", 0L),
            )
        }
    }
}.getOrDefault(emptyList())

fun cacheFollowedArtists(context: Context, artists: List<ArtistsModel>) {
    val json = JSONArray().apply {
        artists.forEach { a ->
            put(JSONObject().apply {
                put("name", a.name)
                put("coverUri", a.coverUri)
                put("id", a.id)
            })
        }
    }.toString()
    context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        .edit().putString("followedArtists", json).apply()
}

fun getCachedFollowedArtists(context: Context): List<ArtistsModel> = runCatching {
    val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        .getString("followedArtists", null) ?: return emptyList()
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        arr.getJSONObject(i).let { o ->
            ArtistsModel(
                name = o.getString("name"),
                coverUri = o.getString("coverUri"),
                id = o.optString("id", ""),
            )
        }
    }
}.getOrDefault(emptyList())
