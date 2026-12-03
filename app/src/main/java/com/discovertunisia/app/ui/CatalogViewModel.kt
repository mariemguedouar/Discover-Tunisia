package com.discovertunisia.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.discovertunisia.app.DiscoverApp
import com.discovertunisia.app.data.InitState
import com.discovertunisia.app.data.Site
import com.discovertunisia.app.data.filterSites
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Catalogue, recherche/filtres et favoris. */
class CatalogViewModel(app: Application) : AndroidViewModel(app) {
    private val appRef = app as DiscoverApp
    private val repo = appRef.repository

    val initState: StateFlow<InitState> = repo.initState

    val query = MutableStateFlow("")
    val governorate = MutableStateFlow<String?>(null)
    val category = MutableStateFlow<String?>(null)

    val allSites: StateFlow<List<Site>> = repo.observeSites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val governorates: StateFlow<List<String>> = allSites
        .map { list -> list.map { it.governorate }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filtered: StateFlow<List<Site>> =
        combine(allSites, query, governorate, category) { sites, q, g, c -> filterSites(sites, q, g, c) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteIds: StateFlow<Set<Long>> = repo.observeFavoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val favorites: StateFlow<List<Site>> = repo.observeFavoriteSites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun site(id: Long): Flow<Site?> = repo.observeSite(id)

    fun resetFilters() {
        query.value = ""
        governorate.value = null
        category.value = null
    }

    fun toggleFavorite(siteId: Long, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch { onResult(repo.toggleFavorite(siteId)) }
    }

    fun retryLoading() = appRef.startSeeding()
}
