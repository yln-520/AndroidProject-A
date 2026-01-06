# Android端适配MySQL收藏功能说明

## 概述
由于云端只同步物品名和价格，Android端的API响应格式需要适配。

---

## 需要修改的文件

### 1. ApiService.kt
需要修改 `getFavorites` 接口的响应类型。

### 2. ApiModels.kt
需要添加新的响应模型类。

---

## 修改步骤

### 步骤1: 更新ApiModels.kt

在 `app/src/main/java/com/fenghaohao/a202305100107/finance/data/model/ApiModels.kt` 中添加：

```kotlin
// 收藏商品项响应（只包含物品名和价格）
data class FavoriteItemResponse(
    val id: String,        // 商品ID
    val name: String,      // 物品名
    val price: Double?     // 价格，null表示失物招领
)

// 收藏列表响应
data class FavoriteListResponse(
    val items: List<FavoriteItemResponse>,
    val total: Int,
    val page: Int,
    val limit: Int
)
```

### 步骤2: 更新ApiService.kt

修改 `getFavorites` 接口：

```kotlin
@GET("api/favorites")
suspend fun getFavorites(
    @Query("page") page: Int = 1,
    @Query("limit") limit: Int = 20
): Response<FavoriteListResponse>  // 改为新的响应类型
```

### 步骤3: 更新FavoriteRepository.kt

修改 `syncFromCloud` 方法，适配新的响应格式：

```kotlin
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
                    val favorites = response.body()?.items ?: emptyList()
                    
                    if (favorites.isEmpty()) {
                        hasMore = false
                    } else {
                        // 将云端收藏保存到本地（标记为已同步）
                        favorites.forEach { item ->
                            val favoriteId = "${userId}_${item.id}_${System.currentTimeMillis()}"
                            val favoriteEntity = FavoriteEntity(
                                id = favoriteId,
                                userId = userId,
                                itemId = item.id,
                                addTime = System.currentTimeMillis(),
                                synced = true
                            )
                            favoriteDao.insertFavorite(favoriteEntity)
                        }
                        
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
```

---

## 注意事项

1. **物品名和价格**: 云端只存储物品名和价格，其他信息（如描述、图片等）需要从商品详情接口获取。

2. **数据同步**: Android端仍然使用完整的 `FavoriteEntity`，但云端同步时只同步物品名和价格。

3. **兼容性**: 现有的收藏功能代码不需要大改，只需要适配API响应格式。

---

## 测试建议

1. 测试添加收藏，验证物品名和价格是否正确同步
2. 测试获取收藏列表，验证响应格式是否正确
3. 测试离线收藏，验证本地存储正常
4. 测试同步功能，验证数据能正确同步到MySQL



