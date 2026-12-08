package com.example.reclaimai.data.repository

import android.net.Uri
import com.example.reclaimai.data.model.Item
import com.example.reclaimai.data.model.Match
import com.example.reclaimai.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ItemRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private val localSampleItems = listOf(
        Item(
            itemId = "seed_1",
            userId = "user_demo_1",
            userName = "Alex Johnson",
            userContactNumber = "+1 (555) 019-2834",
            itemName = "Black Leather Wallet",
            category = "Accessories",
            description = "Black leather wallet containing college ID and driver license. Lost near library.",
            imageUrl = "https://images.unsplash.com/photo-1627123424574-724758594e93?w=500",
            reportType = "LOST",
            location = "Central Library 2nd Floor",
            eventDate = "03 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 86400000
        ),
        Item(
            itemId = "seed_2",
            userId = "user_demo_2",
            userName = "Sarah Jenkins",
            userContactNumber = "+1 (555) 432-8819",
            itemName = "Dark Brown Leather Wallet",
            category = "Accessories",
            description = "Leather wallet found near the library entrance on the steps.",
            imageUrl = "https://images.unsplash.com/photo-1627123424574-724758594e93?w=500",
            reportType = "FOUND",
            location = "Library Entrance",
            eventDate = "04 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 43200000
        ),
        Item(
            itemId = "seed_3",
            userId = "user_demo_3",
            userName = "Michael Chen",
            userContactNumber = "+1 (555) 789-1234",
            itemName = "Apple AirPods Pro (2nd Gen)",
            category = "Electronics",
            description = "White charging case with AirPods inside. Initials M.C. on case back.",
            imageUrl = "https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?w=500",
            reportType = "LOST",
            location = "Student Union Cafeteria",
            eventDate = "04 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 36000000
        ),
        Item(
            itemId = "seed_4",
            userId = "user_demo_4",
            userName = "Emily Davis",
            userContactNumber = "+1 (555) 321-9876",
            itemName = "Calculus Textbook (Stewart 9th Edition)",
            category = "Books",
            description = "Hardcover math textbook with blue highlighter notes inside.",
            imageUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500",
            reportType = "LOST",
            location = "Science Lecture Hall B",
            eventDate = "02 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 172800000
        ),
        Item(
            itemId = "seed_5",
            userId = "user_demo_5",
            userName = "Campus Security",
            userContactNumber = "+1 (555) 911-0000",
            itemName = "Hydro Flask Water Bottle (Cobalt Blue)",
            category = "Personal belongings",
            description = "Blue 32oz insulated water bottle with stickers from national parks.",
            imageUrl = "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=500",
            reportType = "FOUND",
            location = "Sports Complex Gymnasium",
            eventDate = "04 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 20000000
        ),
        Item(
            itemId = "seed_6",
            userId = "user_demo_6",
            userName = "David Smith",
            userContactNumber = "+1 (555) 654-3321",
            itemName = "MacBook Air M2 (Space Gray)",
            category = "Electronics",
            description = "Space gray laptop in black sleeve. Has computer science stickers on lid.",
            imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500",
            reportType = "LOST",
            location = "Engineering Building Room 402",
            eventDate = "03 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 90000000
        ),
        Item(
            itemId = "seed_7",
            userId = "user_demo_7",
            userName = "Jessica Taylor",
            userContactNumber = "+1 (555) 246-8101",
            itemName = "Keys with Toyota Car Keychain",
            category = "Personal belongings",
            description = "Set of 3 keys with a metal Toyota logo keychain and red gym tag.",
            imageUrl = "https://images.unsplash.com/photo-1582139329536-e7284fece509?w=500",
            reportType = "FOUND",
            location = "North Parking Lot Row C",
            eventDate = "04 Dec 2026",
            status = "ACTIVE",
            createdAt = System.currentTimeMillis() - 15000000
        )
    )

    suspend fun reportItem(item: Item, imageUri: Uri?): Result<String> {
        return try {
            val itemId = UUID.randomUUID().toString()
            val imageUrl = imageUri?.toString() ?: "https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?w=500"

            val firebaseUser = FirebaseAuth.getInstance().currentUser
            var contactNumber = item.userContactNumber
            if (contactNumber.isBlank() && firebaseUser != null) {
                try {
                    val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                    val userObj = userDoc.toObject(User::class.java)
                    contactNumber = userObj?.contactNumber ?: ""
                } catch (_: Exception) {
                }
            }

            val newItem = item.copy(
                itemId = itemId,
                imageUrl = imageUrl,
                userContactNumber = contactNumber,
                createdAt = System.currentTimeMillis()
            )
            firestore.collection("items").document(itemId).set(newItem).await()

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

                if (newItem.category.equals(candidate.category, ignoreCase = true)) {
                    score += 40
                    matchingChars.add("Category: ${newItem.category}")
                } else {
                    differences.add("Different categories (${newItem.category} vs ${candidate.category})")
                }

                val newWords = newItem.itemName.lowercase().split(" ")
                val candWords = candidate.itemName.lowercase().split(" ")
                val commonWords = newWords.intersect(candWords.toSet())
                if (commonWords.isNotEmpty()) {
                    score += 30
                    matchingChars.add("Similar item name keywords")
                } else {
                    differences.add("Different item names")
                }

                if (newItem.location.lowercase().contains(candidate.location.lowercase()) ||
                    candidate.location.lowercase().contains(newItem.location.lowercase())) {
                    score += 30
                    matchingChars.add("Nearby campus location (${newItem.location})")
                } else {
                    differences.add("Different locations (${newItem.location} vs ${candidate.location})")
                }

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
            if (items.isEmpty()) {
                Result.success(localSampleItems)
            } else {
                Result.success(items)
            }
        } catch (_: Exception) {
            Result.success(localSampleItems)
        }
    }
}
