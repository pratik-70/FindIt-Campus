package com.example.reclaimai.presentation.details

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(itemId: String, onBack: () -> Unit) {
    var claimText by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Details") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Item ID: $itemId", style = MaterialTheme.typography.titleMedium)
            Text("Category: Electronics")
            Text("Location: Library")
            Text("Description: Black leather wallet containing ID card.")
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = claimText,
                onValueChange = { claimText = it },
                label = { Text("Why is this yours? Provide identifying details.") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { /* Submit claim */ }, modifier = Modifier.fillMaxWidth()) {
                Text("Submit Ownership Claim")
            }
        }
    }
}
