package com.example.concertx.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "concertx.db", null, 1) {

    private val concertColumns =
        "ConcertID, Title, Artist, Venue, City, Latitude, Longitude, Date, Price, Image, Description, Stock"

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

    fun insertConcertIfNotExist(concert: Concert) {
        val db = writableDatabase
        val cursor = db.rawQuery(
            "SELECT ConcertID FROM Concerts WHERE ConcertID = ?",
            arrayOf(concert.id.toString())
        )
        val exist = cursor.count > 0
        cursor.close()
        if (exist) {
            return
        }

        val values = ContentValues()
        values.put("ConcertID", concert.id)
        values.put("Title", concert.title)
        values.put("Artist", concert.artist)
        values.put("Venue", concert.venue)
        values.put("City", concert.city)
        values.put("Latitude", concert.latitude)
        values.put("Longitude", concert.longitude)
        values.put("Date", concert.date)
        values.put("Price", concert.price)
        values.put("Image", concert.image)
        values.put("Description", concert.description)
        values.put("Stock", concert.stock)
        db.insert("Concerts", null, values)
    }

    fun getAllConcerts(): List<Concert> {
        val list = ArrayList<Concert>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $concertColumns FROM Concerts ORDER BY ConcertID", null)
        while (cursor.moveToNext()) {
            list.add(cursorToConcert(cursor))
        }
        cursor.close()
        return list
    }

    fun getConcertById(concertId: Int): Concert? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $concertColumns FROM Concerts WHERE ConcertID = ?",
            arrayOf(concertId.toString())
        )
        var concert: Concert? = null
        if (cursor.moveToFirst()) {
            concert = cursorToConcert(cursor)
        }
        cursor.close()
        return concert
    }

    fun searchConcerts(keyword: String): List<Concert> {
        val list = ArrayList<Concert>()

        val safe = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        val pattern = "%$safe%"

        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $concertColumns FROM Concerts " +
                    "WHERE Title LIKE ? ESCAPE '\\' " +
                    "OR Artist LIKE ? ESCAPE '\\' " +
                    "OR City LIKE ? ESCAPE '\\' " +
                    "ORDER BY ConcertID",
            arrayOf(pattern, pattern, pattern)
        )
        while (cursor.moveToNext()) {
            list.add(cursorToConcert(cursor))
        }
        cursor.close()
        return list
    }

    fun buyTicket(userId: Int, concertId: Int, quantity: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues()
            values.put("UserID", userId)
            values.put("ConcertID", concertId)
            values.put("Quantity", quantity)
            val result = db.insert("Transactions", null, values)
            if (result == -1L) {
                return false
            }

            db.execSQL(
                "UPDATE Concerts SET Stock = Stock - ? WHERE ConcertID = ?",
                arrayOf<Any>(quantity, concertId)
            )

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    fun getTransactionsByUser(userId: Int): List<TransactionItem> {
        val list = ArrayList<TransactionItem>()
        val cursor = readableDatabase.rawQuery(
            "SELECT t.TransactionID, t.ConcertID, c.Title, c.Venue, c.Date, c.Image, t.Quantity " +
                    "FROM Transactions t JOIN Concerts c ON t.ConcertID = c.ConcertID " +
                    "WHERE t.UserID = ? ORDER BY t.TransactionID DESC",
            arrayOf(userId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(
                TransactionItem(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getInt(6)
                )
            )
        }
        cursor.close()
        return list
    }

    fun updateTransactionQuantity(transactionId: Int, quantity: Int): Int {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cursor = db.rawQuery(
                "SELECT ConcertID, Quantity FROM Transactions WHERE TransactionID = ?",
                arrayOf(transactionId.toString())
            )
            if (!cursor.moveToFirst()) {
                cursor.close()
                return 0
            }
            val concertId = cursor.getInt(0)
            val oldQuantity = cursor.getInt(1)
            cursor.close()

            var stock = 0
            val stockCursor = db.rawQuery(
                "SELECT Stock FROM Concerts WHERE ConcertID = ?",
                arrayOf(concertId.toString())
            )
            if (stockCursor.moveToFirst()) {
                stock = stockCursor.getInt(0)
            }
            stockCursor.close()

            val difference = quantity - oldQuantity
            if (difference > stock) {
                return -1
            }

            db.execSQL(
                "UPDATE Transactions SET Quantity = ? WHERE TransactionID = ?",
                arrayOf<Any>(quantity, transactionId)
            )
            db.execSQL(
                "UPDATE Concerts SET Stock = Stock - ? WHERE ConcertID = ?",
                arrayOf<Any>(difference, concertId)
            )

            db.setTransactionSuccessful()
            return 1
        } catch (e: Exception) {
            return 0
        } finally {
            db.endTransaction()
        }
    }

    fun deleteTransaction(transactionId: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cursor = db.rawQuery(
                "SELECT ConcertID, Quantity FROM Transactions WHERE TransactionID = ?",
                arrayOf(transactionId.toString())
            )
            if (!cursor.moveToFirst()) {
                cursor.close()
                return false
            }
            val concertId = cursor.getInt(0)
            val quantity = cursor.getInt(1)
            cursor.close()

            db.delete("Transactions", "TransactionID = ?", arrayOf(transactionId.toString()))
            db.execSQL(
                "UPDATE Concerts SET Stock = Stock + ? WHERE ConcertID = ?",
                arrayOf<Any>(quantity, concertId)
            )

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            return false
        } finally {
            db.endTransaction()
        }
    }

    private fun cursorToConcert(cursor: Cursor): Concert {
        return Concert(
            cursor.getInt(0),
            cursor.getString(1),
            cursor.getString(2),
            cursor.getString(3),
            cursor.getString(4),
            cursor.getDouble(5),
            cursor.getDouble(6),
            cursor.getString(7),
            cursor.getInt(8),
            cursor.getString(9),
            cursor.getString(10),
            cursor.getInt(11)
        )
    }
}