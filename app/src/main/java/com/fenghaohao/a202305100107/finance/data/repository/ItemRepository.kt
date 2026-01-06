package com.fenghaohao.a202305100107.finance.data.repository

import android.content.Context
import android.util.Log
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.data.model.ApiCreateItemRequest
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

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
    private val appContext = context.applicationContext
    
    /**
     * 获取baseUrl用于拼接相对路径的图片URL
     */
    private fun getBaseUrl(): String {
        return NetworkConfigHelper.getBaseUrl(appContext)
    }
    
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
                // 获取baseUrl用于拼接相对路径的图片URL
                val baseUrl = getBaseUrl()
                
                val items = apiItems.map { apiItem ->
                    // 过滤空字符串，取第一个有效的图片URL
                    // 如果是相对路径（以/开头），拼接baseUrl
                    val rawImageUrl = apiItem.images.firstOrNull { it.isNotBlank() }
                    val imageUrl = if (rawImageUrl != null && rawImageUrl.startsWith("/")) {
                        // 相对路径，拼接baseUrl（去掉baseUrl末尾的/，避免双斜杠）
                        val base = baseUrl.removeSuffix("/")
                        "$base$rawImageUrl"
                    } else {
                        rawImageUrl
                    }
                    
                    Item(
                        id = apiItem.id,
                        title = apiItem.title,
                        description = apiItem.description,
                        price = apiItem.price,
                        type = if (apiItem.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                        imageUrl = imageUrl,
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
            // 过滤空字符串，取第一个有效的图片URL
            val imageUrl = entity.images.firstOrNull { it.isNotBlank() }
            Item(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                price = entity.price,
                type = if (entity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                imageUrl = imageUrl, // 使用过滤后的图片URL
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
                    // 获取baseUrl用于拼接相对路径的图片URL
                    val baseUrl = getBaseUrl()
                    
                    // 过滤空字符串，取第一个有效的图片URL
                    // 如果是相对路径（以/开头），拼接baseUrl
                    val rawImageUrl = it.images.firstOrNull { img -> img.isNotBlank() }
                    val imageUrl = if (rawImageUrl != null && rawImageUrl.startsWith("/")) {
                        // 相对路径，拼接baseUrl
                        val base = baseUrl.removeSuffix("/")
                        "$base$rawImageUrl"
                    } else {
                        rawImageUrl
                    }
                    
                    Item(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        price = it.price,
                        type = if (it.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                        imageUrl = imageUrl,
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
            // 过滤空字符串，取第一个有效的图片URL
            val imageUrl = it.images.firstOrNull { img -> img.isNotBlank() }
            Item(
                id = it.id,
                title = it.title,
                description = it.description,
                price = it.price,
                type = if (it.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                imageUrl = imageUrl, // 使用过滤后的图片URL
                publisher = it.publisherName, // ItemEntity使用publisherName
                publishTime = it.publishTime,
                contact = it.contact ?: "",
                location = it.location ?: "",
                isFavorite = false
            )
        }
    }
    
    /**
     * 发布商品
     * 策略：本地优先，后台同步
     * 1. 先保存到本地数据库（标记为未同步，立即返回，不阻塞UI）
     * 2. 后台异步尝试同步到云端（包括图片上传）
     * 3. 如果同步成功，更新本地记录的同步状态和图片URL
     * 
     * @param request 创建商品请求
     * @param userId 用户ID
     * @param username 用户名
     * @param imageFiles 图片文件列表（可选，文件路径会被保存用于后续同步）
     * @return Result<String> 返回商品ID（本地ID）
     */
    suspend fun createItem(
        request: ApiCreateItemRequest,
        userId: String,
        username: String,
        imageFiles: List<File> = emptyList()
    ): Result<String> {
        return try {
            // 1. 生成本地ID（立即返回，不等待云端）
            val localItemId = "${userId}_${System.currentTimeMillis()}"
            
            // 2. 保存图片文件路径（用于后续同步）
            // 将图片文件复制到持久化位置，避免被删除
            val savedImagePaths = mutableListOf<String>()
            if (imageFiles.isNotEmpty()) {
                val imagesDir = File(appContext.filesDir, "item_images")
                if (!imagesDir.exists()) {
                    imagesDir.mkdirs()
                }
                
                imageFiles.forEachIndexed { index, file ->
                    try {
                        val savedFile = File(imagesDir, "${localItemId}_${index}.jpg")
                        file.copyTo(savedFile, overwrite = true)
                        savedImagePaths.add(savedFile.absolutePath)
                        Log.d("ItemRepository", "图片已保存: ${savedFile.absolutePath}")
                    } catch (e: Exception) {
                        Log.e("ItemRepository", "保存图片失败: ${e.message}")
                    }
                }
            }
            
            // 3. 保存到本地数据库（标记为未同步）
            // 如果有图片文件，保存本地文件路径（用于临时显示，同步后会更新为URL）
            val localImagePaths = savedImagePaths.map { "file://$it" }
            val itemEntity = ItemEntity(
                id = localItemId,
                title = request.title,
                description = request.description,
                price = request.price,
                type = request.type,
                category = request.category ?: "",
                images = localImagePaths, // 先保存本地文件路径，同步成功后更新为URL
                location = request.location,
                latitude = request.latitude,
                longitude = request.longitude,
                publisherId = userId,
                publisherName = username,
                contact = request.contact,
                status = "ACTIVE",
                viewCount = 0,
                favoriteCount = 0,
                publishTime = System.currentTimeMillis(),
                updateTime = System.currentTimeMillis(),
                synced = false // 标记为未同步
            )
            
            withContext(Dispatchers.IO) {
                itemDao.insertItem(itemEntity)
            }
            
            Log.d("ItemRepository", "商品已保存到本地: itemId=$localItemId, synced=false")
            
            // 4. 立即尝试同步到云端（在后台线程，不阻塞UI）
            if (NetworkUtils.isNetworkAvailable(appContext)) {
                // 使用协程在后台异步执行，不等待结果
                kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                    try {
                        syncItemToCloud(localItemId, request, savedImagePaths)
                    } catch (e: Exception) {
                        Log.e("ItemRepository", "后台同步失败: ${e.message}", e)
                    }
                }
            } else {
                Log.d("ItemRepository", "网络不可用，将在网络恢复后通过ItemSyncWorker自动同步")
            }
            
            Result.success(localItemId)
        } catch (e: Exception) {
            Log.e("ItemRepository", "发布商品失败: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * 同步单个商品到云端（后台任务）
     * @param localItemId 本地商品ID
     * @param request 创建商品请求
     * @param imagePaths 图片文件路径列表
     */
    private suspend fun syncItemToCloud(
        localItemId: String,
        request: ApiCreateItemRequest,
        imagePaths: List<String>
    ) {
        try {
            Log.d("ItemRepository", "开始同步商品到云端: itemId=$localItemId, title=${request.title}")
            
            // 1. 创建商品
            val createResponse = try {
                withContext(Dispatchers.IO) {
                    apiService.createItem(request)
                }
            } catch (e: Exception) {
                Log.e("ItemRepository", "创建商品请求异常: ${e.message}", e)
                return
            }
            
            if (!createResponse.isSuccessful) {
                val errorBody = createResponse.errorBody()?.string()
                Log.w("ItemRepository", "云端创建失败: code=${createResponse.code()}, error=$errorBody")
                return
            }
            
            val cloudItemId = createResponse.body()?.id
            if (cloudItemId == null) {
                Log.w("ItemRepository", "云端创建失败: 响应为空")
                return
            }
            
            Log.d("ItemRepository", "商品创建成功: cloudItemId=$cloudItemId")
            
            // 2. 上传图片（如果有）
            val imageUrls = mutableListOf<String>()
            if (imagePaths.isNotEmpty()) {
                try {
                    val imageFiles = imagePaths.mapNotNull { path ->
                        val file = File(path)
                        if (file.exists()) file else null
                    }
                    
                    if (imageFiles.isNotEmpty()) {
                        val imageParts = imageFiles.map { file ->
                            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                            MultipartBody.Part.createFormData("images", file.name, requestFile)
                        }
                        
                        val uploadResponse = withContext(Dispatchers.IO) {
                            apiService.uploadItemImages(cloudItemId, imageParts)
                        }
                        
                        if (uploadResponse.isSuccessful) {
                            val baseUrl = getBaseUrl()
                            val rawUrls = uploadResponse.body()?.images ?: emptyList()
                            // 如果是相对路径，拼接baseUrl
                            val fullUrls = rawUrls.map { url ->
                                if (url.startsWith("/")) {
                                    val base = baseUrl.removeSuffix("/")
                                    "$base$url"
                                } else {
                                    url
                                }
                            }
                                    imageUrls.addAll(fullUrls)
                            Log.d("ItemRepository", "图片上传成功: ${imageUrls.size}张, URLs=$imageUrls")
                            
                            // 注意：不要立即删除图片文件，等数据库更新成功后再删除
                            // 因为如果数据库更新失败，图片文件还在，可以重试
                        } else {
                            val errorBody = uploadResponse.errorBody()?.string()
                            Log.w("ItemRepository", "图片上传失败: code=${uploadResponse.code()}, error=$errorBody")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("ItemRepository", "图片上传异常: ${e.message}")
                    // 图片上传失败不影响主流程
                }
            }
            
            // 3. 更新本地记录：使用云端ID，标记为已同步，更新图片URL
            val localEntity = itemDao.getItemById(localItemId)
            if (localEntity != null) {
                // 如果图片上传成功，使用云端URL；否则保留本地文件路径
                val finalImages = if (imageUrls.isNotEmpty()) {
                    imageUrls // 使用云端URL（已经是完整URL）
                } else {
                    // 图片上传失败，保留本地文件路径
                    localEntity.images.filter { it.startsWith("file://") }
                }
                
                val updatedEntity = localEntity.copy(
                    id = cloudItemId, // 使用云端ID
                    images = finalImages, // 更新图片URL（如果有）或保留本地路径
                    synced = imageUrls.isNotEmpty() // 只有图片上传成功才标记为已同步
                )
                
                withContext(Dispatchers.IO) {
                    // 先删除旧记录，再插入新记录（因为ID改变了）
                    itemDao.deleteItemById(localItemId)
                    itemDao.insertItem(updatedEntity)
                }
                
                // 数据库更新成功后，删除已上传的本地图片文件
                if (imageUrls.isNotEmpty() && imagePaths.isNotEmpty()) {
                    imagePaths.forEach { path ->
                        try {
                            val file = File(path)
                            if (file.exists()) {
                                file.delete()
                                Log.d("ItemRepository", "已删除已上传的图片文件: ${file.name}")
                            }
                        } catch (e: Exception) {
                            Log.w("ItemRepository", "删除图片文件失败: $path, ${e.message}")
                        }
                    }
                }
                
                Log.d("ItemRepository", "商品同步成功: localId=$localItemId -> cloudId=$cloudItemId, images=${finalImages.size}张, synced=${updatedEntity.synced}")
            } else {
                Log.w("ItemRepository", "本地记录不存在: localId=$localItemId")
            }
        } catch (e: Exception) {
            Log.e("ItemRepository", "同步商品到云端失败: ${e.message}", e)
            e.printStackTrace()
        }
    }
    
    /**
     * 同步未同步的商品到云端（后台任务）
     * 同步所有未同步的商品记录，包括图片上传
     */
    suspend fun syncUnsyncedItems() {
        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            Log.d("ItemRepository", "网络不可用，跳过同步")
            return
        }
        
        try {
            val unsyncedItems = withContext(Dispatchers.IO) {
                itemDao.getUnsyncedItems()
            }
            
            if (unsyncedItems.isEmpty()) {
                Log.d("ItemRepository", "没有需要同步的商品")
                return
            }
            
            Log.d("ItemRepository", "开始同步 ${unsyncedItems.size} 条商品记录")
            
            unsyncedItems.forEach { item ->
                try {
                    // 创建API请求
                    val createRequest = ApiCreateItemRequest(
                        title = item.title,
                        description = item.description,
                        price = item.price,
                        type = item.type,
                        category = item.category,
                        contact = item.contact,
                        location = item.location,
                        latitude = item.latitude,
                        longitude = item.longitude
                    )
                    
                    // 1. 创建商品
                    val response = withContext(Dispatchers.IO) {
                        apiService.createItem(createRequest)
                    }
                    
                    if (!response.isSuccessful) {
                        Log.w("ItemRepository", "商品同步失败: ${item.title}, code=${response.code()}")
                        return@forEach
                    }
                    
                    val cloudItemId = response.body()?.id
                    if (cloudItemId == null) {
                        Log.w("ItemRepository", "商品同步失败: ${item.title}, 响应为空")
                        return@forEach
                    }
                    
                    Log.d("ItemRepository", "商品创建成功: ${item.title}, cloudId=$cloudItemId")
                    
                    // 2. 查找并上传图片（从保存的图片文件中）
                    val imageUrls = mutableListOf<String>()
                    val imagesDir = File(appContext.filesDir, "item_images")
                    if (imagesDir.exists()) {
                        // 查找匹配的图片文件
                        // 优先使用item.id，如果找不到，尝试使用publisherId
                        val imageFiles = imagesDir.listFiles()?.filter { file ->
                            val fileName = file.name
                            (fileName.startsWith("${item.id}_") && (file.extension == "jpg" || file.extension == "jpeg")) ||
                            (fileName.startsWith("${item.publisherId}_") && (file.extension == "jpg" || file.extension == "jpeg"))
                        } ?: emptyList()
                        
                        // 如果还是找不到，尝试从本地images字段中提取文件路径
                        val localImageFiles = if (imageFiles.isEmpty() && item.images.isNotEmpty()) {
                            item.images.mapNotNull { imagePath ->
                                if (imagePath.startsWith("file://")) {
                                    val file = File(imagePath.removePrefix("file://"))
                                    if (file.exists()) file else null
                                } else null
                            }
                        } else {
                            emptyList()
                        }
                        
                        val allImageFiles = imageFiles + localImageFiles
                        
                        Log.d("ItemRepository", "找到 ${allImageFiles.size} 张图片文件需要上传 (itemId=${item.id})")
                        
                        if (allImageFiles.isNotEmpty()) {
                            try {
                                val imageParts = allImageFiles.map { file ->
                                    val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                                    MultipartBody.Part.createFormData("images", file.name, requestFile)
                                }
                                
                                val uploadResponse = withContext(Dispatchers.IO) {
                                    apiService.uploadItemImages(cloudItemId, imageParts)
                                }
                                
                                if (uploadResponse.isSuccessful) {
                                    val baseUrl = getBaseUrl()
                                    val rawUrls = uploadResponse.body()?.images ?: emptyList()
                                    // 如果是相对路径，拼接baseUrl
                                    val fullUrls = rawUrls.map { url ->
                                        if (url.startsWith("/")) {
                                            val base = baseUrl.removeSuffix("/")
                                            "$base$url"
                                        } else {
                                            url
                                        }
                                    }
                                    imageUrls.addAll(fullUrls)
                                    Log.d("ItemRepository", "图片上传成功: ${imageUrls.size}张, URLs=$imageUrls")
                                    
                                    // 删除已上传的图片文件
                                    allImageFiles.forEach { 
                                        try {
                                            it.delete()
                                            Log.d("ItemRepository", "已删除图片文件: ${it.name}")
                                        } catch (e: Exception) {
                                            Log.w("ItemRepository", "删除图片文件失败: ${it.name}, ${e.message}")
                                        }
                                    }
                                } else {
                                    val errorBody = uploadResponse.errorBody()?.string()
                                    Log.w("ItemRepository", "图片上传失败: code=${uploadResponse.code()}, error=$errorBody")
                                }
                            } catch (e: Exception) {
                                Log.e("ItemRepository", "图片上传异常: ${e.message}", e)
                            }
                        } else {
                            Log.d("ItemRepository", "未找到图片文件，可能已上传或不存在")
                        }
                    } else {
                        Log.d("ItemRepository", "图片目录不存在: ${imagesDir.absolutePath}")
                    }
                    
                    // 3. 更新本地记录：使用云端ID，标记为已同步，更新图片URL
                    val updatedEntity = item.copy(
                        id = cloudItemId, // 使用云端ID
                        images = imageUrls, // 更新图片URL
                        synced = true // 标记为已同步
                    )
                    
                    withContext(Dispatchers.IO) {
                        // 先删除旧记录，再插入新记录（因为ID改变了）
                        itemDao.deleteItemById(item.id)
                        itemDao.insertItem(updatedEntity)
                    }
                    
                    Log.d("ItemRepository", "商品同步成功: ${item.title}, localId=${item.id} -> cloudId=$cloudItemId")
                } catch (e: Exception) {
                    Log.e("ItemRepository", "商品同步异常: ${item.title}, ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("ItemRepository", "同步商品失败: ${e.message}", e)
        }
    }
}
