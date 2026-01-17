package com.example.dompetmahasiswa.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.data.entity.ExpenseEntity
import com.example.dompetmahasiswa.databinding.ActivityAddExpenseBinding
import com.example.dompetmahasiswa.util.currentMonthKey
import kotlinx.coroutines.launch
import java.util.Calendar
import com.example.dompetmahasiswa.R


class AddExpenseActivity : AppCompatActivity() {

    private lateinit var b: ActivityAddExpenseBinding

    private val categories = arrayOf("Makan", "Transport", "Hiburan", "Belanja", "Kuliah", "Lainnya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        b.btnSave.setOnClickListener {
            val amount = b.etAmount.text.toString().trim().toLongOrNull()
            val note = b.etNote.text.toString().trim().ifBlank { null }
            val category = b.spCategory.selectedItem.toString()

            if (amount == null || amount <= 0) {
                toast("Nominal harus > 0")
                return@setOnClickListener
            }

            val monthKey = currentMonthKey()
            val dateMillis = Calendar.getInstance().timeInMillis

            lifecycleScope.launch {
                val db = AppDatabase.get(this@AddExpenseActivity)
                val budget = db.budgetDao().get(monthKey)
                if (budget == null) {
                    toast("Set dulu uang saku & target tabungan ya")
                    return@launch
                }

                val totalBefore = db.expenseDao().totalByMonth(monthKey)
                val idealLimit = budget.allowance - budget.savingTarget
                val totalAfter = totalBefore + amount

                // Warning saat “melewati batas ideal”
                val shouldWarn = (totalBefore <= idealLimit) && (totalAfter > idealLimit)

                if (shouldWarn) {
                    showWarningDialog(
                        onConfirm = { reasonType, reasonNote ->
                            lifecycleScope.launch {
                                db.expenseDao().insert(
                                    ExpenseEntity(
                                        monthKey = monthKey,
                                        dateMillis = dateMillis,
                                        category = category,
                                        amount = amount,
                                        note = note,
                                        spentFromSaving = true,
                                        reasonType = reasonType,
                                        reasonNote = reasonNote
                                    )
                                )
                                toast("Tersimpan (pakai tabungan)")
                                finish()
                            }
                        }
                    )
                } else {
                    db.expenseDao().insert(
                        ExpenseEntity(
                            monthKey = monthKey,
                            dateMillis = dateMillis,
                            category = category,
                            amount = amount,
                            note = note,
                            spentFromSaving = false,
                            reasonType = null,
                            reasonNote = null
                        )
                    )
                    toast("Tersimpan")
                    finish()
                }
            }
        }
    }

    private fun showWarningDialog(onConfirm: (reasonType: String, reasonNote: String) -> Unit) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_warning, null)
        val rg = dialogView.findViewById<RadioGroup>(R.id.rgReason)
        val etReasonNote = dialogView.findViewById<EditText>(R.id.etReasonNote)

        AlertDialog.Builder(this)
            .setTitle("Warning: Menyentuh Tabungan!")
            .setMessage("Pengeluaran ini membuat total melewati batas ideal. Isi alasan dulu.")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                val checkedId = rg.checkedRadioButtonId
                val reasonNote = etReasonNote.text.toString().trim()

                if (checkedId == -1 || reasonNote.isBlank()) {
                    toast("Alasan & catatan wajib diisi")
                    // Re-open dialog (cara cepat)
                    showWarningDialog(onConfirm)
                    return@setPositiveButton
                }

                val reasonType = if (checkedId == R.id.rbUrgent) "URGENT" else "WANT"
                onConfirm(reasonType, reasonNote)
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
