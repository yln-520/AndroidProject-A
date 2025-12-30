package com.fenghaohao.a202305100107.finance.data.repository

import com.fenghaohao.a202305100107.finance.data.model.*
import com.fenghaohao.a202305100107.finance.data.network.ApiService
import com.fenghaohao.a202305100107.finance.data.network.TokenManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    fun getConversations(): Flow<Result<List<Conversation>>> = flow {
        try {
            val token = tokenManager.getToken()
            if (token == null) {
                emit(Result.failure(Exception("未登录")))
                return@flow
            }
            
            val response = apiService.getConversations()
            if (response.isSuccessful && response.body() != null) {
                // ConversationListResponse的data字段包含Conversation列表
                emit(Result.success(response.body()!!.data))
            } else {
                emit(Result.failure(Exception("获取会话列表失败")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getMessages(userId: String, page: Int = 1, pageSize: Int = 50): Flow<Result<List<Message>>> = flow {
        try {
            val token = tokenManager.getToken()
            if (token == null) {
                emit(Result.failure(Exception("未登录")))
                return@flow
            }
            
            val response = apiService.getChatMessages(userId, page, pageSize)
            if (response.isSuccessful && response.body() != null) {
                // ChatMessagesResponse包含messages列表，需要转换为Message模型
                val messageResponses = response.body()!!.messages
                val messages = messageResponses.map { msgResponse ->
                    Message(
                        id = msgResponse.id,
                        senderId = msgResponse.sender.id,
                        receiverId = msgResponse.receiver.id,
                        content = msgResponse.content,
                        type = MessageType.TEXT, // 默认类型，可根据实际需求调整
                        status = if (msgResponse.isRead) MessageStatus.READ else MessageStatus.SENT,
                        timestamp = msgResponse.time,
                        isRead = msgResponse.isRead
                    )
                }
                emit(Result.success(messages))
            } else {
                emit(Result.failure(Exception("获取消息列表失败")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    suspend fun sendMessage(receiverId: String, content: String): Result<Message> {
        return try {
            val token = tokenManager.getToken()
            if (token == null) {
                Result.failure(Exception("未登录"))
            } else {
                val response = apiService.sendMessage(ApiSendMessageRequest(receiverId, content))
                if (response.isSuccessful && response.body() != null) {
                    // MessageResponse需要转换为Message模型
                    val msgResponse = response.body()!!
                    val message = Message(
                        id = msgResponse.id,
                        senderId = msgResponse.sender.id,
                        receiverId = msgResponse.receiver.id,
                        content = msgResponse.content,
                        type = MessageType.TEXT,
                        status = if (msgResponse.isRead) MessageStatus.READ else MessageStatus.SENT,
                        timestamp = msgResponse.time,
                        isRead = msgResponse.isRead
                    )
                    Result.success(message)
                } else {
                    Result.failure(Exception("发送消息失败"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun markAsRead(messageId: String): Result<Boolean> {
        return try {
            val token = tokenManager.getToken()
            if (token == null) {
                Result.failure(Exception("未登录"))
            } else {
                val response = apiService.markAsRead(messageId)
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("标记已读失败"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
