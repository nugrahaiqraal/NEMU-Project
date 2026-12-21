package com.unipma.nemu

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var chatAdapter: ChatAdapter
    private var chatId: String = ""
    private var receiverName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        chatId = intent.getStringExtra("chatId") ?: ""
        receiverName = intent.getStringExtra("receiverName") ?: "Pengguna"

        if (chatId.isEmpty()) {
            Toast.makeText(this, "Ruang obrolan tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val db = FirebaseFirestore.getInstance()
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        // --- Header ---
        val tvName = findViewById<TextView>(R.id.tvChatName)
        val tvAvatar = findViewById<TextView>(R.id.tvChatAvatar)
        val tvSubtitle = findViewById<TextView>(R.id.tvChatSubtitle)

        fun showName(name: String) {
            tvName.text = name
            tvAvatar.text = name.trim().firstOrNull()?.uppercase() ?: "P"
        }
        showName(receiverName)

        findViewById<ImageButton>(R.id.btnBackChat).setOnClickListener { finish() }

        // Ambil nama lawan bicara & nama barang dari dokumen chat
        db.collection("chats").document(chatId).get().addOnSuccessListener { doc ->
            val itemName = doc.getString("itemName")
            tvSubtitle.text = if (!itemName.isNullOrBlank()) "Barang: $itemName" else "Obrolan NEMU"

            val s = doc.getString("senderId") ?: ""
            val r = doc.getString("receiverId") ?: ""
            val otherUid = if (s == myUid) r else s
            if (otherUid.isNotEmpty()) {
                db.collection("users").document(otherUid).get().addOnSuccessListener { u ->
                    val nama = u.getString("nama")
                    if (!nama.isNullOrBlank()) showName(nama)
                }
            }
        }

        // --- Banner keamanan bisa ditutup ---
        val banner = findViewById<View>(R.id.bannerSafety)
        findViewById<View>(R.id.btnCloseBanner).setOnClickListener { banner.visibility = View.GONE }

        // --- Daftar pesan ---
        val rvMessages = findViewById<RecyclerView>(R.id.rvMessages)
        val tvEmpty = findViewById<TextView>(R.id.tvEmptyChat)
        rvMessages.layoutManager = LinearLayoutManager(this)
        chatAdapter = ChatAdapter(mutableListOf())
        rvMessages.adapter = chatAdapter

        // Saat keyboard muncul, daftar otomatis turun ke pesan terakhir
        rvMessages.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom && chatAdapter.itemCount > 0) {
                rvMessages.post { rvMessages.scrollToPosition(chatAdapter.itemCount - 1) }
            }
        }

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend = findViewById<View>(R.id.btnSend)
        var lastMarkedCount = -1

        // Ambil pesan secara real-time
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Gagal memuat: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val messages = snapshot.toObjects(Message::class.java)
                    chatAdapter.setData(messages)
                    tvEmpty.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
                    if (messages.isNotEmpty()) {
                        rvMessages.scrollToPosition(messages.size - 1)
                    }
                    // Tandai sudah dibaca jika pesan terakhir dari lawan bicara
                    val last = messages.lastOrNull()
                    if (last != null && last.senderId != myUid && messages.size != lastMarkedCount) {
                        lastMarkedCount = messages.size
                        db.collection("chats").document(chatId).update("unread", false)
                    }
                }
            }

        // Kirim pesan
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val msg = hashMapOf(
                    "senderId" to myUid,
                    "text" to text,
                    "timestamp" to FieldValue.serverTimestamp()
                )
                etMessage.setText("") // kosongkan langsung agar terasa responsif
                db.collection("chats")
                    .document(chatId)
                    .collection("messages")
                    .add(msg)
                    .addOnSuccessListener {
                        db.collection("chats").document(chatId).update(
                            mapOf(
                                "lastMessage" to text,
                                "lastSenderId" to myUid,
                                "unread" to true,
                                "time" to System.currentTimeMillis()
                            )
                        )
                    }
                    .addOnFailureListener {
                        etMessage.setText(text) // kembalikan teks jika gagal
                        Toast.makeText(this, "Gagal kirim: ${it.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}
