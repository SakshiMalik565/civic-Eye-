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
import com.urbanfixers.civiceye.databinding.ReportIssueBinding
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.*
import okhttp3.MediaType.Companion.toMediaType
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.os.Build
import android.util.Base64
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import android.content.Context

class ReportIssueActivity : AppCompatActivity() {
    private lateinit var binding: ReportIssueBinding
    private var imageUri: Uri? = null
    private val PICK_IMAGE = 100
    private val GEMINI_API_KEY = "AIzaSyBqguvrJCNP23UFYaoIjmspDYUDEGVTz9s"
    private val REQUEST_STORAGE_PERMISSION = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ReportIssueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Request storage/media permission if not granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES), REQUEST_STORAGE_PERMISSION)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), REQUEST_STORAGE_PERMISSION)
            }
        }

        var selectedPriority = "Medium" // Default
        binding.priorityRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedPriority = when (checkedId) {
                binding.radioLow.id -> "Low"
                binding.radioMedium.id -> "Medium"
                binding.radioHigh.id -> "High"
                else -> "Medium"
            }
        }

        binding.btnTakePhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
        }

        binding.btnSubmitReport.setOnClickListener {
            imageUri?.let { uri ->
                uploadImageToCloudinary(uri, { imageUrl ->
                    classifyIssueWithGemini(imageUrl) { issueType, authority, description ->
                        saveComplaint(
                            FirebaseAuth.getInstance().currentUser?.uid ?: "",
                            imageUrl,
                            issueType,
                            authority,
                            binding.etLocation.text.toString(),
                            description,
                            selectedPriority
                        )
                        Toast.makeText(this, "Complaint submitted!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }, {
                    Toast.makeText(this, "Image upload failed", Toast.LENGTH_LONG).show()
                })
            } ?: Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            Toast.makeText(this, "onActivityResult called, URI: $imageUri", Toast.LENGTH_LONG).show()
            binding.imgPreview.setImageURI(imageUri)
            imageUri?.let { uri ->
                Toast.makeText(this, "Starting image upload...", Toast.LENGTH_SHORT).show()
                uploadImageToCloudinary(uri, { imageUrl ->
                    Toast.makeText(this, "Image uploaded: $imageUrl", Toast.LENGTH_LONG).show()
                    Toast.makeText(this, "Starting Gemini analysis...", Toast.LENGTH_SHORT).show()
                    classifyIssueWithGemini(imageUrl) { issueType, authority, description ->
                        Toast.makeText(this, "Gemini analysis complete", Toast.LENGTH_SHORT).show()
                        // Description box is filled in classifyIssueWithGemini
                    }
                }, {
                    Toast.makeText(this, "Image upload failed", Toast.LENGTH_LONG).show()
                })
            }
        }
    }

    // Compress image to JPEG before upload
    private fun getCompressedImageBytes(context: Context, imageUri: Uri): ByteArray? {
        val inputStream = context.contentResolver.openInputStream(imageUri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        if (bitmap == null) return null
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream) // 70% quality
        return outputStream.toByteArray()
    }

    // Cloudinary upload function
    private fun uploadImageToCloudinary(imageUri: Uri, onSuccess: (String) -> Unit, onFailure: () -> Unit = {}) {
        val cloudName = "dfvfxgxzs"
        val uploadPreset = "unsigned_preset"
        val bytes = getCompressedImageBytes(this, imageUri)
        if (bytes == null) {
            onFailure()
            return
        }
        val base64Image = Base64.encodeToString(bytes, Base64.DEFAULT)
        val client = OkHttpClient()
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", "data:image/jpeg;base64,$base64Image")
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
            .post(requestBody)
            .build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { onFailure() }
            }
            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                if (response.isSuccessful && responseBody != null) {
                    val link = org.json.JSONObject(responseBody).getString("secure_url")
                    runOnUiThread { onSuccess(link) }
                } else {
                    runOnUiThread {
                        Toast.makeText(this@ReportIssueActivity, "Cloudinary error: $responseBody", Toast.LENGTH_LONG).show()
                        onFailure()
                    }
                }
            }
        })
    }

    private fun classifyIssueWithGemini(imageUrl: String, onResult: (String, String, String) -> Unit) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro-vision:generateContent?key=$GEMINI_API_KEY"
        val json = JSONObject()
        json.put("imageUrl", imageUrl)
        val body = RequestBody.create("application/json".toMediaType(), json.toString())
        val request = Request.Builder().url(url).post(body).build()
        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@ReportIssueActivity, "Gemini API error: ${e.message}", Toast.LENGTH_LONG).show() }
            }
            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                runOnUiThread {
                    Toast.makeText(this@ReportIssueActivity, "Gemini raw response: $responseBody", Toast.LENGTH_LONG).show()
                }
                if (response.isSuccessful && responseBody != null) {
                    val result = JSONObject(responseBody)
                    val issueType = result.optString("issueType", "Unknown")
                    val authority = result.optString("authority", "Unknown")
                    var description = result.optString("description", "")
                    if (description.isBlank() || issueType == "Unknown") {
                        description = "Everything seems correct, please describe manually."
                    }
                    runOnUiThread {
                        binding.etDescription.setText(description)
                        onResult(issueType, authority, description)
                    }
                } else {
                    runOnUiThread { Toast.makeText(this@ReportIssueActivity, "Gemini API error: Unsuccessful response", Toast.LENGTH_LONG).show() }
                }
            }
        })
    }

    private fun saveComplaint(userId: String, imageUrl: String, issueType: String, authority: String, location: String, description: String, priority: String) {
        val complaint = hashMapOf(
            "userId" to userId,
            "imageUrl" to imageUrl,
            "issueType" to issueType,
            "authority" to authority,
            "location" to location,
            "description" to description,
            "priority" to priority,
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance().collection("complaints").add(complaint)
    }

    // Optionally handle permission result
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Storage/media permission granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Storage/media permission denied. Cannot upload images.", Toast.LENGTH_LONG).show()
            }
        }
    }
} 