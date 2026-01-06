package com.finance.entity

import jakarta.persistence.*

/**
 * 用户实体类
 */
@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    
    @Column(unique = true, nullable = false, length = 50)
    var username: String = "",
    
    @Column(nullable = false)
    var password: String = "",
    
    @Column(length = 100)
    var email: String? = null,
    
    @Column(length = 20)
    var phone: String? = null,
    
    @Column(length = 20)
    var studentId: String? = null,
    
    @Column(length = 500)
    var avatar: String? = null,
    
    @Column(name = "created_at", nullable = false)
    var createdAt: java.time.LocalDateTime = java.time.LocalDateTime.now(),
    
    @Column(name = "updated_at")
    var updatedAt: java.time.LocalDateTime? = null
)


















