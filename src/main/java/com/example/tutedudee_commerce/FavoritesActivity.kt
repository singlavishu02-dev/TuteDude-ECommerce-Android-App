
package com.example.tutedudeecommerce

import android.os.Bundle
import android.graphics.BitmapFactory
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.tutedudeecommerce.data.FavoriteProduct
import com.example.tutedudeecommerce.viewmodel.FavoriteViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class FavoritesActivity : AppCompatActivity() {

    private lateinit var favoritesContainer: LinearLayout
    private lateinit var tvEmptyFavorites: TextView

    private val favoriteViewModel: FavoriteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        favoritesContainer = findViewById(R.id.favoritesContainer)
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites)

        val btnBackHome = findViewById<Button>(R.id.btnBackHome)

        btnBackHome.setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                favoriteViewModel.favorites.collect { favorites ->
                    displayFavorites(favorites)
                }
            }
        }

        favoriteViewModel.loadFavorites()
    }

    private fun displayFavorites(favorites: List<FavoriteProduct>) {

        favoritesContainer.removeAllViews()

        if (favorites.isEmpty()) {
            tvEmptyFavorites.visibility = View.VISIBLE
            return
        }

        tvEmptyFavorites.visibility = View.GONE

        for (product in favorites) {
            addFavoriteCard(product)
        }
    }

    private fun addFavoriteCard(product: FavoriteProduct) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        // Product Image
        if (product.imageFile.isNotEmpty()) {

            val imageFile = File(
                File(filesDir, "product_images"),
                product.imageFile
            )

            if (imageFile.exists()) {

                val bitmap = BitmapFactory.decodeFile(
                    imageFile.absolutePath
                )

                if (bitmap != null) {

                    val imageView = ImageView(this).apply {
                        setImageBitmap(bitmap)
                        scaleType = ImageView.ScaleType.FIT_CENTER

                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            220
                        )
                    }

                    card.addView(imageView)
                }
            }
        }

        // Product Name
        val name = TextView(this).apply {
            text = product.name
            textSize = 20f
            setTextColor(android.graphics.Color.BLACK)
            setPadding(0, 12, 0, 6)
        }

        card.addView(name)

        // Product Price
        val price = TextView(this).apply {
            text = "Price: ₹${product.price}"
            textSize = 17f
            setTextColor(android.graphics.Color.DKGRAY)
        }

        card.addView(price)

        // Product Description
        val description = TextView(this).apply {
            text = product.description
            textSize = 15f
            setTextColor(android.graphics.Color.GRAY)
            setPadding(0, 6, 0, 10)
        }

        card.addView(description)

        // Remove Button
        val removeButton = Button(this).apply {

            text = "REMOVE FROM FAVORITES"
            setBackgroundColor(
                android.graphics.Color.rgb(233, 30, 99)
            )
            setTextColor(android.graphics.Color.WHITE)

            setOnClickListener {

                favoriteViewModel.removeFavorite(product)

                Toast.makeText(
                    this@FavoritesActivity,
                    "Removed from Favorites",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        card.addView(removeButton)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        cardParams.bottomMargin = 20

        favoritesContainer.addView(card, cardParams)
    }
}
