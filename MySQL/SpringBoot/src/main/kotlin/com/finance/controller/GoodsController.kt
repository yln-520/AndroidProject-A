package com.finance.controller

import com.finance.dto.BaseResponse
import com.finance.service.GoodsService
import com.finance.service.AuthService
import com.finance.service.GoodsImageService
import com.finance.util.JwtUtil
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*

/**
 * 商品Controller（Kotlin）
 * 处理商品相关的HTTP请求
 */
@RestController
@RequestMapping("/api/items")
class GoodsController(
    private val goodsService: GoodsService,
    private val authService: AuthService,
    private val goodsImageService: GoodsImageService
) {
    
    /**
     * 创建商品
     * POST /api/items
     */
    @PostMapping
    fun createItem(
        @RequestBody request: CreateItemRequest,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<CreateItemResponse> {
        return try {
            val userId = getUserIdFromToken(token)
            println("GoodsController.createItem: token=$token, 解析的userId=$userId")
            
            // 创建商品到goods表
            val goods = goodsService.createGoods(
                goodsName = request.title,
                price = request.price?.let { BigDecimal(it.toString()) } ?: BigDecimal.ZERO,
                userId = userId
            )
            println("GoodsController.createItem: 创建商品成功, goods.id=${goods.id}, goods.userId=${goods.userId}")
            
            // 返回创建的商品信息
            val response = CreateItemResponse(
                success = true,
                message = "商品创建成功",
                id = goods.id.toString(),
                title = goods.goodsName,
                price = goods.price.toDouble()
            )
            
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            ResponseEntity.status(500)
                .body(CreateItemResponse(
                    success = false,
                    message = "商品创建失败：${e.message}",
                    id = null,
                    title = null,
                    price = null
                ))
        }
    }
    
    /**
     * 获取商品列表
     * GET /api/items
     */
    @GetMapping
    fun getItems(
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") limit: Int,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        return try {
            val allGoods = goodsService.getAllGoods()
            println("GoodsController.getItems: 获取到 ${allGoods.size} 个商品")
            
            // 转换为API响应格式
            val items = allGoods.map { goods ->
                // 获取发布者用户名（如果有用户信息）
                val publisherId = goods.userId ?: "unknown"
                println("GoodsController.getItems: 商品ID=${goods.id}, goods.userId=${goods.userId}, publisherId=$publisherId")
                
                val publisherName = if (publisherId != "unknown" && publisherId.startsWith("user_")) {
                    // 尝试从users表获取用户名
                    try {
                        val userIdNum = publisherId.removePrefix("user_").toLongOrNull()
                        if (userIdNum != null) {
                            val user = authService.getUserById(userIdNum)
                            println("GoodsController.getItems: 从users表获取用户名成功, userId=$userIdNum, username=${user.username}")
                            user.username
                        } else {
                            println("GoodsController.getItems: publisherId格式错误, 无法解析为数字: $publisherId")
                            publisherId
                        }
                    } catch (e: Exception) {
                        println("GoodsController.getItems: 获取用户名失败: ${e.message}, publisherId=$publisherId")
                        publisherId
                    }
                } else {
                    println("GoodsController.getItems: publisherId不是user_格式: $publisherId")
                    publisherId
                }
                
                // 获取商品图片列表
                val imageUrls = goodsImageService.getImageUrlsByGoodsId(goods.id)
                
                val itemMap = mapOf<String, Any>(
                    "id" to goods.id.toString(),
                    "title" to goods.goodsName,
                    "description" to "",
                    "price" to goods.price.toDouble(),
                    "type" to "PRODUCT",
                    "images" to imageUrls,  // 使用从goods_images表查询的图片
                    "publisher" to mapOf<String, Any>(
                        "id" to publisherId,
                        "username" to publisherName
                    ),
                    "publishTime" to (goods.createTime?.toEpochSecond(java.time.ZoneOffset.UTC)?.times(1000) ?: System.currentTimeMillis()),
                    "contact" to "",
                    "location" to ""
                )
                println("GoodsController.getItems: 商品ID=${goods.id}, publisher.id=$publisherId, publisher.username=$publisherName")
                itemMap
            }
            
            val response = mapOf<String, Any>(
                "items" to items,
                "total" to items.size,
                "page" to page,
                "limit" to limit
            )
            
            ResponseEntity.ok(response)
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseEntity.status(500)
                .body(mapOf(
                    "items" to emptyList<Any>(),
                    "total" to 0,
                    "page" to page,
                    "limit" to limit
                ))
        }
    }
    
    /**
     * 获取商品详情
     * GET /api/items/{id}
     */
    @GetMapping("/{id}")
    fun getItem(
        @PathVariable id: String,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        return try {
            val goodsId = id.toInt()
            val goods = goodsService.getGoodsById(goodsId)
            
            if (goods != null) {
                // 获取发布者信息
                val publisherId = goods.userId ?: "unknown"
                println("GoodsController.getItem: 商品ID=$goodsId, goods.userId=${goods.userId}, publisherId=$publisherId")
                
                val publisherName = if (publisherId != "unknown" && publisherId.startsWith("user_")) {
                    // 尝试从users表获取用户名
                    try {
                        val userIdNum = publisherId.removePrefix("user_").toLongOrNull()
                        if (userIdNum != null) {
                            val user = authService.getUserById(userIdNum)
                            println("GoodsController.getItem: 从users表获取用户名成功, userId=$userIdNum, username=${user.username}")
                            user.username
                        } else {
                            println("GoodsController.getItem: publisherId格式错误, 无法解析为数字: $publisherId")
                            publisherId
                        }
                    } catch (e: Exception) {
                        println("GoodsController.getItem: 获取用户名失败: ${e.message}, publisherId=$publisherId")
                        publisherId
                    }
                } else {
                    println("GoodsController.getItem: publisherId不是user_格式: $publisherId")
                    publisherId
                }
                
                // 获取商品图片列表
                val imageUrls = goodsImageService.getImageUrlsByGoodsId(goodsId)
                
                // 返回完整的商品信息，包括publisher和图片
                val response = mapOf<String, Any>(
                    "id" to goods.id.toString(),
                    "title" to goods.goodsName,
                    "description" to "",
                    "price" to goods.price.toDouble(),
                    "type" to "PRODUCT",
                    "images" to imageUrls,  // 使用从goods_images表查询的图片
                    "publisher" to mapOf<String, Any>(
                        "id" to publisherId,
                        "username" to publisherName
                    ),
                    "publishTime" to (goods.createTime?.toEpochSecond(java.time.ZoneOffset.UTC)?.times(1000) ?: System.currentTimeMillis()),
                    "contact" to "",
                    "location" to "",
                    "viewCount" to 0,
                    "favoriteCount" to 0,
                    "isFavorite" to false
                )
                println("GoodsController.getItem: 返回商品信息, publisher.id=$publisherId, publisher.username=$publisherName")
                ResponseEntity.ok(response)
            } else {
                ResponseEntity.status(404)
                    .body(mapOf<String, Any>(
                        "success" to false,
                        "message" to "商品不存在"
                    ))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseEntity.status(500)
                .body(mapOf<String, Any>(
                    "success" to false,
                    "message" to "获取商品失败：${e.message}"
                ))
        }
    }
    
    /**
     * 上传商品图片
     * POST /api/items/{id}/images
     */
    @PostMapping("/{id}/images")
    fun uploadItemImages(
        @PathVariable id: String,
        @RequestPart("images") files: List<MultipartFile>,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        return try {
            val goodsId = id.toInt()
            
            // 验证商品是否存在
            val goods = goodsService.getGoodsById(goodsId)
            if (goods == null) {
                return ResponseEntity.status(404)
                    .body(mapOf(
                        "success" to false,
                        "message" to "商品不存在"
                    ))
            }
            
            // 验证用户权限（只能上传自己发布的商品图片）
            val userId = getUserIdFromToken(token)
            if (goods.userId != userId) {
                return ResponseEntity.status(403)
                    .body(mapOf(
                        "success" to false,
                        "message" to "无权上传此商品的图片"
                    ))
            }
            
            // 创建图片存储目录
            val uploadDir = File("uploads/images")
            if (!uploadDir.exists()) {
                uploadDir.mkdirs()
            }
            
            // 保存图片文件并获取URL列表
            val imageUrls = mutableListOf<String>()
            files.forEachIndexed { index, file ->
                if (!file.isEmpty) {
                    try {
                        // 生成唯一文件名
                        val fileName = "${goodsId}_${System.currentTimeMillis()}_${index}_${UUID.randomUUID().toString().substring(0, 8)}.${file.originalFilename?.substringAfterLast('.') ?: "jpg"}"
                        val filePath = Paths.get(uploadDir.absolutePath, fileName)
                        
                        // 保存文件
                        Files.copy(file.inputStream, filePath, StandardCopyOption.REPLACE_EXISTING)
                        
                        // 生成图片URL（使用完整URL，包含服务器地址）
                        // 注意：这里使用相对路径，Android端需要拼接baseUrl
                        val imageUrl = "/uploads/images/$fileName"
                        imageUrls.add(imageUrl)
                        
                        println("GoodsController.uploadItemImages: 图片已保存, goodsId=$goodsId, fileName=$fileName, imageUrl=$imageUrl")
                        
                        // 保存到数据库
                        goodsImageService.addImage(goodsId, imageUrl, index)
                    } catch (e: Exception) {
                        println("上传图片失败: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
            
            // 返回格式与Android端的ApiUploadImagesResponse一致
            ResponseEntity.ok(mapOf(
                "images" to imageUrls
            ))
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseEntity.status(500)
                .body(mapOf(
                    "success" to false,
                    "message" to "图片上传失败：${e.message}",
                    "images" to emptyList<String>()
                ))
        }
    }
    
    /**
     * 删除商品图片
     * DELETE /api/items/{id}/images/{imageId}
     */
    @DeleteMapping("/{id}/images/{imageId}")
    fun deleteItemImage(
        @PathVariable id: String,
        @PathVariable imageId: Int,
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<Map<String, Any>> {
        return try {
            val goodsId = id.toInt()
            
            // 验证商品是否存在
            val goods = goodsService.getGoodsById(goodsId)
            if (goods == null) {
                return ResponseEntity.status(404)
                    .body(mapOf(
                        "success" to false,
                        "message" to "商品不存在"
                    ))
            }
            
            // 验证用户权限
            val userId = getUserIdFromToken(token)
            if (goods.userId != userId) {
                return ResponseEntity.status(403)
                    .body(mapOf(
                        "success" to false,
                        "message" to "无权删除此商品的图片"
                    ))
            }
            
            // 删除图片
            val success = goodsImageService.deleteImage(imageId)
            if (success) {
                ResponseEntity.ok(mapOf(
                    "success" to true,
                    "message" to "图片删除成功"
                ))
            } else {
                ResponseEntity.status(404)
                    .body(mapOf(
                        "success" to false,
                        "message" to "图片不存在"
                    ))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseEntity.status(500)
                .body(mapOf(
                    "success" to false,
                    "message" to "图片删除失败：${e.message}"
                ))
        }
    }
    
    /**
     * 从Token中获取用户ID
     */
    private fun getUserIdFromToken(token: String): String {
        return JwtUtil.getUserIdFromToken(token)
    }
}

/**
 * 创建商品请求
 */
data class CreateItemRequest(
    val title: String,
    val description: String? = null,
    val price: Double? = null,
    val type: String? = null,
    val category: String? = null,
    val contact: String? = null,
    val location: String? = null
)

/**
 * 创建商品响应
 */
data class CreateItemResponse(
    val success: Boolean,
    val message: String? = null,
    val id: String?,
    val title: String?,
    val price: Double?
)

/**
 * 获取商品响应
 */
data class GetItemResponse(
    val success: Boolean,
    val message: String? = null,
    val id: String?,
    val title: String?,
    val price: Double?
)

