
package com.example.tutedudeecommerce

import android.os.Bundle
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddProductActivity : AppCompatActivity() {

    private lateinit var imageCount: TextView
    private lateinit var productName: EditText
    private lateinit var productDescription: EditText
    private lateinit var productPrice: EditText
    private lateinit var saveProductButton: Button

    private var selectedImageUris = listOf<Uri>()

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var productId: String? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { images ->

        selectedImageUris = images
        imageCount.text = "Selected Images: ${images.size}"

        if (images.size < 3) {
            Toast.makeText(
                this,
                "Please select at least 3 images",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                this,
                "Images selected successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        imageCount = findViewById(R.id.tvImageCount)
        productName = findViewById(R.id.etProductName)
        productDescription = findViewById(R.id.etProductDescription)
        productPrice = findViewById(R.id.etProductPrice)

        val selectImagesButton =
            findViewById<Button>(R.id.btnSelectImages)

        saveProductButton =
            findViewById(R.id.btnSaveProduct)

        productId = intent.getStringExtra("productId")

        if (productId != null) {

            productName.setText(intent.getStringExtra("productName"))
            productDescription.setText(
                intent.getStringExtra("productDescription")
            )
            productPrice.setText(intent.getStringExtra("productPrice"))

            productName.isEnabled = false
            productDescription.isEnabled = false
            productPrice.isEnabled = false

            saveProductButton.text = "Update Images"
        }

        selectImagesButton.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        saveProductButton.setOnClickListener {

            if (selectedImageUris.size < 3) {
                Toast.makeText(
                    this,
                    "Please select at least 3 images",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val currentUser = auth.currentUser

            if (currentUser == null) {
                Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            saveProductButton.isEnabled = false

            val savedImageNames = selectedImageUris.mapNotNull {
                saveImageLocally(it)
            }

            if (savedImageNames.size != selectedImageUris.size) {
                saveProductButton.isEnabled = true

                Toast.makeText(
                    this,
                    "Some images could not be saved",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            if (productId != null) {

                db.collection("products")
                    .document(productId!!)
                    .update(
                        mapOf(
                            "imageCount" to savedImageNames.size,
                            "imageFiles" to savedImageNames
                        )
                    )
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Product images updated successfully!",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    }
                    .addOnFailureListener { exception ->

                        saveProductButton.isEnabled = true

                        Toast.makeText(
                            this,
                            "Error: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

            } else {

                val name = productName.text.toString().trim()
                val description =
                    productDescription.text.toString().trim()
                val priceText = productPrice.text.toString().trim()
                val price = priceText.toDoubleOrNull()

                if (name.isEmpty() || description.isEmpty() ||
                    price == null || price <= 0
                ) {
                    saveProductButton.isEnabled = true

                    Toast.makeText(
                        this,
                        "Please enter valid product details",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                // Seller information
                val sellerName = currentUser.displayName
                    ?: currentUser.email?.substringBefore("@")
                    ?: "Seller"

                val sellerEmail =
                    currentUser.email ?: "Not available"

                // Product information
                val product = hashMapOf(
                    "name" to name,
                    "description" to description,
                    "price" to price,
                    "userId" to currentUser.uid,
                    "uploaderName" to sellerName,
                    "uploaderEmail" to sellerEmail,
                    "imageCount" to savedImageNames.size,
                    "imageFiles" to savedImageNames
                )

                db.collection("products")
                    .add(product)
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Product saved successfully!",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    }
                    .addOnFailureListener { exception ->

                        saveProductButton.isEnabled = true

                        Toast.makeText(
                            this,
                            "Error: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }
    }

    private fun saveImageLocally(uri: Uri): String? {
        return try {

            val folder = File(filesDir, "product_images")

            if (!folder.exists()) {
                folder.mkdirs()
            }

            val inputStream = contentResolver.openInputStream(uri)
                ?: return null

            val fileName = "${UUID.randomUUID()}.img"
            val imageFile = File(folder, fileName)

            inputStream.use { input ->
                FileOutputStream(imageFile).use { output ->
                    input.copyTo(output)
                }
            }

            fileName

        } catch (e: Exception) {
            null
        }
    }
}
