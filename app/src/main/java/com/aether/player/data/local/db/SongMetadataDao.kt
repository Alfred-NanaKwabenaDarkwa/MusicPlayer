package com.aether.player.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aether.player.data.local.db.entities.SongMetadataOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongMetadataDao {
    @Query("SELECT * FROM song_metadata_overrides")
    fun getAllOverrides(): Flow<List<SongMetadataOverrideEntity>>

    @Query("SELECT * FROM song_metadata_overrides")
    suspend fun getAllOverridesSync(): List<SongMetadataOverrideEntity>

    @Query("SELECT * FROM song_metadata_overrides WHERE songUri = :songUri")
    suspend fun getOverride(songUri: String): SongMetadataOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateOverride(override: SongMetadataOverrideEntity)

    @Query("DELETE FROM song_metadata_overrides WHERE songUri = :songUri")
    suspend fun deleteOverride(songUri: String)
}
