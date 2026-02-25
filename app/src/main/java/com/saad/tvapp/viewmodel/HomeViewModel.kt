package com.saad.tvapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.saad.tvapp.data.ContentRepository
import com.saad.tvapp.data.model.ContentItem
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: ContentRepository) : ViewModel() {
    private val _items = MutableLiveData<List<ContentItem>>(emptyList())
    val items: LiveData<List<ContentItem>> = _items

    private val _favorites = MutableLiveData<Set<String>>(emptySet())
    val favorites: LiveData<Set<String>> = _favorites

    fun load(githubJsonUrl: String, youtubeApiKey: String?) {
        viewModelScope.launch {
            _items.value = repository.fetchHomeData(githubJsonUrl, youtubeApiKey)
        }
        viewModelScope.launch {
            repository.observeFavorites().collectLatest { list ->
                _favorites.value = list.map { it.id }.toSet()
            }
        }
    }

    fun filter(query: String): List<ContentItem> {
        val source = _items.value.orEmpty()
        if (query.isBlank()) return source
        return source.filter {
            it.title.contains(query, true) || it.description.contains(query, true)
        }
    }

    fun toggleFavorite(item: ContentItem) {
        viewModelScope.launch { repository.toggleFavorite(item) }
    }
}

class HomeViewModelFactory(private val repository: ContentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
