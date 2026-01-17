package com.example.dompetmahasiswa.ui

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.databinding.ActivityChartBinding
import com.example.dompetmahasiswa.util.currentMonthKey
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import kotlinx.coroutines.launch

class ChartActivity : AppCompatActivity() {

    private lateinit var b: ActivityChartBinding
    private val monthKey: String by lazy {
        intent.getStringExtra("monthKey") ?: currentMonthKey()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityChartBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.tvTitle.text = "Grafik Pengeluaran • $monthKey"

        b.pieChart.description.isEnabled = false
        b.pieChart.setUsePercentValues(true)
        b.pieChart.setDrawEntryLabels(false) // label kategori kita taruh di luar via ValuePosition
        b.pieChart.setHoleColor(Color.TRANSPARENT)

        // Legend
        b.pieChart.legend.isEnabled = true
        b.pieChart.legend.textSize = 12f
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            val db = AppDatabase.get(this@ChartActivity)
            val rows = db.expenseDao().totalsPerCategory(monthKey)

            if (rows.isEmpty()) {
                b.tvInfo.text = "Belum ada data pengeluaran."
                b.pieChart.clear()
                b.pieChart.invalidate()
                return@launch
            }

            b.tvInfo.text = "Tap slice untuk lihat detail"

            val entries = rows.map { PieEntry(it.total.toFloat(), it.category) }

            val dataSet = PieDataSet(entries, "Kategori").apply {
                // Palette kontras (lebih kebaca buat deuteranopia daripada warna mirip2)
                colors = listOf(
                    Color.parseColor("#1F77B4"), // biru
                    Color.parseColor("#FF7F0E"), // oranye
                    Color.parseColor("#2CA02C"), // hijau
                    Color.parseColor("#9467BD"), // ungu
                    Color.parseColor("#8C564B"), // coklat
                    Color.parseColor("#E377C2"), // pink
                    Color.parseColor("#7F7F7F"), // abu
                    Color.parseColor("#BCBD22"), // olive
                    Color.parseColor("#17BECF")  // cyan
                )

                // Label & persen di luar slice biar gak ngandelin warna
                yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
                xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE

                valueLinePart1Length = 0.45f
                valueLinePart2Length = 0.35f
                valueLineWidth = 2f
                valueLineColor = Color.DKGRAY

                valueTextSize = 12f
                valueTextColor = Color.DKGRAY

                sliceSpace = 2f
                selectionShift = 6f
            }

            val data = PieData(dataSet).apply {
                setDrawValues(true)
                setValueFormatter(PercentFormatter(b.pieChart))
            }

            b.pieChart.data = data
            b.pieChart.invalidate()
        }
    }
}
