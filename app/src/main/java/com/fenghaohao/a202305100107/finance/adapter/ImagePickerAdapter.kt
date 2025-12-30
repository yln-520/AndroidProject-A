package com.fenghaohao.a202305100107.finance.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.fenghaohao.a202305100107.finance.R

/**
 * 图片选择适配器
 */
class ImagePickerAdapter(
    private val maxImages: Int = 9,
    private val onImageClick: (Int) -> Unit,
    private val onRemoveClick: (Int) -> Unit
) : RecyclerView.Adapter<ImagePickerAdapter.ViewHolder>() {

    private val imageUris = mutableListOf<Uri?>()

    init {
        // 添加一个"添加图片"的占位符
        imageUris.add(null)
    }

    fun addImage(uri: Uri) {
        if (imageUris.size < maxImages + 1) {
            val insertIndex = imageUris.size - 1
            imageUris.add(insertIndex, uri)
            notifyItemInserted(insertIndex)
            // 如果还没达到最大数量，保持最后一个为null（添加按钮）
            if (imageUris.size <= maxImages) {
                notifyItemChanged(imageUris.size - 1)
            }
        }
    }

    fun removeImage(position: Int) {
        if (position < imageUris.size - 1) {
            imageUris.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, itemCount - position)
            // 如果移除后没有添加按钮，添加一个
            if (imageUris.lastOrNull() != null && imageUris.size < maxImages + 1) {
                imageUris.add(null)
                notifyItemInserted(imageUris.size - 1)
            }
        }
    }

    fun getImages(): List<Uri> {
        return imageUris.filterNotNull()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image_picker, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val uri = imageUris[position]
        
        if (uri == null) {
            // 显示"添加图片"按钮
            holder.ivImage.setImageResource(R.drawable.ic_launcher_foreground)
            holder.ivRemove.visibility = View.GONE
            holder.itemView.setOnClickListener {
                onImageClick(position)
            }
        } else {
            // 显示图片
            Glide.with(holder.itemView.context)
                .load(uri)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.ivImage)
            
            holder.ivRemove.visibility = View.VISIBLE
            holder.ivRemove.setOnClickListener {
                removeImage(position)
                onRemoveClick(position)
            }
            
            holder.itemView.setOnClickListener {
                // 可以点击查看大图
                onImageClick(position)
            }
        }
    }

    override fun getItemCount(): Int = imageUris.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivImage: ImageView = itemView.findViewById(R.id.ivImage)
        val ivRemove: ImageView = itemView.findViewById(R.id.ivRemove)
    }
}

