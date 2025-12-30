package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * 收藏实体（Room）
 */
@Entity(
    tableName = "favorites",
    indices = [Index(value = ["userId", "itemId"], unique = true)]
)
data class FavoriteEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val itemId: String,
    val addTime: Long,
    val synced: Boolean = false // 是否已同步到云端
)


