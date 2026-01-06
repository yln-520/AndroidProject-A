package com.fenghaohao.a202305100107.finance

import android.app.Application
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fenghaohao.a202305100107.finance.utils.FavoriteSyncWorker
import com.fenghaohao.a202305100107.finance.utils.ItemSyncWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class FinanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // 注意：高德地图SDK通过AndroidManifest.xml中的meta-data自动初始化
        // 确保AndroidManifest.xml中配置了正确的API Key：
        // <meta-data android:name="com.amap.api.v2.apikey" android:value="YOUR_API_KEY" />
        // 如果定位功能不工作，请检查：
        // 1. API Key是否正确（在高德开放平台申请：https://lbs.amap.com/）
        // 2. 权限是否已授予（ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION）
        // 3. 设备GPS是否开启
        
        // 启动收藏数据后台同步任务（每30分钟同步一次）
        setupFavoriteSyncWorker()
        
        // 启动商品数据后台同步任务（每30分钟同步一次）
        setupItemSyncWorker()
    }
    
    /**
     * 设置收藏数据后台同步Worker
     */
    private fun setupFavoriteSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // 需要网络连接
            .build()
        
        val syncRequest = PeriodicWorkRequestBuilder<FavoriteSyncWorker>(
            30, TimeUnit.MINUTES, // 每30分钟执行一次
            15, TimeUnit.MINUTES   // 最小间隔15分钟
        )
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(this).enqueue(syncRequest)
    }
    
    /**
     * 设置商品数据后台同步Worker
     */
    private fun setupItemSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // 需要网络连接
            .build()
        
        val syncRequest = PeriodicWorkRequestBuilder<ItemSyncWorker>(
            30, TimeUnit.MINUTES, // 每30分钟执行一次
            15, TimeUnit.MINUTES   // 最小间隔15分钟
        )
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(this).enqueue(syncRequest)
    }
}



