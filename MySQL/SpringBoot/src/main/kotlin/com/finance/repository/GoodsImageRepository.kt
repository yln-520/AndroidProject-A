package com.finance.repository

import com.finance.entity.GoodsImage
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 商品图片Repository（Kotlin）
 * 对应goods_images表，用于查询商品图片信息
 */
@Repository
interface GoodsImageRepository : JpaRepository<GoodsImage, Int> {
    
    /**
     * 根据商品ID查询图片列表（按排序字段排序）
     */
    fun findByGoodsIdOrderByImageOrderAsc(goodsId: Int): List<GoodsImage>
    
    /**
     * 根据商品ID删除所有图片
     */
    fun deleteByGoodsId(goodsId: Int)
    
    /**
     * 根据商品ID查询图片数量
     */
    fun countByGoodsId(goodsId: Int): Int
}


