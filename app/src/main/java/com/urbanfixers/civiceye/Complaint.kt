package com.urbanfixers.civiceye

data class Complaint(
    val userId: String = "",
    val imageUrl: String = "",
    val issueType: String = "",
    val authority: String = "",
    val location: String = "",
    val description: String = "",
    val status: String = "",
    val timestamp: Long = 0L
) 