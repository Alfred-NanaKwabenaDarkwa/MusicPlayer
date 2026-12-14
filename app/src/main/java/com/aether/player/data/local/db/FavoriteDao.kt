package com.aether.player.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aether.player.data.local.db.entities.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT songUri FROM favorites ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE songUri = :songUri)")
    fun isFavorite(songUri: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE songUri = :songUri)")
    suspend fun isFavoriteSync(songUri: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE songUri = :songUri")
    suspend fun removeFavorite(songUri: String)

    suspend fun toggleFavorite(songUri: String) {
        if (isFavoriteSync(songUri)) {
            removeFavorite(songUri)
        } else {
            addFavorite(FavoriteEntity(songUri))
        }
    }
}
