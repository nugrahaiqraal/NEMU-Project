package com.unipma.nemu

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatListAdapter(private val list: MutableList<Chat>) : RecyclerView.Adapter<ChatListAdapter.VH>() {

    fun setData(newList: List<Chat>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvChatName)
        val item: TextView = v.findViewById(R.id.tvChatItem)
        val lastMsg: TextView = v.findViewById(R.id.tvLastMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_chat, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val chat = list[position]

        // Tampilkan Data
        holder.name.text = "Obrolan" // Bisa diganti nama asli jika ada datanya
        holder.item.text = "Barang: ${chat.itemName}"
        holder.lastMsg.text = chat.lastMessage

        // Klik untuk masuk ke ruang chat
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, ChatActivity::class.java)
            intent.putExtra("chatId", chat.chatId)
            intent.putExtra("receiverName", "Pengguna") // Bisa diubah nanti
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = list.size
}