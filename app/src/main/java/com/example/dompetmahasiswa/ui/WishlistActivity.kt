package com.example.dompetmahasiswa.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dompetmahasiswa.data.db.AppDatabase
import com.example.dompetmahasiswa.data.entity.WishlistEntity
import com.example.dompetmahasiswa.databinding.ActivityWishlistBinding
import kotlinx.coroutines.launch
import com.example.dompetmahasiswa.R
import androidx.recyclerview.widget.LinearLayoutManager


class WishlistActivity : AppCompatActivity() {

    private lateinit var b: ActivityWishlistBinding
    private lateinit var adapter: WishlistAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = WishlistAdapter(
            onToggleStatus = { item, newStatus ->
                lifecycleScope.launch {
                    AppDatabase.get(this@WishlistActivity).wishlistDao()
                        .update(item.copy(status = newStatus))
                    load()
                }
            },
            onLongDelete = { item ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus wishlist?")
                    .setPositiveButton("Hapus") { _, _ ->
                        lifecycleScope.launch {
                            AppDatabase.get(this@WishlistActivity).wishlistDao().delete(item)
                            load()
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        b.rv.layoutManager = LinearLayoutManager(this)
        b.rv.adapter = adapter

        b.btnAdd.setOnClickListener { showAddDialog() }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            val list = AppDatabase.get(this@WishlistActivity).wishlistDao().list()
            adapter.submit(list)
            b.tvInfo.text = "Wishlist: ${list.size} (Long-press untuk hapus)"
        }
    }

    private fun showAddDialog() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_add_wishlist, null)
        val etName = v.findViewById<EditText>(R.id.etName)
        val etPrice = v.findViewById<EditText>(R.id.etPrice)
        val etNote = v.findViewById<EditText>(R.id.etNote)

        AlertDialog.Builder(this)
            .setTitle("Tambah Wishlist")
            .setView(v)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString().trim()
                val price = etPrice.text.toString().trim().toLongOrNull()
                val note = etNote.text.toString().trim().ifBlank { null }

                if (name.isBlank() || price == null || price < 0) {
                    Toast.makeText(this, "Input tidak valid", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    AppDatabase.get(this@WishlistActivity).wishlistDao()
                        .insert(WishlistEntity(name = name, estPrice = price, note = note))
                    load()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
