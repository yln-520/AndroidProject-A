package com.finance.repository

import com.finance.entity.Goods
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

/**
 * 商品Repository（Kotlin）
 * 对应goods表，用于查询商品信息（获取物品名和价格）
 */
@Repository
interface GoodsRepository : JpaRepository<Goods, Int> {
    
    /**
     * 根据用户ID查询商品列表
     */
    fun findByUserId(userId: String): List<Goods>
    
    /**
     * 根据ID查询商品（Spring Data JPA自动实现）
     */
    // findById(id: Int): Optional<Goods>  // Spring Data JPA自动提供
}

