package com.shoply.shopping

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val price: Int,
    val imageName: String,
    var isFavorite: Boolean = false,
    var quantity: Int = 0
)
