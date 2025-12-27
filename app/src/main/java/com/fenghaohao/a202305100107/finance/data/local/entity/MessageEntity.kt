package com.fenghaohao.a202305100107.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fenghaohao.a202305100107.finance.model.Message

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val senderId: String,
    val senderName: String,
    val receiverId: String? = null,
    val time: Long,
    val isRead: Boolean = false,
    val type: Message.MessageType,
    val itemId: String? = null,
    val synced: Boolean = false // 是否已同步到服务器
)


