# 最终解决方案 - 使用 IntelliJ IDEA

## 当前问题
JAR 文件找不到主类，可能是 Kotlin 编译后的类名问题。

## 最简单可靠的解决方案：使用 IDEA

### 步骤：

1. **打开 IntelliJ IDEA**

2. **打开项目**
   - File → Open
   - 选择 `MySQL收藏功能实现/SpringBoot实现` 目录

3. **等待 IDEA 索引和下载依赖**
   - IDEA 会自动识别 Spring Boot 项目
   - 会自动下载依赖

4. **运行应用**
   - 找到 `FavoriteApplication.kt` 文件
   - 右键点击文件
   - 选择 "Run 'FavoriteApplicationKt'"
   - 或者点击文件左侧的绿色运行按钮 ▶

5. **查看启动日志**
   - 在 IDEA 底部的 "Run" 窗口查看
   - 查找 "Started FavoriteApplication" 表示启动成功
   - 查找 "Mapped" 关键字查看 Controller 是否注册

## 为什么 IDEA 可以工作？

- IDEA 会自动检测 Kotlin 的主类
- IDEA 会自动配置类路径
- IDEA 会自动处理 Spring Boot 启动

## 如果 IDEA 也无法运行

检查：
1. 是否有编译错误
2. 数据库连接是否失败
3. 查看 IDEA 的错误信息

## 启动成功后

测试端点：
```powershell
curl http://localhost:8080/test
curl http://localhost:8080/api/test/simple
curl http://localhost:8080/api/favorites/health
```

