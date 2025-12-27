package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val itemId: String,
    val addTime: Long = System.currentTimeMillis(),
    val synced: Boolean = false // 是否已同步到服务器
)


