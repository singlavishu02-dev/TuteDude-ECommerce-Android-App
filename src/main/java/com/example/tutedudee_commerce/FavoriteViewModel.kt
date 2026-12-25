
package com.example.tutedudeecommerce.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tutedudeecommerce.data.FavoriteProduct
import com.example.tutedudeecommerce.data.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val repository: FavoriteRepository
) : ViewModel() {

    private val _favorites =
        MutableStateFlow<List<FavoriteProduct>>(emptyList())

    val favorites: StateFlow<List<FavoriteProduct>> = _favorites

    fun loadFavorites() {
        viewModelScope.launch {
            _favorites.value = repository.getAllFavorites()
        }
    }

    fun addFavorite(product: FavoriteProduct) {
        viewModelScope.launch {
            repository.addFavorite(product)
            loadFavorites()
        }
    }

    fun removeFavorite(product: FavoriteProduct) {
        viewModelScope.launch {
            repository.removeFavorite(product)
            loadFavorites()
        }
    }
}
