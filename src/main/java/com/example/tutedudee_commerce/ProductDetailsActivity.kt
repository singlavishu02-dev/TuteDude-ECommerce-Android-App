
package com.example.tutedudeecommerce

import android.os.Bundle
import android.graphics.BitmapFactory
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.example.tutedudeecommerce.data.FavoriteProduct
import com.example.tutedudeecommerce.viewmodel.FavoriteViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class ProductDetailsActivity : AppCompatActivity() {

    private val favoriteViewModel: FavoriteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        val productId = intent.getStringExtra("productId") ?: ""
        val productName = intent.getStringExtra("productName") ?: "Product"
        val productPrice = intent.getStringExtra("productPrice") ?: "N/A"
        val productDescription =
            intent.getStringExtra("productDescription") ?: ""

        val uploaderName =
            intent.getStringExtra("uploaderName") ?: "Not available"

        val uploaderEmail =
            intent.getStringExtra("uploaderEmail") ?: "Not available"

        val imageFiles =
            intent.getStringArrayListExtra("imageFiles") ?: arrayListOf()

        findViewById<TextView>(R.id.detailsProductName).text = productName

        findViewById<TextView>(R.id.detailsProductPrice).text =
            "Price: ₹$productPrice"

        findViewById<TextView>(R.id.detailsProductDescription).text =
            productDescription

        findViewById<TextView>(R.id.detailsUploaderName).text =
            "Seller: $uploaderName"

        findViewById<TextView>(R.id.detailsUploaderEmail).text =
            "Contact: $uploaderEmail"

        val imagesContainer =
            findViewById<LinearLayout>(R.id.detailsImagesContainer)

        for (imageName in imageFiles) {

            val imageFile = File(
                File(filesDir, "product_images"),
                imageName
            )

            if (imageFile.exists()) {

                val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)

                if (bitmap != null) {

                    val imageView = ImageView(this).apply {
                        setImageBitmap(bitmap)
                        scaleType = ImageView.ScaleType.CENTER_CROP

                        layoutParams = LinearLayout.LayoutParams(
                            250.dp(),
                            220.dp()
                        ).apply {
                            setMargins(5.dp(), 10.dp(), 5.dp(), 10.dp())
                        }
                    }

                    imagesContainer.addView(imageView)
                }
            }
        }

        val favoriteButton =
            findViewById<Button>(R.id.detailsFavoriteButton)

        favoriteButton.setOnClickListener {

            if (productId.isEmpty()) {
                Toast.makeText(
                    this,
                    "Product information missing!",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val favoriteProduct = FavoriteProduct(
                productId = productId,
                name = productName,
                price = productPrice,
                description = productDescription,
                imageFile = imageFiles.firstOrNull() ?: ""
            )

            favoriteViewModel.addFavorite(favoriteProduct)

            Toast.makeText(
                this,
                "$productName added to Favorites!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
