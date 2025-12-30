package com.fenghaohao.a202305100107.finance.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fenghaohao.a202305100107.finance.data.local.converter.StringListConverter
import com.fenghaohao.a202305100107.finance.data.local.dao.FavoriteRoomDao
import com.fenghaohao.a202305100107.finance.data.local.dao.ItemRoomDao
import com.fenghaohao.a202305100107.finance.data.local.dao.MessageRoomDao
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.data.local.entity.MessageEntity

/**
 * Room数据库
 */
@Database(
    entities = [ItemEntity::class, FavoriteEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun itemDao(): ItemRoomDao
    abstract fun favoriteDao(): FavoriteRoomDao
    abstract fun messageDao(): MessageRoomDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_trade_database"
                )
                    .fallbackToDestructiveMigration() // 开发阶段使用，生产环境需要Migration
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}


