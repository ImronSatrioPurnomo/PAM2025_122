package com.example.dompetmahasiswa.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dompetmahasiswa.data.entity.WishlistEntity
import com.example.dompetmahasiswa.databinding.ItemWishlistBinding
import com.example.dompetmahasiswa.util.rupiah

class WishlistAdapter(
    private val onToggleStatus: (WishlistEntity, String) -> Unit,
    private val onLongDelete: (WishlistEntity) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.VH>() {

    private val items = mutableListOf<WishlistEntity>()

    fun submit(list: List<WishlistEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val b: ItemWishlistBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.b.tvTitle.text = "${item.name} • ${rupiah(item.estPrice)}"
        holder.b.tvSub.text = item.note ?: "-"
        holder.b.cbBought.isChecked = item.status == "BOUGHT"

        holder.b.cbBought.setOnCheckedChangeListener(null)
        holder.b.cbBought.isChecked = item.status == "BOUGHT"
        holder.b.cbBought.setOnCheckedChangeListener { _, isChecked ->
            onToggleStatus(item, if (isChecked) "BOUGHT" else "PENDING")
        }

        holder.itemView.setOnLongClickListener {
            onLongDelete(item)
            true
        }
    }

    override fun getItemCount() = items.size
}
