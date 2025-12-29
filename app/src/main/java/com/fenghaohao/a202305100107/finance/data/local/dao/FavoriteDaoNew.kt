package com.fenghaohao.a202305100107.finance.data.local.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.fenghaohao.a202305100107.finance.data.local.database.DatabaseHelper
import com.fenghaohao.a202305100107.finance.data.model.Item
import java.util.*

class FavoriteDaoNew(private val context: Context) {

    private val dbHelper = DatabaseHelper(context)
    private val itemDao = ItemDaoNew(context)

    fun insertFavorite(userId: String, itemId: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_FAVORITE_ID, UUID.randomUUID().toString())
            put(DatabaseHelper.COLUMN_FAVORITE_USER_ID, userId)
            put(DatabaseHelper.COLUMN_FAVORITE_ITEM_ID, itemId)
            put(DatabaseHelper.COLUMN_FAVORITE_ADD_TIME, System.currentTimeMillis())
            put(DatabaseHelper.COLUMN_FAVORITE_SYNCED, 0) // 0表示未同步到云端
        }
        return db.insert(DatabaseHelper.TABLE_FAVORITES, null, values)
    }

    fun deleteFavorite(userId: String, itemId: String): Int {
        val db = dbHelper.writableDatabase
        val selection = "${DatabaseHelper.COLUMN_FAVORITE_USER_ID} = ? AND ${DatabaseHelper.COLUMN_FAVORITE_ITEM_ID} = ?"
        val selectionArgs = arrayOf(userId, itemId)
        
        return db.delete(DatabaseHelper.TABLE_FAVORITES, selection, selectionArgs)
    }

    fun deleteFavoriteByItemId(itemId: String): Int {
        val db = dbHelper.writableDatabase
        val selection = "${DatabaseHelper.COLUMN_FAVORITE_ITEM_ID} = ?"
        val selectionArgs = arrayOf(itemId)
        
        return db.delete(DatabaseHelper.TABLE_FAVORITES, selection, selectionArgs)
    }

    fun isFavorite(userId: String, itemId: String): Boolean {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_FAVORITE_USER_ID} = ? AND ${DatabaseHelper.COLUMN_FAVORITE_ITEM_ID} = ?"
        val selectionArgs = arrayOf(userId, itemId)
        
        val cursor = db.query(
            DatabaseHelper.TABLE_FAVORITES,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        return cursor.use { it.count > 0 }
    }

    fun getFavoriteByItemId(itemId: String): FavoriteEntity? {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_FAVORITE_ITEM_ID} = ?"
        val selectionArgs = arrayOf(itemId)
        
        val cursor = db.query(
            DatabaseHelper.TABLE_FAVORITES,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        return cursor.use { if (it.moveToFirst()) cursorToFavorite(cursor) else null }
    }

    fun getFavoriteItems(userId: String, page: Int = 1, pageSize: Int = 20): List<Item> {
        val db = dbHelper.readableDatabase
        
        // 首先获取收藏的商品ID列表
        val selection = "${DatabaseHelper.COLUMN_FAVORITE_USER_ID} = ?"
        val selectionArgs = arrayOf(userId)
        val orderBy = "${DatabaseHelper.COLUMN_FAVORITE_ADD_TIME} DESC"
        val limit = "$pageSize OFFSET ${(page - 1) * pageSize}"
        
        val cursor = db.query(
            DatabaseHelper.TABLE_FAVORITES,
            arrayOf(DatabaseHelper.COLUMN_FAVORITE_ITEM_ID),
            selection,
            selectionArgs,
            null,
            null,
            orderBy,
            limit
        )
        
        val itemIds = mutableListOf<String>()
        cursor.use {
            while (it.moveToNext()) {
                itemIds.add(it.getString(0))
            }
        }
        
        // 然后根据ID获取商品详情
        val items = mutableListOf<Item>()
        itemIds.forEach { itemId ->
            itemDao.getItemById(itemId)?.let { items.add(it) }
        }
        
        return items
    }

    private fun cursorToFavorite(cursor: Cursor): FavoriteEntity {
        return FavoriteEntity(
            id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_ID)),
            userId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_USER_ID)),
            itemId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_ITEM_ID)),
            addTime = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_ADD_TIME)),
            synced = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_SYNCED)) == 1
        )
    }
}

// 收藏实体类
data class FavoriteEntity(
    val id: String,
    val userId: String,
    val itemId: String,
    val addTime: Long,
    val synced: Boolean
)
