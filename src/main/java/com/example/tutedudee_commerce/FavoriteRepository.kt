package com.example.tutedudeecommerce.data

class FavoriteRepository(
    private val favoriteDao: FavoriteDao
) {

    suspend fun addFavorite(product: FavoriteProduct) {
        favoriteDao.addFavorite(product)
    }

    suspend fun removeFavorite(product: FavoriteProduct) {
        favoriteDao.removeFavorite(product)
    }

    suspend fun getAllFavorites(): List<FavoriteProduct> {
        return favoriteDao.getAllFavorites()
    }

    suspend fun isFavorite(id: String): Boolean {
        return favoriteDao.isFavorite(id)
    }
}