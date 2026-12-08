package com.unipma.nemu

import android.app.AlertDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReportAdapter(
    private val list: MutableList<Report>,
    private val isFromActivity: Boolean = false // Parameter pembeda Beranda vs Aktivitas
) : RecyclerView.Adapter<ReportAdapter.VH>() {

    fun setData(newList: List<Report>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.ivImage)
        val name: TextView = v.findViewById(R.id.tvName)
        val loc: TextView = v.findViewById(R.id.tvLocation)
        val badge: TextView = v.findViewById(R.id.tvStatusBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_report, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]

        // 1. Tampilkan Data
        holder.name.text = item.itemName
        holder.loc.text = item.location

        // 2. Atur Warna & Teks Badge Berdasarkan Status
        when (item.status) {
            "Dicari" -> {
                holder.badge.text = "DICARI"
                holder.badge.setTextColor(0xFFEF4444.toInt()) // Merah
                holder.badge.setBackgroundColor(0xFFFEE2E2.toInt())
            }
            "Ditemukan" -> {
                holder.badge.text = "DITEMUKAN"
                holder.badge.setTextColor(0xFF10B981.toInt()) // Hijau
                holder.badge.setBackgroundColor(0xFFD1FAE5.toInt())
            }
            "Selesai" -> {
                holder.badge.text = "SELESAI"
                holder.badge.setTextColor(0xFF6B7280.toInt()) // Abu-abu
                holder.badge.setBackgroundColor(0xFFF3F4F6.toInt())
            }
            else -> {
                // Default jika tipe hilang/temuan
                if (item.type == "hilang") {
                    holder.badge.text = "HILANG"
                    holder.badge.setTextColor(0xFFEF4444.toInt())
                    holder.badge.setBackgroundColor(0xFFFEE2E2.toInt())
                } else {
                    holder.badge.text = "DITEMUKAN"
                    holder.badge.setTextColor(0xFF10B981.toInt())
                    holder.badge.setBackgroundColor(0xFFD1FAE5.toInt())
                }
            }
        }

        // 3. Tampilkan Gambar (Base64)
        if (item.imageUrl.isNotEmpty()) {
            try {
                val imageBytes = Base64.decode(item.imageUrl, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                holder.img.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                holder.img.setImageResource(0)
            }
        } else {
            holder.img.setImageResource(0)
        }

        // 4. Aksi Saat Kartu Diklik
        holder.itemView.setOnClickListener {
            val currentUid = FirebaseAuth.getInstance().currentUser?.uid

            // JIKA DARI AKTIVITAS DAN LAPORAN MILIK SENDIRI -> Ubah Status
            if (isFromActivity && item.userId == currentUid) {
                val options = arrayOf("Dicari", "Ditemukan", "Selesai")
                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Ubah Status Laporan")
                    .setItems(options) { _, which ->
                        val newStatus = options[which]
                        FirebaseFirestore.getInstance()
                            .collection("reports")
                            .document(item.id)
                            .update("status", newStatus)
                    }
                    .show()
            } else {
                // JIKA DARI BERANDA ATAU LAPORAN ORANG LAIN -> Buka DetailActivity
                val intent = Intent(holder.itemView.context, DetailActivity::class.java)
                intent.putExtra("itemName", item.itemName)
                intent.putExtra("location", item.location)
                intent.putExtra("description", item.description)
                intent.putExtra("imageUrl", item.imageUrl)
                intent.putExtra("type", item.type)
                intent.putExtra("userId", item.userId) // Kirim userId untuk fitur chat
                holder.itemView.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = list.size
}