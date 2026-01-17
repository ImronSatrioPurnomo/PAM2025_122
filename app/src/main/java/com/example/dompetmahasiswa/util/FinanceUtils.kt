package com.example.dompetmahasiswa.util

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

fun currentMonthKey(): String {
    val cal = Calendar.getInstance()
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    return "%04d-%02d".format(y, m)
}

fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
    val parts = monthKey.split("-")
    val y = parts[0].toInt()
    val m = parts[1].toInt()

    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, y)
    cal.set(Calendar.MONTH, m - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.add(Calendar.MONTH, deltaMonths)

    val yy = cal.get(Calendar.YEAR)
    val mm = cal.get(Calendar.MONTH) + 1
    return "%04d-%02d".format(yy, mm)
}

fun rupiah(amount: Long): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    return nf.format(amount)
}

data class MonthlySummary(
    val allowance: Long,
    val savingTarget: Long,
    val totalExpense: Long,
    val remaining: Long,
    val usagePercent: Double,
    val status: String,
    val savingCondition: String
)

fun computeSummary(allowance: Long, savingTarget: Long, totalExpense: Long): MonthlySummary {
    val remaining = allowance - totalExpense
    val usagePercent = if (allowance <= 0) 0.0 else (totalExpense.toDouble() / allowance.toDouble()) * 100.0

    val status = when {
        usagePercent < 60.0 -> "Aman"
        usagePercent <= 90.0 -> "Waspada"
        else -> "Bahaya"
    }

    val savingCondition = if (remaining >= savingTarget) "Tercapai" else "Terpakai"

    return MonthlySummary(
        allowance = allowance,
        savingTarget = savingTarget,
        totalExpense = totalExpense,
        remaining = remaining,
        usagePercent = usagePercent,
        status = status,
        savingCondition = savingCondition
    )
}
