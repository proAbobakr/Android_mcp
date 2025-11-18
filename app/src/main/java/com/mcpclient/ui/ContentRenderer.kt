package com.mcpclient.ui

import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import com.mcpclient.models.*

@Composable
fun ContentItemRenderer(item: ContentItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        when (item) {
            is ContentItem.TextContent -> TextContentView(item)
            is ContentItem.ImageContent -> ImageContentView(item)
            is ContentItem.VideoContent -> VideoContentView(item)
            is ContentItem.ListContent -> ListContentView(item)
            is ContentItem.ChartContent -> ChartContentView(item)
            is ContentItem.TableContent -> TableContentView(item)
            is ContentItem.CodeContent -> CodeContentView(item)
            is ContentItem.LinkContent -> LinkContentView(item)
            is ContentItem.ErrorContent -> ErrorContentView(item)
        }
    }
}

@Composable
fun TextContentView(item: ContentItem.TextContent) {
    val textStyle = when (item.style) {
        TextStyle.BOLD -> MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        TextStyle.ITALIC -> MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light)
        TextStyle.HEADING1 -> MaterialTheme.typography.headlineLarge
        TextStyle.HEADING2 -> MaterialTheme.typography.headlineMedium
        TextStyle.HEADING3 -> MaterialTheme.typography.headlineSmall
        else -> MaterialTheme.typography.bodyLarge
    }

    Text(
        text = item.text,
        style = textStyle,
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
fun ImageContentView(item: ContentItem.ImageContent) {
    Column(modifier = Modifier.padding(8.dp)) {
        AsyncImage(
            model = item.url,
            contentDescription = item.caption,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
        )
        item.caption?.let { caption ->
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp)
            )
        }
    }
}

@Composable
fun VideoContentView(item: ContentItem.VideoContent) {
    Column(modifier = Modifier.padding(8.dp)) {
        Text(
            text = "Video: ${item.url}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(8.dp)
        )
        item.caption?.let { caption ->
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun ListContentView(item: ContentItem.ListContent) {
    Column(modifier = Modifier.padding(16.dp)) {
        item.title?.let { title ->
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        item.items.forEachIndexed { index, listItem ->
            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                val prefix = if (item.ordered) "${index + 1}. " else "• "
                Text(
                    text = "$prefix$listItem",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun ChartContentView(item: ContentItem.ChartContent) {
    Column(modifier = Modifier.padding(8.dp)) {
        item.title?.let { title ->
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(8.dp)
            )
        }

        when (item.chartType) {
            ChartType.LINE -> LineChartView(item.data)
            ChartType.BAR -> BarChartView(item.data)
            ChartType.PIE -> PieChartView(item.data)
            ChartType.SCATTER -> BarChartView(item.data) // Fallback to bar
        }
    }
}

@Composable
fun LineChartView(chartData: ChartData) {
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    800
                )
                description.isEnabled = false
                setDrawGridBackground(false)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(8.dp),
        update = { chart ->
            val dataSets = chartData.datasets.mapIndexed { index, dataset ->
                val entries = dataset.values.mapIndexed { i, value ->
                    Entry(i.toFloat(), value)
                }
                LineDataSet(entries, dataset.label).apply {
                    color = parseColor(dataset.color) ?: ColorTemplate.COLORFUL_COLORS[index % ColorTemplate.COLORFUL_COLORS.size]
                    setCircleColor(color)
                    lineWidth = 2f
                    circleRadius = 4f
                    setDrawValues(true)
                }
            }

            chart.data = LineData(dataSets)
            chart.xAxis.setDrawLabels(true)
            chart.invalidate()
        }
    )
}

@Composable
fun BarChartView(chartData: ChartData) {
    AndroidView(
        factory = { context ->
            BarChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    800
                )
                description.isEnabled = false
                setDrawGridBackground(false)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(8.dp),
        update = { chart ->
            val dataSets = chartData.datasets.mapIndexed { index, dataset ->
                val entries = dataset.values.mapIndexed { i, value ->
                    BarEntry(i.toFloat(), value)
                }
                BarDataSet(entries, dataset.label).apply {
                    color = parseColor(dataset.color) ?: ColorTemplate.COLORFUL_COLORS[index % ColorTemplate.COLORFUL_COLORS.size]
                    setDrawValues(true)
                }
            }

            chart.data = BarData(dataSets)
            chart.xAxis.setDrawLabels(true)
            chart.invalidate()
        }
    )
}

@Composable
fun PieChartView(chartData: ChartData) {
    AndroidView(
        factory = { context ->
            PieChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    800
                )
                description.isEnabled = false
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(8.dp),
        update = { chart ->
            val firstDataset = chartData.datasets.firstOrNull()
            if (firstDataset != null) {
                val entries = firstDataset.values.mapIndexed { i, value ->
                    PieEntry(value, chartData.labels.getOrNull(i) ?: "Item $i")
                }
                val dataSet = PieDataSet(entries, firstDataset.label).apply {
                    colors = ColorTemplate.COLORFUL_COLORS.toList()
                    setDrawValues(true)
                }
                chart.data = PieData(dataSet)
                chart.invalidate()
            }
        }
    )
}

@Composable
fun TableContentView(item: ContentItem.TableContent) {
    Column(modifier = Modifier.padding(16.dp)) {
        item.title?.let { title ->
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(8.dp)
        ) {
            item.headers.forEach { header ->
                Text(
                    text = header,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Rows
        item.rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            HorizontalDivider()
        }
    }
}

@Composable
fun CodeContentView(item: ContentItem.CodeContent) {
    Column(modifier = Modifier.padding(8.dp)) {
        item.language?.let { lang ->
            Text(
                text = lang,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 8.dp, top = 8.dp)
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = item.code,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun LinkContentView(item: ContentItem.LinkContent) {
    Column(modifier = Modifier.padding(16.dp)) {
        TextButton(onClick = { /* TODO: Open URL */ }) {
            Text(text = item.title)
        }
        item.description?.let { desc ->
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Text(
            text = item.url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun ErrorContentView(item: ContentItem.ErrorContent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(16.dp)
    ) {
        Text(
            text = "Error: ${item.message}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        item.details?.let { details ->
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun parseColor(colorString: String?): Int? {
    if (colorString == null) return null
    return try {
        Color.parseColor(colorString)
    } catch (e: Exception) {
        null
    }
}
