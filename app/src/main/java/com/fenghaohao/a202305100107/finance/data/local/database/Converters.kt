package com.fenghaohao.a202305100107.finance.data.local.database

import androidx.room.TypeConverter
import com.fenghaohao.a202305100107.finance.model.Item

class Converters {
    @TypeConverter
    fun fromItemType(type: Item.ItemType): String {
        return type.name
    }
    
    @TypeConverter
    fun toItemType(type: String): Item.ItemType {
        return Item.ItemType.valueOf(type)
    }
    
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}


