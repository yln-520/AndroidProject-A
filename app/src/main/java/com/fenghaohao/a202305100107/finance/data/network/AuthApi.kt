package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * 认证相关API接口
 */
interface AuthApi {
    
    @POST("api/auth/register")
    suspend fun register(@Body request: ApiRegisterRequest): Response<AuthResponse>
    
    @POST("api/auth/login")
    suspend fun login(@Body request: ApiLoginRequest): Response<AuthResponse>
    
    @GET("api/user/profile")
    suspend fun getUserProfile(): Response<UserResponse>
    
    @PUT("api/user/profile")
    suspend fun updateUserProfile(@Body request: UpdateUserRequest): Response<UserResponse>
}


