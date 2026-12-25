
package com.example.tutedudeecommerce

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File

data class ProductItem(
    val productId: String,
    val name: String,
    val description: String,
    val price: String,
    val imageFiles: List<String>,
    val uploaderName: String = "Not available",
    val uploaderEmail: String = "Not available"
)

class ProductAdapter(
    private val context: Context,
    private val products: List<ProductItem>,
    private val onFavoriteClick: (ProductItem) -> Unit,
    private val onUpdateImagesClick: (ProductItem) -> Unit,
    private val onProductClick: (ProductItem) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(val card: LinearLayout) :
        RecyclerView.ViewHolder(card)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15.dp(), 15.dp(), 15.dp(), 15.dp())

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 18.dp().toFloat()
            }

            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        return ProductViewHolder(card)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {

        val product = products[position]
        val card = holder.card

        card.removeAllViews()

        card.setOnClickListener {
            onProductClick(product)
        }

        val imageRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        for (imageName in product.imageFiles) {

            val imageFile = File(
                File(context.filesDir, "product_images"),
                imageName
            )

            if (imageFile.exists()) {

                val bitmap = BitmapFactory.decodeFile(
                    imageFile.absolutePath
                )

                if (bitmap != null) {

                    val imageView = ImageView(context).apply {
                        setImageBitmap(bitmap)
                        scaleType = ImageView.ScaleType.CENTER_CROP

                        layoutParams = LinearLayout.LayoutParams(
                            0,
                            120.dp(),
                            1f
                        ).apply {
                            setMargins(
                                4.dp(),
                                4.dp(),
                                4.dp(),
                                4.dp()
                            )
                        }

                        setOnClickListener {
                            onProductClick(product)
                        }
                    }

                    imageRow.addView(imageView)
                }
            }
        }

        card.addView(imageRow)

        val nameText = TextView(context).apply {
            text = product.name
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
            setPadding(5.dp(), 12.dp(), 5.dp(), 5.dp())

            setOnClickListener {
                onProductClick(product)
            }
        }

        card.addView(nameText)

        val priceText = TextView(context).apply {
            text = "Price: ₹${product.price}"
            textSize = 18f
            setTextColor(Color.rgb(103, 58, 183))
            setPadding(5.dp(), 5.dp(), 5.dp(), 5.dp())
        }

        card.addView(priceText)

        val descriptionText = TextView(context).apply {
            text = product.description
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(5.dp(), 5.dp(), 5.dp(), 10.dp())
        }

        card.addView(descriptionText)

        val favoriteButton = Button(context).apply {
            text = "❤️ Add to Favorites"

            setOnClickListener {
                onFavoriteClick(product)
            }
        }

        card.addView(favoriteButton)

        val updateButton = Button(context).apply {
            text = "Update Images"

            setOnClickListener {
                onUpdateImagesClick(product)
            }
        }

        card.addView(updateButton)
    }

    override fun getItemCount(): Int = products.size

    private fun Int.dp(): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
}
