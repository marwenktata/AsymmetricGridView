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
import com.sheepfarm.manager.data.entity.Birth
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordBirthScreen(navController: NavController, viewModel: SheepViewModel) {
    var motherId by remember { mutableStateOf("") }
    var fatherId by remember { mutableStateOf("") }
    var numberOfLambs by remember { mutableStateOf("") }
    var birthWeight by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Birth") },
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
                value = motherId,
                onValueChange = { motherId = it },
                label = { Text("Mother ID") },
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
                value = numberOfLambs,
                onValueChange = { numberOfLambs = it },
                label = { Text("Number of Lambs") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = birthWeight,
                onValueChange = { birthWeight = it },
                label = { Text("Average Birth Weight (kg)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberDecimal)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val mId = motherId.toIntOrNull()
                    val fId = fatherId.toIntOrNull()
                    val count = numberOfLambs.toIntOrNull() ?: 1
                    val weight = birthWeight.toFloatOrNull() ?: 0f

                    if (mId != null) {
                        viewModel.recordBirth(
                            Birth(
                                motherId = mId,
                                fatherId = fId,
                                numberOfLambs = count,
                                birthDate = Date().time,
                                birthWeight = weight
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Record")
            }
        }
    }
}
