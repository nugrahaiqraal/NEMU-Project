package com.unipma.nemu

data class Chat(
    var chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val itemName: String = "",
    val lastMessage: String = "",
    val time: Long = 0
)

data class Message(
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0
)