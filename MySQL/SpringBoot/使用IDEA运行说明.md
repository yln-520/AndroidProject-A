# 使用 IntelliJ IDEA 运行 Spring Boot 项目

## 方法 1：使用 IDEA（推荐，最简单）

### 步骤：

1. **打开项目**
   - 打开 IntelliJ IDEA
   - File → Open
   - 选择 `MySQL收藏功能实现/SpringBoot实现` 目录

2. **等待 IDEA 索引和下载依赖**
   - IDEA 会自动识别这是一个 Spring Boot 项目
   - 会自动下载 Gradle 和依赖

3. **运行项目**
   - 找到 `FavoriteApplication.kt` 文件
   - 右键点击文件
   - 选择 "Run 'FavoriteApplicationKt'"
   - 或者点击文件左侧的绿色运行按钮

4. **查看日志**
   - 在 IDEA 底部的 "Run" 窗口查看启动日志
   - 查找 "Started FavoriteApplication" 表示启动成功
   - 查找 "Mapped" 关键字查看 Controller 是否注册

## 方法 2：使用命令行（需要先初始化 Gradle Wrapper）

### 步骤 1：初始化 Gradle Wrapper

**如果已安装 Gradle：**
```powershell
cd "MySQL收藏功能实现/SpringBoot实现"
gradle wrapper --gradle-version 8.0
```

**或者运行批处理脚本：**
```powershell
.\初始化GradleWrapper.bat
```

### 步骤 2：构建和运行

**Windows PowerShell：**
```powershell
# 构建
.\gradlew.bat clean build

# 运行
.\gradlew.bat bootRun
```

**或者直接运行：**
```powershell
.\运行项目.bat
```

## 方法 3：使用系统 Gradle（如果已安装）

```powershell
cd "MySQL收藏功能实现/SpringBoot实现"

# 构建
gradle clean build

# 运行
gradle bootRun
```

## 检查项目是否正常运行

启动成功后，应该看到：
```
Started FavoriteApplication in X.XXX seconds
Tomcat started on port(s): 8080 (http)
```

然后可以测试：
- 浏览器访问：`http://localhost:8080/api/test/simple`
- 或使用 Android 应用的 API 测试界面

## 常见问题

### 问题 1：找不到 Gradle
**解决：** 使用 IDEA 打开项目（IDEA 自带 Gradle）

### 问题 2：依赖下载失败
**解决：** 
- 检查网络连接
- 配置 Maven 镜像（在 `build.gradle.kts` 的 `repositories` 中添加阿里云镜像）

### 问题 3：端口被占用
**解决：**
- 修改 `application.yml` 中的 `server.port`
- 或关闭占用 8080 端口的程序

### 问题 4：数据库连接失败
**解决：**
- 检查 `application.yml` 中的数据库配置
- 确认数据库可以访问
- 或使用临时修复方案（简化 FavoriteService）

