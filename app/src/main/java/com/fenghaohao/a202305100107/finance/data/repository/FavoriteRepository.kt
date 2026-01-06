package com.fenghaohao.a202305100107.finance.data.repository

import android.content.Context
import android.util.Log
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

/**
 * 收藏数据仓库
 * 负责管理收藏数据的本地存储和云端同步
 * 
 * 策略：本地优先，后台同步
 * 1. 所有操作先保存到本地SQLite
 * 2. 网络操作在后台异步进行，不阻塞UI
 * 3. 同步失败的数据会标记为未同步，等待下次同步
 */
class FavoriteRepository(
    private val database: AppDatabase,
    private val context: Context
) {
    private val favoriteDao = database.favoriteDao()
    private val apiService = RetrofitClient.apiService
    
    /**
     * 添加收藏
     * @param userId 用户ID
     * @param itemId 商品ID
     * @return Result<Unit> 操作结果
     */
    suspend fun addFavorite(userId: String, itemId: String): Result<Unit> {
        return try {
            // 1. 先检查是否已收藏
            val isAlreadyFavorite = favoriteDao.isFavorite(userId, itemId)
            if (isAlreadyFavorite) {
                Log.d("FavoriteRepository", "商品已收藏，跳过")
                return Result.success(Unit)
            }
            
            // 2. 保存到本地数据库
            val favoriteId = "${userId}_${itemId}_${System.currentTimeMillis()}"
            val favoriteEntity = FavoriteEntity(
                id = favoriteId,
                userId = userId,
                itemId = itemId,
                addTime = System.currentTimeMillis(),
                synced = false // 标记为未同步
            )
            
            withContext(Dispatchers.IO) {
                favoriteDao.insertFavorite(favoriteEntity)
            }
            
            Log.d("FavoriteRepository", "收藏已保存到本地: userId=$userId, itemId=$itemId")
            
            // 3. 尝试同步到云端（后台进行，不阻塞）
            if (NetworkUtils.isNetworkAvailable(context)) {
                try {
                    val response = withContext(Dispatchers.IO) {
                        apiService.addFavorite(itemId)
                    }
                    
                    if (response.isSuccessful) {
                        // 同步成功，标记为已同步
                        withContext(Dispatchers.IO) {
                            favoriteDao.markAsSynced(favoriteId)
                        }
                        Log.d("FavoriteRepository", "收藏已同步到云端")
                    } else {
                        Log.w("FavoriteRepository", "云端同步失败: ${response.code()}")
                    }
                } catch (e: Exception) {
                    Log.e("FavoriteRepository", "云端同步异常: ${e.message}")
                    // 网络错误不影响本地操作
                }
            } else {
                Log.d("FavoriteRepository", "网络不可用，跳过云端同步")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FavoriteRepository", "添加收藏失败: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * 删除收藏
     * @param userId 用户ID
     * @param itemId 商品ID
     * @return Result<Unit> 操作结果
     */
    suspend fun removeFavorite(userId: String, itemId: String): Result<Unit> {
        return try {
            // 1. 从本地数据库删除
            withContext(Dispatchers.IO) {
                favoriteDao.deleteFavorite(userId, itemId)
            }
            
            Log.d("FavoriteRepository", "收藏已从本地删除: userId=$userId, itemId=$itemId")
            
            // 2. 尝试同步到云端（后台进行，不阻塞）
            if (NetworkUtils.isNetworkAvailable(context)) {
                try {
                    val response = withContext(Dispatchers.IO) {
                        apiService.removeFavorite(itemId)
                    }
                    
                    if (response.isSuccessful) {
                        Log.d("FavoriteRepository", "取消收藏已同步到云端")
                    } else {
                        Log.w("FavoriteRepository", "云端同步失败: ${response.code()}")
                    }
                } catch (e: Exception) {
                    Log.e("FavoriteRepository", "云端同步异常: ${e.message}")
                    // 网络错误不影响本地操作
                }
            } else {
                Log.d("FavoriteRepository", "网络不可用，跳过云端同步")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FavoriteRepository", "删除收藏失败: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param itemId 商品ID
     * @return Boolean 是否已收藏
     */
    suspend fun isFavorite(userId: String, itemId: String): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                favoriteDao.isFavorite(userId, itemId)
            }
        } catch (e: Exception) {
            Log.e("FavoriteRepository", "检查收藏状态失败: ${e.message}", e)
            false
        }
    }
    
    /**
     * 获取收藏列表（Flow形式，支持实时更新）
     * @param userId 用户ID
     * @return Flow<List<FavoriteEntity>> 收藏列表
     */
    fun getFavorites(userId: String): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavoritesByUserId(userId)
    }
    
    /**
     * 同步收藏到云端（后台任务）
     * 同步所有未同步的收藏记录
     */
    suspend fun syncFavoritesToCloud() {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            Log.d("FavoriteRepository", "网络不可用，跳过同步")
            return
        }
        
        try {
            val unsyncedFavorites = withContext(Dispatchers.IO) {
                favoriteDao.getUnsyncedFavorites()
            }
            
            if (unsyncedFavorites.isEmpty()) {
                Log.d("FavoriteRepository", "没有需要同步的收藏")
                return
            }
            
            Log.d("FavoriteRepository", "开始同步 ${unsyncedFavorites.size} 条收藏记录")
            
            unsyncedFavorites.forEach { favorite ->
                try {
                    val response = withContext(Dispatchers.IO) {
                        apiService.addFavorite(favorite.itemId)
                    }
                    
                    if (response.isSuccessful) {
                        withContext(Dispatchers.IO) {
                            favoriteDao.markAsSynced(favorite.id)
                        }
                        Log.d("FavoriteRepository", "收藏同步成功: ${favorite.itemId}")
                    } else {
                        Log.w("FavoriteRepository", "收藏同步失败: ${favorite.itemId}, code=${response.code()}")
                    }
                } catch (e: Exception) {
                    Log.e("FavoriteRepository", "收藏同步异常: ${favorite.itemId}, ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("FavoriteRepository", "同步收藏失败: ${e.message}", e)
        }
    }
}
