package com.fenghaohao.a202305100107.finance.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.model.Item
import java.text.SimpleDateFormat
import java.util.*

/**
 * 商品/失物列表适配器（瀑布流布局）
 */
class ItemAdapter(
    private val items: List<Item>,
    private val onItemClick: (Item) -> Unit,
    private val onFavoriteClick: ((Item) -> Unit)? = null
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_staggered, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvItemTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        private val tvPublisher: TextView = itemView.findViewById(R.id.tvItemPublisher)
        private val tvTime: TextView = itemView.findViewById(R.id.tvItemTime)
        private val tvType: TextView = itemView.findViewById(R.id.tvItemType)
        private val ivImage: ImageView? = itemView.findViewById(R.id.ivItemImage)
        private val btnFavorite: ImageButton? = itemView.findViewById(R.id.btnFavorite)

        fun bind(item: Item) {
            tvTitle.text = item.title
            tvDescription.text = item.description
            // publisher是String类型，不是User对象
            tvPublisher.text = "发布者: ${item.publisher}"
            tvTime.text = dateFormat.format(Date(item.publishTime))
            
            // 加载图片 - 使用imageUrl字段（String?类型）
            if (item.imageUrl != null && ivImage != null) {
                ivImage.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(ivImage)
            } else if (ivImage != null) {
                ivImage.visibility = View.GONE
            }
            
            when (item.type) {
                Item.ItemType.PRODUCT -> {
                    tvType.text = "商品"
                    tvPrice.text = if (item.price != null) "¥${item.price}" else "面议"
                    tvPrice.visibility = View.VISIBLE
                }
                Item.ItemType.LOST_FOUND -> {
                    tvType.text = "失物招领"
                    tvPrice.visibility = View.GONE
                }
            }

            itemView.setOnClickListener { onItemClick(item) }
            
            // 设置收藏按钮
            btnFavorite?.setOnClickListener { view ->
                view.isEnabled = false // 防止重复点击
                onFavoriteClick?.invoke(item)
                view.isEnabled = true
            }
            
            // 更新收藏按钮状态
            updateFavoriteButton(item)
        }
        
        private fun updateFavoriteButton(item: Item) {
            btnFavorite?.let { btn ->
                if (item.isFavorite) {
                    btn.setImageResource(android.R.drawable.star_big_on)
                    btn.contentDescription = "已收藏"
                } else {
                    btn.setImageResource(android.R.drawable.star_big_off)
                    btn.contentDescription = "收藏"
                }
            }
        }
    }
}



