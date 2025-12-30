package com.fenghaohao.a202305100107.finance.model

/**
 * 消息数据模型
 */
data class Message(
    val id: String,
    val title: String,
    val content: String,
    val sender: String,
    val time: Long, // 时间戳
    val isRead: Boolean = false,
    val type: MessageType
) {
    enum class MessageType {
        SYSTEM, // 系统消息
        CHAT // 聊天消息
    }
}



