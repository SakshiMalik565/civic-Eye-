package com.urbanfixers.civiceye

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.urbanfixers.civiceye.databinding.TrackComplaintsBinding

class TrackComplaintsActivity : AppCompatActivity() {
    private lateinit var binding: TrackComplaintsBinding
    private val db = FirebaseFirestore.getInstance()
    private val complaints = mutableListOf<Complaint>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TrackComplaintsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // TODO: Create ComplaintsAdapter and set up RecyclerView
        // val adapter = ComplaintsAdapter(complaints)
        // binding.recyclerView.layoutManager = LinearLayoutManager(this)
        // binding.recyclerView.adapter = adapter

        db.collection("complaints")
            .get()
            .addOnSuccessListener { result ->
                complaints.clear()
                for (doc in result) {
                    val complaint = doc.toObject(Complaint::class.java)
                    complaints.add(complaint)
                }
                // adapter.notifyDataSetChanged()
            }
    }
} 