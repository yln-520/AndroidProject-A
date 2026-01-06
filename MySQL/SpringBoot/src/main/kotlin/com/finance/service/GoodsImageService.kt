package com.finance.service

import com.finance.entity.GoodsImage
import com.finance.repository.GoodsImageRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * 商品图片服务（Kotlin）
 * 处理商品图片相关的业务逻辑
 */
@Service
class GoodsImageService(
    private val goodsImageRepository: GoodsImageRepository
) {
    
    /**
     * 添加商品图片
     * @param goodsId 商品ID
     * @param imageUrl 图片URL
     * @param imageOrder 图片排序（可选，默认0）
     * @return 创建的图片实体
     */
    @Transactional
    fun addImage(
        goodsId: Int,
        imageUrl: String,
        imageOrder: Int = 0
    ): GoodsImage {
        val image = GoodsImage()
        image.goodsId = goodsId
        image.imageUrl = imageUrl
        image.imageOrder = imageOrder
        image.createTime = LocalDateTime.now()
        image.updateTime = LocalDateTime.now()
        
        return goodsImageRepository.save(image)
    }
    
    /**
     * 批量添加商品图片
     * @param goodsId 商品ID
     * @param imageUrls 图片URL列表
     * @return 创建的图片实体列表
     */
    @Transactional
    fun addImages(
        goodsId: Int,
        imageUrls: List<String>
    ): List<GoodsImage> {
        val images = imageUrls.mapIndexed { index, url ->
            val image = GoodsImage()
            image.goodsId = goodsId
            image.imageUrl = url
            image.imageOrder = index
            image.createTime = LocalDateTime.now()
            image.updateTime = LocalDateTime.now()
            image
        }
        
        return goodsImageRepository.saveAll(images)
    }
    
    /**
     * 根据商品ID获取图片列表（按排序字段排序）
     * @param goodsId 商品ID
     * @return 图片列表
     */
    fun getImagesByGoodsId(goodsId: Int): List<GoodsImage> {
        return goodsImageRepository.findByGoodsIdOrderByImageOrderAsc(goodsId)
    }
    
    /**
     * 根据商品ID获取图片URL列表
     * @param goodsId 商品ID
     * @return 图片URL列表
     */
    fun getImageUrlsByGoodsId(goodsId: Int): List<String> {
        return getImagesByGoodsId(goodsId).map { it.imageUrl }
    }
    
    /**
     * 删除商品的所有图片
     * @param goodsId 商品ID
     */
    @Transactional
    fun deleteImagesByGoodsId(goodsId: Int) {
        goodsImageRepository.deleteByGoodsId(goodsId)
    }
    
    /**
     * 删除单张图片
     * @param imageId 图片ID
     */
    @Transactional
    fun deleteImage(imageId: Int): Boolean {
        return if (goodsImageRepository.existsById(imageId)) {
            goodsImageRepository.deleteById(imageId)
            true
        } else {
            false
        }
    }
    
    /**
     * 更新图片排序
     * @param imageId 图片ID
     * @param imageOrder 新的排序值
     */
    @Transactional
    fun updateImageOrder(imageId: Int, imageOrder: Int): GoodsImage? {
        return goodsImageRepository.findById(imageId).map { image ->
            image.imageOrder = imageOrder
            image.updateTime = LocalDateTime.now()
            goodsImageRepository.save(image)
        }.orElse(null)
    }
}


