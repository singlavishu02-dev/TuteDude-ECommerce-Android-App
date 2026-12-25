
package com.example.tutedudeecommerce.di

import android.content.Context
import androidx.room.Room
import com.example.tutedudeecommerce.data.FavoriteDao
import com.example.tutedudeecommerce.data.FavoriteDatabase
import com.example.tutedudeecommerce.data.FavoriteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFavoriteDatabase(
        @ApplicationContext context: Context
    ): FavoriteDatabase {
        return Room.databaseBuilder(
            context,
            FavoriteDatabase::class.java,
            "favorite_database"
        ).build()
    }

    @Provides
    fun provideFavoriteDao(
        database: FavoriteDatabase
    ): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    @Singleton
    fun provideFavoriteRepository(
        dao: FavoriteDao
    ): FavoriteRepository {
        return FavoriteRepository(dao)
    }
}
