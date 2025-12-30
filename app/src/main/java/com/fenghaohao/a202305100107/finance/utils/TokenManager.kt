package com.fenghaohao.a202305100107.finance.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * JWT Token管理器
 */
class TokenManager private constructor(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("token_prefs", Context.MODE_PRIVATE)
    
    companion object {
        @Volatile
        private var INSTANCE: TokenManager? = null
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        
        fun getInstance(context: Context? = null): TokenManager {
            return INSTANCE ?: synchronized(this) {
                val instance = TokenManager(
                    context ?: throw IllegalArgumentException("Context cannot be null on first call")
                )
                INSTANCE = instance
                instance
            }
        }
    }
    
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }
    
    fun saveRefreshToken(refreshToken: String) {
        prefs.edit().putString(KEY_REFRESH_TOKEN, refreshToken).apply()
    }
    
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }
    
    fun getRefreshToken(): String? {
        return prefs.getString("refresh_token", null)
    }
    
    fun clearTokens() {
        prefs.edit().clear().apply()
    }
    
    fun isLoggedIn(): Boolean {
        return getToken() != null
    }
    
    // 用户信息管理
    fun saveUserInfo(userId: String, username: String, email: String? = null, 
                     phone: String? = null, studentId: String? = null, avatar: String? = null) {
        prefs.edit().apply {
            putString("user_id", userId)
            putString("username", username)
            putString("email", email)
            putString("phone", phone)
            putString("student_id", studentId)
            putString("avatar", avatar)
            apply()
        }
    }
    
    fun getUserInfo(): Map<String, String?> {
        return mapOf(
            "user_id" to prefs.getString("user_id", null),
            "username" to prefs.getString("username", null),
            "email" to prefs.getString("email", null),
            "phone" to prefs.getString("phone", null),
            "student_id" to prefs.getString("student_id", null),
            "avatar" to prefs.getString("avatar", null)
        )
    }
    
    fun getUserId(): String? {
        return prefs.getString("user_id", null)
    }
    
    fun clearUserInfo() {
        prefs.edit().apply {
            remove("user_id")
            remove("username")
            remove("email")
            remove("phone")
            remove("student_id")
            remove("avatar")
            apply()
        }
    }
}


