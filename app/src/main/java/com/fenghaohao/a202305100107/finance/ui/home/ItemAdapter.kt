package com.fenghaohao.a202305100107.finance.ui.home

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
import com.fenghaohao.a202305100107.finance.data.model.Item
import com.fenghaohao.a202305100107.finance.data.model.ItemType
import java.text.SimpleDateFormat
import java.util.*

class ItemAdapter(
    private val onItemClick: (Item) -> Unit,
    private val onFavoriteClick: (Item) -> Unit
) : ListAdapter<Item, ItemAdapter.ItemViewHolder>(ItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvItemTitle)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        private val tvTime: TextView = itemView.findViewById(R.id.tvItemTime)
        private val tvType: TextView = itemView.findViewById(R.id.tvItemType)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        private val tvPublisher: TextView = itemView.findViewById(R.id.tvItemPublisher)

        fun bind(item: Item) {
            tvTitle.text = item.title
            tvDescription.text = item.description
            tvPublisher.text = "发布者: ${item.publisher.username}"

            // 设置价格显示
            tvPrice.text = when (item.type) {
                ItemType.PRODUCT -> "¥${item.price ?: "0"}"
                ItemType.LOST_FOUND -> if (item.price != null) "酬金 ¥${item.price}" else "失物招领"
            }

            // 设置类型标签
            tvType.text = when (item.type) {
                ItemType.PRODUCT -> "二手"
                ItemType.LOST_FOUND -> "失物"
            }

            // 设置时间
            val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
            tvTime.text = timeFormat.format(Date(item.publishTime))

            // 加载图片
            if (item.images.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(item.images.first())
                    .centerCrop()
                    .into(ivImage)
            } else {
                ivImage.setImageDrawable(null)
            }

            // 设置点击事件
            itemView.setOnClickListener { onItemClick(item) }
            itemView.setOnLongClickListener {
                onFavoriteClick(item)
                true
            }
        }
    }

    private class ItemDiffCallback : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
            return oldItem == newItem
        }
    }
}
