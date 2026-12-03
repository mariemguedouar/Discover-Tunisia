package com.discovertunisia.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.discovertunisia.app.DiscoverApp
import com.discovertunisia.app.data.Itinerary
import com.discovertunisia.app.data.ItineraryWithCount
import com.discovertunisia.app.data.OpResult
import com.discovertunisia.app.data.Site
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Itinéraires personnalisés : création, contenu, ordre, sauvegarde (Room). */
class ItineraryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as DiscoverApp).repository

    val itineraries: StateFlow<List<ItineraryWithCount>> = repo.observeItineraries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun itinerary(id: Long): Flow<Itinerary?> = repo.observeItinerary(id)
    fun sitesOf(id: Long): Flow<List<Site>> = repo.observeItinerarySites(id)
    fun containing(siteId: Long): Flow<List<Long>> = repo.observeItinerariesContaining(siteId)

    private fun run(onResult: (OpResult) -> Unit, block: suspend () -> OpResult) {
        viewModelScope.launch { onResult(block()) }
    }

    fun create(name: String, onResult: (OpResult) -> Unit) = run(onResult) { repo.createItinerary(name) }

    fun rename(id: Long, name: String, onResult: (OpResult) -> Unit) =
        run(onResult) { repo.renameItinerary(id, name) }

    fun delete(id: Long) {
        viewModelScope.launch { repo.deleteItinerary(id) }
    }

    fun addSite(itineraryId: Long, siteId: Long, onResult: (OpResult) -> Unit) =
        run(onResult) { repo.addSiteToItinerary(itineraryId, siteId) }

    /** Crée un itinéraire puis y ajoute directement le site. */
    fun createWithSite(name: String, siteId: Long, onResult: (OpResult) -> Unit) = run(onResult) {
        val created = repo.createItinerary(name)
        if (created.ok) repo.addSiteToItinerary(created.id!!, siteId).copy(id = created.id) else created
    }

    fun removeSite(itineraryId: Long, siteId: Long) {
        viewModelScope.launch { repo.removeSiteFromItinerary(itineraryId, siteId) }
    }

    fun move(itineraryId: Long, siteId: Long, delta: Int) {
        viewModelScope.launch { repo.moveSite(itineraryId, siteId, delta) }
    }
}
