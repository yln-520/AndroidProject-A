package com.fenghaohao.a202305100107.finance.ui.detail

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.dao.FavoriteDao
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.databinding.ActivityItemDetailBinding
import com.fenghaohao.a202305100107.finance.model.Item
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class ItemDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityItemDetailBinding
    private lateinit var favoriteDao: FavoriteDao
    private var itemId: String? = null
    private var isFavorite: Boolean = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        itemId = intent.getStringExtra("item_id")
        favoriteDao = AppDatabase.getDatabase(this).favoriteDao()
        
        setupToolbar()
        setupViews()
        loadItemDetail()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupViews() {
        binding.btnFavorite.setOnClickListener {
            toggleFavorite()
        }
        
        binding.btnContact.setOnClickListener {
            // TODO: 打开聊天界面或拨打电话
            Toast.makeText(this, "联系卖家", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadItemDetail() {
        itemId ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getItemDetail(itemId!!)
                if (response.isSuccessful) {
                    response.body()?.let { itemResponse ->
                        displayItem(itemResponse)
                        checkFavorite()
                    }
                } else {
                    Toast.makeText(this@ItemDetailActivity, "加载失败", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ItemDetailActivity, "网络错误", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun displayItem(item: com.fenghaohao.a202305100107.finance.data.model.ItemResponse) {
        binding.tvTitle.text = item.title
        binding.tvDescription.text = item.description
        binding.tvPublisher.text = "发布者: ${item.publisher.username}"
        binding.tvContact.text = "联系方式: ${item.contact}"
        binding.tvLocation.text = item.location ?: "未提供位置"
        
        if (item.price != null) {
            binding.tvPrice.text = "¥${item.price}"
            binding.tvPrice.visibility = android.view.View.VISIBLE
        } else {
            binding.tvPrice.visibility = android.view.View.GONE
        }
        
        // 加载图片
        if (item.images.isNotEmpty()) {
            Glide.with(this)
                .load(item.images[0])
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.ivImage)
        }
        
        isFavorite = item.isFavorite
        updateFavoriteButton()
    }
    
    private fun checkFavorite() {
        itemId ?: return
        
        lifecycleScope.launch {
            try {
                val favorite = favoriteDao.getFavoriteByItemIdFlow(itemId!!).first()
                isFavorite = favorite != null
                updateFavoriteButton()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun toggleFavorite() {
        itemId ?: return
        
        lifecycleScope.launch {
            try {
                if (isFavorite) {
                    // 取消收藏
                    favoriteDao.deleteFavoriteByItemId(itemId!!)
                    RetrofitClient.apiService.removeFavorite(itemId!!)
                    isFavorite = false
                    Toast.makeText(this@ItemDetailActivity, "已取消收藏", Toast.LENGTH_SHORT).show()
                } else {
                    // 添加收藏
                    val favorite = com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity(
                        itemId = itemId!!,
                        synced = false
                    )
                    favoriteDao.insertFavorite(favorite)
                    RetrofitClient.apiService.addFavorite(itemId!!)
                    isFavorite = true
                    Toast.makeText(this@ItemDetailActivity, "已添加收藏", Toast.LENGTH_SHORT).show()
                }
                updateFavoriteButton()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ItemDetailActivity, "操作失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun updateFavoriteButton() {
        binding.btnFavorite.text = if (isFavorite) "已收藏" else "收藏"
        binding.btnFavorite.setCompoundDrawablesWithIntrinsicBounds(
            if (isFavorite) R.drawable.ic_launcher_foreground else R.drawable.ic_launcher_foreground,
            0, 0, 0
        )
    }
}


