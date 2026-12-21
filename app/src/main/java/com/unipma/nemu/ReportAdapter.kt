package com.unipma.nemu

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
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
            "Dicari" -> styleBadge(holder.badge, "DICARI", 0xFFEF4444.toInt(), 0xFFFEE2E2.toInt())
            "Ditemukan" -> styleBadge(holder.badge, "DITEMUKAN", 0xFF10B981.toInt(), 0xFFD1FAE5.toInt())
            "Selesai" -> styleBadge(holder.badge, "SELESAI", 0xFF6B7280.toInt(), 0xFFF3F4F6.toInt())
            else -> {
                if (item.type == "hilang") {
                    styleBadge(holder.badge, "HILANG", 0xFFEF4444.toInt(), 0xFFFEE2E2.toInt())
                } else {
                    styleBadge(holder.badge, "DITEMUKAN", 0xFF10B981.toInt(), 0xFFD1FAE5.toInt())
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
            val context = holder.itemView.context
            val currentUid = FirebaseAuth.getInstance().currentUser?.uid

            // JIKA DARI AKTIVITAS DAN LAPORAN MILIK SENDIRI -> Ubah Status / Hapus
            if (isFromActivity && item.userId == currentUid) {
                // Opsi hapus hanya muncul untuk laporan yang sudah selesai
                val options = if (item.status == "Selesai") {
                    arrayOf("Dicari", "Ditemukan", "Selesai", "Hapus Laporan")
                } else {
                    arrayOf("Dicari", "Ditemukan", "Selesai")
                }

                AlertDialog.Builder(context)
                    .setTitle("Kelola Laporan")
                    .setItems(options) { _, which ->
                        val choice = options[which]
                        if (choice == "Hapus Laporan") {
                            confirmDelete(context, item)
                        } else {
                            FirebaseFirestore.getInstance()
                                .collection("reports")
                                .document(item.id)
                                .update("status", choice)
                        }
                    }
                    .show()
            } else {
                // JIKA DARI BERANDA ATAU LAPORAN ORANG LAIN -> Buka DetailActivity
                val intent = Intent(context, DetailActivity::class.java)
                intent.putExtra("itemName", item.itemName)
                intent.putExtra("location", item.location)
                intent.putExtra("description", item.description)
                intent.putExtra("imageUrl", item.imageUrl)
                intent.putExtra("type", item.type)
                intent.putExtra("userId", item.userId) // Kirim userId untuk fitur chat
                context.startActivity(intent)
            }
        }
    }

    // Konfirmasi sebelum menghapus laporan secara permanen
    private fun confirmDelete(context: Context, item: Report) {
        AlertDialog.Builder(context)
            .setTitle("Hapus laporan?")
            .setMessage("Laporan \"${item.itemName}\" akan dihapus permanen dan tidak bisa dikembalikan.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                FirebaseFirestore.getInstance()
                    .collection("reports")
                    .document(item.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Laporan dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Gagal menghapus: ${it.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .show()
    }

    // Badge status dengan sudut membulat (warna latar lewat tint)
    private fun styleBadge(tv: TextView, text: String, textColor: Int, bgColor: Int) {
        tv.text = text
        tv.setTextColor(textColor)
        tv.backgroundTintList = ColorStateList.valueOf(bgColor)
    }

    override fun getItemCount() = list.size
}