package com.fenghaohao.a202305100107.finance.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.model.Message
import com.fenghaohao.a202305100107.finance.data.model.MessageType
import java.text.SimpleDateFormat
import java.util.*

class MessageAdapter(
    private val currentUserId: String
) : ListAdapter<Message, MessageAdapter.MessageViewHolder>(MessageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layout = when (viewType) {
            VIEW_TYPE_SENT -> R.layout.item_message_sent
            else -> R.layout.item_message_received
        }
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return MessageViewHolder(view, viewType)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    inner class MessageViewHolder(itemView: View, private val viewType: Int) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        private val ivStatus: ImageView? = itemView.findViewById(R.id.ivStatus)

        fun bind(message: Message) {
            tvMessage.text = message.content
            
            // 设置时间
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            tvTime.text = timeFormat.format(Date(message.timestamp))
            
            // 设置消息状态（仅发送的消息显示状态）
            ivStatus?.let { statusView ->
                when (message.status) {
                    com.fenghaohao.a202305100107.finance.data.model.MessageStatus.SENDING -> {
                        statusView.setImageResource(R.drawable.ic_sending)
                    }
                    com.fenghaohao.a202305100107.finance.data.model.MessageStatus.SENT -> {
                        statusView.setImageResource(R.drawable.ic_sent)
                    }
                    com.fenghaohao.a202305100107.finance.data.model.MessageStatus.DELIVERED -> {
                        statusView.setImageResource(R.drawable.ic_delivered)
                    }
                    com.fenghaohao.a202305100107.finance.data.model.MessageStatus.READ -> {
                        statusView.setImageResource(R.drawable.ic_read)
                    }
                    com.fenghaohao.a202305100107.finance.data.model.MessageStatus.FAILED -> {
                        statusView.setImageResource(R.drawable.ic_failed)
                    }
                }
            }
        }
    }

    private class MessageDiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem == newItem
        }
    }

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }
}
