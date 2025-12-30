package com.fenghaohao.a202305100107.finance.data.model

import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.model.Message
import com.fenghaohao.a202305100107.finance.model.User

/**
 * API请求和响应模型
 */

// ========== 用户相关 ==========
data class ApiRegisterRequest(
    val username: String,
    val password: String,
    val email: String? = null,
    val phone: String? = null,
    val studentId: String? = null
)

data class ApiLoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean = true,
    val message: String? = null,
    val token: String,
    val refreshToken: String? = null,
    val user: UserResponse
)

data class UserResponse(
    val id: String,
    val username: String,
    val email: String?,
    val phone: String?,
    val studentId: String?,
    val avatar: String? = null
)

data class UpdateUserRequest(
    val email: String? = null,
    val phone: String? = null,
    val studentId: String? = null,
    val avatar: String? = null
)

// ========== 商品相关 ==========
data class ApiCreateItemRequest(
    val title: String,
    val description: String,
    val price: Double? = null,
    val type: String, // "PRODUCT" or "LOST_FOUND"
    val category: String? = null,
    val contact: String,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class ApiItemResponse(
    val id: String,
    val title: String,
    val description: String,
    val price: Double? = null,
    val type: String,
    val images: List<String> = emptyList(),
    val publisher: UserResponse,
    val publishTime: Long,
    val contact: String,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val viewCount: Int = 0,
    val favoriteCount: Int = 0,
    val isFavorite: Boolean = false
)

data class ApiItemsResponse(
    val items: List<ApiItemResponse>,
    val total: Int,
    val page: Int,
    val limit: Int
)

data class ApiUploadImagesResponse(
    val images: List<String>
)

// ========== 收藏相关 ==========
data class FavoriteCheckResponse(
    val isFavorite: Boolean
)

// 收藏商品项响应（只包含物品名和价格，适配MySQL goods表）
data class FavoriteItemResponse(
    val id: String,        // 商品ID（String类型，对应goods表的id）
    val name: String,      // 物品名（对应goods表的goods_name）
    val price: Double      // 价格（对应goods表的price，不能为null）
)

// 收藏列表响应（适配MySQL）
data class FavoriteListResponse(
    val items: List<FavoriteItemResponse>,
    val total: Int,
    val page: Int,
    val limit: Int
)

// ========== 消息相关 ==========
data class ApiSendMessageRequest(
    val receiverId: String,
    val content: String,
    val itemId: String? = null
)

data class MessageResponse(
    val id: String,
    val sender: UserResponse,
    val receiver: UserResponse,
    val content: String,
    val time: Long,
    val itemId: String? = null,
    val isRead: Boolean = false
)

data class MessagesResponse(
    val messages: List<MessageResponse>,
    val total: Int
)

data class ChatMessagesResponse(
    val messages: List<MessageResponse>,
    val total: Int
)

// ========== 通用响应 ==========
data class BaseResponse(
    val success: Boolean,
    val message: String? = null
)



