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

        // Ambil data dari Intent
        chatId = intent.getStringExtra("chatId") ?: ""
        receiverName = intent.getStringExtra("receiverName") ?: "Pengguna"

        findViewById<TextView>(R.id.tvChatName).text = receiverName
        findViewById<ImageButton>(R.id.btnBackChat).setOnClickListener { finish() }

        val rvMessages = findViewById<RecyclerView>(R.id.rvMessages)
        rvMessages.layoutManager = LinearLayoutManager(this)
        chatAdapter = ChatAdapter(mutableListOf())
        rvMessages.adapter = chatAdapter

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend = findViewById<Button>(R.id.btnSend)

        // Ambil pesan secara Real-time
        FirebaseFirestore.getInstance().collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    chatAdapter.setData(snapshot.toObjects(Message::class.java))
                    rvMessages.scrollToPosition(chatAdapter.itemCount - 1)
                }
            }

        // Kirim Pesan
        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val msg = hashMapOf(
                    "senderId" to FirebaseAuth.getInstance().currentUser?.uid,
                    "text" to text,
                    "timestamp" to FieldValue.serverTimestamp()
                )
                FirebaseFirestore.getInstance().collection("chats")
                    .document(chatId)
                    .collection("messages")
                    .add(msg)
                    .addOnSuccessListener {
                        etMessage.setText("")
                    }
            }
        }
    }
}