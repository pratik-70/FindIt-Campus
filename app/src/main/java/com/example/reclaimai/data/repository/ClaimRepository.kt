package com.example.reclaimai.data.repository

import com.example.reclaimai.data.model.Claim
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ClaimRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun submitClaim(claim: Claim): Result<String> {
        return try {
            val claimId = UUID.randomUUID().toString()
            val newClaim = claim.copy(claimId = claimId, createdAt = System.currentTimeMillis())
            firestore.collection("claims").document(claimId).set(newClaim).await()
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
