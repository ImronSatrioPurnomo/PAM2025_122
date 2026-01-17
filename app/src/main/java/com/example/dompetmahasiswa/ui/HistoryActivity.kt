package com.example.dompetmahasiswa.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.databinding.ActivityHistoryBinding
import com.example.dompetmahasiswa.util.currentMonthKey
import com.example.dompetmahasiswa.util.shiftMonthKey
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var b: ActivityHistoryBinding
    private lateinit var adapter: ExpenseAdapter

    private var selectedMonthKey: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Ambil bulan dari MainActivity kalau ada, kalau nggak fallback ke bulan sekarang
        selectedMonthKey = intent.getStringExtra("monthKey") ?: currentMonthKey()
        updateMonthUI()

        adapter = ExpenseAdapter(
            onLongClickDelete = { expense ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus?")
                    .setMessage("Yakin hapus pengeluaran ini?")
                    .setPositiveButton("Hapus") { _, _ ->
                        lifecycleScope.launch {
                            AppDatabase.get(this@HistoryActivity).expenseDao().delete(expense)
                            load(selectedMonthKey)
                            Toast.makeText(this@HistoryActivity, "Dihapus", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter

        b.btnPrevMonth.setOnClickListener {
            selectedMonthKey = shiftMonthKey(selectedMonthKey, -1)
            updateMonthUI()
            load(selectedMonthKey)
        }

        b.btnNextMonth.setOnClickListener {
            selectedMonthKey = shiftMonthKey(selectedMonthKey, 1)
            updateMonthUI()
            load(selectedMonthKey)
        }
    }

    override fun onResume() {
        super.onResume()
        load(selectedMonthKey)
    }

    private fun updateMonthUI() {
        b.tvMonth.text = "Bulan: $selectedMonthKey"
    }

    private fun load(monthKey: String) {
        lifecycleScope.launch {
            val db = AppDatabase.get(this@HistoryActivity)
            val list = db.expenseDao().listByMonth(monthKey)

            adapter.submit(list)
            b.tvInfo.text = "Total item: ${list.size} (Long-press untuk hapus)"
        }
    }
}
