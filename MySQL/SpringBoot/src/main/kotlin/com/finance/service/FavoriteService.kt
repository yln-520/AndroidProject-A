package com.finance.service

import com.finance.dto.FavoriteItemResponse
import com.finance.entity.Favorite
import com.finance.entity.Goods
import com.finance.repository.FavoriteRepository
import com.finance.repository.GoodsRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 收藏功能Service（Kotlin）
 * 适配goods表结构
 */
@Service
class FavoriteService(
    private val favoriteRepository: FavoriteRepository,
    private val goodsRepository: GoodsRepository
) {
    
    /**
     * 添加收藏
     * 自动从goods表获取物品名和价格，如果商品不存在则使用默认值
     */
    @Transactional
    fun addFavorite(userId: String, itemId: String) {
        // 检查是否已收藏
        if (favoriteRepository.existsByUserIdAndItemId(userId, itemId)) {
            return // 已收藏，直接返回
        }
        
        // 尝试从goods表获取商品信息（物品名和价格），如果不存在则使用默认值
        var itemName = "商品$itemId"  // 默认名称
        var itemPrice = java.math.BigDecimal.ZERO  // 默认价格
        
        try {
            val goodsId = itemId.toInt()
            goodsRepository.findById(goodsId).ifPresent { goods ->
                itemName = goods.goodsName
                itemPrice = goods.price
            }
        } catch (e: NumberFormatException) {
            // itemId不是数字，使用默认值
        } catch (e: Exception) {
            // 其他异常，使用默认值
        }
        
        // 创建收藏记录（不检查商品是否存在）
        val favorite = Favorite(
            id = "${userId}_${itemId}_${System.currentTimeMillis()}",
            userId = userId,
            itemId = itemId,  // 保存为String类型，兼容Android端
            itemName = itemName,  // 如果能获取到商品名就用，否则用默认值
            itemPrice = itemPrice,  // 如果能获取到价格就用，否则用默认值
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        
        favoriteRepository.save(favorite)
    }
    
    /**
     * 删除收藏
     */
    @Transactional
    fun removeFavorite(userId: String, itemId: String) {
        favoriteRepository.deleteByUserIdAndItemId(userId, itemId)
    }
    
    /**
     * 检查是否已收藏
     */
    fun isFavorite(userId: String, itemId: String): Boolean {
        return favoriteRepository.existsByUserIdAndItemId(userId, itemId)
    }
    
    /**
     * 获取收藏列表（分页）
     */
    fun getFavorites(userId: String, page: Int, limit: Int): List<FavoriteItemResponse> {
        val pageable = PageRequest.of(page - 1, limit)
        val favoritesPage = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
        
        return favoritesPage.content.map { favorite ->
            FavoriteItemResponse(
                id = favorite.itemId,
                name = favorite.itemName,
                price = favorite.itemPrice.toDouble()  // BigDecimal转Double
            )
        }
    }
    
    /**
     * 获取收藏总数
     */
    fun getFavoriteCount(userId: String): Int {
        return favoriteRepository.countByUserId(userId).toInt()
    }
}

