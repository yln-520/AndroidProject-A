package com.fenghaohao.a202305100107.finance.model

/**
 * 用户数据模型
 */
data class User(
    val id: String,
    val name: String,
    val avatar: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val studentId: String? = null // 学号
)



