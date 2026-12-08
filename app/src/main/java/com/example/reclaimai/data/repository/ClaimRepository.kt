package com.example.reclaimai.data.repository

import com.example.reclaimai.data.model.Claim
import com.example.reclaimai.data.model.NotificationModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ClaimRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun submitClaim(claim: Claim): Result<String> {
        return try {
            val claimId = UUID.randomUUID().toString()
            val newClaim = claim.copy(claimId = claimId, createdAt = System.currentTimeMillis())
            
            // 1. Save claim to Firestore
            firestore.collection("claims").document(claimId).set(newClaim).await()

            // 2. Automatically dispatch notification to the other user (reporter who found the item)
            val notificationId = UUID.randomUUID().toString()
            val notification = NotificationModel(
                notificationId = notificationId,
                userId = claim.reporterId,
                title = "New Ownership Claim Received!",
                message = "${claim.claimantName} submitted a claim for your found item: '${claim.itemName}'. Tap to review.",
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
            firestore.collection("notifications").document(notificationId).set(notification).await()

            Result.success(claimId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getClaimsForItem(itemId: String): Result<List<Claim>> {
        return try {
            val snapshot = firestore.collection("claims")
                .whereEqualTo("itemId", itemId)
                .get()
                .await()
            Result.success(snapshot.toObjects(Claim::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
