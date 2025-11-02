package com.example.halloween.data


import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class HalloweenDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "halloween.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Criar tabela house
        db.execSQL("""
            CREATE TABLE house (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                address TEXT,
                scare_level INTEGER CHECK (scare_level BETWEEN 0 AND 5),
                visited_at INTEGER
            )
        """)

        // Criar tabela candy
        db.execSQL("""
            CREATE TABLE candy (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                house_id INTEGER NOT NULL,
                type TEXT NOT NULL,
                qty INTEGER DEFAULT 1,
                FOREIGN KEY (house_id) REFERENCES house(id) ON DELETE CASCADE
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS candy")
        db.execSQL("DROP TABLE IF EXISTS house")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }
}