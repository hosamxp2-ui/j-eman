package net.jeman.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import net.jeman.app.data.*

data class HomeState(val lectures: List<AudioLecture> = emptyList(), val videos: List<VideoLesson> = emptyList(), val articles: List<Article> = emptyList(), val loading: Boolean = true, val error: String? = null)
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = Repository()
    private val _home = MutableStateFlow(HomeState()); val home: StateFlow<HomeState> = _home
    private val _search = MutableStateFlow<List<Article>>(emptyList()); val search: StateFlow<List<Article>> = _search
    private val prefs = application.getSharedPreferences("jeman", 0)
    private val _favorites = MutableStateFlow(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()); val favorites: StateFlow<Set<String>> = _favorites
    init { refresh() }
    fun refresh() = viewModelScope.launch(Dispatchers.IO) { _home.value = HomeState(loading = true); runCatching { HomeState(repo.lectures(), repo.videos(), repo.articles(), loading = false) }.onSuccess { _home.value = it }.onFailure { _home.value = HomeState(loading = false, error = it.message ?: "تعذّر تحميل البيانات") } }
    fun search(q: String) = viewModelScope.launch(Dispatchers.IO) { if (q.isBlank()) _search.value = emptyList() else runCatching { repo.search(q) }.onSuccess { _search.value = it } }
    fun toggleFavorite(id: String) { _favorites.value = _favorites.value.let { if (id in it) it - id else it + id }; prefs.edit().putStringSet("favorites", _favorites.value).apply() }
}
