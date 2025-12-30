package com.fenghaohao.a202305100107.finance.data.model

import com.google.gson.annotations.SerializedName

data class Message(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val type: MessageType,
    val status: MessageStatus,
    val timestamp: Long,
    val isRead: Boolean = false
)

data class Conversation(
    val id: String,
    val participant: User,
    val lastMessage: Message?,
    val unreadCount: Int,
    val timestamp: Long
)

enum class MessageType {
    @SerializedName("TEXT") TEXT,
    @SerializedName("IMAGE") IMAGE,
    @SerializedName("VOICE") VOICE
}

enum class MessageStatus {
    @SerializedName("SENDING") SENDING,
    @SerializedName("SENT") SENT,
    @SerializedName("DELIVERED") DELIVERED,
    @SerializedName("READ") READ,
    @SerializedName("FAILED") FAILED
}

data class MessageListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Message>,
    val total: Int,
    val page: Int,
    val pageSize: Int
)

data class ConversationListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Conversation>
)
