package com.example.reclaimai.data.repository

import com.example.reclaimai.data.model.Match
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class MatchRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun getMatches(): Result<List<Match>> {
        return try {
            val snapshot = firestore.collection("matches")
                .orderBy("matchScore", Query.Direction.DESCENDING)
                .get()
                .await()
            val matches = snapshot.toObjects(Match::class.java)
            Result.success(matches)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
