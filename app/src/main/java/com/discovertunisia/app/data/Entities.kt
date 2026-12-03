package com.discovertunisia.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Un site touristique du catalogue. */
@Entity(tableName = "sites")
data class Site(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
    val governorate: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    /** Titre de la page Wikipédia (fr) utilisée pour retrouver l'image et citer la source. */
    val wikiTitle: String,
    /** Citation des sources du texte. */
    val source: String,
    /** URL de l'image (résolue depuis Wikipédia, null tant qu'elle n'est pas connue). */
    val imageUrl: String? = null,
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val siteId: Long,
    val addedAt: Long,
)

@Entity(tableName = "itineraries")
data class Itinerary(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
)

@Entity(
    tableName = "itinerary_sites",
    primaryKeys = ["itineraryId", "siteId"],
    foreignKeys = [
        ForeignKey(
            entity = Itinerary::class,
            parentColumns = ["id"],
            childColumns = ["itineraryId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Site::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("siteId")],
)
data class ItinerarySite(
    val itineraryId: Long,
    val siteId: Long,
    val position: Int,
)

/** Résumé d'un itinéraire pour la liste (avec le nombre de sites). */
data class ItineraryWithCount(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val siteCount: Int,
)
