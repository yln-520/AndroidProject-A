package com.fenghaohao.a202305100107.finance.data.local.dao

import androidx.room.*
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addTime DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>
    
    @Query("SELECT * FROM favorites WHERE itemId = :itemId")
    suspend fun getFavoriteByItemId(itemId: String): FavoriteEntity?
    
    @Query("SELECT * FROM favorites WHERE itemId = :itemId")
    fun getFavoriteByItemIdFlow(itemId: String): Flow<FavoriteEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)
    
    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun deleteFavoriteByItemId(itemId: String)
    
    @Query("SELECT * FROM favorites WHERE synced = 0")
    suspend fun getUnsyncedFavorites(): List<FavoriteEntity>
}


