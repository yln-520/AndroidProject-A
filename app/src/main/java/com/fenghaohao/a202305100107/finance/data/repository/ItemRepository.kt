package com.fenghaohao.a202305100107.finance.data.repository

import android.content.Context
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 商品数据仓库（Repository模式）
 * 
 * 职责：
 * 1. 统一管理数据源（网络API + 本地数据库）
 * 2. 提供统一的数据访问接口
 * 3. 处理数据转换（Entity <-> Model）
 * 4. 实现数据缓存策略
 * 
 * 设计模式：Repository Pattern
 * - 封装数据访问逻辑
 * - 解耦UI层和数据层
 * - 支持多数据源切换
 * 
 * @author 冯浩浩
 * @date 2025
 */
class ItemRepository private constructor(context: Context) {
    
    private val itemDao = AppDatabase.getDatabase(context).itemDao()
    private val apiService = RetrofitClient.apiService
    
    companion object {
        @Volatile
        private var INSTANCE: ItemRepository? = null
        
        /**
         * 获取ItemRepository单例
         * @param context 上下文
         * @return ItemRepository实例
         */
        fun getInstance(context: Context? = null): ItemRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = ItemRepository(
                    context ?: throw IllegalArgumentException("Context cannot be null on first call")
                )
                INSTANCE = instance
                instance
            }
        }
    }
    
    /**
     * 获取所有商品
     * 优先从网络获取，失败则从本地数据库获取
     * @return 商品列表
     */
    suspend fun getAllItems(): List<Item> = withContext(Dispatchers.IO) {
        try {
            // 1. 尝试从网络获取
            val response = apiService.getItems(
                page = 1,
                limit = 100
            )
            
            if (response.isSuccessful) {
                val apiItems = response.body()?.items ?: emptyList()
                
                // 转换为Item模型
                val items = apiItems.map { apiItem ->
                    Item(
                        id = apiItem.id,
                        title = apiItem.title,
                        description = apiItem.description,
                        price = apiItem.price,
                        type = if (apiItem.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                        imageUrl = apiItem.images.firstOrNull(),
                        publisher = apiItem.publisher.username,
                        publishTime = apiItem.publishTime ?: System.currentTimeMillis(),
                        contact = apiItem.contact ?: "",
                        location = apiItem.location,
                        isFavorite = false
                    )
                }
                
                // 保存到本地数据库（异步）
                saveItemsToLocal(items)
                
                items
            } else {
                // 网络请求失败，从本地数据库获取
                getItemsFromLocal()
            }
        } catch (e: Exception) {
            // 网络异常，从本地数据库获取
            android.util.Log.w("ItemRepository", "网络请求失败，使用本地数据: ${e.message}")
            getItemsFromLocal()
        }
    }
    
    /**
     * 从本地数据库获取商品
     * @return 商品列表
     */
    private suspend fun getItemsFromLocal(): List<Item> {
        val entities = itemDao.getItems(limit = 200, offset = 0)
        return entities.map { entity ->
            Item(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                price = entity.price,
                type = if (entity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                imageUrl = entity.images.firstOrNull(), // ItemEntity使用images列表，取第一个
                publisher = entity.publisherName, // ItemEntity使用publisherName
                publishTime = entity.publishTime,
                contact = entity.contact ?: "",
                location = entity.location ?: "",
                isFavorite = false
            )
        }
    }
    
    /**
     * 保存商品到本地数据库
     * @param items 商品列表
     */
    private suspend fun saveItemsToLocal(items: List<Item>) {
        try {
            val entities = items.map { item ->
                ItemEntity(
                    id = item.id,
                    title = item.title,
                    description = item.description,
                    price = item.price,
                    type = if (item.type == Item.ItemType.PRODUCT) "PRODUCT" else "LOST_FOUND",
                    category = "", // 默认分类
                    images = if (item.imageUrl != null) listOf(item.imageUrl) else emptyList(), // 转换为列表
                    location = item.location,
                    latitude = null,
                    longitude = null,
                    publisherId = "", // 默认发布者ID
                    publisherName = item.publisher, // 使用publisher作为publisherName
                    contact = item.contact,
                    status = "ACTIVE", // 默认状态
                    viewCount = 0,
                    favoriteCount = 0,
                    publishTime = item.publishTime,
                    updateTime = item.publishTime, // 使用publishTime作为updateTime
                    synced = false
                )
            }
            itemDao.insertItems(entities) // 使用insertItems而不是insertAll
        } catch (e: Exception) {
            android.util.Log.e("ItemRepository", "保存到本地数据库失败: ${e.message}")
        }
    }
    
    /**
     * 根据ID获取商品
     * @param itemId 商品ID
     * @return 商品（如果存在）
     */
    suspend fun getItemById(itemId: String): Item? = withContext(Dispatchers.IO) {
        try {
            // 优先从网络获取
            val response = apiService.getItemDetail(itemId)
            if (response.isSuccessful) {
                val apiItem = response.body() // ApiItemResponse 直接就是商品数据，不是包装在item字段中
                apiItem?.let {
                    Item(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        price = it.price,
                        type = if (it.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                        imageUrl = it.images.firstOrNull(),
                        publisher = it.publisher.username, // publisher是UserResponse类型，使用username字段
                        publishTime = it.publishTime,
                        contact = it.contact ?: "",
                        location = it.location,
                        isFavorite = it.isFavorite
                    )
                }
            } else {
                // 从本地数据库获取
                getItemFromLocal(itemId)
            }
        } catch (e: Exception) {
            // 从本地数据库获取
            android.util.Log.w("ItemRepository", "网络请求失败，使用本地数据: ${e.message}")
            getItemFromLocal(itemId)
        }
    }
    
    /**
     * 从本地数据库获取单个商品
     * @param itemId 商品ID
     * @return 商品（如果存在）
     */
    private suspend fun getItemFromLocal(itemId: String): Item? {
        val entity = itemDao.getItemById(itemId)
        return entity?.let {
            Item(
                id = it.id,
                title = it.title,
                description = it.description,
                price = it.price,
                type = if (it.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                imageUrl = it.images.firstOrNull(), // ItemEntity使用images列表，取第一个
                publisher = it.publisherName, // ItemEntity使用publisherName
                publishTime = it.publishTime,
                contact = it.contact ?: "",
                location = it.location ?: "",
                isFavorite = false
            )
        }
    }
}
