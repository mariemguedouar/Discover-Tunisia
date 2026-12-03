package com.discovertunisia.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Site::class, Favorite::class, Itinerary::class, ItinerarySite::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun siteDao(): SiteDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun itineraryDao(): ItineraryDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "discover_tunisia.db")
                .build()
    }
}
