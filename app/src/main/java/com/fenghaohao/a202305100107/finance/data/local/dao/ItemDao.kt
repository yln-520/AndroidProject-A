package com.fenghaohao.a202305100107.finance.data.local.dao

import androidx.room.*
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY publishTime DESC")
    fun getAllItems(): Flow<List<ItemEntity>>
    
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: String): ItemEntity?
    
    @Query("SELECT * FROM items WHERE title LIKE '%' || :keyword || '%' OR description LIKE '%' || :keyword || '%'")
    fun searchItems(keyword: String): Flow<List<ItemEntity>>
    
    @Query("SELECT * FROM items WHERE type = :type ORDER BY publishTime DESC")
    fun getItemsByType(type: String): Flow<List<ItemEntity>>
    
    @Query("SELECT * FROM items ORDER BY price ASC")
    fun getItemsByPriceAsc(): Flow<List<ItemEntity>>
    
    @Query("SELECT * FROM items ORDER BY price DESC")
    fun getItemsByPriceDesc(): Flow<List<ItemEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItemEntity>)
    
    @Update
    suspend fun updateItem(item: ItemEntity)
    
    @Delete
    suspend fun deleteItem(item: ItemEntity)
    
    @Query("DELETE FROM items")
    suspend fun deleteAllItems()
    
    @Query("SELECT * FROM items WHERE synced = 0")
    suspend fun getUnsyncedItems(): List<ItemEntity>
}


