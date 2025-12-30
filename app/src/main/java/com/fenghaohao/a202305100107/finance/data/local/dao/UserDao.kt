package com.fenghaohao.a202305100107.finance.data.local.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.fenghaohao.a202305100107.finance.data.local.database.DatabaseHelper
import com.fenghaohao.a202305100107.finance.data.model.*

class UserDao(private val context: Context) {

    private val dbHelper = DatabaseHelper(context)

    fun insertUser(user: User): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_USER_ID, user.id)
            put(DatabaseHelper.COLUMN_USERNAME, user.username)
            put(DatabaseHelper.COLUMN_EMAIL, user.email)
            put(DatabaseHelper.COLUMN_PASSWORD, "") // 密码不存储在本地
            put(DatabaseHelper.COLUMN_PHONE, user.phone)
            put(DatabaseHelper.COLUMN_STUDENT_ID, user.studentId)
            put(DatabaseHelper.COLUMN_AVATAR, user.avatar)
            put(DatabaseHelper.COLUMN_RATING, user.rating)
            put(DatabaseHelper.COLUMN_TRADE_COUNT, user.tradeCount)
            put(DatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis())
        }
        return db.insert(DatabaseHelper.TABLE_USERS, null, values)
    }

    fun getUserById(userId: String): User? {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_USER_ID} = ?"
        val selectionArgs = arrayOf(userId)
        
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        return cursor.use { it.moveToFirst() }.let { if (it) cursorToUser(cursor) else null }
    }

    fun getUserByEmail(email: String): User? {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_EMAIL} = ?"
        val selectionArgs = arrayOf(email)
        
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        return cursor.use { it.moveToFirst() }.let { if (it) cursorToUser(cursor) else null }
    }

    fun updateUser(user: User): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_USERNAME, user.username)
            put(DatabaseHelper.COLUMN_PHONE, user.phone)
            put(DatabaseHelper.COLUMN_STUDENT_ID, user.studentId)
            put(DatabaseHelper.COLUMN_AVATAR, user.avatar)
            put(DatabaseHelper.COLUMN_RATING, user.rating)
            put(DatabaseHelper.COLUMN_TRADE_COUNT, user.tradeCount)
        }
        
        val selection = "${DatabaseHelper.COLUMN_USER_ID} = ?"
        val selectionArgs = arrayOf(user.id)
        
        return db.update(DatabaseHelper.TABLE_USERS, values, selection, selectionArgs)
    }

    private fun cursorToUser(cursor: Cursor): User {
        return User(
            id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
            username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL)),
            phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE)),
            studentId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_ID)),
            avatar = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AVATAR)),
            rating = cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RATING)),
            tradeCount = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRADE_COUNT))
        )
    }
}
