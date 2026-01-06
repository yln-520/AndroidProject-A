package com.finance.entity

import jakarta.persistence.*
import java.math.BigDecimal

/**
 * 收藏实体（Kotlin）
 * 对应MySQL的favorites表
 */
@Entity
@Table(name = "favorites", indexes = [
    Index(name = "idx_user_id", columnList = "user_id"),
    Index(name = "idx_item_id", columnList = "item_id"),
    Index(name = "uk_user_item", columnList = "user_id,item_id", unique = true)
])
data class Favorite(
    @Id
    @Column(name = "id", length = 64)
    val id: String,
    
    @Column(name = "user_id", length = 64, nullable = false)
    val userId: String,
    
    @Column(name = "item_id", length = 64, nullable = false)
    val itemId: String,
    
    @Column(name = "item_name", length = 255, nullable = false)
    val itemName: String,
    
    @Column(name = "item_price", precision = 10, scale = 2, nullable = false)
    val itemPrice: BigDecimal,  // 价格不能为null（适配goods表结构）
    
    @Column(name = "created_at", nullable = false)
    val createdAt: Long,
    
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Long
)

