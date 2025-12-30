package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * 消息实体（Room）
 */
@Entity(
    tableName = "messages",
    indices = [Index(value = ["senderId", "receiverId", "timestamp"])]
)
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val senderId: String,
    val senderName: String,
    val receiverId: String,
    val receiverName: String?,
    val content: String,
    val type: String, // "TEXT", "IMAGE", "VOICE"
    val status: String, // "SENDING", "SENT", "DELIVERED", "READ", "FAILED"
    val timestamp: Long,
    val isRead: Boolean = false,
    val itemId: String? = null, // 关联的商品ID（可选）
    val synced: Boolean = false // 是否已同步到云端
)


