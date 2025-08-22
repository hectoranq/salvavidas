package com.salvavidas.app.configuration
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
class ConfigDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "users.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE configuration (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customNumber TEXT,
                blueButtonMessage TEXT,
                messageStrategy TEXT
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS configuration")
            onCreate(db)
        }
    }

    fun insertConfiguration(customNumber: String, blueButtonMessage: String, messageStrategy: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("customNumber", customNumber)
            put("blueButtonMessage", blueButtonMessage)
            put("messageStrategy", messageStrategy)
        }
        val result = db.insert("configuration", null, values)
        db.close()
        return result != -1L
    }

    fun updateConfiguration(customNumber: String, newBlueButtonMessage: String, newMessageStrategy: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("blueButtonMessage", newBlueButtonMessage)
            put("messageStrategy", newMessageStrategy)
        }
        val result = db.update("configuration", values, "customNumber = ?", arrayOf(customNumber))
        db.close()
        return result > 0
    }

    fun getAllConfigurations(): List<Configuration> {
        val configurations = mutableListOf<Configuration>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT customNumber, blueButtonMessage, messageStrategy FROM configuration", null)

        if (cursor.moveToFirst()) {
            do {
                val customNumber = cursor.getString(cursor.getColumnIndexOrThrow("customNumber"))
                val blueButtonMessage = cursor.getString(cursor.getColumnIndexOrThrow("blueButtonMessage"))
                val messageStrategy = cursor.getString(cursor.getColumnIndexOrThrow("messageStrategy"))
                configurations.add(Configuration(customNumber, blueButtonMessage, messageStrategy))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return configurations
    }

    fun deleteConfigurationByCustomNumber(customNumber: String): Boolean {
        val db = writableDatabase
        val result = db.delete("configuration", "customNumber = ?", arrayOf(customNumber))
        db.close()
        return result > 0
    }
}

// Data class para representar la configuración
data class Configuration(
    val customNumber: String,
    val blueButtonMessage: String,
    val messageStrategy: String
)
