package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.data.model.*

/**
 * Mock数据提供者，用于在没有真实服务器时提供测试数据
 */
object MockDataProvider {

    /**
     * 获取模拟的商品详情数据
     */
    fun getMockItemDetail(itemId: String): ApiItemResponse {
        return when (itemId) {
            "1" -> ApiItemResponse(
                id = "1",
                title = "MacBook Pro 13寸",
                description = "2021款M1芯片，16GB内存，512GB存储。主要用于编程学习，运行流畅，电池健康度95%。因换新电脑出售，包装盒和充电器齐全。",
                price = 6800.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user1",
                    username = "冯浩浩",
                    email = "fenghaohao@example.com",
                    phone = "13800138000",
                    studentId = "202305100107"
                ),
                contact = "微信: fhh202305100107",
                location = "宿舍楼A座",
                latitude = 30.256586,
                longitude = 119.728266,
                images = listOf("https://example.com/laptop1.jpg"),
                publishTime = System.currentTimeMillis() - 3600000,
                viewCount = 25,
                favoriteCount = 3,
                isFavorite = false
            )
            "2" -> ApiItemResponse(
                id = "2",
                title = "寻找丢失的校园卡",
                description = "今天下午在图书馆三楼自习区丢失，学号：202305100107，姓名：冯浩浩。卡套是蓝色的，里面有饭卡和门禁卡。拾到请联系，非常感谢！",
                price = null,
                type = "LOST_FOUND",
                publisher = UserResponse(
                    id = "user2",
                    username = "冯浩浩",
                    email = "fenghaohao@example.com",
                    phone = "13800138000",
                    studentId = "202305100107"
                ),
                contact = "电话: 13800138000 或 微信: fhh202305100107",
                location = "图书馆",
                latitude = 30.258586,
                longitude = 119.730266,
                images = listOf("https://example.com/card1.jpg"),
                publishTime = System.currentTimeMillis() - 7200000,
                viewCount = 18,
                favoriteCount = 1,
                isFavorite = false
            )
            "3" -> ApiItemResponse(
                id = "3",
                title = "山地自行车",
                description = "美利达公爵600，21速变速，前后碟刹。骑了两年，保养良好，适合校园代步。送锁和打气筒。",
                price = 800.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user3",
                    username = "陈同学",
                    email = "chen@example.com",
                    phone = "13700137000",
                    studentId = "202305100108"
                ),
                contact = "微信: chen_student",
                location = "教学楼",
                latitude = 30.259586,
                longitude = 119.731266,
                images = listOf("https://example.com/bike1.jpg"),
                publishTime = System.currentTimeMillis() - 10800000,
                viewCount = 32,
                favoriteCount = 5,
                isFavorite = false
            )
            "4" -> ApiItemResponse(
                id = "4",
                title = "丢失的宿舍钥匙",
                description = "昨天在食堂吃饭时可能掉落了，是一串钥匙，包含宿舍A座301的钥匙和一把小钥匙。拾到请联系，必有感谢！",
                price = null,
                type = "LOST_FOUND",
                publisher = UserResponse(
                    id = "user4",
                    username = "刘同学",
                    email = "liu@example.com",
                    phone = "13600136000",
                    studentId = "202305100109"
                ),
                contact = "电话: 13600136000",
                location = "食堂",
                latitude = 30.260586,
                longitude = 119.732266,
                images = listOf("https://example.com/keys1.jpg"),
                publishTime = System.currentTimeMillis() - 14400000,
                viewCount = 12,
                favoriteCount = 0,
                isFavorite = false
            )
            "5" -> ApiItemResponse(
                id = "5",
                title = "篮球和球鞋",
                description = "斯伯丁TF-1000篮球，几乎全新，只打过几次。还有一双42码的篮球鞋，适合打球的同学。一起买更优惠。",
                price = 280.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user5",
                    username = "张同学",
                    email = "zhang@example.com",
                    phone = "13500135000",
                    studentId = "202305100110"
                ),
                contact = "微信: zhang_basketball",
                location = "体育馆",
                latitude = 30.261586,
                longitude = 119.733266,
                images = listOf("https://example.com/basketball1.jpg"),
                publishTime = System.currentTimeMillis() - 18000000,
                viewCount = 28,
                favoriteCount = 4,
                isFavorite = false
            )
            "6" -> ApiItemResponse(
                id = "6",
                title = "大学物理实验报告",
                description = "上学期整理的物理实验报告，包含所有实验的详细记录和数据分析。格式规范，可以直接参考。适合需要补实验报告的同学。",
                price = 35.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user6",
                    username = "王同学",
                    email = "wang@example.com",
                    phone = "13400134000",
                    studentId = "202305100111"
                ),
                contact = "QQ: 87654321",
                location = "实验楼",
                latitude = 30.262586,
                longitude = 119.734266,
                images = listOf("https://example.com/report1.jpg"),
                publishTime = System.currentTimeMillis() - 21600000,
                viewCount = 45,
                favoriteCount = 8,
                isFavorite = false
            )
            else -> ApiItemResponse(
                id = itemId,
                title = "未知商品",
                description = "暂无描述",
                price = null,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user_unknown",
                    username = "未知用户",
                    email = "unknown@example.com",
                    phone = "",
                    studentId = ""
                ),
                contact = "暂无联系方式",
                location = "未知位置",
                latitude = null,
                longitude = null,
                images = emptyList(),
                publishTime = System.currentTimeMillis(),
                viewCount = 0,
                favoriteCount = 0,
                isFavorite = false
            )
        }
    }

    /**
     * 获取模拟的商品列表数据
     */
    fun getMockItemList(): List<ApiItemResponse> {
        return listOf(
            getMockItemDetail("1"),
            getMockItemDetail("2"),
            getMockItemDetail("3"),
            getMockItemDetail("4"),
            getMockItemDetail("5"),
            getMockItemDetail("6")
        )
    }

    /**
     * 获取所有物品数据（雷达功能使用）
     */
    fun getItems(): List<ApiItemResponse> {
        return getMockItemList()
    }
}