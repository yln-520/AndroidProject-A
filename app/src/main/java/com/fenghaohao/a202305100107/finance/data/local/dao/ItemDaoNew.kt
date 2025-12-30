package com.fenghaohao.a202305100107.finance.data.local.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.fenghaohao.a202305100107.finance.data.local.database.DatabaseHelper
import com.fenghaohao.a202305100107.finance.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ItemDaoNew(private val context: Context) {

    private val dbHelper = DatabaseHelper(context)
    private val gson = Gson()

    fun insertItem(item: Item): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_ITEM_ID, item.id)
            put(DatabaseHelper.COLUMN_ITEM_TITLE, item.title)
            put(DatabaseHelper.COLUMN_ITEM_DESCRIPTION, item.description)
            put(DatabaseHelper.COLUMN_ITEM_PRICE, item.price)
            put(DatabaseHelper.COLUMN_ITEM_TYPE, item.type.name)
            put(DatabaseHelper.COLUMN_ITEM_CATEGORY, item.category)
            put(DatabaseHelper.COLUMN_ITEM_IMAGES, gson.toJson(item.images))
            put(DatabaseHelper.COLUMN_ITEM_LOCATION, item.location)
            put(DatabaseHelper.COLUMN_ITEM_LATITUDE, item.latitude)
            put(DatabaseHelper.COLUMN_ITEM_LONGITUDE, item.longitude)
            put(DatabaseHelper.COLUMN_ITEM_PUBLISHER_ID, item.publisher.id)
            put(DatabaseHelper.COLUMN_ITEM_CONTACT, item.contact)
            put(DatabaseHelper.COLUMN_ITEM_STATUS, item.status.name)
            put(DatabaseHelper.COLUMN_ITEM_VIEW_COUNT, item.viewCount)
            put(DatabaseHelper.COLUMN_ITEM_FAVORITE_COUNT, item.favoriteCount)
            put(DatabaseHelper.COLUMN_ITEM_PUBLISH_TIME, item.publishTime)
            put(DatabaseHelper.COLUMN_ITEM_UPDATE_TIME, item.updateTime)
        }
        return db.insert(DatabaseHelper.TABLE_ITEMS, null, values)
    }

    fun getItemById(itemId: String): Item? {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_ITEM_ID} = ?"
        val selectionArgs = arrayOf(itemId)
        
        val cursor = db.query(
            DatabaseHelper.TABLE_ITEMS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        return cursor.use { if (it.moveToFirst()) cursorToItem(cursor) else null }
    }

    fun getItems(
        page: Int = 1,
        pageSize: Int = 20,
        type: String? = null,
        category: String? = null,
        keyword: String? = null,
        sortBy: String = "publishTime",
        sortOrder: String = "desc",
        minPrice: Double? = null,
        maxPrice: Double? = null
    ): List<Item> {
        val db = dbHelper.readableDatabase
        
        val selection = StringBuilder()
        val selectionArgs = mutableListOf<String>()
        
        if (type != null) {
            selection.append("${DatabaseHelper.COLUMN_ITEM_TYPE} = ?")
            selectionArgs.add(type)
        }
        
        if (category != null) {
            if (selection.isNotEmpty()) selection.append(" AND ")
            selection.append("${DatabaseHelper.COLUMN_ITEM_CATEGORY} = ?")
            selectionArgs.add(category)
        }
        
        if (keyword != null) {
            if (selection.isNotEmpty()) selection.append(" AND ")
            selection.append("(${DatabaseHelper.COLUMN_ITEM_TITLE} LIKE ? OR ${DatabaseHelper.COLUMN_ITEM_DESCRIPTION} LIKE ?)")
            selectionArgs.add("%$keyword%")
            selectionArgs.add("%$keyword%")
        }
        
        if (minPrice != null) {
            if (selection.isNotEmpty()) selection.append(" AND ")
            selection.append("${DatabaseHelper.COLUMN_ITEM_PRICE} >= ?")
            selectionArgs.add(minPrice.toString())
        }
        
        if (maxPrice != null) {
            if (selection.isNotEmpty()) selection.append(" AND ")
            selection.append("${DatabaseHelper.COLUMN_ITEM_PRICE} <= ?")
            selectionArgs.add(maxPrice.toString())
        }
        
        val orderBy = when (sortBy) {
            "price" -> "${DatabaseHelper.COLUMN_ITEM_PRICE} $sortOrder"
            "publishTime" -> "${DatabaseHelper.COLUMN_ITEM_PUBLISH_TIME} $sortOrder"
            else -> "${DatabaseHelper.COLUMN_ITEM_PUBLISH_TIME} DESC"
        }
        
        val limit = "$pageSize OFFSET ${(page - 1) * pageSize}"
        
        val cursor = db.query(
            DatabaseHelper.TABLE_ITEMS,
            null,
            if (selection.isNotEmpty()) selection.toString() else null,
            if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null,
            null,
            null,
            orderBy,
            limit
        )
        
        val items = mutableListOf<Item>()
        cursor.use {
            while (it.moveToNext()) {
                items.add(cursorToItem(it))
            }
        }
        
        return items
    }

    fun updateItem(item: Item): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_ITEM_TITLE, item.title)
            put(DatabaseHelper.COLUMN_ITEM_DESCRIPTION, item.description)
            put(DatabaseHelper.COLUMN_ITEM_PRICE, item.price)
            put(DatabaseHelper.COLUMN_ITEM_TYPE, item.type.name)
            put(DatabaseHelper.COLUMN_ITEM_CATEGORY, item.category)
            put(DatabaseHelper.COLUMN_ITEM_IMAGES, gson.toJson(item.images))
            put(DatabaseHelper.COLUMN_ITEM_LOCATION, item.location)
            put(DatabaseHelper.COLUMN_ITEM_LATITUDE, item.latitude)
            put(DatabaseHelper.COLUMN_ITEM_LONGITUDE, item.longitude)
            put(DatabaseHelper.COLUMN_ITEM_CONTACT, item.contact)
            put(DatabaseHelper.COLUMN_ITEM_STATUS, item.status.name)
            put(DatabaseHelper.COLUMN_ITEM_VIEW_COUNT, item.viewCount)
            put(DatabaseHelper.COLUMN_ITEM_FAVORITE_COUNT, item.favoriteCount)
            put(DatabaseHelper.COLUMN_ITEM_UPDATE_TIME, System.currentTimeMillis())
        }
        
        val selection = "${DatabaseHelper.COLUMN_ITEM_ID} = ?"
        val selectionArgs = arrayOf(item.id)
        
        return db.update(DatabaseHelper.TABLE_ITEMS, values, selection, selectionArgs)
    }

    private fun cursorToItem(cursor: Cursor): Item {
        val imagesJson = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_IMAGES))
        val imagesType = object : TypeToken<List<String>>() {}.type
        val images = gson.fromJson<List<String>>(imagesJson, imagesType) ?: emptyList()
        
        return Item(
            id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_TITLE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_DESCRIPTION)),
            price = if (cursor.isNull(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PRICE))) null 
                else cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PRICE)),
            type = ItemType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_TYPE))),
            category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_CATEGORY)),
            images = images,
            location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_LOCATION)),
            latitude = if (cursor.isNull(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_LATITUDE))) null
                else cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_LATITUDE)),
            longitude = if (cursor.isNull(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_LONGITUDE))) null
                else cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_LONGITUDE)),
            publisher = User( // 简化的用户对象，实际应该关联查询
                id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PUBLISHER_ID)),
                username = "",
                email = "",
                phone = "",
                studentId = "",
                avatar = null
            ),
            contact = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_CONTACT)),
            status = ItemStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_STATUS))),
            viewCount = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_VIEW_COUNT)),
            favoriteCount = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_FAVORITE_COUNT)),
            publishTime = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_PUBLISH_TIME)),
            updateTime = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_UPDATE_TIME))
        )
    }
}
