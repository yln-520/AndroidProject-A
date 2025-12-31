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
                title = "二手笔记本电脑",
                description = "9成新，配置良好，运行流畅，适合学习办公使用",
                price = 2500.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user1",
                    username = "张三",
                    email = "zhangsan@example.com",
                    phone = "13800138000",
                    studentId = "2023051001"
                ),
                contact = "13800138000",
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
                title = "丢失的校园卡",
                description = "在图书馆附近丢失，卡号：202305100107，拾到请联系",
                price = null,
                type = "LOST_FOUND",
                publisher = UserResponse(
                    id = "user2",
                    username = "李四",
                    email = "lisi@example.com",
                    phone = "13900139000",
                    studentId = "2023051002"
                ),
                contact = "QQ: 123456789",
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
                title = "二手自行车",
                description = "7成新，功能正常，价格可议",
                price = 300.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user3",
                    username = "王五",
                    email = "wangwu@example.com",
                    phone = "13700137000",
                    studentId = "2023051003"
                ),
                contact = "微信: wangwu123",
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
                title = "寻找丢失的钥匙",
                description = "一串钥匙，包含宿舍钥匙和教室钥匙，拾到请归还",
                price = null,
                type = "LOST_FOUND",
                publisher = UserResponse(
                    id = "user4",
                    username = "赵六",
                    email = "zhaoliu@example.com",
                    phone = "13600136000",
                    studentId = "2023051004"
                ),
                contact = "电话: 13900139000",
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
                title = "篮球出售",
                description = "斯伯丁篮球，几乎全新，适合篮球爱好者",
                price = 150.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user5",
                    username = "钱七",
                    email = "qianqi@example.com",
                    phone = "13500135000",
                    studentId = "2023051005"
                ),
                contact = "微信: qianqi456",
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
                title = "实验报告模板",
                description = "物理实验报告模板，格式规范，可直接使用",
                price = 20.0,
                type = "PRODUCT",
                publisher = UserResponse(
                    id = "user6",
                    username = "孙八",
                    email = "sunba@example.com",
                    phone = "13400134000",
                    studentId = "2023051006"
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