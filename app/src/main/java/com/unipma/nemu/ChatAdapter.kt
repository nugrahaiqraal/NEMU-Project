package com.unipma.nemu

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Locale

class ChatAdapter(private val messages: MutableList<Message>) : RecyclerView.Adapter<ChatAdapter.VH>() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun setData(newList: List<Message>) {
        messages.clear()
        messages.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val root: LinearLayout = v.findViewById(R.id.llMessage)
        val text: TextView = v.findViewById(R.id.tvMessageText)
        val time: TextView = v.findViewById(R.id.tvMessageTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val msg = messages[position]
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        val mine = msg.senderId == currentUserId

        holder.text.text = msg.text
        holder.time.text = when {
            msg.timestamp != null -> timeFormat.format(msg.timestamp)
            mine -> "Mengirim..."
            else -> ""
        }

        // Posisi & gaya bubble
        holder.root.gravity = if (mine) Gravity.END else Gravity.START
        if (mine) {
            holder.text.setBackgroundResource(R.drawable.bg_bubble_sent)
            holder.text.setTextColor(0xFFFFFFFF.toInt())
        } else {
            holder.text.setBackgroundResource(R.drawable.bg_bubble_received)
            holder.text.setTextColor(0xFF1F2937.toInt())
        }

        // Jarak lebih lebar saat pengirim berganti, rapat jika berurutan
        val density = holder.itemView.resources.displayMetrics.density
        val sameSender = position > 0 && messages[position - 1].senderId == msg.senderId
        val top = ((if (sameSender) 2 else 12) * density).toInt()
        holder.root.setPadding(0, top, 0, 0)
    }

    override fun getItemCount() = messages.size
}
