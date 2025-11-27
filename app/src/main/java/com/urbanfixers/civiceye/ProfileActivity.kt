package com.urbanfixers.civiceye

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.urbanfixers.civiceye.databinding.ProfileBinding

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ProfileBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                binding.tvProfileName.text = doc.getString("name")
                binding.tvProfileLocation.text = doc.getString("city")
                // Load avatar, stats, etc.
            }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            finish()
        }
    }
} 