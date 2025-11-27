package com.urbanfixers.civiceye

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.urbanfixers.civiceye.databinding.ActivityDashboardBinding

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Example navigation
        binding.btnReportIssue.setOnClickListener {
            startActivity(Intent(this, ReportIssueActivity::class.java))
        }
        binding.btnLostFound.setOnClickListener {
            startActivity(Intent(this, LostFoundActivity::class.java))
        }
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        // Add more navigation as needed
    }
} 