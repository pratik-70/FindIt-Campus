package com.example.reclaimai.data.model

data class Item(
    val itemId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userContactNumber: String = "",
    val itemName: String = "",
    val category: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val reportType: String = "LOST", // LOST or FOUND
    val location: String = "",
    val eventDate: String = "",
    val status: String = "ACTIVE", // ACTIVE, CLAIMED, RETURNED, DELETED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
