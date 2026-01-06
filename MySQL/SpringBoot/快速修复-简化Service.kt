package com.finance.service

import com.finance.dto.FavoriteItemResponse
import org.springframework.stereotype.Service

/**
 * 收藏功能Service（临时简化版）
 * 不依赖数据库，用于测试 Controller 是否可以被注册
 * 
 * 使用方法：
 * 1. 备份当前的 FavoriteService.kt
 * 2. 用这个文件的内容替换 FavoriteService.kt
 * 3. 重新编译并启动应用
 * 4. 测试 /api/favorites/health 端点
 */
@Service
class FavoriteService {
    
    /**
     * 添加收藏（临时实现，不访问数据库）
     */
    fun addFavorite(userId: String, itemId: String) {
        println("addFavorite: userId=$userId, itemId=$itemId")
        // 暂时不做任何操作，只打印日志
    }
    
    /**
     * 删除收藏（临时实现）
     */
    fun removeFavorite(userId: String, itemId: String) {
        println("removeFavorite: userId=$userId, itemId=$itemId")
    }
    
    /**
     * 检查是否已收藏（临时实现）
     */
    fun isFavorite(userId: String, itemId: String): Boolean {
        return false // 临时返回 false
    }
    
    /**
     * 获取收藏列表（临时实现）
     */
    fun getFavorites(userId: String, page: Int, limit: Int): List<FavoriteItemResponse> {
        return emptyList() // 临时返回空列表
    }
    
    /**
     * 获取收藏总数（临时实现）
     */
    fun getFavoriteCount(userId: String): Int {
        return 0 // 临时返回 0
    }
}

