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
import com.sheepfarm.manager.data.entity.WeightRecord
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightTrackingScreen(navController: NavController, viewModel: SheepViewModel) {
    var sheepId by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Weight") },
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
                value = sheepId,
                onValueChange = { sheepId = it },
                label = { Text("Sheep ID") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Weight (kg)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberDecimal)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val id = sheepId.toIntOrNull()
                    val w = weight.toFloatOrNull()

                    if (id != null && w != null) {
                        viewModel.addWeightRecord(
                            WeightRecord(
                                sheepId = id,
                                weight = w,
                                date = Date().time
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Weight Record")
            }
        }
    }
}
