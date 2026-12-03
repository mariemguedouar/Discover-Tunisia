package com.discovertunisia.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

/** Résultat d'une action utilisateur validée. */
data class OpResult(val ok: Boolean, val message: String? = null, val id: Long? = null)

sealed interface InitState {
    data object Loading : InitState
    data object Ready : InitState
    data class Error(val message: String) : InitState
}

class Repository(private val context: Context, private val db: AppDatabase) {
    private val sites = db.siteDao()
    private val favorites = db.favoriteDao()
    private val itineraries = db.itineraryDao()

    private val _initState = MutableStateFlow<InitState>(InitState.Loading)
    val initState: StateFlow<InitState> = _initState

    /** Charge le catalogue de démonstration (les sites déjà présents sont conservés). */
    suspend fun seedCatalog() {
        _initState.value = InitState.Loading
        try {
            withContext(Dispatchers.IO) {
                val json = context.assets.open("sites.json").bufferedReader().use { it.readText() }
                sites.insertAll(SeedParser.parse(json))
            }
            _initState.value = InitState.Ready
        } catch (e: Exception) {
            _initState.value = InitState.Error("Impossible de charger le catalogue : ${e.message ?: "erreur inconnue"}")
        }
    }

    private val imageMutex = Mutex()

    /** Complète les images manquantes depuis Wikipédia (silencieux hors ligne, une seule passe à la fois). */
    suspend fun resolveMissingImages() {
        if (!imageMutex.tryLock()) return
        try {
            withContext(Dispatchers.IO) {
                for (site in sites.withoutImage()) {
                    WikipediaImages.fetchThumbnail(site.wikiTitle)?.let { sites.setImage(site.id, it) }
                }
            }
        } finally {
            imageMutex.unlock()
        }
    }

    // --- Découverte -------------------------------------------------------------------
    fun observeSites(): Flow<List<Site>> = sites.observeAll()
    fun observeSite(id: Long): Flow<Site?> = sites.observe(id)

    // --- Favoris ----------------------------------------------------------------------
    fun observeFavoriteIds(): Flow<List<Long>> = favorites.observeIds()
    fun observeFavoriteSites(): Flow<List<Site>> = favorites.observeSites()

    suspend fun toggleFavorite(siteId: Long): Boolean {
        return if (favorites.count(siteId) > 0) {
            favorites.remove(siteId)
            false
        } else {
            favorites.add(Favorite(siteId, System.currentTimeMillis()))
            true
        }
    }

    // --- Itinéraires ------------------------------------------------------------------
    fun observeItineraries(): Flow<List<ItineraryWithCount>> = itineraries.observeAll()
    fun observeItinerary(id: Long): Flow<Itinerary?> = itineraries.observe(id)
    fun observeItinerarySites(id: Long): Flow<List<Site>> = itineraries.observeSites(id)
    fun observeItinerariesContaining(siteId: Long): Flow<List<Long>> =
        itineraries.observeItinerariesContaining(siteId)

    private suspend fun validateName(raw: String, excludeId: Long): Pair<String, String?> {
        val name = raw.trim().replace(Regex("\\s+"), " ")
        val error = when {
            name.isEmpty() -> "Le nom de l'itinéraire est obligatoire."
            name.length > MAX_NAME -> "Le nom ne doit pas dépasser $MAX_NAME caractères."
            itineraries.countByName(name, excludeId) > 0 -> "Un itinéraire porte déjà ce nom."
            else -> null
        }
        return name to error
    }

    suspend fun createItinerary(rawName: String): OpResult {
        val (name, error) = validateName(rawName, excludeId = -1)
        if (error != null) return OpResult(false, error)
        val id = itineraries.insert(Itinerary(name = name, createdAt = System.currentTimeMillis()))
        return OpResult(true, id = id)
    }

    suspend fun renameItinerary(id: Long, rawName: String): OpResult {
        val (name, error) = validateName(rawName, excludeId = id)
        if (error != null) return OpResult(false, error)
        itineraries.rename(id, name)
        return OpResult(true)
    }

    suspend fun deleteItinerary(id: Long) = itineraries.delete(id)

    suspend fun addSiteToItinerary(itineraryId: Long, siteId: Long): OpResult =
        if (itineraries.appendSite(itineraryId, siteId)) OpResult(true)
        else OpResult(false, "Ce site figure déjà dans l'itinéraire.")

    suspend fun removeSiteFromItinerary(itineraryId: Long, siteId: Long) =
        itineraries.removeSite(itineraryId, siteId)

    suspend fun moveSite(itineraryId: Long, siteId: Long, delta: Int) =
        itineraries.moveSite(itineraryId, siteId, delta)

    companion object {
        const val MAX_NAME = 60
    }
}
