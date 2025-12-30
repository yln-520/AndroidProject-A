package com.fenghaohao.a202305100107.finance.data.network

import android.content.Context
import com.fenghaohao.a202305100107.finance.data.model.UserResponse
import javax.inject.Inject
import javax.inject.Singleton
import com.fenghaohao.a202305100107.finance.utils.TokenManager as LegacyTokenManager

@Singleton
class TokenManager @Inject constructor(
    private val context: Context
) {
    private val legacy = LegacyTokenManager.getInstance(context)
    
    fun saveToken(token: String, user: UserResponse) {
        legacy.saveToken(token)
        legacy.saveUserInfo(
            userId = user.id,
            username = user.username,
            email = user.email,
            phone = user.phone,
            studentId = user.studentId,
            avatar = user.avatar
        )
    }
    
    fun getToken(): String? {
        return legacy.getToken()
    }
    
    fun getUserId(): String? {
        return legacy.getUserInfo()["user_id"]
    }
    
    fun getUsername(): String? {
        return legacy.getUserInfo()["username"]
    }
    
    fun getEmail(): String? {
        return legacy.getUserInfo()["email"]
    }
    
    fun isLoggedIn(): Boolean {
        return getToken() != null
    }
    
    fun clearToken() {
        legacy.clearTokens()
        legacy.clearUserInfo()
    }
    
    fun getAuthHeader(): String {
        return "Bearer ${getToken()}"
    }
}
