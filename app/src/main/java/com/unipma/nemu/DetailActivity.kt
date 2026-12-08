package com.unipma.nemu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
        val targetUserId = intent.getStringExtra("userId") ?: "" // Ambil userId pemilik laporan

        // 2. Hubungkan ke komponen XML
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvLoc = findViewById<TextView>(R.id.tvDetailLocation)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDesc)
        val tvStatus = findViewById<TextView>(R.id.tvDetailStatus)
        val ivImage = findViewById<ImageView>(R.id.ivDetailImage)
        val btnContact = findViewById<Button>(R.id.btnContact)

        // 3. Tampilkan Data Asli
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

        // 5. Tampilkan gambar dari Base64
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

        // 6. Aksi Tombol Hubungi (Membuka Chat)
        btnContact.setOnClickListener {
            val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

            // Cegah chat ke diri sendiri
            if (currentUid == targetUserId || targetUserId.isEmpty()) {
                Toast.makeText(this, "Ini laporan Anda sendiri", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Buat ID Room Chat yang unik (diurutkan agar tidak dobel)
            val roomId = if (currentUid < targetUserId) "$currentUid-$targetUserId" else "$targetUserId-$currentUid"

            // Simpan data chat ke Firestore (jika belum ada)
            val chatData = hashMapOf(
                "senderId" to currentUid,
                "receiverId" to targetUserId,
                "itemName" to name,
                "lastMessage" to "Mulai obrolan...",
                "time" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance().collection("chats").document(roomId).set(chatData)

            // Buka ChatActivity
            val chatIntent = Intent(this, ChatActivity::class.java)
            chatIntent.putExtra("chatId", roomId)
            chatIntent.putExtra("receiverName", "Pengguna") // Bisa diganti dengan nama pemilik jika ada datanya
            startActivity(chatIntent)
        }
    }
}