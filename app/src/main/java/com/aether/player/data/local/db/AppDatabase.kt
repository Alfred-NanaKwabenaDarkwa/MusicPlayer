package com.aether.player.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aether.player.data.local.db.entities.FavoriteEntity
import com.aether.player.data.local.db.entities.PlaylistEntity
import com.aether.player.data.local.db.entities.PlaylistSongCrossRef
import com.aether.player.data.local.db.entities.SongMetadataOverrideEntity
import com.aether.player.data.local.db.entities.SongStatsEntity

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        SongStatsEntity::class,
        FavoriteEntity::class,
        SongMetadataOverrideEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun playbackStatsDao(): PlaybackStatsDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun songMetadataDao(): SongMetadataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aether_player_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
