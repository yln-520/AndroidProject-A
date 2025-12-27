package com.fenghaohao.a202305100107.finance.data.repository

import com.fenghaohao.a202305100107.finance.data.local.dao.ItemDao
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.data.network.ApiService
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.model.Item
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ItemRepository(private val itemDao: ItemDao) {
    private val apiService = RetrofitClient.apiService
    
    fun getAllItems(): Flow<List<Item>> {
        return itemDao.getAllItems().map { entities ->
            entities.map { it.toItem() }
        }
    }
    
    suspend fun getItemById(id: String): Item? {
        return itemDao.getItemById(id)?.toItem()
    }
    
    fun searchItems(keyword: String): Flow<List<Item>> {
        return itemDao.searchItems(keyword).map { entities ->
            entities.map { it.toItem() }
        }
    }
    
    suspend fun syncItemsFromServer() {
        try {
            val response = apiService.getItems()
            if (response.isSuccessful) {
                response.body()?.items?.let { items ->
                    val entities = items.map { it.toEntity() }
                    itemDao.insertItems(entities)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun createItem(item: Item): Result<String> {
        return try {
            val request = item.toCreateRequest()
            val response = apiService.createItem(request)
            if (response.isSuccessful) {
                response.body()?.let { itemResponse ->
                    val entity = itemResponse.toEntity()
                    itemDao.insertItem(entity)
                    Result.success(itemResponse.id)
                } ?: Result.failure(Exception("创建失败"))
            } else {
                Result.failure(Exception("创建失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    // 扩展函数：转换Entity到Item
    private fun ItemEntity.toItem(): Item {
        return Item(
            id = id,
            title = title,
            description = description,
            price = price,
            type = type,
            imageUrl = images.firstOrNull(),
            publisher = publisherName,
            publishTime = publishTime,
            contact = contact,
            location = location
        )
    }
    
    // 扩展函数：转换ItemResponse到Entity
    private fun com.fenghaohao.a202305100107.finance.data.model.ItemResponse.toEntity(): ItemEntity {
        return ItemEntity(
            id = id,
            title = title,
            description = description,
            price = price,
            type = com.fenghaohao.a202305100107.finance.model.Item.ItemType.valueOf(type),
            images = images,
            publisherId = publisher.id,
            publisherName = publisher.username,
            publishTime = publishTime,
            contact = contact,
            location = location,
            latitude = latitude,
            longitude = longitude,
            viewCount = viewCount,
            favoriteCount = favoriteCount,
            isFavorite = isFavorite,
            synced = true
        )
    }
    
    // 扩展函数：转换Item到CreateRequest
    private fun Item.toCreateRequest(): com.fenghaohao.a202305100107.finance.data.model.CreateItemRequest {
        return com.fenghaohao.a202305100107.finance.data.model.CreateItemRequest(
            title = title,
            description = description,
            price = price,
            type = type.name,
            contact = contact,
            location = location
        )
    }
}


