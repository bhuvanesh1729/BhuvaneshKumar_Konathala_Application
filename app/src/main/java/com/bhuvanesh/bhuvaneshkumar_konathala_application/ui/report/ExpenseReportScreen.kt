package com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.report

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.drawToBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.bhuvanesh.bhuvaneshkumar_konathala_application.utils.ShareUtils
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ExpenseReportScreen(viewModel: ExpenseReportViewModel = hiltViewModel()) {
    val ui = viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val rootView = LocalView.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                actions = {
                    IconButton(onClick = {
                        try {
                            val bitmap = rootView.drawToBitmap()
                            val document = PdfDocument()
                            val pageInfo =
                                PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1)
                                    .create()
                            val page = document.startPage(pageInfo)
                            val canvas = page.canvas
                            canvas.drawBitmap(bitmap, 0f, 0f, null)
                            document.finishPage(page)
                            val pdfFile = File(context.cacheDir, "expense_report.pdf")
                            FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
                            document.close()
                            ShareUtils.shareFile(
                                context,
                                pdfFile,
                                "application/pdf",
                                title = "Share report"
                            )
                        } catch (r: Exception) {
                            r.printStackTrace()
                        }
                    }) { Icon(Icons.Default.Share, contentDescription = "Share") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {


            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier
                    .fillMaxWidth()
                    .padding(8.dp)) {
                    Text("Summary", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(
                                "$${
                                    ui.value.report?.grandTotal?.let {
                                        String.format(
                                            "%.2f",
                                            it
                                        )
                                    } ?: "0.00"
                                }",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold); Text(
                            "Total Spent",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Avg. Daily:"); Text(
                            "$41.68",
                            fontWeight = FontWeight.Medium
                        )
                        }
                    }
                }
            }

            Card {
                Column(Modifier
                    .fillMaxWidth()
                    .padding(16.dp)) {
                    Text("Spending by Category", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    val categories = ui.value.report?.totalsByCategory ?: emptyList()
                    if (categories.isNotEmpty()) {
                        val entries =
                            categories.map { PieEntry(it.totalAmount.toFloat(), it.category) }
                        AndroidView(factory = { context ->
                            PieChart(context).apply {
                                description = Description().apply { text = "" }
                                setUsePercentValues(true)
                                isDrawHoleEnabled = true
                                holeRadius = 55f
                                transparentCircleRadius = 60f
                                setEntryLabelColor(android.graphics.Color.DKGRAY)
                                legend.apply {
                                    verticalAlignment = Legend.LegendVerticalAlignment.CENTER
                                    horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
                                    orientation = Legend.LegendOrientation.VERTICAL
                                    isWordWrapEnabled = true
                                }
                            }
                        }, update = { chart ->
                            val dataSet = PieDataSet(entries, "").apply {
                                colors = listOf(
                                    android.graphics.Color.parseColor("#4CAF50"),
                                    android.graphics.Color.parseColor("#2196F3"),
                                    android.graphics.Color.parseColor("#FF9800"),
                                    android.graphics.Color.parseColor("#9C27B0"),
                                    android.graphics.Color.parseColor("#03A9F4"),
                                    android.graphics.Color.parseColor("#8BC34A")
                                )
                                sliceSpace = 2f
                                valueTextColor = android.graphics.Color.DKGRAY
                                valueTextSize = 11f
                            }
                            chart.data =
                                PieData(dataSet).apply { setValueFormatter(PercentFormatter(chart)) }
                            chart.invalidate()
                        }, modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp))
                    } else {
                        Text("No data")
                    }
                }
            }

            Card {
                Column(Modifier
                    .fillMaxWidth()
                    .padding(16.dp)) {
                    Text("Spending Over Time", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    val totals =
                        ui.value.report?.dailyTotals?.toSortedMap()?.values?.mapIndexed { index, value ->
                            BarEntry(index.toFloat(), value.toFloat())
                        } ?: emptyList()
                    if (totals.isNotEmpty()) {
                        AndroidView(factory = { context ->
                            BarChart(context).apply {
                                description = Description().apply { text = "" }
                                axisRight.isEnabled = false
                                legend.isEnabled = false
                                xAxis.setDrawGridLines(false)
                                axisLeft.setDrawGridLines(false)
                            }
                        }, update = { chart ->
                            chart.data = BarData(BarDataSet(totals, "").apply {
                                color = android.graphics.Color.parseColor("#4CAF50")
                                valueTextColor = android.graphics.Color.DKGRAY
                                valueTextSize = 10f
                            })
                            chart.invalidate()
                        }, modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp))
                    } else {
                        Text("No data")
                    }
                }
            }

            Card {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Top Categories", style = MaterialTheme.typography.titleMedium)
                    ui.value.report?.totalsByCategory?.take(3)?.forEach { ct ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ct.category)
                            Text("$${String.format("%.2f", ct.totalAmount)}")
                        }
                    }
                }
            }
        }
    }
}


