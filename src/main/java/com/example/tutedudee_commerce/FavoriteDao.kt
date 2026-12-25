package com.example.tutedudeecommerce.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(product: FavoriteProduct)

    @Delete
    suspend fun removeFavorite(product: FavoriteProduct)

    @Query("SELECT * FROM favorite_products")
    suspend fun getAllFavorites(): List<FavoriteProduct>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_products WHERE productId = :id)")
    suspend fun isFavorite(id: String): Boolean
}