# 不影响 Android 开发的 Java 17 配置方案

## 当前情况
- ✅ 系统已安装：Java 11（Amazon Corretto）
- ❌ 系统未安装：Java 17
- ✅ Android 项目：使用 Java 11（兼容）

## 重要说明

### Android Studio 不会受影响的原因：

1. **Android Studio 使用内置 JDK**
   - Android Studio 自带 JDK（通常是 jbr-17 或 jbr-11）
   - 不依赖系统的 JAVA_HOME
   - 可以在 Android Studio 设置中单独配置

2. **Android 项目配置独立**
   - Android 项目的 `gradle.properties` 可以指定使用的 Java 版本
   - 不会受系统环境变量影响

## 推荐方案

### 方案 1：只安装 Java 17，使用项目级别配置（最安全）⭐

**优点：**
- ✅ 不影响 Android 项目
- ✅ 不影响系统环境变量
- ✅ 两个项目可以同时使用不同的 Java 版本

**步骤：**

1. **下载并安装 Java 17**
   - Amazon Corretto 17: https://aws.amazon.com/corretto/
   - 安装到：`C:\Program Files\Amazon Corretto\jdk17.x.x`

2. **在 Spring Boot 项目的 `gradle.properties` 中配置**（已完成）
   ```properties
   # 只在 Spring Boot 项目中使用 Java 17
   org.gradle.java.home=C:/Program Files/Amazon Corretto/jdk17.0.12_7
   ```
   **注意：** 安装后需要修改为实际的路径

3. **Android 项目保持不变**
   - Android Studio 会继续使用内置 JDK
   - 或者使用系统的 Java 11（如果配置了）

4. **验证：**
   ```powershell
   # 测试 Spring Boot 项目
   cd "MySQL收藏功能实现/SpringBoot实现"
   .\gradlew.bat -version
   # 应该显示 Java 17
   
   # 测试 Android 项目（在 Android Studio 中）
   # Build → Make Project
   # 应该正常构建
   ```

### 方案 2：降级 Spring Boot 到 2.7.x（兼容 Java 11）⭐

**优点：**
- ✅ 不需要安装 Java 17
- ✅ 完全不影响 Android 项目
- ✅ 使用现有的 Java 11

**缺点：**
- ⚠️ Spring Boot 2.7.x 是旧版本
- ⚠️ 可能需要调整代码（使用 `javax` 而不是 `jakarta`）

**步骤：**

1. **使用兼容 Java 11 的配置**
   ```powershell
   cd "MySQL收藏功能实现/SpringBoot实现"
   # 备份原文件
   Copy-Item build.gradle.kts build.gradle.kts.backup
   # 使用兼容版本
   Copy-Item build.gradle.kts.java11 build.gradle.kts -Force
   ```

2. **可能需要调整代码**
   - Spring Boot 2.7.x 使用 `javax.persistence`
   - 你的代码使用 `jakarta.persistence`
   - 需要修改实体类

## 验证 Android 项目不受影响

### 在 Android Studio 中：

1. **打开 Android 项目**
2. **检查 JDK 设置：**
   - File → Project Structure → SDK Location
   - 查看 "JDK location"，应该是 Android Studio 内置的

3. **测试构建：**
   - Build → Make Project
   - 应该正常构建，没有错误

4. **如果出现问题：**
   - File → Settings → Build, Execution, Deployment → Build Tools → Gradle
   - 在 "Gradle JDK" 中选择 Android Studio 内置的 JDK（如 "jbr-17"）

## 我的推荐

**推荐方案 1**（安装 Java 17 + 项目级别配置），因为：
- ✅ 不影响 Android 项目
- ✅ Spring Boot 3.x 是主流版本
- ✅ 未来兼容性更好
- ✅ 配置简单，只需在 Spring Boot 项目的 `gradle.properties` 中指定

**如果不想安装 Java 17**，可以使用方案 2（降级 Spring Boot），但需要调整代码。

## 快速操作

### 如果选择方案 1：

1. 下载 Java 17：https://aws.amazon.com/corretto/
2. 安装后，修改 `MySQL收藏功能实现/SpringBoot实现/gradle.properties`：
   ```properties
   org.gradle.java.home=C:/Program Files/Amazon Corretto/jdk17.x.x
   ```
   （替换为实际安装路径）

3. 测试：
   ```powershell
   cd "MySQL收藏功能实现/SpringBoot实现"
   .\gradlew.bat clean build
   ```

### 如果选择方案 2：

```powershell
cd "MySQL收藏功能实现/SpringBoot实现"
Copy-Item build.gradle.kts build.gradle.kts.backup
Copy-Item build.gradle.kts.java11 build.gradle.kts -Force
.\gradlew.bat clean build
```

## 总结

✅ **Android 项目不会受影响**，因为：
- Android Studio 使用内置 JDK
- 可以在项目级别配置不同的 Java 版本
- 系统环境变量可以保持不变

✅ **最安全的做法**：在 Spring Boot 项目的 `gradle.properties` 中指定 Java 17

