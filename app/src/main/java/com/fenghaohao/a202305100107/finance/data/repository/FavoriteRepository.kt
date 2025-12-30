package com.fenghaohao.a202305100107.finance.data.repository

import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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

    /**
     * 添加收藏（本地优先，后台同步到云端）
     */
    suspend fun addFavorite(userId: String, itemId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. 先保存到本地数据库（标记为未同步）
                val favoriteId = "${userId}_${itemId}_${System.currentTimeMillis()}"
                val favoriteEntity = FavoriteEntity(
                    id = favoriteId,
                    userId = userId,
                    itemId = itemId,
                    addTime = System.currentTimeMillis(),
                    synced = false
                )
                favoriteDao.insertFavorite(favoriteEntity)

                // 2. 尝试同步到云端（失败不影响本地操作）
                syncToCloud(favoriteEntity)

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 删除收藏（本地优先，后台同步到云端）
     */
    suspend fun removeFavorite(userId: String, itemId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. 先从本地删除
                favoriteDao.getFavorite(userId, itemId)?.let { favorite ->
                    favoriteDao.deleteFavorite(favorite)
                    
                    // 2. 如果已同步，尝试从云端删除
                    if (favorite.synced && NetworkUtils.isNetworkAvailable(context)) {
                        try {
                            apiService.removeFavorite(itemId)
                        } catch (e: Exception) {
                            // 云端删除失败，重新标记为未同步（用于后续同步）
                            val unsyncedEntity = favorite.copy(synced = false)
                            favoriteDao.insertFavorite(unsyncedEntity)
                        }
                    }
                }

                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 检查是否已收藏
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
                            
                            // 如果云端和本地不一致，同步本地数据
                            if (cloudFavorite != localResult) {
                                if (cloudFavorite) {
                                    // 云端有但本地没有，添加到本地
                                    addFavorite(userId, itemId)
                                } else {
                                    // 云端没有但本地有，从本地删除
                                    removeFavorite(userId, itemId)
                                }
                                return@withContext cloudFavorite
                            }
                        }
                    } catch (e: Exception) {
                        // 云端查询失败，使用本地结果
                        e.printStackTrace()
                    }
                }
                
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
     */
    private suspend fun syncToCloud(favorite: FavoriteEntity) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            return
        }

        try {
            val response = apiService.addFavorite(favorite.itemId)
            if (response.isSuccessful) {
                // 同步成功，标记为已同步
                favoriteDao.markAsSynced(favorite.id)
            }
        } catch (e: Exception) {
            // 同步失败，保持未同步状态，等待下次同步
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

