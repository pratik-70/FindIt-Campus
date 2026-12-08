package com.example.reclaimai.presentation.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.reclaimai.data.model.Claim
import com.example.reclaimai.data.model.Item
import com.example.reclaimai.data.model.User
import com.example.reclaimai.data.repository.ClaimRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(itemId: String, onBack: () -> Unit) {
    var item by remember { mutableStateOf<Item?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var claimText by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val claimRepository = remember { ClaimRepository() }
    val scope = rememberCoroutineScope()
    val firebaseUser = FirebaseAuth.getInstance().currentUser
    val context = LocalContext.current

    LaunchedEffect(itemId) {
        try {
            val doc = FirebaseFirestore.getInstance()
                .collection("items")
                .document(itemId)
                .get()
                .await()
            var loadedItem = doc.toObject(Item::class.java)

            // Fallback: if userContactNumber is blank, fetch reporter's profile contactNumber from users collection
            if (loadedItem != null && loadedItem.userContactNumber.isBlank() && loadedItem.userId.isNotBlank()) {
                try {
                    val userDoc = FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(loadedItem.userId)
                        .get()
                        .await()
                    val userObj = userDoc.toObject(User::class.java)
                    if (userObj != null && userObj.contactNumber.isNotBlank()) {
                        loadedItem = loadedItem.copy(userContactNumber = userObj.contactNumber)
                    }
                } catch (_: Exception) {
                }
            }
            item = loadedItem
        } catch (_: Exception) {
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Item not found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Item Image Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    AsyncImage(
                        model = item!!.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?w=500" },
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Item Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item!!.itemName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (item!!.reportType == "LOST") MaterialTheme.colorScheme.error.copy(alpha = 0.1f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = item!!.reportType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item!!.reportType == "LOST") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "Category: ${item!!.category}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            text = item!!.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${item!!.location} • ${item!!.eventDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Reported by: ${item!!.userName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (item!!.userContactNumber.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item!!.userContactNumber}"))
                                    context.startActivity(intent)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Call / Contact Reporter (${item!!.userContactNumber})", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Claim Submission Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Submit Ownership Claim",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Provide identifying characteristics or proof to claim this item.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (errorMessage != null) {
                            Text(errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        if (successMessage != null) {
                            Text(successMessage!!, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                        }

                        OutlinedTextField(
                            value = claimText,
                            onValueChange = { claimText = it },
                            label = { Text("Why is this yours? (e.g., contains student ID #12345)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        Button(
                            onClick = {
                                if (claimText.isBlank()) {
                                    errorMessage = "Please explain why this item belongs to you."
                                    return@Button
                                }
                                isSubmitting = true
                                errorMessage = null
                                scope.launch {
                                    val claim = Claim(
                                        itemId = item!!.itemId,
                                        itemName = item!!.itemName,
                                        claimantId = firebaseUser?.uid ?: "anonymous",
                                        claimantName = firebaseUser?.displayName ?: "Campus Student",
                                        reporterId = item!!.userId,
                                        claimDescription = claimText,
                                        status = "PENDING"
                                    )
                                    val result = claimRepository.submitClaim(claim)
                                    isSubmitting = false
                                    if (result.isSuccess) {
                               		successMessage = "Ownership claim submitted successfully!"
                                    } else {
                                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to submit claim"
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isSubmitting
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Submit Ownership Claim", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
