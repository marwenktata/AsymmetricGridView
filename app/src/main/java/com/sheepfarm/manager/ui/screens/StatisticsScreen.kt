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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController, viewModel: SheepViewModel) {
    val totalSheep by viewModel.totalSheepCount.collectAsState()
    val femaleSheep by viewModel.femaleSheepCount.collectAsState()
    val averageWeight by viewModel.averageWeight.collectAsState()
    val allWeightRecords by viewModel.allWeightRecords.collectAsState()
    val births by viewModel.recentBirths.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Farm Statistics") },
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
            Text("Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Sheep: $totalSheep", style = MaterialTheme.typography.bodyLarge)
                    Text("Female Sheep: $femaleSheep", style = MaterialTheme.typography.bodyLarge)
                    Text("Male Sheep: ${totalSheep - femaleSheep}", style = MaterialTheme.typography.bodyLarge)
                    Text("Average Weight: ${averageWeight ?: 0} kg", style = MaterialTheme.typography.bodyLarge)
                    Text("Total Births Recorded: ${births.size}", style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Weight Growth Distribution", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    if (allWeightRecords.isEmpty()) {
                        Text("No weight records available")
                    } else {
                        val pointsData = allWeightRecords.mapIndexed { index, record ->
                            Point(index.toFloat(), record.weight)
                        }
                        val maxWeight = allWeightRecords.maxOfOrNull { it.weight } ?: 100f
                        val steps = 5

                        val xAxisData = AxisData.Builder()
                            .axisStepSize(100.dp)
                            .backgroundColor(MaterialTheme.colorScheme.surface)
                            .steps(pointsData.size - 1)
                            .labelData { i -> i.toString() }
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
        }
    }
}
