package com.urbanfixers.civiceye

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.urbanfixers.civiceye.databinding.LostFoundBinding
import java.util.*

class LostFoundActivity : AppCompatActivity() {
    private lateinit var binding: LostFoundBinding
    private var imageUri: Uri? = null
    private val PICK_IMAGE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LostFoundBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnUploadPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
        }

        binding.btnSubmitLostFound.setOnClickListener {
            imageUri?.let { uri ->
                uploadImageToFirebase(uri) { imageUrl ->
                    saveLostFound(
                        FirebaseAuth.getInstance().currentUser?.uid ?: "",
                        imageUrl,
                        binding.etDescription.text.toString(),
                        binding.etLocation.text.toString(),
                        binding.toggleLostFound.isChecked // true = found, false = lost
                    )
                    Toast.makeText(this, "Submitted!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } ?: Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            binding.imgPreview.setImageURI(imageUri)
        }
    }

    private fun uploadImageToFirebase(uri: Uri, onSuccess: (String) -> Unit) {
        val storageRef = FirebaseStorage.getInstance().reference.child("lostfound/${UUID.randomUUID()}.jpg")
        storageRef.putFile(uri)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    onSuccess(downloadUri.toString())
                }
            }
    }

    private fun saveLostFound(userId: String, imageUrl: String, description: String, location: String, isFound: Boolean) {
        val item = hashMapOf(
            "userId" to userId,
            "imageUrl" to imageUrl,
            "description" to description,
            "location" to location,
            "isFound" to isFound,
            "timestamp" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance().collection("lost_found").add(item)
    }
} 