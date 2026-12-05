package com.music.spotui.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.spotui.data.api.Response
import com.music.spotui.data.entity.LibraryEntry
import com.music.spotui.ui.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Charts hub: the same Spotify playlist search the category pages use
 * (AppRepository.provideCategoryPlaylists), run once per chart. A chart whose
 * search fails or comes back empty is dropped, never shown as a dead tile;
 * if every chart fails the screen reports it with a retry.
 */
@HiltViewModel
class ChartsViewModel @Inject constructor(private val repository: AppRepository) : ViewModel() {

    data class ChartSection(val title: String, val entries: List<LibraryEntry>)

    private val _sections: MutableStateFlow<List<ChartSection>> = MutableStateFlow(emptyList())
    val sections: StateFlow<List<ChartSection>> = _sections

    private val _loading: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    /** True when no chart at all could be loaded (all searches failed/empty). */
    private val _failed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed

    init {
        load()
    }

    fun load() = viewModelScope.launch(Dispatchers.IO) {
        _loading.value = true
        _failed.value = false
        val defs = listOf(
            "Featured Charts" to "Top charts",
            "Top 50 Global" to "Top 50 Global",
            "Top Songs Global" to "Top Songs Global",
            "Viral 50" to "Viral 50 Global",
        )
        val results = defs.map { (title, query) ->
            async {
                val res = runCatching {
                    repository.provideCategoryPlaylists(query).first { it !is Response.Loading }
                }.getOrNull()
                val entries = (res as? Response.Success)?.data.orEmpty()
                if (entries.isNotEmpty()) ChartSection(title, entries) else null
            }
        }.mapNotNull { it.await() }
        _sections.value = results
        _failed.value = results.isEmpty()
        _loading.value = false
    }
}
