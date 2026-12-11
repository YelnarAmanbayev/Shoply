package com.shoply.shopping

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ShopDatabase(context: Context) :
    SQLiteOpenHelper(context, "shoply.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE products(id INTEGER PRIMARY KEY, name TEXT, category TEXT, description TEXT, price INTEGER, emoji TEXT)")
        db.execSQL("CREATE TABLE favorites(product_id INTEGER PRIMARY KEY)")
        db.execSQL("CREATE TABLE cart(product_id INTEGER PRIMARY KEY, quantity INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, created_at TEXT, total INTEGER)")
        db.execSQL("CREATE TABLE order_items(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, product_id INTEGER, quantity INTEGER, price INTEGER)")
        val items = listOf(
            arrayOf("Беспроводные наушники", "Электроника", "Комфортное звучание и удобная посадка на каждый день.", "18990", "product_headphones"),
            arrayOf("Смарт-часы", "Электроника", "Контролируйте активность, уведомления и повседневные задачи.", "24990", "product_watch"),
            arrayOf("Портативная колонка", "Электроника", "Компактная колонка для музыки дома и на прогулке.", "15990", "product_speaker"),
            arrayOf("Кроссовки Urban", "Одежда", "Универсальные кроссовки для городского образа.", "21990", "product_sneakers"),
            arrayOf("Худи Basic", "Одежда", "Мягкое худи свободного кроя.", "12990", "product_hoodie"),
            arrayOf("Рюкзак City", "Аксессуары", "Вместительный рюкзак для учёбы и поездок.", "9990", "product_backpack"),
            arrayOf("Солнцезащитные очки", "Аксессуары", "Лаконичный аксессуар для повседневного стиля.", "7990", "product_sunglasses"),
            arrayOf("Кофейная кружка", "Для дома", "Керамическая кружка для любимых напитков.", "3990", "product_mug"),
            arrayOf("Настольная лампа", "Для дома", "Минималистичная лампа для рабочего пространства.", "8990", "product_lamp"),
            arrayOf("Фитнес-коврик", "Спорт", "Нескользящий коврик для домашних тренировок.", "6990", "product_mat")
        )
        items.forEachIndexed { index, item ->
            val values = ContentValues().apply {
                put("id", index + 1)
                put("name", item[0])
                put("category", item[1])
                put("description", item[2])
                put("price", item[3].toInt())
                put("emoji", item[4])
            }
            db.insert("products", null, values)
        }
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            val images = listOf(
                "product_headphones",
                "product_watch",
                "product_speaker",
                "product_sneakers",
                "product_hoodie",
                "product_backpack",
                "product_sunglasses",
                "product_mug",
                "product_lamp",
                "product_mat"
            )

            images.forEachIndexed { index, image ->
                db.execSQL(
                    "UPDATE products SET emoji=? WHERE id=?",
                    arrayOf(image, index + 1)
                )
            }
        }
    }

    fun getProducts(search: String = "", category: String = "Все", favoritesOnly: Boolean = false): List<Product> {
        val result = mutableListOf<Product>()
        val sql = StringBuilder("SELECT p.*, CASE WHEN f.product_id IS NULL THEN 0 ELSE 1 END AS favorite FROM products p LEFT JOIN favorites f ON p.id=f.product_id")
        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (search.isNotBlank()) { conditions.add("(p.name LIKE ? OR p.category LIKE ?)"); args.add("%$search%"); args.add("%$search%") }
        if (category != "Все") { conditions.add("p.category=?"); args.add(category) }
        if (favoritesOnly) conditions.add("f.product_id IS NOT NULL")
        if (conditions.isNotEmpty()) sql.append(" WHERE ").append(conditions.joinToString(" AND "))
        sql.append(" ORDER BY p.name")
        readableDatabase.rawQuery(sql.toString(), args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) result.add(
                Product(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getInt(4),
                    cursor.getString(5),
                    cursor.getInt(6) == 1
                )
            )
        }
        return result
    }

    fun getCart(): List<Product> {
        val result = mutableListOf<Product>()
        val sql = "SELECT p.*, c.quantity FROM products p INNER JOIN cart c ON p.id=c.product_id ORDER BY p.name"
        readableDatabase.rawQuery(sql, null).use { cursor ->
            while (cursor.moveToNext()) result.add(
                Product(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getInt(4),
                    cursor.getString(5),
                    quantity = cursor.getInt(6)
                )
            )
        }
        return result
    }

    fun toggleFavorite(productId: Int) {
        val db = writableDatabase
        val exists = db.rawQuery("SELECT product_id FROM favorites WHERE product_id=?", arrayOf(productId.toString())).use { it.moveToFirst() }
        if (exists) db.delete("favorites", "product_id=?", arrayOf(productId.toString()))
        else db.insert("favorites", null, ContentValues().apply { put("product_id", productId) })
    }

    fun addToCart(productId: Int) {
        val db = writableDatabase
        val updated = db.compileStatement("UPDATE cart SET quantity=quantity+1 WHERE product_id=?").apply { bindLong(1, productId.toLong()) }.executeUpdateDelete()
        if (updated == 0) db.insert("cart", null, ContentValues().apply { put("product_id", productId); put("quantity", 1) })
    }

    fun changeQuantity(productId: Int, delta: Int) {
        val db = writableDatabase
        db.execSQL("UPDATE cart SET quantity=quantity+? WHERE product_id=?", arrayOf(delta, productId))
        db.delete("cart", "quantity<=0", null)
    }

    fun createOrder(): Boolean {
        val db = writableDatabase
        val items = getCart()
        if (items.isEmpty()) return false
        val total = items.sumOf { it.price * it.quantity }
        val orderId: Long
        db.beginTransaction()
        try {
            val values = ContentValues().apply { put("created_at", SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(
                Date()
            )); put("total", total) }
            orderId = db.insert("orders", null, values)
            items.forEach { item ->
                val row = ContentValues().apply { put("order_id", orderId); put("product_id", item.id); put("quantity", item.quantity); put("price", item.price) }
                db.insert("order_items", null, row)
            }
            db.delete("cart", null, null)
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        return true
    }

    fun getOrders(): List<String> {
        val result = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT id, created_at, total FROM orders ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add("Заказ №${cursor.getInt(0)} • ${cursor.getString(1)} • ${cursor.getInt(2)} ₸")
        }
        return result
    }
}