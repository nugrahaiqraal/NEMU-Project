package com.unipma.nemu

import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReportAdapter(private val list: MutableList<Report>) : RecyclerView.Adapter<ReportAdapter.VH>() {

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

        // Menampilkan data ke kartu di Beranda
        holder.name.text = item.itemName
        holder.loc.text = item.location

        if (item.type == "hilang") {
            holder.badge.text = "HILANG"
            holder.badge.setTextColor(0xFFEF4444.toInt())
            holder.badge.setBackgroundColor(0xFFFEE2E2.toInt())
        } else {
            holder.badge.text = "DITEMUKAN"
            holder.badge.setTextColor(0xFF10B981.toInt())
            holder.badge.setBackgroundColor(0xFFD1FAE5.toInt())
        }

        // --- LOGIKA BARU: MENAMPILKAN GAMBAR DARI BASE64 ---
        if (item.imageUrl.isNotEmpty()) {
            try {
                // Ubah teks Base64 kembali menjadi gambar
                val imageBytes = Base64.decode(item.imageUrl, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                holder.img.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                // Jika gagal decode, tampilkan kotak kosong
                holder.img.setImageResource(0)
            }
        } else {
            // Jika tidak ada gambar, tampilkan kotak kosong
            holder.img.setImageResource(0)
        }

        // KLIK KARTU: Kirim data asli ke DetailActivity
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailActivity::class.java)
            intent.putExtra("itemName", item.itemName)
            intent.putExtra("location", item.location)
            intent.putExtra("description", item.description)
            intent.putExtra("imageUrl", item.imageUrl) // Kirim teks Base64
            intent.putExtra("type", item.type)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = list.size
}