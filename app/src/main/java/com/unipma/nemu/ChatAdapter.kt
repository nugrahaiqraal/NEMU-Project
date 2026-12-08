package com.unipma.nemu

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ChatAdapter(private val messages: MutableList<Message>) : RecyclerView.Adapter<ChatAdapter.VH>() {

    fun setData(newList: List<Message>) {
        messages.clear()
        messages.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val text: TextView = v.findViewById(R.id.tvMessageText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val msg = messages[position]
        holder.text.text = msg.text

        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        val params = holder.text.layoutParams as LinearLayout.LayoutParams

        if (msg.senderId == currentUserId) {
            params.gravity = Gravity.END
            holder.text.setBackgroundColor(0xFF004D6E.toInt())
            holder.text.setTextColor(0xFFFFFFFF.toInt())
        } else {
            params.gravity = Gravity.START
            holder.text.setBackgroundColor(0xFFFFFFFF.toInt())
            holder.text.setTextColor(0xFF000000.toInt())
        }
        holder.text.layoutParams = params
    }

    override fun getItemCount() = messages.size
}