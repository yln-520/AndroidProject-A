package com.finance

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

/**
 * Spring Boot应用主类（Kotlin）
 */
@SpringBootApplication
@ComponentScan(basePackages = ["com.finance"])
class FavoriteApplication
 
fun main(args: Array<String>) {
    println("=== Spring Boot 应用启动 ===")
    println("主类包路径: ${FavoriteApplication::class.java.`package`.name}")
    runApplication<FavoriteApplication>(*args)
}



