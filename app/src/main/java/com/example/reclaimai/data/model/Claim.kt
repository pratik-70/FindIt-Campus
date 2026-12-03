package com.example.reclaimai.data.model

data class Claim(
    val claimId: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val claimantId: String = "",
    val claimantName: String = "",
    val reporterId: String = "",
    val claimDescription: String = "",
    val status: String = "PENDING", // PENDING, UNDER_REVIEW, APPROVED, REJECTED, RETURNED
    val createdAt: Long = System.currentTimeMillis()
)
