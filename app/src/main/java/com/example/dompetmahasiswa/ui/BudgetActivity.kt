package com.example.dompetmahasiswa.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.data.entity.BudgetEntity
import com.example.dompetmahasiswa.databinding.ActivityBudgetBinding
import com.example.dompetmahasiswa.util.currentMonthKey
import kotlinx.coroutines.launch

class BudgetActivity : AppCompatActivity() {

    private lateinit var b: ActivityBudgetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityBudgetBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.tvMonth.text = "Bulan: ${currentMonthKey()}"

        b.btnSave.setOnClickListener {
            val allowance = b.etAllowance.text.toString().trim().toLongOrNull()
            val target = b.etTarget.text.toString().trim().toLongOrNull()

            if (allowance == null || target == null || allowance < 0 || target < 0) {
                Toast.makeText(this, "Input angka yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                AppDatabase.get(this@BudgetActivity)
                    .budgetDao()
                    .upsert(BudgetEntity(currentMonthKey(), allowance, target))

                Toast.makeText(this@BudgetActivity, "Tersimpan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
