import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.springframework.boot") version "3.1.0"
    id("io.spring.dependency-management") version "1.1.0"
    // Kotlin核心插件（必须保留）
    kotlin("jvm") version "1.8.22"
    kotlin("plugin.spring") version "1.8.22"
    kotlin("plugin.jpa") version "1.8.22"
    application
}

group = "com.finance"
version = "1.0.0"

// 明确指定JDK 17
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring Boot核心依赖
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Kotlin核心依赖（匹配1.8.22版本）
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    // MySQL驱动（由Spring Boot管理版本，避免冲突）
    implementation("com.mysql:mysql-connector-j")

    // 测试依赖
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        // 移除严格检查，减少新手报错
        freeCompilerArgs = listOf("-Xjsr305=warn")
        jvmTarget = "17" // 与JDK 17保持一致
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// 配置 Spring Boot 主类
// 注意：Kotlin 顶层函数编译后类名为 文件名Kt
springBoot {
    mainClass.set("com.finance.FavoriteApplicationKt")
}

// 配置 application 插件的主类（用于 bootRun）
application {
    mainClass.set("com.finance.FavoriteApplicationKt")
}

// 确保 bootJar 任务正确设置主类
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    manifest {
        attributes(
            "Main-Class" to "org.springframework.boot.loader.JarLauncher",
            "Start-Class" to "com.finance.FavoriteApplicationKt"
        )
    }
}