package com.finance.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * 商品实体（Kotlin）
 * 对应MySQL的goods表
 * 用于获取物品名和价格
 */
@Entity
@Table(name = "goods")
data class Goods(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int = 0,  // 自增ID
    
    @Column(name = "goods_name", length = 100, nullable = false)
    var goodsName: String = "",  // 物品名
    
    @Column(name = "price", precision = 10, scale = 2, nullable = false)
    var price: BigDecimal = java.math.BigDecimal.ZERO,  // 金额（保留2位小数）
    
    @Column(name = "user_id", length = 100)
    var userId: String? = null,  // 发布者用户ID
    
    @Column(name = "create_time")
    var createTime: LocalDateTime? = null  // 创建时间
) {
    // 无参构造函数（JPA要求）
    constructor() : this(0, "", java.math.BigDecimal.ZERO, null, null)
}

