package com.finance

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 主包中的测试 Controller
 * 用于验证 Spring Boot 是否正常工作
 */
@RestController
class MainController {
    
    @GetMapping("/test")
    fun test(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "ok",
            "message" to "Main Controller works",
            "timestamp" to System.currentTimeMillis().toString()
        ))
    }
    
    @GetMapping("/api/test/main")
    fun testApi(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "ok",
            "message" to "Main API Controller works",
            "timestamp" to System.currentTimeMillis().toString()
        ))
    }
}

