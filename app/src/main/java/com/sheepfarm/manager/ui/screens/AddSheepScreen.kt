package com.sheepfarm.manager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sheepfarm.manager.data.entity.Sheep
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSheepScreen(navController: NavController, viewModel: SheepViewModel) {
    var tagNumber by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var motherId by remember { mutableStateOf("") }
    var fatherId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Active") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Sheep") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = tagNumber,
                onValueChange = { tagNumber = it },
                label = { Text("Tag Number") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Breed") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("Gender", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                RadioButton(
                    selected = gender == "Male",
                    onClick = { gender = "Male" }
                )
                Text("Male", modifier = Modifier.padding(top = 12.dp, end = 16.dp))
                RadioButton(
                    selected = gender == "Female",
                    onClick = { gender = "Female" }
                )
                Text("Female", modifier = Modifier.padding(top = 12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = motherId,
                onValueChange = { motherId = it },
                label = { Text("Mother ID (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = fatherId,
                onValueChange = { fatherId = it },
                label = { Text("Father ID (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (tagNumber.isNotBlank() && breed.isNotBlank()) {
                        viewModel.addSheep(
                            Sheep(
                                tagNumber = tagNumber,
                                breed = breed,
                                gender = gender,
                                birthDate = Date().time, // Use current date or implement date picker
                                motherId = motherId.toIntOrNull(),
                                fatherId = fatherId.toIntOrNull(),
                                status = status
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Sheep")
            }
        }
    }
}
