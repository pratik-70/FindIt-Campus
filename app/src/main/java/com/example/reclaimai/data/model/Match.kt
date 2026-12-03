package com.example.reclaimai.data.model

data class Match(
    val matchId: String = "",
    val lostItemId: String = "",
    val foundItemId: String = "",
    val lostItemName: String = "",
    val foundItemName: String = "",
    val lostItemImageUrl: String = "",
    val foundItemImageUrl: String = "",
    val matchScore: Int = 0,
    val explanation: String = "",
    val matchingCharacteristics: List<String> = emptyList(),
    val differences: List<String> = emptyList(),
    val status: String = "PENDING", // PENDING, REVIEWED, CLAIMED
    val createdAt: Long = System.currentTimeMillis()
)
