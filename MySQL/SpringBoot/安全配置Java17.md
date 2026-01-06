# 安全配置 Java 17 - 不影响 Android 开发

## 重要说明

✅ **Android Studio 通常使用内置 JDK，不依赖系统的 JAVA_HOME**
✅ **可以通过项目级别的配置，只让 Spring Boot 项目使用 Java 17**

## 推荐方案：项目级别配置（最安全）

### 方法 1：在 Spring Boot 项目的 gradle.properties 中指定（推荐）

**优点：**
- 只影响 Spring Boot 项目
- 不影响 Android 项目
- 不影响系统环境变量

**操作：**

1. 安装 Java 17（如果还没有）
   - 下载：https://aws.amazon.com/corretto/
   - 安装到：`C:\Program Files\Amazon Corretto\jdk17.x.x`

2. 在 Spring Boot 项目的 `gradle.properties` 中指定：

```properties
# 只在 Spring Boot 项目中使用 Java 17
org.gradle.java.home=C:/Program Files/Amazon Corretto/jdk17.0.12_7
```

**注意：** 路径中的反斜杠要改为正斜杠，或者使用双反斜杠。

3. 验证：
```powershell
cd "MySQL收藏功能实现/SpringBoot实现"
.\gradlew.bat -version
# 应该显示使用 Java 17
```

### 方法 2：使用 Gradle Toolchains（更灵活）

在 `build.gradle.kts` 中配置：

```kotlin
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}
```

这样 Gradle 会自动下载并使用 Java 17（如果已安装）。

## 验证不影响 Android 项目

### 测试 Android 项目

1. 在 Android Studio 中打开 Android 项目
2. 尝试构建：`Build → Make Project`
3. 确认没有错误

### 检查 Android 项目使用的 Java 版本

在 Android Studio 中：
- File → Project Structure → SDK Location
- 查看 "JDK location"，通常是 Android Studio 内置的 JDK

## 如果必须修改系统环境变量

如果项目级别配置不起作用，可以修改系统环境变量，但要注意：

### 安全的方法：

1. **不要删除 Java 11**
   - 保留 Java 11 的安装
   - 只添加 Java 17 到 PATH

2. **设置 JAVA_HOME 为 Java 17**
   ```powershell
   # 设置 JAVA_HOME（临时，仅当前会话）
   $env:JAVA_HOME = "C:\Program Files\Amazon Corretto\jdk17.0.12_7"
   ```

3. **Android Studio 设置**
   - File → Settings → Build, Execution, Deployment → Build Tools → Gradle
   - 在 "Gradle JDK" 中选择 Android Studio 内置的 JDK
   - 这样 Android 项目会使用 Android Studio 的 JDK，而不是系统的

## 最佳实践

### 推荐配置：

1. **Spring Boot 项目**：使用项目级别的 `gradle.properties` 指定 Java 17
2. **Android 项目**：使用 Android Studio 内置的 JDK（在 Android Studio 设置中配置）
3. **系统环境变量**：保持原样，或设置为 Java 11（Android 项目兼容）

### 配置步骤：

1. **Spring Boot 项目配置**（已完成）：
   ```properties
   # MySQL收藏功能实现/SpringBoot实现/gradle.properties
   org.gradle.java.home=C:/Program Files/Amazon Corretto/jdk17.0.12_7
   ```

2. **Android Studio 配置**：
   - File → Settings → Build, Execution, Deployment → Build Tools → Gradle
   - Gradle JDK: 选择 "jbr-17" 或 Android Studio 内置的 JDK
   - 这样 Android 项目使用 Android Studio 的 JDK

## 总结

✅ **最安全的方法**：在 Spring Boot 项目的 `gradle.properties` 中指定 Java 17
✅ **Android 项目不受影响**：Android Studio 使用内置 JDK
✅ **系统环境变量**：可以保持不变

## 快速检查

**检查 Spring Boot 项目使用的 Java：**
```powershell
cd "MySQL收藏功能实现/SpringBoot实现"
.\gradlew.bat -version
```

**检查 Android 项目使用的 Java：**
- 在 Android Studio 中查看：File → Project Structure → SDK Location

