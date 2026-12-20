package com.unipma.nemu

import android.os.Bundle
import android.widget.Button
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

        findViewById<TextView>(R.id.tvChatName).text = receiverName
        findViewById<ImageButton>(R.id.btnBackChat).setOnClickListener { finish() }

        val rvMessages = findViewById<RecyclerView>(R.id.rvMessages)
        rvMessages.layoutManager = LinearLayoutManager(this)
        chatAdapter = ChatAdapter(mutableListOf())
        rvMessages.adapter = chatAdapter

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend = findViewById<Button>(R.id.btnSend)

        val db = FirebaseFirestore.getInstance()
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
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
                db.collection("chats")
                    .document(chatId)
                    .collection("messages")
                    .add(msg)
                    .addOnSuccessListener {
                        etMessage.setText("")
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
                        Toast.makeText(this, "Gagal kirim: ${it.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}