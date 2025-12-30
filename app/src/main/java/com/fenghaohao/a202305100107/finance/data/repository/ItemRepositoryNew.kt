package com.fenghaohao.a202305100107.finance.data.repository

import android.content.Context
import com.fenghaohao.a202305100107.finance.data.model.*
import com.fenghaohao.a202305100107.finance.data.network.*
import com.fenghaohao.a202305100107.finance.data.local.dao.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext

@Singleton
class ItemRepositoryNew @Inject constructor(
    private val itemApi: ItemApi,
    private val tokenManager: TokenManager,
    @ApplicationContext private val context: Context
) {
    private val itemDao = ItemDaoNew(context)
    private val favoriteDao = FavoriteDaoNew(context)

    fun getItems(
        page: Int = 1,
        pageSize: Int = 20,
        type: String? = null,
        category: String? = null,
        keyword: String? = null,
        sortBy: String = "publishTime",
        sortOrder: String = "desc",
        minPrice: Double? = null,
        maxPrice: Double? = null
    ): Flow<Result<ItemListResponse>> = flow {
        try {
            // 先从本地数据库获取数据
            val localItems = itemDao.getItems(
                page = page,
                pageSize = pageSize,
                type = type,
                category = category,
                keyword = keyword,
                sortBy = sortBy,
                sortOrder = sortOrder,
                minPrice = minPrice,
                maxPrice = maxPrice
            )
            
            // 如果有网络连接，从服务器获取最新数据
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val response = itemApi.getItems(
                        token = token,
                        page = page,
                        pageSize = pageSize,
                        type = type,
                        category = category,
                        keyword = keyword,
                        sortBy = sortBy,
                        sortOrder = sortOrder,
                        minPrice = minPrice,
                        maxPrice = maxPrice
                    )
                    
                    if (response.isSuccessful) {
                        val serverItems = response.body()!!
                        
                        // 更新本地数据库
                        serverItems.data.forEach { item ->
                            val existingItem = itemDao.getItemById(item.id)
                            if (existingItem != null) {
                                itemDao.updateItem(item)
                            } else {
                                itemDao.insertItem(item)
                            }
                        }
                        
                        emit(Result.success(serverItems))
                    } else {
                        // 网络请求失败，返回本地数据
                        emit(Result.success(ItemListResponse(
                            success = true,
                            message = "使用本地数据",
                            data = localItems,
                            total = localItems.size,
                            page = page,
                            pageSize = pageSize
                        )))
                    }
                } catch (e: Exception) {
                    // 网络异常，返回本地数据
                    emit(Result.success(ItemListResponse(
                        success = true,
                        message = "网络异常，使用本地数据",
                        data = localItems,
                        total = localItems.size,
                        page = page,
                        pageSize = pageSize
                    )))
                }
            } else {
                // 未登录，返回本地数据
                emit(Result.success(ItemListResponse(
                    success = true,
                    message = "本地数据",
                    data = localItems,
                    total = localItems.size,
                    page = page,
                    pageSize = pageSize
                )))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    suspend fun getItem(id: String): Result<Item> {
        return try {
            // 先从本地获取
            val localItem = itemDao.getItemById(id)
            
            // 尝试从服务器获取最新数据
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val response = itemApi.getItem(token, id)
                    if (response.isSuccessful) {
                        val serverItem = response.body()!!.data
                        
                        // 更新本地数据库
                        if (localItem != null) {
                            itemDao.updateItem(serverItem)
                        } else {
                            itemDao.insertItem(serverItem)
                        }
                        
                        Result.success(serverItem)
                    } else {
                        if (localItem != null) {
                            Result.success(localItem)
                        } else {
                            Result.failure(Exception("获取商品详情失败"))
                        }
                    }
                } catch (e: Exception) {
                    if (localItem != null) {
                        Result.success(localItem)
                    } else {
                        Result.failure(e)
                    }
                }
            } else {
                if (localItem != null) {
                    Result.success(localItem)
                } else {
                    Result.failure(Exception("未登录且无本地数据"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun toggleFavorite(itemId: String): Result<Boolean> {
        return try {
            val userId = tokenManager.getUserId()
            if (userId == null) {
                Result.failure(Exception("未登录"))
            } else {
                val isFavorite = favoriteDao.isFavorite(userId, itemId)
                
                if (isFavorite) {
                    // 取消收藏
                    favoriteDao.deleteFavorite(userId, itemId)
                    
                    // 同步到服务器
                    val token = tokenManager.getToken()
                    if (token != null) {
                        try {
                            itemApi.toggleFavorite(token, itemId)
                        } catch (e: Exception) {
                            // 网络失败，本地操作已成功
                        }
                    }
                    
                    Result.success(false)
                } else {
                    // 添加收藏
                    favoriteDao.insertFavorite(userId, itemId)
                    
                    // 同步到服务器
                    val token = tokenManager.getToken()
                    if (token != null) {
                        try {
                            itemApi.toggleFavorite(token, itemId)
                        } catch (e: Exception) {
                            // 网络失败，本地操作已成功
                        }
                    }
                    
                    Result.success(true)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getFavoriteItems(page: Int = 1, pageSize: Int = 20): Flow<Result<ItemListResponse>> = flow {
        try {
            val userId = tokenManager.getUserId()
            if (userId == null) {
                emit(Result.failure(Exception("未登录")))
                return@flow
            }
            
            val favoriteItems = favoriteDao.getFavoriteItems(userId, page, pageSize)
            
            emit(Result.success(ItemListResponse(
                success = true,
                message = "收藏列表",
                data = favoriteItems,
                total = favoriteItems.size,
                page = page,
                pageSize = pageSize
            )))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
