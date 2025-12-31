package com.fenghaohao.a202305100107.finance.ui.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.model.Message
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(private val currentUserId: String) : ListAdapter<Message, ChatAdapter.MessageViewHolder>(MessageDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return MessageViewHolder(view, currentUserId)
    }
    
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class MessageViewHolder(itemView: View, private val currentUserId: String) : RecyclerView.ViewHolder(itemView) {
        private val tvContent: TextView = itemView.findViewById(R.id.tvMessageContent)
        private val tvTime: TextView = itemView.findViewById(R.id.tvMessageTime)
        private val cardView: androidx.cardview.widget.CardView = itemView.findViewById(R.id.cardViewMessage)
        private val constraintLayout: androidx.constraintlayout.widget.ConstraintLayout = itemView as androidx.constraintlayout.widget.ConstraintLayout
        
        private val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        
        fun bind(message: Message) {
            tvContent.text = message.content
            tvTime.text = dateFormat.format(Date(message.timestamp))
            
            // 判断是发送的消息还是接收的消息
            val isSent = message.senderId == currentUserId
            
            // 设置消息对齐方式和背景色
            val layoutParams = cardView.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            if (isSent) {
                // 发送的消息：右对齐，蓝色背景
                layoutParams.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                layoutParams.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
                layoutParams.startToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
                cardView.setCardBackgroundColor(itemView.context.getColor(com.fenghaohao.a202305100107.finance.R.color.colorPrimary))
            } else {
                // 接收的消息：左对齐，灰色背景
                layoutParams.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
                layoutParams.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
                layoutParams.endToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
                cardView.setCardBackgroundColor(itemView.context.getColor(android.R.color.darker_gray))
            }
            cardView.layoutParams = layoutParams
        }
    }
    
    class MessageDiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem == newItem
        }
    }
}



