package com.finance.controller

import com.finance.dto.*
import com.finance.service.FavoriteService
import com.finance.util.JwtUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * 收藏功能Controller（Kotlin）
 * 只需要同步物品名和价格
 */
@RestController
@RequestMapping("/api/favorites")
class FavoriteController(
    private val favoriteService: FavoriteService
) {
    
    /**
     * 添加收藏
     * POST /api/favorites/{itemId}
     */
    @PostMapping("/{itemId}")
    fun addFavorite(
        @PathVariable itemId: String,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<BaseResponse> {
        return try {
            val userId = getUserIdFromToken(token)
            println("Controller收到请求: itemId=$itemId, token=${token.take(20)}..., userId=$userId")
            favoriteService.addFavorite(userId, itemId)
            ResponseEntity.ok(BaseResponse(success = true, message = "收藏成功"))
        } catch (e: Exception) {
            println("Controller异常: ${e.message}")
            e.printStackTrace()
            ResponseEntity.status(500)
                .body(BaseResponse(success = false, message = "收藏失败：${e.message}"))
        }
    }
    
    /**
     * 删除收藏
     * DELETE /api/favorites/{itemId}
     */
    @DeleteMapping("/{itemId}")
    fun removeFavorite(
        @PathVariable itemId: String,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<BaseResponse> {
        return try {
            val userId = getUserIdFromToken(token)
            favoriteService.removeFavorite(userId, itemId)
            ResponseEntity.ok(BaseResponse(success = true, message = "取消收藏成功"))
        } catch (e: Exception) {
            ResponseEntity.status(500)
                .body(BaseResponse(success = false, message = "取消收藏失败：${e.message}"))
        }
    }
    
    /**
     * 检查收藏状态
     * GET /api/favorites/check/{itemId}
     */
    @GetMapping("/check/{itemId}")
    fun checkFavorite(
        @PathVariable itemId: String,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<FavoriteCheckResponse> {
        return try {
            val userId = getUserIdFromToken(token)
            val isFavorite = favoriteService.isFavorite(userId, itemId)
            ResponseEntity.ok(FavoriteCheckResponse(isFavorite = isFavorite))
        } catch (e: Exception) {
            ResponseEntity.status(500).build()
        }
    }
    
    /**
     * 获取收藏列表
     * GET /api/favorites?page=1&limit=20
     */
    @GetMapping
    fun getFavorites(
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") limit: Int,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<FavoriteListResponse> {
        return try {
            val userId = getUserIdFromToken(token)
            val items = favoriteService.getFavorites(userId, page, limit)
            val total = favoriteService.getFavoriteCount(userId)
            ResponseEntity.ok(FavoriteListResponse(items = items, total = total, page = page, limit = limit))
        } catch (e: Exception) {
            ResponseEntity.status(500).build()
        }
    }
    
    /**
     * 健康检查端点（用于测试服务器是否运行）
     * GET /api/favorites/health
     */
    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "ok",
            "message" to "Favorite API is running",
            "timestamp" to System.currentTimeMillis().toString()
        ))
    }
    
    /**
     * 从Token中获取用户ID
     */
    private fun getUserIdFromToken(token: String): String {
        return JwtUtil.getUserIdFromToken(token)
    }
}

