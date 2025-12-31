package com.fenghaohao.a202305100107.finance.model

/**
 * 商品/失物数据模型
 */
data class Item(
    val id: String,
    val title: String,
    val description: String,
    val price: Double? = null, // 商品有价格，失物为null
    val type: ItemType, // 商品或失物
    val imageUrl: String? = null,
    val publisher: String, // 发布者
    val publishTime: Long, // 发布时间戳
    val contact: String, // 联系方式
    val location: String? = null, // 位置信息
    var isFavorite: Boolean = false // 是否已收藏
) {
    enum class ItemType {
        PRODUCT, // 商品
        LOST_FOUND // 失物
    }
}



