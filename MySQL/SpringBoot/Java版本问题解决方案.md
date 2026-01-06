# Java 版本问题解决方案

## 问题
- Spring Boot 3.1.0 需要 Java 17 或更高版本
- 当前系统使用 Java 11

## 解决方案

### 方案 1：升级到 Java 17（推荐）

#### 步骤 1：下载并安装 Java 17

**下载地址：**
- Oracle JDK 17: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
- OpenJDK 17: https://adoptium.net/temurin/releases/?version=17
- Amazon Corretto 17: https://aws.amazon.com/corretto/

**推荐使用 Amazon Corretto 17（与你的 Java 11 是同一系列）**

#### 步骤 2：配置环境变量

**Windows:**
1. 下载并安装 Java 17
2. 设置环境变量 `JAVA_HOME` 指向 Java 17 安装目录
   - 例如：`C:\Program Files\Amazon Corretto\jdk17.0.12_7`
3. 将 `%JAVA_HOME%\bin` 添加到 `PATH` 环境变量

**验证：**
```powershell
java -version
# 应该显示 Java 17
```

#### 步骤 3：配置 Gradle 使用 Java 17

**方法 1：使用环境变量（推荐）**
- 设置 `JAVA_HOME` 环境变量指向 Java 17
- Gradle 会自动使用

**方法 2：在 gradle.properties 中指定**
```properties
org.gradle.java.home=C:/Program Files/Amazon Corretto/jdk17.0.12_7
```

#### 步骤 4：重新构建

```powershell
.\gradlew.bat clean build
```

### 方案 2：降级 Spring Boot 到 2.7.x（兼容 Java 11）

如果不想升级 Java，可以降级 Spring Boot。

#### 修改 build.gradle.kts

```kotlin
plugins {
    id("org.springframework.boot") version "2.7.18"  // 改为 2.7.x
    id("io.spring.dependency-management") version "1.0.15.RELEASE"
    kotlin("jvm") version "1.8.22"
    kotlin("plugin.spring") version "1.8.22"
    kotlin("plugin.jpa") version "1.8.22"
}

java {
    sourceCompatibility = JavaVersion.VERSION_11  // 改为 11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs = listOf("-Xjsr305=warn")
        jvmTarget = "11"  // 改为 11
    }
}
```

**注意：** Spring Boot 2.7.x 使用 `jakarta.persistence` 而不是 `javax.persistence`，但你的代码使用的是 `jakarta`，可能需要调整。

## 推荐方案

**强烈推荐方案 1（升级到 Java 17）**，因为：
1. Spring Boot 3.x 是当前主流版本
2. Java 17 是 LTS（长期支持）版本
3. 性能更好，功能更强大
4. 未来兼容性更好

## 快速检查

**检查当前 Java 版本：**
```powershell
java -version
```

**检查已安装的 Java 版本（Windows）：**
```powershell
# 查看所有已安装的 Java
dir "C:\Program Files\Java"
dir "C:\Program Files\Amazon Corretto"
```

**如果已安装 Java 17，只需配置环境变量即可！**

