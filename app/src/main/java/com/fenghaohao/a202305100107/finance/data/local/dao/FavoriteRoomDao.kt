package com.fenghaohao.a202305100107.finance.data.local.dao

import androidx.room.*
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * 收藏DAO（Room）
 */
@Dao
interface FavoriteRoomDao {
    
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY addTime DESC")
    fun getFavoritesByUserId(userId: String): Flow<List<FavoriteEntity>>
    
    @Query("SELECT * FROM favorites WHERE userId = :userId AND itemId = :itemId")
    suspend fun getFavorite(userId: String, itemId: String): FavoriteEntity?
    
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND itemId = :itemId)")
    suspend fun isFavorite(userId: String, itemId: String): Boolean
    
    @Query("SELECT itemId FROM favorites WHERE userId = :userId")
    suspend fun getFavoriteItemIds(userId: String): List<String>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)
    
    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE userId = :userId AND itemId = :itemId")
    suspend fun deleteFavorite(userId: String, itemId: String)
    
    @Query("SELECT * FROM favorites WHERE synced = 0")
    suspend fun getUnsyncedFavorites(): List<FavoriteEntity>
    
    @Query("UPDATE favorites SET synced = 1 WHERE id = :favoriteId")
    suspend fun markAsSynced(favoriteId: String)
}

