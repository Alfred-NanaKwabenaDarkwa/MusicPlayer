package com.aether.player.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aether.player.data.local.db.entities.SongStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaybackStatsDao {
    @Query("SELECT * FROM song_stats WHERE songUri = :songUri")
    suspend fun getStats(songUri: String): SongStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(stats: SongStatsEntity)

    @Query("SELECT * FROM song_stats ORDER BY lastPlayed DESC LIMIT :limit")
    fun getRecentlyPlayed(limit: Int = 50): Flow<List<SongStatsEntity>>

    @Query("SELECT * FROM song_stats ORDER BY playCount DESC LIMIT :limit")
    fun getMostPlayed(limit: Int = 50): Flow<List<SongStatsEntity>>

    suspend fun logPlay(songUri: String) {
        val current = getStats(songUri)
        val count = (current?.playCount ?: 0) + 1
        insertOrUpdate(SongStatsEntity(songUri = songUri, playCount = count, lastPlayed = System.currentTimeMillis()))
    }
}
