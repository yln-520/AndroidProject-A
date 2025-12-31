package com.fenghaohao.a202305100107.finance.data.repository

import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.network.NetworkClient
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 收藏功能Repository
 * 负责本地SQLite存储和云端同步
 */
class FavoriteRepository(
    private val database: AppDatabase,
    private val context: android.content.Context
) {
    private val favoriteDao = database.favoriteDao()
    private val apiService = RetrofitClient.apiService
    // 延迟初始化 itemApi，确保 RetrofitClient 已经初始化
    private val itemApi: com.fenghaohao.a202305100107.finance.data.network.ItemApi by lazy {
        RetrofitClient.itemApi
    }
    private val tokenManager = TokenManager.getInstance(context)

    /**
     * 添加收藏（直接调用云端接口，成功后再保存到本地）
     */
    suspend fun addFavorite(userId: String, itemId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. 先检查网络连接
                if (!NetworkUtils.isNetworkAvailable(context)) {
                    return@withContext Result.failure(Exception("网络不可用"))
                }

                // 2. 直接调用云端接口添加收藏（不检查商品是否存在）
                android.util.Log.d("FavoriteRepository", "开始同步到云端: userId=$userId, itemId=$itemId")
                val response = itemApi.toggleFavorite(itemId)
                
                if (response.isSuccessful) {
                    // 云端同步成功，保存到本地（标记为已同步）
                    val favoriteId = "${userId}_${itemId}_${System.currentTimeMillis()}"
                    val favoriteEntity = FavoriteEntity(
                        id = favoriteId,
                        userId = userId,
                        itemId = itemId,
                        addTime = System.currentTimeMillis(),
                        synced = true
                    )
                    favoriteDao.insertFavorite(favoriteEntity)
                    android.util.Log.d("FavoriteRepository", "云端同步成功，保存到本地: userId=$userId, itemId=$itemId")
                    Result.success(Unit)
                } else {
                    // 云端同步失败，不保存到本地
                    val errorBody = try {
                        response.errorBody()?.string() ?: "未知错误"
                    } catch (e: Exception) {
                        "无法读取错误信息"
                    }
                    android.util.Log.e("FavoriteRepository", "云端同步失败: ${response.code()}, $errorBody")
                    Result.failure(Exception("收藏失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                android.util.Log.e("FavoriteRepository", "添加收藏异常: ${e.message}")
                Result.failure(e)
            }
        }
    }

    /**
     * 删除收藏（直接调用云端接口删除，成功后再从本地删除）
     */
    suspend fun removeFavorite(userId: String, itemId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. 先检查网络连接
                if (!NetworkUtils.isNetworkAvailable(context)) {
                    // 网络不可用时，只从本地删除
                    favoriteDao.getFavorite(userId, itemId)?.let { favorite ->
                        favoriteDao.deleteFavorite(favorite)
                    }
                    return@withContext Result.success(Unit)
                }

                // 2. 直接调用云端接口删除收藏（使用DELETE接口）
                android.util.Log.d("FavoriteRepository", "开始从云端删除收藏: userId=$userId, itemId=$itemId")
                val response = itemApi.removeFavorite(itemId)
                
                if (response.isSuccessful) {
                    // 云端删除成功，从本地删除
                    favoriteDao.getFavorite(userId, itemId)?.let { favorite ->
                        favoriteDao.deleteFavorite(favorite)
                    }
                    android.util.Log.d("FavoriteRepository", "云端删除成功，从本地删除: userId=$userId, itemId=$itemId")
                    Result.success(Unit)
                } else {
                    // 云端删除失败，仍然从本地删除（保持一致性）
                    favoriteDao.getFavorite(userId, itemId)?.let { favorite ->
                        favoriteDao.deleteFavorite(favorite)
                    }
                    android.util.Log.e("FavoriteRepository", "云端删除失败，但已从本地删除: ${response.code()}")
                    Result.success(Unit) // 即使云端失败，本地也删除成功
                }
            } catch (e: Exception) {
                // 异常时，仍然尝试从本地删除
                try {
                    favoriteDao.getFavorite(userId, itemId)?.let { favorite ->
                        favoriteDao.deleteFavorite(favorite)
                    }
                } catch (localE: Exception) {
                    android.util.Log.e("FavoriteRepository", "本地删除失败: ${localE.message}")
                }
                Result.failure(e)
            }
        }
    }

    /**
     * 检查是否已收藏
     * 优先使用本地状态，云端状态仅用于补充（不删除本地收藏）
     */
    suspend fun isFavorite(userId: String, itemId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // 优先从本地查询（快速响应）
                val localResult = favoriteDao.isFavorite(userId, itemId)
                
                // 如果有网络，尝试从云端同步状态
                if (NetworkUtils.isNetworkAvailable(context)) {
                    try {
                        val cloudResult = apiService.checkFavorite(itemId)
                        if (cloudResult.isSuccessful) {
                            val cloudFavorite = cloudResult.body()?.isFavorite ?: false
                            
                            // 如果云端和本地不一致，进行同步
                            if (cloudFavorite != localResult) {
                                if (cloudFavorite) {
                                    // 云端有但本地没有，添加到本地
                                    addFavorite(userId, itemId)
                                    return@withContext true
                                } else {
                                    // 云端没有但本地有，可能是云端同步失败
                                    // 不删除本地收藏，保留本地状态
                                    // 如果本地收藏未同步，会在后台自动同步
                                    return@withContext localResult
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // 云端查询失败，使用本地结果
                        e.printStackTrace()
                    }
                }
                
                // 返回本地状态
                localResult
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 获取用户的收藏列表（Flow形式，支持实时更新）
     */
    fun getFavorites(userId: String): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavoritesByUserId(userId)
    }

    /**
     * 获取收藏的商品ID列表
     */
    suspend fun getFavoriteItemIds(userId: String): List<String> {
        return withContext(Dispatchers.IO) {
            favoriteDao.getFavoriteItemIds(userId)
        }
    }

    /**
     * 同步单个收藏到云端
     * 使用 ItemApi 的 toggleFavorite 接口（这是一个切换接口）
     * 注意：即使服务器返回错误（如商品不存在），也不影响本地收藏
     */
    private suspend fun syncToCloud(favorite: FavoriteEntity) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return
        }

        try {
            // 先检查云端是否已收藏
            val checkResponse = apiService.checkFavorite(favorite.itemId)
            val isCloudFavorite = checkResponse.body()?.isFavorite ?: false
            
            // 如果云端未收藏，则调用 toggleFavorite 添加收藏
            // 如果云端已收藏，则不需要操作（因为本地和云端已同步）
            if (!isCloudFavorite) {
                val response = itemApi.toggleFavorite(favorite.itemId)
                if (response.isSuccessful) {
                    // 同步成功，标记为已同步
                    favoriteDao.markAsSynced(favorite.id)
                } else {
                    // 同步失败（可能是商品不存在等），但不影响本地收藏
                    // 保持未同步状态，等待下次同步或商品添加后再同步
                    android.util.Log.d("FavoriteRepository", "同步收藏失败: ${response.code()}, ${response.message()}")
                }
            } else {
                // 云端已收藏，直接标记为已同步
                favoriteDao.markAsSynced(favorite.id)
            }
        } catch (e: Exception) {
            // 同步失败（网络错误、服务器错误等），保持未同步状态，等待下次同步
            // 不影响本地收藏功能
            android.util.Log.d("FavoriteRepository", "同步收藏异常: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * 同步所有未同步的收藏到云端（后台任务）
     */
    suspend fun syncAllUnsyncedFavorites() {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return
        }

        withContext(Dispatchers.IO) {
            try {
                val unsyncedFavorites = favoriteDao.getUnsyncedFavorites()
                unsyncedFavorites.forEach { favorite ->
                    syncToCloud(favorite)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 从云端拉取收藏列表并同步到本地
     * 适配MySQL响应格式（只包含物品名和价格）
     */
    suspend fun syncFromCloud(userId: String) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return
        }

        withContext(Dispatchers.IO) {
            try {
                var page = 1
                val limit = 20
                var hasMore = true

                while (hasMore) {
                    val response = apiService.getFavorites(page, limit)
                    if (response.isSuccessful) {
                        // 适配MySQL响应格式：FavoriteListResponse（只包含物品名和价格）
                        val favorites = response.body()?.items ?: emptyList()
                        
                        if (favorites.isEmpty()) {
                            hasMore = false
                        } else {
                            // 将云端收藏保存到本地（标记为已同步）
                            // 注意：云端只返回物品名和价格，其他信息需要从商品详情获取
                            favorites.forEach { favoriteItem ->
                                val favoriteId = "${userId}_${favoriteItem.id}_${System.currentTimeMillis()}"
                                val favoriteEntity = FavoriteEntity(
                                    id = favoriteId,
                                    userId = userId,
                                    itemId = favoriteItem.id,
                                    addTime = System.currentTimeMillis(),
                                    synced = true
                                )
                                favoriteDao.insertFavorite(favoriteEntity)
                            }
                            
                            // 如果返回的数量小于limit，说明没有更多了
                            if (favorites.size < limit) {
                                hasMore = false
                            } else {
                                page++
                            }
                        }
                    } else {
                        hasMore = false
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

