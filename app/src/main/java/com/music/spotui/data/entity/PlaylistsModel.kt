package com.music.spotui.data.entity

/** A Spotify playlist from search: id + name + cover + owner (for the subtitle). */
data class PlaylistsModel(
    val id: String,
    val name: String,
    val coverUri: String,
    val owner: String = "",
) {
    constructor() : this("", "", "", "")
}
