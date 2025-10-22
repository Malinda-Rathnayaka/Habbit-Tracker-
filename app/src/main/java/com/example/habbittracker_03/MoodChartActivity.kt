package com.example.habbittracker_03

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.formatter.ValueFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class MoodChartActivity : AppCompatActivity() {

    private lateinit var lineChart: LineChart
    private lateinit var pieChart: PieChart
    private lateinit var barChart: BarChart
    private lateinit var prefsHelper: SharedPreferencesHelper
    private lateinit var backButton: Button
    private lateinit var titleText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_chart)

        // Initialize components
        prefsHelper = SharedPreferencesHelper(this)
        lineChart = findViewById(R.id.moodLineChart)
        pieChart = findViewById(R.id.moodPieChart)
        barChart = findViewById(R.id.moodBarChart)
        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.chartTitle)

        // Setup back button
        backButton.setOnClickListener {
            try {
                val intent = Intent(this, feeling_history::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                finish()
            } catch (_: Throwable) {
                finish()
            }
        }

        // Setup chart
        try {
            setupMoodChart()
            setupPieChart()
            setupBarChart()
        } catch (t: Throwable) {
            // Fallback to a friendly message instead of crashing
            titleText.text = "Unable to load mood chart"
            lineChart.clear()
            try { pieChart.clear() } catch (_: Throwable) {}
            try { barChart.clear() } catch (_: Throwable) {}
        }
    }

    private fun setupMoodChart() {
        // Get mood data for the last 7 days
        val moodData = try {
            getMoodDataForLastWeek()
        } catch (t: Throwable) {
            emptyList()
        }
        
        if (moodData.isEmpty()) {
            titleText.text = "No mood data available"
            return
        }

        // Create entries for the chart
        val entries = mutableListOf<Entry>()
        val moodValues = mapOf(
            "Stressed 😩" to 1f,
            "Anxious 😰" to 2f,
            "Overwhelmed 😵‍💫" to 3f,
            "Discouraged 😞" to 4f,
            "Bored 😐" to 5f,
            "Curious 🤔" to 6f,
            "Relieved 😌" to 7f,
            "Proud 🥰" to 8f,
            "Confident 😎" to 9f,
            "Motivated 💪" to 10f
        )

        // Process mood data
        val dailyMoods = mutableMapOf<LocalDate, MutableList<String>>()
        for (mood in moodData) {
            dailyMoods.getOrPut(mood.date) { mutableListOf() }.add(mood.feeling)
        }

        // Calculate average mood for each day
        val sortedDates = try {
            dailyMoods.keys.sorted()
        } catch (t: Throwable) {
            emptyList()
        }
        for ((index, date) in sortedDates.withIndex()) {
            val moods = dailyMoods[date] ?: continue
            val averageMood = moods.mapNotNull { moodValues[it] }.average()
            if (averageMood.isFinite()) {
                entries.add(Entry(index.toFloat(), averageMood.toFloat()))
            }
        }

        if (entries.isEmpty()) {
            titleText.text = "No mood data available"
            return
        }

        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#FF6B6B")
            setCircleColor(Color.parseColor("#4ECDC4"))
            lineWidth = 3f
            circleRadius = 6f
            setDrawFilled(true)
            fillColor = Color.parseColor("#4ECDC4")
            fillAlpha = 100
            setDrawValues(false)
        }

        // Create line data
        val lineData = LineData(dataSet)
        lineChart.data = lineData

        // Customize chart appearance
        lineChart.description.isEnabled = false
        lineChart.legend.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)

        // Setup X-axis
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(true)
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true

        // Custom X-axis labels
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                if (index < 0 || index >= sortedDates.size) return ""
                return sortedDates[index].format(DateTimeFormatter.ofPattern("MMM dd"))
            }
        }

        // Setup Y-axis
        val leftAxis = lineChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 11f
        leftAxis.setDrawLabels(true)

        val rightAxis = lineChart.axisRight
        rightAxis.isEnabled = false

        // Animate chart
        lineChart.animateX(1000)
        
        // Update title
        titleText.text = "Mood Trend (Last 7 Days)"
    }

    private fun getMoodDataForLastWeek(): List<Mood> {
        return try {
            val allMoods = prefsHelper.getMoods()
            val today = LocalDate.now()
            val weekAgo = today.minusDays(7)

            allMoods.filter { mood ->
                // Defensive guard: if any record has unexpected data
                try {
                    mood.date.isAfter(weekAgo) && !mood.date.isAfter(today)
                } catch (_: Throwable) {
                    false
                }
            }.sortedBy { it.date }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun setupPieChart() {
        val moodData = getMoodDataForLastWeek()
        if (moodData.isEmpty()) {
            pieChart.clear()
            return
        }

        val counts = moodData.groupingBy { it.feeling }.eachCount()
        val entries = counts.entries.map { (feeling, count) ->
            PieEntry(count.toFloat(), feeling)
        }

        val dataSet = PieDataSet(entries, "").apply {
            setColors(
                Color.parseColor("#FF6B6B"),
                Color.parseColor("#4ECDC4"),
                Color.parseColor("#45B7D1"),
                Color.parseColor("#F7B267"),
                Color.parseColor("#A5D6A7")
            )
            sliceSpace = 2f
            valueTextColor = Color.BLACK
        }
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.data = PieData(dataSet)
        pieChart.animateY(800)
        pieChart.invalidate()
    }

    private fun setupBarChart() {
        val moodData = getMoodDataForLastWeek()
        if (moodData.isEmpty()) {
            barChart.clear()
            return
        }

        val dailyCounts = moodData.groupingBy { it.date }.eachCount().toSortedMap()
        val entries = mutableListOf<BarEntry>()
        var i = 0
        for (entry in dailyCounts.entries) {
            entries.add(BarEntry(i.toFloat(), entry.value.toFloat()))
            i++
        }

        val dataSet = BarDataSet(entries, "Entries per Day").apply {
            color = Color.parseColor("#45B7D1")
            valueTextColor = Color.BLACK
        }
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.data = BarData(dataSet).apply { barWidth = 0.6f }
        barChart.setFitBars(true)
        barChart.animateY(800)
        barChart.invalidate()
    }
}
