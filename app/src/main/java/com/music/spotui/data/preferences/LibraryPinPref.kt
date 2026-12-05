package com.music.spotui.data.preferences

import android.content.Context

/**
 * Library pins: spotifyIds of library entries pinned to the top of Your
 * Library (long-press a row to pin/unpin). Plain SharedPreferences, no
 * migration — a missing set just means nothing is pinned.
 */
private const val PREF = "LibraryPins"
private const val KEY = "pinned_ids"

fun getPinnedLibraryIds(context: Context): Set<String> =
    context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        .getStringSet(KEY, emptySet()).orEmpty()

fun setLibraryPinned(context: Context, id: String, pinned: Boolean) {
    val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
    val ids = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
    if (pinned) ids.add(id) else ids.remove(id)
    prefs.edit().putStringSet(KEY, ids).apply()
}
