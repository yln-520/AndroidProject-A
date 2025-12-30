package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * 消息相关API接口
 */
interface MessageApi {
    
    @GET("api/messages")
    suspend fun getMessages(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<MessagesResponse>
    
    @GET("api/messages/{userId}")
    suspend fun getChatMessages(
        @Path("userId") userId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ChatMessagesResponse>
    
    @POST("api/messages")
    suspend fun sendMessage(@Body request: ApiSendMessageRequest): Response<MessageResponse>
    
    @PUT("api/messages/{messageId}/read")
    suspend fun markAsRead(@Path("messageId") messageId: String): Response<BaseResponse>
}


