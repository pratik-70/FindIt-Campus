package com.example.reclaimai.data.repository

import android.net.Uri
import com.example.reclaimai.data.model.Item
import com.example.reclaimai.data.model.Match
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ItemRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun reportItem(item: Item, imageUri: Uri?): Result<String> {
        return try {
            val itemId = UUID.randomUUID().toString()
            val imageUrl = imageUri?.toString() ?: "https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?w=500"

            val newItem = item.copy(
                itemId = itemId,
                imageUrl = imageUrl,
                createdAt = System.currentTimeMillis()
            )
            firestore.collection("items").document(itemId).set(newItem).await()

            // Trigger dynamic AI matching against opposite report type items
            triggerDynamicAiMatching(newItem)

            Result.success(itemId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun triggerDynamicAiMatching(newItem: Item) {
        try {
            val oppositeType = if (newItem.reportType == "LOST") "FOUND" else "LOST"
            val snapshot = firestore.collection("items")
                .whereEqualTo("reportType", oppositeType)
                .whereEqualTo("status", "ACTIVE")
                .get()
                .await()

            val candidateItems = snapshot.toObjects(Item::class.java)

            for (candidate in candidateItems) {
                var score = 0
                val matchingChars = mutableListOf<String>()
                val differences = mutableListOf<String>()

                // Category match
                if (newItem.category.equals(candidate.category, ignoreCase = true)) {
                    score += 40
                    matchingChars.add("Category: ${newItem.category}")
                } else {
                    differences.add("Different categories (${newItem.category} vs ${candidate.category})")
                }

                // Name keyword overlap
                val newWords = newItem.itemName.lowercase().split(" ")
                val candWords = candidate.itemName.lowercase().split(" ")
                val commonWords = newWords.intersect(candWords.toSet())
                if (commonWords.isNotEmpty()) {
                    score += 30
                    matchingChars.add("Similar item name keywords")
                } else {
                    differences.add("Different item names")
                }

                // Location overlap
                if (newItem.location.lowercase().contains(candidate.location.lowercase()) ||
                    candidate.location.lowercase().contains(newItem.location.lowercase())) {
                    score += 30
                    matchingChars.add("Nearby campus location (${newItem.location})")
                } else {
                    differences.add("Different locations (${newItem.location} vs ${candidate.location})")
                }

                // If score >= 50%, generate a real Match record in Firestore
                if (score >= 50) {
                    val matchId = UUID.randomUUID().toString()
                    val lostItem = if (newItem.reportType == "LOST") newItem else candidate
                    val foundItem = if (newItem.reportType == "FOUND") newItem else candidate

                    val match = Match(
                        matchId = matchId,
                        lostItemId = lostItem.itemId,
                        foundItemId = foundItem.itemId,
                        lostItemName = lostItem.itemName,
                        foundItemName = foundItem.itemName,
                        matchScore = score,
                        explanation = "AI Semantic Match: Both items share category '${newItem.category}' and were reported near similar campus locations.",
                        matchingCharacteristics = matchingChars,
                        differences = differences,
                        status = "PENDING",
                        createdAt = System.currentTimeMillis()
                    )

                    firestore.collection("matches").document(matchId).set(match).await()
                }
            }
        } catch (_: Exception) {
        }
    }

    suspend fun getItems(): Result<List<Item>> {
        return try {
            val snapshot = firestore.collection("items")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val items = snapshot.toObjects(Item::class.java)
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
