package com.fenghaohao.a202305100107.finance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.model.Message
import java.text.SimpleDateFormat
import java.util.*

/**
 * 消息列表适配器
 */
class MessageAdapter(
    private val messages: List<Message>,
    private val onItemClick: (Message) -> Unit
) : RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount() = messages.size

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvMessageTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvMessageContent)
        private val tvSender: TextView = itemView.findViewById(R.id.tvMessageSender)
        private val tvTime: TextView = itemView.findViewById(R.id.tvMessageTime)
        private val indicator: View = itemView.findViewById(R.id.viewUnreadIndicator)

        fun bind(message: Message) {
            tvTitle.text = message.title
            tvContent.text = message.content
            tvSender.text = "来自: ${message.sender}"
            tvTime.text = dateFormat.format(Date(message.time))
            
            // 未读消息显示指示器
            indicator.visibility = if (message.isRead) View.GONE else View.VISIBLE

            itemView.setOnClickListener { onItemClick(message) }
        }
    }
}



