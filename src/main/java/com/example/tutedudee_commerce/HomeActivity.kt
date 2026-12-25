
package com.example.tutedudeecommerce

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.activity.viewModels
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.tutedudeecommerce.data.FavoriteProduct
import com.example.tutedudeecommerce.viewmodel.FavoriteViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var productsRecyclerView: RecyclerView

    private val productList = mutableListOf<ProductItem>()
    private lateinit var productAdapter: ProductAdapter

    private val favoriteViewModel: FavoriteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        productsRecyclerView = findViewById(R.id.productsRecyclerView)

        productAdapter = ProductAdapter(
            this,
            productList,

            onFavoriteClick = { product ->
                val favoriteProduct = FavoriteProduct(
                    productId = product.productId,
                    name = product.name,
                    price = product.price,
                    description = product.description,
                    imageFile = product.imageFiles.firstOrNull() ?: ""
                )

                favoriteViewModel.addFavorite(favoriteProduct)

                Toast.makeText(
                    this,
                    "${product.name} added to Favorites!",
                    Toast.LENGTH_SHORT
                ).show()
            },

            onUpdateImagesClick = { product ->
                val intent = Intent(this, AddProductActivity::class.java)
                intent.putExtra("productId", product.productId)
                intent.putExtra("productName", product.name)
                intent.putExtra("productDescription", product.description)
                intent.putExtra("productPrice", product.price)
                startActivity(intent)
            },

            onProductClick = { product ->
                val intent = Intent(
                    this,
                    ProductDetailsActivity::class.java
                )

                intent.putExtra("productId", product.productId)
                intent.putExtra("productName", product.name)
                intent.putExtra("productPrice", product.price)
                intent.putExtra("productDescription", product.description)
                intent.putExtra("uploaderName", product.uploaderName)
                intent.putExtra("uploaderEmail", product.uploaderEmail)

                intent.putStringArrayListExtra(
                    "imageFiles",
                    ArrayList(product.imageFiles)
                )

                startActivity(intent)
            }
        )

        productsRecyclerView.layoutManager = LinearLayoutManager(this)
        productsRecyclerView.adapter = productAdapter
        productsRecyclerView.isNestedScrollingEnabled = true
        productsRecyclerView.setHasFixedSize(false)
        productsRecyclerView.overScrollMode = RecyclerView.OVER_SCROLL_ALWAYS

        val addProductButton = findViewById<Button>(R.id.btnAddProduct)
        val logoutButton = findViewById<Button>(R.id.btnLogout)
        val favoritesButton = findViewById<Button>(R.id.btnViewFavorites)

        addProductButton.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        favoritesButton.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }

        logoutButton.setOnClickListener {
            auth.signOut()

            Toast.makeText(
                this,
                "Logged out successfully!",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {

        db.collection("products")
            .get()
            .addOnSuccessListener { result ->

                productList.clear()

                val currentUser = auth.currentUser

                val sellerName = currentUser?.displayName
                    ?: currentUser?.email?.substringBefore("@")
                    ?: "Seller"

                val sellerEmail = currentUser?.email ?: "Not available"

                for (document in result) {

                    val name =
                        document.getString("name") ?: "Unnamed Product"

                    val description =
                        document.getString("description") ?: ""

                    val price =
                        document.get("price")?.toString() ?: "N/A"

                    val imageFiles =
                        (document.get("imageFiles") as? List<*>)
                            ?.mapNotNull { it as? String }
                            ?: emptyList()

                    // Check whether this product belongs to current user
                    val isMyProduct =
                        document.getString("userId") == currentUser?.uid

                    // Fill missing seller details for old products
                    val updates = hashMapOf<String, Any>()

                    if (isMyProduct) {

                        if (document.getString("uploaderName").isNullOrBlank()) {
                            updates["uploaderName"] = sellerName
                        }

                        if (document.getString("uploaderEmail").isNullOrBlank()) {
                            updates["uploaderEmail"] = sellerEmail
                        }

                        if (updates.isNotEmpty()) {
                            document.reference.update(updates)
                        }
                    }

                    val uploaderName =
                        document.getString("uploaderName")
                            ?: if (isMyProduct) sellerName else "Not available"

                    val uploaderEmail =
                        document.getString("uploaderEmail")
                            ?: if (isMyProduct) sellerEmail else "Not available"

                    val product = ProductItem(
                        productId = document.id,
                        name = name,
                        description = description,
                        price = price,
                        imageFiles = imageFiles,
                        uploaderName = uploaderName,
                        uploaderEmail = uploaderEmail
                    )

                    productList.add(product)
                }

                productAdapter.notifyDataSetChanged()

                if (productList.isEmpty()) {
                    Toast.makeText(
                        this,
                        "No products available yet.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
