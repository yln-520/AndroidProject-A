package com.fenghaohao.a202305100107.finance.data.repository

import com.fenghaohao.a202305100107.finance.data.model.*
import com.fenghaohao.a202305100107.finance.data.network.ApiService
import com.fenghaohao.a202305100107.finance.data.network.TokenManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<UserResponse> {
        return try {
            val response = apiService.login(com.fenghaohao.a202305100107.finance.data.model.ApiLoginRequest(email, password))
            if (response.isSuccessful) {
                val authResponse = response.body()
                if (authResponse?.success == true && authResponse.token != null && authResponse.user != null) {
                    tokenManager.saveToken(authResponse.token, authResponse.user)
                    Result.success(authResponse.user)
                } else {
                    Result.failure(Exception(authResponse?.message ?: "登录失败"))
                }
            } else {
                Result.failure(Exception("网络错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun register(
        username: String,
        email: String,
        password: String,
        phone: String,
        studentId: String
    ): Result<UserResponse> {
        return try {
            val response = apiService.register(com.fenghaohao.a202305100107.finance.data.model.ApiRegisterRequest(username, password, email, phone, studentId))
            if (response.isSuccessful) {
                val authResponse = response.body()
                if (authResponse?.success == true && authResponse.token != null && authResponse.user != null) {
                    tokenManager.saveToken(authResponse.token, authResponse.user)
                    Result.success(authResponse.user)
                } else {
                    Result.failure(Exception(authResponse?.message ?: "注册失败"))
                }
            } else {
                Result.failure(Exception("网络错误: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getProfile(): Result<UserResponse> {
        return try {
            val token = tokenManager.getToken()
            if (token == null) {
                Result.failure(Exception("未登录"))
            } else {
                val response = apiService.getUserProfile()
                if (response.isSuccessful) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取用户信息失败"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun logout() {
        tokenManager.clearToken()
    }
    
    fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }
    
    fun getCurrentUser(): UserResponse? {
        return if (tokenManager.isLoggedIn()) {
            UserResponse(
                id = tokenManager.getUserId() ?: "",
                username = tokenManager.getUsername() ?: "",
                email = tokenManager.getEmail() ?: "",
                phone = "",
                studentId = "",
                avatar = null
            )
        } else null
    }
}
