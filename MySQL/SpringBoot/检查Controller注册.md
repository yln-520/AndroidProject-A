# 检查 Controller 是否被注册

## 问题现象
- Ping 和健康检查测试显示 null（可能连接成功但响应为空）
- 收藏相关端点全部返回 404（Controller 未注册）

## 诊断步骤

### 1. 检查 Spring Boot 启动日志

启动应用后，查找以下关键信息：

```
Mapped "{[/api/favorites],methods=[GET]}" 
Mapped "{[/api/favorites/{itemId}],methods=[POST]}"
Mapped "{[/api/favorites/{itemId}],methods=[DELETE]}"
Mapped "{[/api/favorites/check/{itemId}],methods=[GET]}"
Mapped "{[/api/favorites/health],methods=[GET]}"
```

**如果没有看到这些映射，说明 Controller 没有被注册！**

### 2. 检查编译错误

运行：
```bash
./gradlew clean build
```

查看是否有编译错误，特别是：
- `FavoriteController` 编译失败
- `FavoriteService` 依赖注入失败
- `FavoriteRepository` 或 `GoodsRepository` 找不到

### 3. 检查依赖注入

如果 `FavoriteService` 的依赖（`FavoriteRepository` 或 `GoodsRepository`）无法注入，Controller 可能无法创建。

**检查方法：**
查看启动日志中是否有：
```
Error creating bean with name 'favoriteController'
```

### 4. 检查包路径

确认所有类都在正确的包下：
- `FavoriteApplication`: `com.finance`
- `FavoriteController`: `com.finance.controller`
- `FavoriteService`: `com.finance.service`
- `FavoriteRepository`: `com.finance.repository`
- `GoodsRepository`: `com.finance.repository`

### 5. 临时解决方案：创建最简单的 Controller

如果以上都正常，创建一个最简单的 Controller 来测试：

```kotlin
@RestController
@RequestMapping("/api/test")
class SimpleTestController {
    @GetMapping("/simple")
    fun simple(): Map<String, String> {
        return mapOf("status" to "ok", "message" to "Simple Controller works")
    }
}
```

如果这个可以访问，说明 Spring Boot 正常，问题在 `FavoriteController`。

### 6. 检查数据库连接

如果数据库连接失败，可能导致 Repository 无法创建，进而导致 Service 和 Controller 无法创建。

**检查方法：**
查看启动日志中是否有：
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
```

如果看到连接失败的错误，需要：
1. 检查 `application.yml` 中的数据库配置
2. 确认数据库可以访问
3. 或者临时禁用数据库相关功能进行测试

## 快速修复建议

### 方案 1：检查并修复依赖注入

如果 `FavoriteService` 需要 `GoodsRepository`，但 `GoodsRepository` 找不到或无法注入，会导致整个 Controller 无法创建。

**检查 `ItemRepository.kt`：**
```kotlin
@Repository
interface GoodsRepository : JpaRepository<Goods, Int>
```

确认 `Goods` 实体类存在且正确。

### 方案 2：临时禁用数据库依赖

修改 `FavoriteService`，使其不依赖数据库：

```kotlin
@Service
class FavoriteService {
    fun addFavorite(userId: String, itemId: String) {
        // 临时实现，不访问数据库
        println("addFavorite: userId=$userId, itemId=$itemId")
    }
    
    fun removeFavorite(userId: String, itemId: String) {
        println("removeFavorite: userId=$userId, itemId=$itemId")
    }
    
    fun isFavorite(userId: String, itemId: String): Boolean {
        return false
    }
    
    fun getFavorites(userId: String, page: Int, limit: Int): List<FavoriteItemResponse> {
        return emptyList()
    }
    
    fun getFavoriteCount(userId: String): Int {
        return 0
    }
}
```

这样可以先验证 Controller 是否被注册。

### 方案 3：检查 JPA 配置

如果使用 JPA，确保：
1. `@Entity` 注解正确
2. `@Repository` 接口正确
3. `application.yml` 中 JPA 配置正确

## 需要提供的信息

如果问题仍然存在，请提供：
1. **完整的启动日志**（从启动到完全启动的所有输出）
2. **编译日志**（`./gradlew build` 的输出）
3. **测试 `/api/test/simple` 的结果**（如果创建了 SimpleTestController）

