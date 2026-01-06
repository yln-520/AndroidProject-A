package com.finance.entity

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * 商品图片实体（Kotlin）
 * 对应MySQL的goods_images表
 * 用于存储商品的图片信息
 */
@Entity
@Table(name = "goods_images")
data class GoodsImage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int = 0,  // 自增ID
    
    @Column(name = "goods_id", nullable = false)
    var goodsId: Int = 0,  // 商品ID，关联goods表的id
    
    @Column(name = "image_url", length = 500, nullable = false)
    var imageUrl: String = "",  // 图片URL
    
    @Column(name = "image_order", nullable = false)
    var imageOrder: Int = 0,  // 图片排序（用于多图排序）
    
    @Column(name = "create_time")
    var createTime: LocalDateTime? = null,  // 创建时间
    
    @Column(name = "update_time")
    var updateTime: LocalDateTime? = null  // 更新时间
    
) {
    // 无参构造函数（JPA要求）
    constructor() : this(0, 0, "", 0, null, null)
}

