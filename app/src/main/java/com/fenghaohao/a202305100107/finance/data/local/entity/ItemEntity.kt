package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.fenghaohao.a202305100107.finance.data.local.database.Converters
import com.fenghaohao.a202305100107.finance.model.Item

@Entity(tableName = "items")
@TypeConverters(Converters::class)
data class ItemEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val price: Double? = null,
    val type: Item.ItemType,
    val images: List<String> = emptyList(),
    val publisherId: String,
    val publisherName: String,
    val publishTime: Long,
    val contact: String,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val viewCount: Int = 0,
    val favoriteCount: Int = 0,
    val isFavorite: Boolean = false,
    val synced: Boolean = false // 是否已同步到服务器
)


