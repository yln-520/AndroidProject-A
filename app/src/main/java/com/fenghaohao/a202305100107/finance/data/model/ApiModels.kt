package com.fenghaohao.a202305100107.finance.data.model

import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.model.Message
import com.fenghaohao.a202305100107.finance.model.User

/**
 * API请求和响应模型
 */

// ========== 用户相关 ==========
data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String? = null,
    val phone: String? = null,
    val studentId: String? = null
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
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
data class CreateItemRequest(
    val title: String,
    val description: String,
    val price: Double? = null,
    val type: String, // "PRODUCT" or "LOST_FOUND"
    val contact: String,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class ItemResponse(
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

data class ItemsResponse(
    val items: List<ItemResponse>,
    val total: Int,
    val page: Int,
    val limit: Int
)

data class UploadImagesResponse(
    val images: List<String>
)

// ========== 收藏相关 ==========
data class FavoriteCheckResponse(
    val isFavorite: Boolean
)

// ========== 消息相关 ==========
data class SendMessageRequest(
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


