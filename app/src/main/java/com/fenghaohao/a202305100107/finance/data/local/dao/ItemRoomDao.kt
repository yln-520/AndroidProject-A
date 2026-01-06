package com.fenghaohao.a202305100107.finance.data.local.dao

import androidx.room.*
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * 商品DAO（Room）
 */
@Dao
interface ItemRoomDao {
    
    @Query("SELECT * FROM items ORDER BY publishTime DESC")
    fun getAllItems(): Flow<List<ItemEntity>>
    
    @Query("SELECT * FROM items WHERE id = :itemId")
    suspend fun getItemById(itemId: String): ItemEntity?
    
    @Query("SELECT * FROM items WHERE type = :type ORDER BY publishTime DESC")
    fun getItemsByType(type: String): Flow<List<ItemEntity>>
    
    @Query("""
        SELECT * FROM items 
        WHERE (:type IS NULL OR type = :type)
        AND (:keyword IS NULL OR title LIKE '%' || :keyword || '%' OR description LIKE '%' || :keyword || '%')
        AND (:minPrice IS NULL OR price >= :minPrice)
        AND (:maxPrice IS NULL OR price <= :maxPrice)
        ORDER BY 
        CASE WHEN :sortBy = 'price' AND :sortOrder = 'asc' THEN price END ASC,
        CASE WHEN :sortBy = 'price' AND :sortOrder = 'desc' THEN price END DESC,
        CASE WHEN :sortBy = 'publishTime' THEN publishTime END DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getItems(
        type: String? = null,
        keyword: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        sortBy: String = "publishTime",
        sortOrder: String = "desc",
        limit: Int = 20,
        offset: Int = 0
    ): List<ItemEntity>
    
    @Query("""
        SELECT * FROM items 
        WHERE latitude IS NOT NULL AND longitude IS NOT NULL
        AND (6371000 * acos(cos(radians(:latitude)) * cos(radians(latitude)) * 
        cos(radians(longitude) - radians(:longitude)) + 
        sin(radians(:latitude)) * sin(radians(latitude)))) <= :radius
        ORDER BY publishTime DESC
        LIMIT :limit
    """)
    suspend fun getNearbyItems(
        latitude: Double,
        longitude: Double,
        radius: Int = 5000,
        limit: Int = 20
    ): List<ItemEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItemEntity>)
    
    @Update
    suspend fun updateItem(item: ItemEntity)
    
    @Delete
    suspend fun deleteItem(item: ItemEntity)
    
    @Query("DELETE FROM items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: String)
    
    @Query("DELETE FROM items WHERE publisherId = :publisherId")
    suspend fun deleteItemsByPublisherId(publisherId: String)
    
    @Query("DELETE FROM items WHERE publisherName = :publisherName")
    suspend fun deleteItemsByPublisherName(publisherName: String)
    
    @Query("SELECT * FROM items WHERE synced = 0")
    suspend fun getUnsyncedItems(): List<ItemEntity>
    
    @Query("UPDATE items SET synced = 1 WHERE id = :itemId")
    suspend fun markAsSynced(itemId: String)
}

