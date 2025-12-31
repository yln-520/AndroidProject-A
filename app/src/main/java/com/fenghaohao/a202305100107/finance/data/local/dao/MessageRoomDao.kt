package com.fenghaohao.a202305100107.finance.data.local.dao

import androidx.room.*
import com.fenghaohao.a202305100107.finance.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 消息DAO（Room）
 */
@Dao
interface MessageRoomDao {
    
    @Query("""
        SELECT * FROM messages 
        WHERE (senderId = :userId1 AND receiverId = :userId2) 
        OR (senderId = :userId2 AND receiverId = :userId1)
        ORDER BY timestamp ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getChatMessages(
        userId1: String,
        userId2: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<MessageEntity>
    
    @Query("""
        SELECT * FROM messages 
        WHERE (senderId = :userId1 AND receiverId = :userId2) 
        OR (senderId = :userId2 AND receiverId = :userId1)
        ORDER BY timestamp ASC
    """)
    fun getChatMessagesFlow(userId1: String, userId2: String): Flow<List<MessageEntity>>
    
    @Query("SELECT * FROM messages WHERE receiverId = :userId AND isRead = 0")
    suspend fun getUnreadMessages(userId: String): List<MessageEntity>
    
    @Query("SELECT COUNT(*) FROM messages WHERE receiverId = :userId AND isRead = 0")
    suspend fun getUnreadCount(userId: String): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)
    
    @Update
    suspend fun updateMessage(message: MessageEntity)
    
    @Query("UPDATE messages SET isRead = 1 WHERE receiverId = :userId AND senderId = :senderId")
    suspend fun markAsRead(userId: String, senderId: String)
    
    @Query("SELECT * FROM messages WHERE synced = 0")
    suspend fun getUnsyncedMessages(): List<MessageEntity>
    
    @Query("UPDATE messages SET synced = 1 WHERE id = :messageId")
    suspend fun markAsSynced(messageId: String)
    
    /**
     * 获取所有包含指定用户的消息（作为发送者或接收者）
     * 用于显示会话列表
     */
    @Query("""
        SELECT * FROM messages 
        WHERE senderId = :userId OR receiverId = :userId
        ORDER BY timestamp DESC
    """)
    suspend fun getAllMessagesByUserId(userId: String): List<MessageEntity>
}

