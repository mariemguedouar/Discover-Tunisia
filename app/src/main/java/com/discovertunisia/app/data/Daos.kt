package com.discovertunisia.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteDao {
    @Query("SELECT * FROM sites ORDER BY name")
    fun observeAll(): Flow<List<Site>>

    @Query("SELECT * FROM sites WHERE id = :id")
    fun observe(id: Long): Flow<Site?>

    @Query("SELECT * FROM sites WHERE imageUrl IS NULL")
    suspend fun withoutImage(): List<Site>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(sites: List<Site>)

    @Query("UPDATE sites SET imageUrl = :url WHERE id = :id")
    suspend fun setImage(id: Long, url: String)
}

@Dao
interface FavoriteDao {
    @Query("SELECT siteId FROM favorites")
    fun observeIds(): Flow<List<Long>>

    @Query(
        "SELECT s.* FROM sites s INNER JOIN favorites f ON f.siteId = s.id " +
            "ORDER BY f.addedAt DESC"
    )
    fun observeSites(): Flow<List<Site>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE siteId = :siteId")
    suspend fun remove(siteId: Long)

    @Query("SELECT COUNT(*) FROM favorites WHERE siteId = :siteId")
    suspend fun count(siteId: Long): Int
}

@Dao
abstract class ItineraryDao {
    @Query(
        "SELECT i.id AS id, i.name AS name, i.createdAt AS createdAt, " +
            "(SELECT COUNT(*) FROM itinerary_sites x WHERE x.itineraryId = i.id) AS siteCount " +
            "FROM itineraries i ORDER BY i.createdAt DESC"
    )
    abstract fun observeAll(): Flow<List<ItineraryWithCount>>

    @Query("SELECT * FROM itineraries WHERE id = :id")
    abstract fun observe(id: Long): Flow<Itinerary?>

    @Query(
        "SELECT s.* FROM sites s INNER JOIN itinerary_sites x ON x.siteId = s.id " +
            "WHERE x.itineraryId = :itineraryId ORDER BY x.position"
    )
    abstract fun observeSites(itineraryId: Long): Flow<List<Site>>

    @Query("SELECT itineraryId FROM itinerary_sites WHERE siteId = :siteId")
    abstract fun observeItinerariesContaining(siteId: Long): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM itineraries WHERE LOWER(name) = LOWER(:name) AND id != :excludeId")
    abstract suspend fun countByName(name: String, excludeId: Long): Int

    @Insert
    abstract suspend fun insert(itinerary: Itinerary): Long

    @Query("UPDATE itineraries SET name = :name WHERE id = :id")
    abstract suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM itineraries WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Query("SELECT siteId FROM itinerary_sites WHERE itineraryId = :itineraryId ORDER BY position")
    abstract suspend fun siteIds(itineraryId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertLink(link: ItinerarySite): Long

    @Query("DELETE FROM itinerary_sites WHERE itineraryId = :itineraryId AND siteId = :siteId")
    abstract suspend fun deleteLink(itineraryId: Long, siteId: Long)

    @Query(
        "UPDATE itinerary_sites SET position = :position " +
            "WHERE itineraryId = :itineraryId AND siteId = :siteId"
    )
    abstract suspend fun setPosition(itineraryId: Long, siteId: Long, position: Int)

    /** Ajoute un site en fin de parcours. Retourne false s'il y figure déjà. */
    @Transaction
    open suspend fun appendSite(itineraryId: Long, siteId: Long): Boolean {
        val size = siteIds(itineraryId).size
        return insertLink(ItinerarySite(itineraryId, siteId, size)) != -1L
    }

    /** Retire un site puis renumérote les positions restantes (0..n-1). */
    @Transaction
    open suspend fun removeSite(itineraryId: Long, siteId: Long) {
        deleteLink(itineraryId, siteId)
        siteIds(itineraryId).forEachIndexed { index, id -> setPosition(itineraryId, id, index) }
    }

    /** Décale un site de [delta] rangs (-1 = monter, +1 = descendre). */
    @Transaction
    open suspend fun moveSite(itineraryId: Long, siteId: Long, delta: Int) {
        val ids = siteIds(itineraryId).toMutableList()
        val from = ids.indexOf(siteId)
        val to = from + delta
        if (from < 0 || to < 0 || to >= ids.size) return
        ids.removeAt(from)
        ids.add(to, siteId)
        ids.forEachIndexed { index, id -> setPosition(itineraryId, id, index) }
    }
}
