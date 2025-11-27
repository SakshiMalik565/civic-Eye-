package com.urbanfixers.civiceye

data class LostFoundItem(
    val userId: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val location: String = "",
    val isFound: Boolean = false,
    val timestamp: Long = 0L
) 