package com.unipma.nemu

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Chat(
    var chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val itemName: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val unread: Boolean = false,
    val time: Long = 0
)

data class Message(
    val senderId: String = "",
    val text: String = "",
    @ServerTimestamp val timestamp: Date? = null
)