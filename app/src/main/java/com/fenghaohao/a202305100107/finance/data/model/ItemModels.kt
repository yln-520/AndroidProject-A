package com.fenghaohao.a202305100107.finance.data.model

import com.google.gson.annotations.SerializedName

data class Item(
    val id: String,
    val title: String,
    val description: String,
    val price: Double?,
    val type: ItemType,
    val category: String,
    val images: List<String>,
    val location: String,
    val latitude: Double?,
    val longitude: Double?,
    val publisher: User,
    val contact: String,
    val status: ItemStatus,
    val viewCount: Int,
    val favoriteCount: Int,
    val publishTime: Long,
    val updateTime: Long,
    val isFavorite: Boolean = false
)

data class User(
    val id: String,
    val username: String,
    val email: String,
    val phone: String,
    val studentId: String,
    val avatar: String?,
    val rating: Float = 5.0f,
    val tradeCount: Int = 0
)

enum class ItemType {
    @SerializedName("PRODUCT") PRODUCT,
    @SerializedName("LOST_FOUND") LOST_FOUND
}

enum class ItemStatus {
    @SerializedName("ACTIVE") ACTIVE,
    @SerializedName("SOLD") SOLD,
    @SerializedName("FOUND") FOUND,
    @SerializedName("EXPIRED") EXPIRED
}


data class ItemListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Item>,
    val total: Int,
    val page: Int,
    val pageSize: Int
)

data class ItemResponse(
    val success: Boolean,
    val message: String,
    val data: Item
)
