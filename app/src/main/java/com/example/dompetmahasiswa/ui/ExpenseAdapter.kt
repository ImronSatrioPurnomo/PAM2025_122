package com.example.dompetmahasiswa.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dompetmahasiswa.data.entity.ExpenseEntity
import com.example.dompetmahasiswa.databinding.ItemExpenseBinding
import com.example.dompetmahasiswa.util.rupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpenseAdapter(
    private val onLongClickDelete: (ExpenseEntity) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.VH>() {

    private val items = mutableListOf<ExpenseEntity>()
    private val df = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))

    fun submit(list: List<ExpenseEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val b: ItemExpenseBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.b.tvTitle.text = "${item.category} • ${rupiah(item.amount)}"
        holder.b.tvSub.text = "${df.format(Date(item.dateMillis))} • ${item.note ?: "-"}"

        holder.b.tvTag.text = if (item.spentFromSaving) {
            val rt = if (item.reasonType == "URGENT") "Urgent" else "Keinginan"
            "Pakai tabungan • $rt • ${item.reasonNote ?: ""}"
        } else {
            "Normal"
        }

        holder.itemView.setOnLongClickListener {
            onLongClickDelete(item)
            true
        }
    }

    override fun getItemCount() = items.size
}
