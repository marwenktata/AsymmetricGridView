package com.sheepfarm.manager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.IntersectionPoint
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.linechart.model.SelectionHighlightPoint
import co.yml.charts.ui.linechart.model.SelectionHighlightPopUp
import co.yml.charts.ui.linechart.model.ShadowUnderLine
import com.sheepfarm.manager.ui.viewmodel.SheepViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheepDetailScreen(navController: NavController, viewModel: SheepViewModel, sheepId: Int) {
    val sheepState by viewModel.getSheepById(sheepId).collectAsState(initial = null)
    val weightRecords by viewModel.getWeightRecordsForSheep(sheepId).collectAsState(initial = emptyList())
    val healthRecords by viewModel.getHealthRecordsForSheep(sheepId).collectAsState(initial = emptyList())
    val birthRecords by viewModel.getBirthsForSheep(sheepId).collectAsState(initial = emptyList())

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sheep Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (sheepState == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            sheepState?.let { sheep ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(text = "Information", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Tag Number: ${sheep.tagNumber}", style = MaterialTheme.typography.bodyLarge)
                            Text("Breed: ${sheep.breed}", style = MaterialTheme.typography.bodyLarge)
                            Text("Gender: ${sheep.gender}", style = MaterialTheme.typography.bodyLarge)
                            Text("Birth Date: ${dateFormat.format(Date(sheep.birthDate))}", style = MaterialTheme.typography.bodyLarge)
                            Text("Mother ID: ${sheep.motherId ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge)
                            Text("Father ID: ${sheep.fatherId ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge)
                            Text("Status: ${sheep.status}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Weight History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                            if (weightRecords.isEmpty()) {
                                Text("No weight records")
                            } else {
                                val pointsData = weightRecords.mapIndexed { index, record ->
                                    Point(index.toFloat(), record.weight)
                                }
                                val maxWeight = weightRecords.maxOfOrNull { it.weight } ?: 100f
                                val steps = 5

                                val xAxisData = AxisData.Builder()
                                    .axisStepSize(100.dp)
                                    .backgroundColor(MaterialTheme.colorScheme.surface)
                                    .steps(pointsData.size - 1)
                                    .labelData { i -> dateFormat.format(Date(weightRecords[i].date)) }
                                    .labelAndAxisLinePadding(15.dp)
                                    .build()

                                val yAxisData = AxisData.Builder()
                                    .steps(steps)
                                    .backgroundColor(MaterialTheme.colorScheme.surface)
                                    .labelAndAxisLinePadding(20.dp)
                                    .labelData { i ->
                                        val yScale = maxWeight / steps
                                        "%.1f".format(i * yScale)
                                    }
                                    .build()

                                val lineChartData = LineChartData(
                                    linePlotData = LinePlotData(
                                        lines = listOf(
                                            Line(
                                                dataPoints = pointsData,
                                                LineStyle(),
                                                IntersectionPoint(),
                                                SelectionHighlightPoint(),
                                                ShadowUnderLine(),
                                                SelectionHighlightPopUp()
                                            )
                                        )
                                    ),
                                    xAxisData = xAxisData,
                                    yAxisData = yAxisData,
                                    gridLines = GridLines()
                                )

                                LineChart(
                                    modifier = Modifier.fillMaxWidth().height(300.dp),
                                    lineChartData = lineChartData
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Birth Records (As Parent)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (birthRecords.isEmpty()) {
                                Text("No birth records")
                            } else {
                                birthRecords.forEach { record ->
                                    Text("Date: ${dateFormat.format(Date(record.birthDate))} | Lambs: ${record.numberOfLambs}", style = MaterialTheme.typography.bodyLarge)
                                    Text("Avg Birth Weight: ${record.birthWeight} kg", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Health Records", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (healthRecords.isEmpty()) {
                                Text("No health records")
                            } else {
                                healthRecords.forEach { record ->
                                    Text("${dateFormat.format(Date(record.date))}: ${record.treatment}", style = MaterialTheme.typography.bodyLarge)
                                    Text("Notes: ${record.notes}", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
