package com.finance.repository

import com.finance.entity.Favorite
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 收藏Repository（Kotlin）
 */
@Repository
interface FavoriteRepository : JpaRepository<Favorite, String> {
    
    /**
     * 根据用户ID和商品ID查询是否存在
     */
    fun existsByUserIdAndItemId(userId: String, itemId: String): Boolean
    
    /**
     * 根据用户ID和商品ID删除
     */
    fun deleteByUserIdAndItemId(userId: String, itemId: String)
    
    /**
     * 根据用户ID查询收藏列表（按创建时间倒序）
     */
    fun findByUserIdOrderByCreatedAtDesc(userId: String, pageable: Pageable): Page<Favorite>
    
    /**
     * 统计用户的收藏数量
     */
    fun countByUserId(userId: String): Long
}



