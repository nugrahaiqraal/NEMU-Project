package com.unipma.nemu

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Tombol Back
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // 1. Ambil data dari Intent (data yang dikirim dari Adapter)
        val name = intent.getStringExtra("itemName") ?: ""
        val location = intent.getStringExtra("location") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val type = intent.getStringExtra("type") ?: ""

        // 2. Hubungkan ke komponen XML
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvLoc = findViewById<TextView>(R.id.tvDetailLocation)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDesc)
        val tvStatus = findViewById<TextView>(R.id.tvDetailStatus)
        val ivImage = findViewById<ImageView>(R.id.ivDetailImage)
        val btnContact = findViewById<Button>(R.id.btnContact)

        // 3. Tampilkan Data Asli (Jika kosong, biarkan kosong)
        tvName.text = name
        tvLoc.text = location
        tvDesc.text = if (description.isNotEmpty()) description else "Tidak ada deskripsi."

        // 4. Atur status dan tombol
        if (type == "hilang") {
            tvStatus.text = "HILANG"
            tvStatus.setTextColor(0xFFEF4444.toInt())
            tvStatus.setBackgroundColor(0xFFFEE2E2.toInt())
            btnContact.text = "Hubungi Pemilik"
        } else {
            tvStatus.text = "DITEMUKAN"
            tvStatus.setTextColor(0xFF10B981.toInt())
            tvStatus.setBackgroundColor(0xFFD1FAE5.toInt())
            btnContact.text = "Hubungi Penemu"
        }

        // 5. Tampilkan gambar (jika ada)
        // Tampilkan gambar dari Base64
        if (imageUrl.isNotEmpty()) {
            try {
                val imageBytes = android.util.Base64.decode(imageUrl, android.util.Base64.DEFAULT)
                val decodedImage = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ivImage.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                ivImage.setImageResource(0)
            }
        } else {
            ivImage.setImageResource(0)
        }

        // Aksi tombol (fitur chat menyusul)
        btnContact.setOnClickListener {
            Toast.makeText(this, "Fitur chat akan segera hadir!", Toast.LENGTH_SHORT).show()
        }
    }
}