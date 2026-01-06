package com.finance

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 最简测试 - 禁用数据库自动配置
 * 
 * 使用方法：
 * 1. 临时重命名 FavoriteApplication.kt 为 FavoriteApplication.kt.backup
 * 2. 将这个文件重命名为 FavoriteApplication.kt
 * 3. 重新编译并启动
 * 4. 测试 http://localhost:8080/test
 */
@SpringBootApplication(
    exclude = [
        DataSourceAutoConfiguration::class,
        HibernateJpaAutoConfiguration::class
    ]
)
@ComponentScan(basePackages = ["com.finance"])
class FavoriteApplication

@RestController
class TestController {
    @GetMapping("/test")
    fun test(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "ok",
            "message" to "Test Controller works without database",
            "timestamp" to System.currentTimeMillis().toString()
        ))
    }
}

fun main(args: Array<String>) {
    println("=== Spring Boot 应用启动（禁用数据库）===")
    println("主类包路径: ${FavoriteApplication::class.java.`package`.name}")
    runApplication<FavoriteApplication>(*args)
}

