package com.example.dompetmahasiswa.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.databinding.ActivityMainBinding
import com.example.dompetmahasiswa.util.computeSummary
import com.example.dompetmahasiswa.util.currentMonthKey
import com.example.dompetmahasiswa.util.rupiah
import com.example.dompetmahasiswa.util.shiftMonthKey
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private var selectedMonthKey: String = currentMonthKey()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnBudget.setOnClickListener {
            startActivity(Intent(this, BudgetActivity::class.java).apply {
                putExtra("monthKey", selectedMonthKey)
            })
        }

        b.btnAddExpense.setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java).apply {
                putExtra("monthKey", selectedMonthKey)
            })
        }

        b.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java).apply {
                putExtra("monthKey", selectedMonthKey)
            })
        }

        b.btnWishlist.setOnClickListener { startActivity(Intent(this, WishlistActivity::class.java)) }

        b.btnChart.setOnClickListener {
            startActivity(Intent(this, ChartActivity::class.java).apply {
                putExtra("monthKey", selectedMonthKey)
            })
        }

        // Tombol ganti bulan
        b.btnPrevMonth.setOnClickListener {
            selectedMonthKey = shiftMonthKey(selectedMonthKey, -1)
            loadSummary(selectedMonthKey)
        }

        b.btnNextMonth.setOnClickListener {
            selectedMonthKey = shiftMonthKey(selectedMonthKey, 1)
            loadSummary(selectedMonthKey)
        }

        loadSummary(selectedMonthKey)
    }

    override fun onResume() {
        super.onResume()
        // kalau balik dari screen lain, refresh bulan yang lagi dipilih
        loadSummary(selectedMonthKey)
    }

    private fun loadSummary(monthKey: String) {
        val db = AppDatabase.get(this)

        lifecycleScope.launch {
            val budget = db.budgetDao().get(monthKey)
            val total = db.expenseDao().totalByMonth(monthKey)

            b.tvMonth.text = "Bulan: $monthKey"

            if (budget == null) {
                b.tvAllowance.text = "Uang saku: (belum diset)"
                b.tvTarget.text = "Target tabungan: (belum diset)"
                b.tvTotal.text = "Total pengeluaran: ${rupiah(total)}"
                b.tvRemaining.text = "Sisa uang: -"
                b.tvStatus.text = "Status: -"
                b.tvSaving.text = "Tabungan: -"
                b.tvPercent.text = "Penggunaan: -"
                return@launch
            }

            val s = computeSummary(budget.allowance, budget.savingTarget, total)

            b.tvAllowance.text = "Uang saku: ${rupiah(s.allowance)}"
            b.tvTarget.text = "Target tabungan: ${rupiah(s.savingTarget)}"
            b.tvTotal.text = "Total pengeluaran: ${rupiah(s.totalExpense)}"
            b.tvRemaining.text = "Sisa uang: ${rupiah(s.remaining)}"
            b.tvStatus.text = "Status: ${s.status}"
            b.tvSaving.text = "Tabungan: ${s.savingCondition}"
            b.tvPercent.text = "Penggunaan: ${"%.1f".format(s.usagePercent)}%"
        }
    }
}