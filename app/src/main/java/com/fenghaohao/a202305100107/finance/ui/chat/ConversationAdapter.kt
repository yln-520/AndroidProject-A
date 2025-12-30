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
import com.fenghaohao.a202305100107.finance.data.model.Conversation
import com.fenghaohao.a202305100107.finance.data.model.Message
import java.text.SimpleDateFormat
import java.util.*

class ConversationAdapter(
    private val onItemClick: (Conversation) -> Unit
) : ListAdapter<Conversation, ConversationAdapter.ConversationViewHolder>(ConversationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ConversationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivAvatar: ImageView = itemView.findViewById(R.id.ivAvatar)
        private val tvUsername: TextView = itemView.findViewById(R.id.tvUsername)
        private val tvLastMessage: TextView = itemView.findViewById(R.id.tvLastMessage)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        private val tvUnreadCount: TextView = itemView.findViewById(R.id.tvUnreadCount)

        fun bind(conversation: Conversation) {
            tvUsername.text = conversation.participant.username
            
            // 设置最后消息
            tvLastMessage.text = conversation.lastMessage?.content ?: "暂无消息"
            
            // 设置时间
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            tvTime.text = conversation.lastMessage?.let { 
                timeFormat.format(Date(it.timestamp))
            } ?: ""
            
            // 设置未读数量
            if (conversation.unreadCount > 0) {
                tvUnreadCount.visibility = View.VISIBLE
                tvUnreadCount.text = if (conversation.unreadCount > 99) "99+" else conversation.unreadCount.toString()
            } else {
                tvUnreadCount.visibility = View.GONE
            }
            
            // 加载头像
            Glide.with(itemView.context)
                .load(conversation.participant.avatar)
                .placeholder(R.drawable.placeholder_avatar)
                .error(R.drawable.placeholder_avatar)
                .circleCrop()
                .into(ivAvatar)
            
            // 设置点击事件
            itemView.setOnClickListener { onItemClick(conversation) }
        }
    }

    private class ConversationDiffCallback : DiffUtil.ItemCallback<Conversation>() {
        override fun areItemsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem == newItem
        }
    }
}
