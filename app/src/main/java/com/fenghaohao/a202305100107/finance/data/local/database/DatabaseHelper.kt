package com.fenghaohao.a202305100107.finance.data.local.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "campus_trade.db"
        private const val DATABASE_VERSION = 1

        // 用户表
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_PHONE = "phone"
        const val COLUMN_STUDENT_ID = "student_id"
        const val COLUMN_AVATAR = "avatar"
        const val COLUMN_RATING = "rating"
        const val COLUMN_TRADE_COUNT = "trade_count"
        const val COLUMN_CREATED_AT = "created_at"

        // 商品表
        const val TABLE_ITEMS = "items"
        const val COLUMN_ITEM_ID = "id"
        const val COLUMN_ITEM_TITLE = "title"
        const val COLUMN_ITEM_DESCRIPTION = "description"
        const val COLUMN_ITEM_PRICE = "price"
        const val COLUMN_ITEM_TYPE = "type"
        const val COLUMN_ITEM_CATEGORY = "category"
        const val COLUMN_ITEM_IMAGES = "images"
        const val COLUMN_ITEM_LOCATION = "location"
        const val COLUMN_ITEM_LATITUDE = "latitude"
        const val COLUMN_ITEM_LONGITUDE = "longitude"
        const val COLUMN_ITEM_PUBLISHER_ID = "publisher_id"
        const val COLUMN_ITEM_CONTACT = "contact"
        const val COLUMN_ITEM_STATUS = "status"
        const val COLUMN_ITEM_VIEW_COUNT = "view_count"
        const val COLUMN_ITEM_FAVORITE_COUNT = "favorite_count"
        const val COLUMN_ITEM_PUBLISH_TIME = "publish_time"
        const val COLUMN_ITEM_UPDATE_TIME = "update_time"

        // 收藏表
        const val TABLE_FAVORITES = "favorites"
        const val COLUMN_FAVORITE_ID = "id"
        const val COLUMN_FAVORITE_USER_ID = "user_id"
        const val COLUMN_FAVORITE_ITEM_ID = "item_id"
        const val COLUMN_FAVORITE_ADD_TIME = "add_time"
        const val COLUMN_FAVORITE_SYNCED = "synced"

        // 消息表
        const val TABLE_MESSAGES = "messages"
        const val COLUMN_MESSAGE_ID = "id"
        const val COLUMN_MESSAGE_SENDER_ID = "sender_id"
        const val COLUMN_MESSAGE_RECEIVER_ID = "receiver_id"
        const val COLUMN_MESSAGE_CONTENT = "content"
        const val COLUMN_MESSAGE_TYPE = "type"
        const val COLUMN_MESSAGE_STATUS = "status"
        const val COLUMN_MESSAGE_TIMESTAMP = "timestamp"
        const val COLUMN_MESSAGE_IS_READ = "is_read"

        // 会话表
        const val TABLE_CONVERSATIONS = "conversations"
        const val COLUMN_CONVERSATION_ID = "id"
        const val COLUMN_CONVERSATION_USER_ID = "user_id"
        const val COLUMN_CONVERSATION_PARTICIPANT_ID = "participant_id"
        const val COLUMN_CONVERSATION_LAST_MESSAGE_ID = "last_message_id"
        const val COLUMN_CONVERSATION_UNREAD_COUNT = "unread_count"
        const val COLUMN_CONVERSATION_UPDATE_TIME = "update_time"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 创建用户表
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID TEXT PRIMARY KEY,
                $COLUMN_USERNAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_PHONE TEXT,
                $COLUMN_STUDENT_ID TEXT,
                $COLUMN_AVATAR TEXT,
                $COLUMN_RATING REAL DEFAULT 5.0,
                $COLUMN_TRADE_COUNT INTEGER DEFAULT 0,
                $COLUMN_CREATED_AT INTEGER NOT NULL
            )
        """.trimIndent()

        // 创建商品表
        val createItemsTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ITEM_ID TEXT PRIMARY KEY,
                $COLUMN_ITEM_TITLE TEXT NOT NULL,
                $COLUMN_ITEM_DESCRIPTION TEXT NOT NULL,
                $COLUMN_ITEM_PRICE REAL,
                $COLUMN_ITEM_TYPE TEXT NOT NULL,
                $COLUMN_ITEM_CATEGORY TEXT NOT NULL,
                $COLUMN_ITEM_IMAGES TEXT,
                $COLUMN_ITEM_LOCATION TEXT NOT NULL,
                $COLUMN_ITEM_LATITUDE REAL,
                $COLUMN_ITEM_LONGITUDE REAL,
                $COLUMN_ITEM_PUBLISHER_ID TEXT NOT NULL,
                $COLUMN_ITEM_CONTACT TEXT NOT NULL,
                $COLUMN_ITEM_STATUS TEXT NOT NULL,
                $COLUMN_ITEM_VIEW_COUNT INTEGER DEFAULT 0,
                $COLUMN_ITEM_FAVORITE_COUNT INTEGER DEFAULT 0,
                $COLUMN_ITEM_PUBLISH_TIME INTEGER NOT NULL,
                $COLUMN_ITEM_UPDATE_TIME INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_ITEM_PUBLISHER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        // 创建收藏表
        val createFavoritesTable = """
            CREATE TABLE $TABLE_FAVORITES (
                $COLUMN_FAVORITE_ID TEXT PRIMARY KEY,
                $COLUMN_FAVORITE_USER_ID TEXT NOT NULL,
                $COLUMN_FAVORITE_ITEM_ID TEXT NOT NULL,
                $COLUMN_FAVORITE_ADD_TIME INTEGER NOT NULL,
                $COLUMN_FAVORITE_SYNCED INTEGER DEFAULT 0,
                UNIQUE($COLUMN_FAVORITE_USER_ID, $COLUMN_FAVORITE_ITEM_ID),
                FOREIGN KEY ($COLUMN_FAVORITE_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY ($COLUMN_FAVORITE_ITEM_ID) REFERENCES $TABLE_ITEMS($COLUMN_ITEM_ID)
            )
        """.trimIndent()

        // 创建消息表
        val createMessagesTable = """
            CREATE TABLE $TABLE_MESSAGES (
                $COLUMN_MESSAGE_ID TEXT PRIMARY KEY,
                $COLUMN_MESSAGE_SENDER_ID TEXT NOT NULL,
                $COLUMN_MESSAGE_RECEIVER_ID TEXT NOT NULL,
                $COLUMN_MESSAGE_CONTENT TEXT NOT NULL,
                $COLUMN_MESSAGE_TYPE TEXT NOT NULL,
                $COLUMN_MESSAGE_STATUS TEXT NOT NULL,
                $COLUMN_MESSAGE_TIMESTAMP INTEGER NOT NULL,
                $COLUMN_MESSAGE_IS_READ INTEGER DEFAULT 0,
                FOREIGN KEY ($COLUMN_MESSAGE_SENDER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY ($COLUMN_MESSAGE_RECEIVER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        // 创建会话表
        val createConversationsTable = """
            CREATE TABLE $TABLE_CONVERSATIONS (
                $COLUMN_CONVERSATION_ID TEXT PRIMARY KEY,
                $COLUMN_CONVERSATION_USER_ID TEXT NOT NULL,
                $COLUMN_CONVERSATION_PARTICIPANT_ID TEXT NOT NULL,
                $COLUMN_CONVERSATION_LAST_MESSAGE_ID TEXT,
                $COLUMN_CONVERSATION_UNREAD_COUNT INTEGER DEFAULT 0,
                $COLUMN_CONVERSATION_UPDATE_TIME INTEGER NOT NULL,
                UNIQUE($COLUMN_CONVERSATION_USER_ID, $COLUMN_CONVERSATION_PARTICIPANT_ID),
                FOREIGN KEY ($COLUMN_CONVERSATION_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY ($COLUMN_CONVERSATION_PARTICIPANT_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createItemsTable)
        db.execSQL(createFavoritesTable)
        db.execSQL(createMessagesTable)
        db.execSQL(createConversationsTable)

        // 创建索引
        db.execSQL("CREATE INDEX idx_items_publisher ON $TABLE_ITEMS($COLUMN_ITEM_PUBLISHER_ID)")
        db.execSQL("CREATE INDEX idx_items_type ON $TABLE_ITEMS($COLUMN_ITEM_TYPE)")
        db.execSQL("CREATE INDEX idx_items_category ON $TABLE_ITEMS($COLUMN_ITEM_CATEGORY)")
        db.execSQL("CREATE INDEX idx_items_publish_time ON $TABLE_ITEMS($COLUMN_ITEM_PUBLISH_TIME)")
        db.execSQL("CREATE INDEX idx_favorites_user ON $TABLE_FAVORITES($COLUMN_FAVORITE_USER_ID)")
        db.execSQL("CREATE INDEX idx_messages_sender ON $TABLE_MESSAGES($COLUMN_MESSAGE_SENDER_ID)")
        db.execSQL("CREATE INDEX idx_messages_receiver ON $TABLE_MESSAGES($COLUMN_MESSAGE_RECEIVER_ID)")
        db.execSQL("CREATE INDEX idx_conversations_user ON $TABLE_CONVERSATIONS($COLUMN_CONVERSATION_USER_ID)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONVERSATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }
}
