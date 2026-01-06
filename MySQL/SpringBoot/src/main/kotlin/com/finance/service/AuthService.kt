package com.finance.service

import com.finance.entity.User
import com.finance.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

/**
 * 认证服务
 * 处理用户注册和登录
 */
@Service
class AuthService(
    private val userRepository: UserRepository
) {
    
    /**
     * 用户注册
     */
    @Transactional
    fun register(
        username: String,
        password: String,
        email: String? = null,
        phone: String? = null,
        studentId: String? = null
    ): User {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw IllegalArgumentException("用户名已存在")
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (email != null && userRepository.existsByEmail(email)) {
            throw IllegalArgumentException("邮箱已被注册")
        }
        
        // 创建新用户
        val user = User(
            username = username,
            password = password, // 注意：实际应用中应该加密密码
            email = email,
            phone = phone,
            studentId = studentId,
            createdAt = LocalDateTime.now()
        )
        
        return userRepository.save(user)
    }
    
    /**
     * 用户登录
     */
    fun login(username: String, password: String): User {
        val user = userRepository.findByUsername(username)
            .orElseThrow { IllegalArgumentException("用户名或密码错误") }
        
        // 验证密码（注意：实际应用中应该使用加密密码比较）
        if (user.password != password) {
            throw IllegalArgumentException("用户名或密码错误")
        }
        
        return user
    }
    
    /**
     * 根据ID获取用户
     */
    fun getUserById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { IllegalArgumentException("用户不存在") }
    }
    
    /**
     * 根据用户名获取用户
     */
    fun getUserByUsername(username: String): User? {
        return userRepository.findByUsername(username).orElse(null)
    }
}


















