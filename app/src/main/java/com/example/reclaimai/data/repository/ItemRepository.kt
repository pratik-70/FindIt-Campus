package com.example.reclaimai.data.repository

import android.net.Uri
import com.example.reclaimai.data.model.Item
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ItemRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun reportItem(item: Item, imageUri: Uri?): Result<String> {
        return try {
            val itemId = UUID.randomUUID().toString()
            var imageUrl = ""

            if (imageUri != null) {
                val ref = storage.reference.child("item_images/$itemId.jpg")
                ref.putFile(imageUri).await()
                imageUrl = ref.downloadUrl.await().toString()
            }

            val newItem = item.copy(itemId = itemId, imageUrl = imageUrl, createdAt = System.currentTimeMillis())
            firestore.collection("items").document(itemId).set(newItem).await()
            Result.success(itemId)
        } catch (e: Exception) {
            Result.failure(e)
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
