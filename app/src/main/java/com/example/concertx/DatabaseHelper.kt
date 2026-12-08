package com.example.concertx

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "concertx.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE Users (" +
                    "UserID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "Email TEXT, " +
                    "Username TEXT, " +
                    "PhoneNumber TEXT, " +
                    "Password TEXT)"
        )

        db.execSQL(
            "CREATE TABLE Concerts (" +
                    "ConcertID INTEGER PRIMARY KEY, " +
                    "Title TEXT, " +
                    "Artist TEXT, " +
                    "Venue TEXT, " +
                    "City TEXT, " +
                    "Latitude REAL, " +
                    "Longitude REAL, " +
                    "Date TEXT, " +
                    "Price INTEGER, " +
                    "Image TEXT, " +
                    "Description TEXT, " +
                    "Stock INTEGER)"
        )

        db.execSQL(
            "CREATE TABLE Transactions (" +
                    "TransactionID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "UserID INTEGER, " +
                    "ConcertID INTEGER, " +
                    "Quantity INTEGER, " +
                    "FOREIGN KEY (UserID) REFERENCES Users(UserID), " +
                    "FOREIGN KEY (ConcertID) REFERENCES Concerts(ConcertID))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Transactions")
        db.execSQL("DROP TABLE IF EXISTS Concerts")
        db.execSQL("DROP TABLE IF EXISTS Users")
        onCreate(db)
    }

    fun isUsernameTaken(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT UserID FROM Users WHERE Username = ?", arrayOf(username))
        val taken = cursor.count > 0
        cursor.close()
        return taken
    }

    fun insertUser(username: String, password: String, email: String, phone: String): Long {
        val values = ContentValues()
        values.put("Username", username)
        values.put("Password", password)
        values.put("Email", email)
        values.put("PhoneNumber", phone)
        return writableDatabase.insert("Users", null, values)
    }

    fun loginUser(username: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT UserID, Username, Email, PhoneNumber FROM Users WHERE Username = ? AND Password = ?",
            arrayOf(username, password)
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
        }
        cursor.close()
        return user
    }

    fun getUserById(userId: Int): User? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT UserID, Username, Email, PhoneNumber FROM Users WHERE UserID = ?",
            arrayOf(userId.toString())
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3)
            )
        }
        cursor.close()
        return user
    }
}
