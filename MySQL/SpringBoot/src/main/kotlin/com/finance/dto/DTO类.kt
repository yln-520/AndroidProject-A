package com.finance.dto

/**
 * 基础响应DTO
 */
data class BaseResponse(
    val success: Boolean,
    val message: String? = null
)

/**
 * 收藏检查响应DTO
 */
data class FavoriteCheckResponse(
    val isFavorite: Boolean
)

/**
 * 收藏商品项响应DTO（只包含物品名和价格）
 * 适配goods表结构
 */
data class FavoriteItemResponse(
    val id: String,        // 商品ID（String类型，对应goods表的id）
    val name: String,      // 物品名（对应goods表的goods_name）
    val price: Double      // 价格（对应goods表的price，不能为null）
)

/**
 * 收藏列表响应DTO
 */
data class FavoriteListResponse(
    val items: List<FavoriteItemResponse>,
    val total: Int,
    val page: Int,
    val limit: Int
)

