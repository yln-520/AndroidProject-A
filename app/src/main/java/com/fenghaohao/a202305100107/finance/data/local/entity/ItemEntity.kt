package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.fenghaohao.a202305100107.finance.data.local.converter.StringListConverter

/**
 * 商品实体（Room）
 */
@Entity(tableName = "items")
@TypeConverters(StringListConverter::class)
data class ItemEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val price: Double?,
    val type: String, // "PRODUCT" or "LOST_FOUND"
    val category: String,
    val images: List<String>,
    val location: String?,
    val latitude: Double?,
    val longitude: Double?,
    val publisherId: String,
    val publisherName: String,
    val contact: String,
    val status: String, // "ACTIVE", "SOLD", "FOUND", "EXPIRED"
    val viewCount: Int = 0,
    val favoriteCount: Int = 0,
    val publishTime: Long,
    val updateTime: Long,
    val synced: Boolean = false // 是否已同步到云端
)


