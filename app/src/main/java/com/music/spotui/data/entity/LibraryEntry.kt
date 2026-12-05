package com.music.spotui.data.entity

/**
 * A single row in "Your Library": either a saved album or a saved/followed
 * playlist. [spotifyId] is the Spotify string id used to open the detail screen
 * (playlistRoute for playlists, name-based albumRoute for albums).
 * [addedTs] / [lastPlayedTs] are recorded from v2 onwards (epoch ms, 0 when
 * unknown) so a future version can sort by date added / last played. Old
 * cached entries have 0 until they are re-cached or played.
 */
data class LibraryEntry(
    val spotifyId: String,
    val name: String,
    val subtitle: String,
    val coverUri: String,
    val isPlaylist: Boolean,
    val artists: String = "",
    val addedTs: Long = 0L,
    val lastPlayedTs: Long = 0L,
)
