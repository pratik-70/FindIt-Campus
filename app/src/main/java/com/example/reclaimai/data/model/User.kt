package com.example.reclaimai.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val college: String = "",
    val studentId: String = "",
    val contactNumber: String = "",
    val role: String = "student", // student or admin
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
