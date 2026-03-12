package com.sheepfarm.manager.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sheepfarm.manager.ui.navigation.Screen
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: SheepViewModel) {
    val totalSheep by viewModel.totalSheepCount.collectAsState()
    val femaleSheep by viewModel.femaleSheepCount.collectAsState()
    val recentBirths by viewModel.recentBirths.collectAsState()
    val averageWeight by viewModel.averageWeight.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Sheep Farm Manager") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Total Sheep", totalSheep.toString(), Modifier.weight(1f)) {
                    navController.navigate(Screen.SheepList.route)
                }
                StatCard("Pregnant Sheep", femaleSheep.toString(), Modifier.weight(1f)) // Simplified metric
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Recent Births", recentBirths.size.toString(), Modifier.weight(1f))
                StatCard("Avg Weight", "${averageWeight ?: 0} kg", Modifier.weight(1f)) {
                    navController.navigate(Screen.Statistics.route)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { navController.navigate(Screen.AddSheep.route) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Add Sheep")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { navController.navigate(Screen.RecordBirth.route) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Record Birth")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { navController.navigate(Screen.WeightTracking.route) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Add Weight")
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}
