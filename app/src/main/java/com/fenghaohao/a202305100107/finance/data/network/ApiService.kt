package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * API接口定义
 */
interface ApiService {
    
    // ========== 用户相关 ==========
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @GET("api/user/profile")
    suspend fun getUserProfile(): Response<UserResponse>
    
    @PUT("api/user/profile")
    suspend fun updateUserProfile(@Body request: UpdateUserRequest): Response<UserResponse>
    
    // ========== 商品相关 ==========
    @GET("api/items")
    suspend fun getItems(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("keyword") keyword: String? = null,
        @Query("type") type: String? = null,
        @Query("sort") sort: String? = null, // price_asc, price_desc, time_desc
        @Query("minPrice") minPrice: Double? = null,
        @Query("maxPrice") maxPrice: Double? = null
    ): Response<ItemsResponse>
    
    @GET("api/items/{id}")
    suspend fun getItemDetail(@Path("id") id: String): Response<ItemResponse>
    
    @POST("api/items")
    suspend fun createItem(@Body request: CreateItemRequest): Response<ItemResponse>
    
    @Multipart
    @POST("api/items/{id}/images")
    suspend fun uploadItemImages(
        @Path("id") itemId: String,
        @Part images: List<MultipartBody.Part>
    ): Response<UploadImagesResponse>
    
    @DELETE("api/items/{id}")
    suspend fun deleteItem(@Path("id") id: String): Response<BaseResponse>
    
    // ========== 收藏相关 ==========
    @POST("api/favorites/{itemId}")
    suspend fun addFavorite(@Path("itemId") itemId: String): Response<BaseResponse>
    
    @DELETE("api/favorites/{itemId}")
    suspend fun removeFavorite(@Path("itemId") itemId: String): Response<BaseResponse>
    
    @GET("api/favorites")
    suspend fun getFavorites(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ItemsResponse>
    
    @GET("api/favorites/check/{itemId}")
    suspend fun checkFavorite(@Path("itemId") itemId: String): Response<FavoriteCheckResponse>
    
    // ========== 消息相关 ==========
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
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<MessageResponse>
    
    // ========== 位置相关 ==========
    @GET("api/items/nearby")
    suspend fun getNearbyItems(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Int = 5000, // 米
        @Query("limit") limit: Int = 20
    ): Response<ItemsResponse>
}


