package com.finance.util

/**
 * JWT工具类（Kotlin）
 * TODO: 根据你的实际JWT实现来修改
 */
object JwtUtil {
    
    /**
     * 从Token中解析用户ID
     * 
     * 如果你的Token格式不同，请修改此方法
     * 
     * 示例实现（使用jjwt库）:
     * ```kotlin
     * fun getUserIdFromToken(token: String): String {
     *     val claims = Jwts.parserBuilder()
     *         .setSigningKey(secretKey)
     *         .build()
     *         .parseClaimsJws(token)
     *         .body
     *     return claims["userId"] as String
     * }
     * ```
     */
    fun getUserIdFromToken(token: String): String {
        // 移除 "Bearer " 前缀
        val cleanToken = if (token.startsWith("Bearer ")) {
            token.substring(7)
        } else {
            token
        }
        
        println("JwtUtil解析token: cleanToken=$cleanToken")
        
        // 解析不同格式的token
        // 1. AuthController生成的token格式: "token_{userId}_{timestamp}"
        // 例如: "token_1_1234567890" -> userId应该是 "user_1"
        if (cleanToken.startsWith("token_")) {
            val afterToken = cleanToken.substring("token_".length)
            val parts = afterToken.split("_")
            if (parts.isNotEmpty()) {
                // 第一部分是userId（数字），格式转换为 "user_{id}"
                val userIdNum = parts[0]
                val userId = "user_$userIdNum"
                println("JwtUtil解析结果（token_格式）: token=$cleanToken, userIdNum=$userIdNum, userId=$userId")
                return userId
            }
        }
        
        // 2. mock_token格式: "mock_token_1767104797886" -> "mock_1767104797886"
        if (cleanToken.startsWith("mock_token_")) {
            val userId = "mock_" + cleanToken.substring("mock_token_".length)
            println("JwtUtil解析结果（mock_token格式）: userId=$userId")
            return userId
        }
        
        // 3. 如果token格式是 "user_xxx" 或 "mock_xxx"，直接返回
        if (cleanToken.startsWith("user_") || cleanToken.startsWith("mock_")) {
            println("JwtUtil解析结果（直接格式）: userId=$cleanToken")
            return cleanToken
        }
        
        // 4. 如果包含下划线，尝试提取（兼容旧格式）
        if (cleanToken.contains("_")) {
            val firstUnderscore = cleanToken.indexOf("_")
            val prefix = cleanToken.substring(0, firstUnderscore)
            val suffix = cleanToken.substring(firstUnderscore + 1)
            // 如果前缀是数字，可能是 "user_{id}" 格式
            if (prefix.all { it.isDigit() }) {
                val userId = "user_$prefix"
                println("JwtUtil解析结果（数字前缀格式）: userId=$userId")
                return userId
            }
            // 如果前缀不是数字，直接返回原始token（可能是其他格式）
            val userId = "${prefix}_${suffix}"
            println("JwtUtil解析结果（下划线格式）: userId=$userId")
            return userId
        }
        
        // 5. 否则直接返回（临时方案）
        println("JwtUtil解析结果（默认）: userId=$cleanToken")
        return cleanToken
    }
}



