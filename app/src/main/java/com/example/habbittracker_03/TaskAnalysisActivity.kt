package com.example.habbittracker_03

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class TaskAnalysisActivity : AppCompatActivity() {

    private lateinit var backButton: Button
    private lateinit var titleText: TextView
    private lateinit var lineChart: LineChart
    private lateinit var pieChart: PieChart
    private lateinit var barChart: BarChart

    private lateinit var taskStorageHelper: TaskStorageHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_analysis)

        taskStorageHelper = TaskStorageHelper(this)

        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.chartTitle)
        lineChart = findViewById(R.id.tasksLineChart)
        pieChart = findViewById(R.id.tasksPieChart)
        barChart = findViewById(R.id.tasksBarChart)

        backButton.setOnClickListener {
            try {
                val intent = Intent(this, profile::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                finish()
            } catch (_: Throwable) {
                finish()
            }
        }

        try {
            setupLineChart()
            setupPieChart()
            setupBarChart()
        } catch (_: Throwable) {
            titleText.text = "Unable to load task analysis"
            try { lineChart.clear() } catch (_: Throwable) {}
            try { pieChart.clear() } catch (_: Throwable) {}
            try { barChart.clear() } catch (_: Throwable) {}
        }
    }

    private fun getTasksLast7Days(): List<Task> {
        val allTasks = taskStorageHelper.getTasks()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val todayCal = Calendar.getInstance()
        val weekAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }

        return allTasks.filter { task ->
            try {
                val date = sdf.parse(task.dateTime) ?: return@filter false
                date.after(weekAgoCal.time) && !date.after(todayCal.time)
            } catch (_: Throwable) {
                false
            }
        }.sortedBy { sdf.parse(it.dateTime)?.time ?: Long.MAX_VALUE }
    }

    private fun setupLineChart() {
        val tasks = getTasksLast7Days()
        if (tasks.isEmpty()) {
            titleText.text = "No tasks to analyze"
            return
        }

        // Done vs Pending per day (two lines)
        val sdfDay = SimpleDateFormat("MM-dd", Locale.getDefault())
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val doneByDay = TreeMap<String, Int>()
        val pendingByDay = TreeMap<String, Int>()
        for (task in tasks) {
            val d = sdf.parse(task.dateTime) ?: continue
            val key = sdfDay.format(d)
            if (task.isDone) doneByDay[key] = (doneByDay[key] ?: 0) + 1 else pendingByDay[key] = (pendingByDay[key] ?: 0) + 1
        }

        val dayKeys = TreeSet<String>().apply {
            addAll(doneByDay.keys)
            addAll(pendingByDay.keys)
        }.toList()

        val doneEntries = mutableListOf<Entry>()
        val pendingEntries = mutableListOf<Entry>()
        for (i in dayKeys.indices) {
            val key = dayKeys[i]
            doneEntries.add(Entry(i.toFloat(), (doneByDay[key] ?: 0).toFloat()))
            pendingEntries.add(Entry(i.toFloat(), (pendingByDay[key] ?: 0).toFloat()))
        }

        val doneSet = LineDataSet(doneEntries, "Done").apply {
            color = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#4CAF50"))
            lineWidth = 3f
            circleRadius = 4f
            setDrawValues(false)
        }
        val pendingSet = LineDataSet(pendingEntries, "Pending").apply {
            color = Color.parseColor("#FF9800")
            setCircleColor(Color.parseColor("#FF9800"))
            lineWidth = 3f
            circleRadius = 4f
            setDrawValues(false)
        }
        lineChart.data = LineData(doneSet, pendingSet)
        lineChart.description.isEnabled = false
        lineChart.legend.isEnabled = false

        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val idx = value.toInt()
                if (idx < 0 || idx >= dayKeys.size) return ""
                return dayKeys[idx]
            }
        }
        lineChart.axisRight.isEnabled = false
        lineChart.animateX(800)
        lineChart.invalidate()
    }

    private fun setupPieChart() {
        val tasks = getTasksLast7Days()
        if (tasks.isEmpty()) {
            pieChart.clear()
            return
        }

        val done = tasks.count { it.isDone }
        val todo = tasks.size - done

        val entries = listOf(
            PieEntry(done.toFloat(), "Completed"),
            PieEntry(todo.toFloat(), "Pending")
        )
        val dataSet = PieDataSet(entries, "").apply {
            setColors(
                Color.parseColor("#66BB6A"), // green
                Color.parseColor("#FFA726")  // orange
            )
            sliceSpace = 2f
            valueTextColor = Color.BLACK
        }
        pieChart.data = PieData(dataSet)
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.animateY(800)
        pieChart.invalidate()
    }

    private fun setupBarChart() {
        val tasks = getTasksLast7Days()
        if (tasks.isEmpty()) {
            barChart.clear()
            return
        }

        val sdfDay = SimpleDateFormat("MM-dd", Locale.getDefault())
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val doneByDay = TreeMap<String, Int>()
        val pendingByDay = TreeMap<String, Int>()
        for (task in tasks) {
            val d = sdf.parse(task.dateTime) ?: continue
            val key = sdfDay.format(d)
            if (task.isDone) doneByDay[key] = (doneByDay[key] ?: 0) + 1 else pendingByDay[key] = (pendingByDay[key] ?: 0) + 1
        }

        val dayKeys = TreeSet<String>().apply {
            addAll(doneByDay.keys)
            addAll(pendingByDay.keys)
        }.toList()

        val doneEntries = mutableListOf<BarEntry>()
        val pendingEntries = mutableListOf<BarEntry>()
        for (i in dayKeys.indices) {
            val key = dayKeys[i]
            doneEntries.add(BarEntry(i.toFloat(), (doneByDay[key] ?: 0).toFloat()))
            pendingEntries.add(BarEntry(i.toFloat(), (pendingByDay[key] ?: 0).toFloat()))
        }

        val doneSet = BarDataSet(doneEntries, "Done").apply {
            color = Color.parseColor("#42A5F5")
            valueTextColor = Color.BLACK
        }
        val pendingSet = BarDataSet(pendingEntries, "Pending").apply {
            color = Color.parseColor("#EF5350")
            valueTextColor = Color.BLACK
        }

        val barData = BarData(doneSet, pendingSet)
        val groupSpace = 0.2f
        val barSpace = 0.05f
        val barWidth = 0.35f
        barData.barWidth = barWidth
        barChart.data = barData
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = true
        barChart.axisRight.isEnabled = false
        barChart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            isGranularityEnabled = true
            setDrawGridLines(false)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val idx = value.toInt()
                    if (idx < 0 || idx >= dayKeys.size) return ""
                    return dayKeys[idx]
                }
            }
        }
        // X axis bounds for grouping
        barChart.xAxis.axisMinimum = 0f
        barChart.xAxis.axisMaximum = dayKeys.size.toFloat()
        // Group the bars: (barWidth + barSpace) * 2 + groupSpace must be <= 1.0
        barChart.groupBars(0f, groupSpace, barSpace)
        barChart.setFitBars(false)
        barChart.animateY(800)
        barChart.invalidate()
    }
}


