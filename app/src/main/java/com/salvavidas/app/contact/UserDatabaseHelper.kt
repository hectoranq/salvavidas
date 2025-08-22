package com.salvavidas.app.contact

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "users.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                phone TEXT,
                buttonColor TEXT
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    fun insertUser(name: String, phone: String, buttonColor: String): Boolean {
        val db = writableDatabase



        val values = ContentValues().apply {
            put("name", name)
            put("phone", phone)
            put("buttonColor", buttonColor)
        }
        val result = db.insert("users", null, values)
        db.close()
        return result != -1L
    }

    fun customNumberExists(customNumber: String, buttonColor: String): Boolean {
        val db = readableDatabase
        val query = """
        SELECT COUNT(*) 
        FROM users 
        WHERE phone = ? 
        AND buttonColor = ?
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(customNumber, buttonColor))
        var exists = false

        if (cursor.moveToFirst()) {
            exists = cursor.getInt(0) > 0
        }

        cursor.close()
        db.close()
        return exists
    }

    fun updateButtonColorByPhone(phone: String, newButtonColor: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("buttonColor", newButtonColor)
        }
        val result = db.update("users", values, "phone = ?", arrayOf(phone))
        db.close()
        return result > 0
    }

    fun getAllContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT name, phone, buttonColor FROM users", null)

        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val buttonColor = cursor.getString(cursor.getColumnIndexOrThrow("buttonColor"))
                contacts.add(Contact(name, phone, buttonColor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return contacts
    }

    fun getContactsByColor(color: String): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val db = readableDatabase
        val query = "SELECT name, phone, buttonColor FROM users WHERE buttonColor = ?"
        val cursor = db.rawQuery(query, arrayOf(color))

        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                val buttonColor = cursor.getString(cursor.getColumnIndexOrThrow("buttonColor"))
                contacts.add(Contact(name, phone, buttonColor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return contacts
    }

    fun deleteContactByPhone(phone: String, buttonColor: String): Boolean {
        val db = writableDatabase
        val result = db.delete(
            "users",
            "phone = ? AND buttonColor = ?",
            arrayOf(phone, buttonColor)
        )
        db.close()
        return result > 0
    }

}
