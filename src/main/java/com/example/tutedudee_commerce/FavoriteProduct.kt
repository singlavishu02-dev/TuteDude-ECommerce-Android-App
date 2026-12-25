package com.example.tutedudeecommerce.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_products")
data class FavoriteProduct(
    @PrimaryKey
    val productId: String,
    val name: String,
    val price: String,
    val description: String,
    val imageFile: String
)