package com.unipma.nemu

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotificationAdapter(
    private val items: MutableList<Chat>,
    private val nameOf: (String) -> String,
    private val onClick: (Chat) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.VH>() {

    fun setData(list: List<Chat>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvNotifTitle)
        val body: TextView = v.findViewById(R.id.tvNotifBody)
        val time: TextView = v.findViewById(R.id.tvNotifTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val chat = items[position]
        holder.title.text = "${nameOf(chat.lastSenderId)} • ${chat.itemName}"
        holder.body.text = chat.lastMessage
        holder.time.text = if (chat.time > 0) {
            DateUtils.getRelativeTimeSpanString(
                chat.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
            ).toString()
        } else ""
        holder.itemView.setOnClickListener { onClick(chat) }
    }

    override fun getItemCount() = items.size
}