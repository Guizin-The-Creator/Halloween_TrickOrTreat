package com.example.halloween.repository

import android.content.ContentValues
import com.example.halloween.data.HalloweenDatabase
import com.example.halloween.models.House
import com.example.halloween.models.Candy

class HalloweenRepository(private val db: HalloweenDatabase) {

    // ========== HOUSE OPERATIONS ==========

    fun insertHouse(house: House): Long {
        val values = ContentValues().apply {
            put("name", house.name)
            put("address", house.address)
            put("scare_level", house.scareLevel)
            put("visited_at", house.visitedAt)
        }
        return db.writableDatabase.insert("house", null, values)
    }

    fun getAllHouses(): List<House> {
        val houses = mutableListOf<House>()
        val cursor = db.readableDatabase.query(
            "house",
            null,
            null,
            null,
            null,
            null,
            "visited_at DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val houseId = it.getLong(it.getColumnIndexOrThrow("id"))
                houses.add(
                    House(
                        id = houseId,
                        name = it.getString(it.getColumnIndexOrThrow("name")),
                        address = it.getString(it.getColumnIndexOrThrow("address")) ?: "",
                        scareLevel = it.getInt(it.getColumnIndexOrThrow("scare_level")),
                        visitedAt = it.getLong(it.getColumnIndexOrThrow("visited_at")),
                        candies = getCandiesByHouseId(houseId)
                    )
                )
            }
        }
        return houses
    }

    fun deleteHouse(houseId: Long): Int {
        return db.writableDatabase.delete("house", "id = ?", arrayOf(houseId.toString()))
    }

    // ========== CANDY OPERATIONS ==========

    fun insertCandy(candy: Candy): Long {
        val values = ContentValues().apply {
            put("house_id", candy.houseId)
            put("type", candy.type)
            put("qty", candy.qty)
        }
        return db.writableDatabase.insert("candy", null, values)
    }

    fun getCandiesByHouseId(houseId: Long): List<Candy> {
        val candies = mutableListOf<Candy>()
        val cursor = db.readableDatabase.query(
            "candy",
            null,
            "house_id = ?",
            arrayOf(houseId.toString()),
            null,
            null,
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                candies.add(
                    Candy(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        houseId = it.getLong(it.getColumnIndexOrThrow("house_id")),
                        type = it.getString(it.getColumnIndexOrThrow("type")),
                        qty = it.getInt(it.getColumnIndexOrThrow("qty"))
                    )
                )
            }
        }
        return candies
    }

    // ========== STATISTICS ==========

    fun getTotalCandies(): Int {
        val cursor = db.readableDatabase.rawQuery(
            "SELECT SUM(qty) as total FROM candy",
            null
        )
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun getMostGenerousHouses(limit: Int = 5): List<Pair<House, Int>> {
        val query = """
            SELECT h.*, COALESCE(SUM(c.qty), 0) as total_candies
            FROM house h
            LEFT JOIN candy c ON h.id = c.house_id
            GROUP BY h.id
            ORDER BY total_candies DESC
            LIMIT ?
        """

        val result = mutableListOf<Pair<House, Int>>()
        val cursor = db.readableDatabase.rawQuery(query, arrayOf(limit.toString()))

        cursor.use {
            while (it.moveToNext()) {
                val houseId = it.getLong(it.getColumnIndexOrThrow("id"))
                val house = House(
                    id = houseId,
                    name = it.getString(it.getColumnIndexOrThrow("name")),
                    address = it.getString(it.getColumnIndexOrThrow("address")) ?: "",
                    scareLevel = it.getInt(it.getColumnIndexOrThrow("scare_level")),
                    visitedAt = it.getLong(it.getColumnIndexOrThrow("visited_at")),
                    candies = getCandiesByHouseId(houseId)
                )
                val totalCandies = it.getInt(it.getColumnIndexOrThrow("total_candies"))
                result.add(Pair(house, totalCandies))
            }
        }
        return result
    }

    // ========== UPDATE OPERATIONS ==========

    fun updateHouse(house: House): Int {
        val values = ContentValues().apply {
            put("name", house.name)
            put("address", house.address)
            put("scare_level", house.scareLevel)
            put("visited_at", house.visitedAt)
        }
        val rowsAffected = db.writableDatabase.update(
            "house",
            values,
            "id = ?",
            arrayOf(house.id.toString())
        )
        android.util.Log.d("HalloweenDB", "🔄 Casa atualizada: ${house.name} | Linhas afetadas: $rowsAffected")
        return rowsAffected
    }

    fun updateCandy(candy: Candy): Int {
        val values = ContentValues().apply {
            put("house_id", candy.houseId)
            put("type", candy.type)
            put("qty", candy.qty)
        }
        val rowsAffected = db.writableDatabase.update(
            "candy",
            values,
            "id = ?",
            arrayOf(candy.id.toString())
        )
        android.util.Log.d("HalloweenDB", "🔄 Doce atualizado: ${candy.type} | Linhas afetadas: $rowsAffected")
        return rowsAffected
    }

    fun deleteCandy(candyId: Long): Int {
        return db.writableDatabase.delete("candy", "id = ?", arrayOf(candyId.toString()))
    }
}