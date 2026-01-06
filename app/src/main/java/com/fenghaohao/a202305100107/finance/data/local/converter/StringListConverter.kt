package com.fenghaohao.a202305100107.finance.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room类型转换器：List<String> <-> String (JSON)
 */
class StringListConverter {
    private val gson = Gson()
    
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        if (value == null || value.isEmpty()) {
            return "[]" // 返回空数组JSON
        }
        return gson.toJson(value)
    }
    
    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value == null || value.isBlank() || value == "null") {
            return emptyList()
        }
        try {
            val listType = object : TypeToken<List<String>>() {}.type
            val list = gson.fromJson<List<String>>(value, listType)
            // 过滤掉空字符串和null值
            return list?.filter { it.isNotBlank() } ?: emptyList()
        } catch (e: Exception) {
            android.util.Log.e("StringListConverter", "解析JSON失败: $value, error: ${e.message}")
            return emptyList()
        }
    }
}

