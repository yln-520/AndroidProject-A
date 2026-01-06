# 收藏功能云端API需求说明

## 概述
收藏功能需要以下云端API接口支持，用于实现本地SQLite与云端数据的双向同步。

---

## 必需的API接口

### 1. 添加收藏
**接口**: `POST /api/favorites/{itemId}`

**请求头**:
```
Authorization: Bearer {token}
Content-Type: application/json
```

**路径参数**:
- `itemId` (String): 商品ID

**响应**:
```json
{
  "success": true,
  "message": "收藏成功"
}
```

**状态码**:
- `200`: 成功
- `401`: 未授权
- `404`: 商品不存在
- `409`: 已收藏（可选，也可以返回200）

---

### 2. 取消收藏
**接口**: `DELETE /api/favorites/{itemId}`

**请求头**:
```
Authorization: Bearer {token}
```

**路径参数**:
- `itemId` (String): 商品ID

**响应**:
```json
{
  "success": true,
  "message": "取消收藏成功"
}
```

**状态码**:
- `200`: 成功
- `401`: 未授权
- `404`: 收藏不存在（可选，也可以返回200）

---

### 3. 检查收藏状态
**接口**: `GET /api/favorites/check/{itemId}`

**请求头**:
```
Authorization: Bearer {token}
```

**路径参数**:
- `itemId` (String): 商品ID

**响应**:
```json
{
  "isFavorite": true
}
```

**状态码**:
- `200`: 成功
- `401`: 未授权

---

### 4. 获取收藏列表
**接口**: `GET /api/favorites`

**请求头**:
```
Authorization: Bearer {token}
```

**查询参数**:
- `page` (Int, 可选): 页码，默认1
- `limit` (Int, 可选): 每页数量，默认20

**响应**:
```json
{
  "items": [
    {
      "id": "item_id_1",
      "title": "商品标题",
      "description": "商品描述",
      "price": 100.0,
      "type": "PRODUCT",
      "images": ["url1", "url2"],
      "publisher": {
        "id": "user_id",
        "username": "用户名"
      },
      "publishTime": 1234567890,
      "contact": "联系方式",
      "location": "位置",
      "viewCount": 100,
      "favoriteCount": 50,
      "isFavorite": true
    }
  ],
  "total": 100,
  "page": 1,
  "limit": 20
}
```

**状态码**:
- `200`: 成功
- `401`: 未授权

---

## 云端服务推荐

### 1. **Firebase (Google) - 推荐⭐⭐⭐⭐⭐**
**优点**:
- 免费额度充足（Spark计划免费）
- 实时数据库，自动同步
- 认证系统完善
- 文档详细，易于集成
- 支持离线数据同步

**适用场景**: 中小型项目，快速开发

**API示例**:
```kotlin
// 使用Firebase Realtime Database
val favoritesRef = FirebaseDatabase.getInstance()
    .getReference("users/$userId/favorites")
favoritesRef.child(itemId).setValue(true)
```

**文档**: https://firebase.google.com/docs/android/setup

---

### 2. **Supabase - 推荐⭐⭐⭐⭐⭐**
**优点**:
- 开源，PostgreSQL数据库
- 免费额度：500MB数据库，2GB带宽
- RESTful API自动生成
- 实时订阅功能
- 类似Firebase但更灵活

**适用场景**: 需要关系型数据库的项目

**API示例**:
```sql
-- 收藏表结构
CREATE TABLE favorites (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES users(id),
  item_id UUID REFERENCES items(id),
  created_at TIMESTAMP DEFAULT NOW(),
  UNIQUE(user_id, item_id)
);
```

**文档**: https://supabase.com/docs

---

### 3. **LeanCloud - 推荐⭐⭐⭐⭐**
**优点**:
- 国内服务，速度快
- 免费额度：3GB存储，30万次API调用/天
- 支持实时数据同步
- 中文文档完善

**适用场景**: 国内项目，需要快速响应

**文档**: https://leancloud.cn/docs/

---

### 4. **自建后端 (Node.js/Spring Boot)**
**优点**:
- 完全控制
- 可定制化
- 数据安全可控

**缺点**:
- 需要服务器和维护成本
- 开发时间较长

**推荐框架**:
- **Node.js**: Express + MongoDB/PostgreSQL
- **Spring Boot**: Spring Boot + MySQL/PostgreSQL

---

## 实现建议

### 方案1: 使用现有后端（推荐）
如果你的项目已经有后端服务器，只需要实现上述4个API接口即可。

**后端实现示例（Spring Boot）**:
```java
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @PostMapping("/{itemId}")
    public ResponseEntity<?> addFavorite(@PathVariable String itemId) {
        // 获取当前用户ID（从token中）
        String userId = getCurrentUserId();
        // 添加到数据库
        favoriteService.addFavorite(userId, itemId);
        return ResponseEntity.ok(new BaseResponse(true, "收藏成功"));
    }
    
    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> removeFavorite(@PathVariable String itemId) {
        String userId = getCurrentUserId();
        favoriteService.removeFavorite(userId, itemId);
        return ResponseEntity.ok(new BaseResponse(true, "取消收藏成功"));
    }
    
    @GetMapping("/check/{itemId}")
    public ResponseEntity<FavoriteCheckResponse> checkFavorite(@PathVariable String itemId) {
        String userId = getCurrentUserId();
        boolean isFavorite = favoriteService.isFavorite(userId, itemId);
        return ResponseEntity.ok(new FavoriteCheckResponse(isFavorite));
    }
    
    @GetMapping
    public ResponseEntity<ApiItemsResponse> getFavorites(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        String userId = getCurrentUserId();
        List<Item> items = favoriteService.getFavorites(userId, page, limit);
        return ResponseEntity.ok(new ApiItemsResponse(items, total, page, limit));
    }
}
```

---

### 方案2: 使用Firebase（快速开发）
如果还没有后端，可以使用Firebase快速搭建。

**步骤**:
1. 在Firebase控制台创建项目
2. 启用Realtime Database或Firestore
3. 配置安全规则
4. 在Android项目中集成Firebase SDK

**数据库结构**:
```
users/
  {userId}/
    favorites/
      {itemId}: true
```

---

## 数据同步策略

### 本地优先策略（已实现）
1. **添加收藏**: 先保存到本地SQLite，标记为未同步，后台异步同步到云端
2. **删除收藏**: 先从本地删除，如果已同步则尝试从云端删除
3. **查询收藏**: 优先从本地查询（快速响应），后台同步云端状态
4. **后台同步**: 定期同步未同步的数据到云端

### 同步时机
- 用户操作时立即尝试同步
- 应用启动时同步一次
- 定期后台同步（使用WorkManager）
- 网络恢复时自动同步

---

## 测试建议

1. **离线测试**: 关闭网络，验证本地收藏功能正常
2. **同步测试**: 开启网络，验证数据能正确同步到云端
3. **冲突测试**: 多设备同时操作，验证数据一致性
4. **性能测试**: 大量收藏数据时的查询和同步性能

---

## 注意事项

1. **数据一致性**: 确保本地和云端数据最终一致
2. **错误处理**: 网络失败时不影响本地操作
3. **用户体验**: 本地操作立即响应，云端同步在后台进行
4. **安全性**: 所有API都需要用户认证（Token验证）


























