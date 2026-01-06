package com.finance.service

import com.finance.entity.Goods
import com.finance.repository.GoodsRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * 商品服务（Kotlin）
 * 处理商品相关的业务逻辑
 */
@Service
class GoodsService(
    private val goodsRepository: GoodsRepository
) {
    
    /**
     * 创建商品
     * 保存到goods表
     */
    @Transactional
    fun createGoods(
        goodsName: String,
        price: BigDecimal,
        userId: String? = null
    ): Goods {
        val goods = Goods()
        goods.goodsName = goodsName
        goods.price = price
        goods.userId = userId  // 保存用户ID
        goods.createTime = LocalDateTime.now()
        
        return goodsRepository.save(goods)
    }
    
    /**
     * 根据用户ID获取商品列表
     */
    fun getGoodsByUserId(userId: String): List<Goods> {
        return goodsRepository.findByUserId(userId)
    }
    
    /**
     * 获取所有商品
     */
    fun getAllGoods(): List<Goods> {
        return goodsRepository.findAll()
    }
    
    /**
     * 根据ID获取商品
     */
    fun getGoodsById(id: Int): Goods? {
        return goodsRepository.findById(id).orElse(null)
    }
    
    /**
     * 更新商品信息
     */
    @Transactional
    fun updateGoods(id: Int, goodsName: String, price: BigDecimal): Goods? {
        return goodsRepository.findById(id).map { existing ->
            existing.goodsName = goodsName
            existing.price = price
            goodsRepository.save(existing)
        }.orElse(null)
    }
    
    /**
     * 删除商品
     */
    @Transactional
    fun deleteGoods(id: Int): Boolean {
        return if (goodsRepository.existsById(id)) {
            goodsRepository.deleteById(id)
            true
        } else {
            false
        }
    }
}

