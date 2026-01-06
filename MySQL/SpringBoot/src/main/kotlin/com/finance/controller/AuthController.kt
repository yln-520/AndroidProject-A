package com.finance.controller

import com.finance.service.AuthService
import com.finance.util.JwtUtil
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime
import java.util.*

/**
 * 认证控制器
 * 处理用户注册和登录
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["*"])
class AuthController(
    private val authService: AuthService
) {
    
    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<Map<String, Any>> {
        return try {
            val user = authService.register(
                username = request.username,
                password = request.password,
                email = request.email,
                phone = request.phone,
                studentId = request.studentId
            )
            
            // 生成Token（简化版，实际应该使用JWT）
            val token = generateToken(user.id!!, user.username)
            
            val userMap = mutableMapOf<String, Any>()
            userMap["id"] = "user_${user.id}"
            userMap["username"] = user.username
            userMap["email"] = user.email ?: ""
            userMap["phone"] = user.phone ?: ""
            userMap["studentId"] = user.studentId ?: ""
            userMap["avatar"] = user.avatar ?: ""
            
            val response = mapOf<String, Any>(
                "success" to true,
                "message" to "注册成功",
                "token" to token,
                "refreshToken" to "",
                "user" to userMap
            )
            
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            val errorMessage = e.message ?: "注册失败"
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf<String, Any>(
                "success" to false,
                "message" to errorMessage
            ))
        } catch (e: Exception) {
            e.printStackTrace()
            val errorMessage = e.message ?: "未知错误"
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(mapOf<String, Any>(
                "success" to false,
                "message" to "服务器错误: $errorMessage"
            ))
        }
    }
    
    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<Map<String, Any>> {
        return try {
            val user = authService.login(
                username = request.username,
                password = request.password
            )
            
            // 生成Token（简化版，实际应该使用JWT）
            val token = generateToken(user.id!!, user.username)
            
            val userMap = mutableMapOf<String, Any>()
            userMap["id"] = "user_${user.id}"
            userMap["username"] = user.username
            userMap["email"] = user.email ?: ""
            userMap["phone"] = user.phone ?: ""
            userMap["studentId"] = user.studentId ?: ""
            userMap["avatar"] = user.avatar ?: ""
            
            val response = mapOf<String, Any>(
                "success" to true,
                "message" to "登录成功",
                "token" to token,
                "refreshToken" to "",
                "user" to userMap
            )
            
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            val errorMessage = e.message ?: "登录失败"
            ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf<String, Any>(
                "success" to false,
                "message" to errorMessage
            ))
        } catch (e: Exception) {
            e.printStackTrace()
            val errorMessage = e.message ?: "未知错误"
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(mapOf<String, Any>(
                "success" to false,
                "message" to "服务器错误: $errorMessage"
            ))
        }
    }
    
    /**
     * 生成Token（简化版）
     * 实际应用中应该使用JWT库生成真正的JWT Token
     * 
     * Token格式: "token_{userId}_{timestamp}"
     * 例如: "token_1_1234567890" 表示用户ID为1
     */
    private fun generateToken(userId: Long, username: String): String {
        // 简化版Token生成，实际应该使用JWT
        // 格式: token_{userId}_{timestamp}
        val token = "token_${userId}_${System.currentTimeMillis()}"
        println("AuthController生成token: userId=$userId, token=$token")
        return token
    }
    
    /**
     * 注册请求DTO
     */
    data class RegisterRequest(
        val username: String,
        val password: String,
        val email: String? = null,
        val phone: String? = null,
        val studentId: String? = null
    )
    
    /**
     * 登录请求DTO
     */
    data class LoginRequest(
        val username: String,
        val password: String
    )
}

