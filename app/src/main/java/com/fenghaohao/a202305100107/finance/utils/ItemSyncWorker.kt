package com.fenghaohao.a202305100107.finance.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.repository.ItemRepository

/**
 * 商品数据后台同步Worker
 * 定期同步本地商品数据到云端
 */
class ItemSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val itemRepository = ItemRepository.getInstance(applicationContext)
            
            // 同步所有未同步的商品到云端
            itemRepository.syncUnsyncedItems()
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry() // 失败时重试
        }
    }
}

