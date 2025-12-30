package com.fenghaohao.a202305100107.finance.ui.detail

import android.os.Bundle
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.repository.FavoriteRepository
import com.fenghaohao.a202305100107.finance.databinding.ActivityItemDetailBinding
import com.fenghaohao.a202305100107.finance.ui.map.ItemLocationActivity
import kotlinx.coroutines.launch
import android.content.Intent
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import com.fenghaohao.a202305100107.finance.data.network.MockDataProvider
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ItemDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityItemDetailBinding
    private val database = AppDatabase.getDatabase(this)
    private lateinit var favoriteRepository: FavoriteRepository
    private var itemId: String? = null
    private var isFavorite: Boolean = false
    private var currentItem: com.fenghaohao.a202305100107.finance.data.model.ApiItemResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // 强制关闭系统ActionBar（兜底方案，防止主题配置不生效）
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)

        binding = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 安全获取itemId，为空则直接关闭Activity
        itemId = intent.getStringExtra("item_id")
        if (itemId.isNullOrEmpty()) {
            Toast.makeText(this, getString(R.string.invalid_item_id), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 初始化收藏Repository
        favoriteRepository = FavoriteRepository(database, this)

        setupToolbar()
        setupViews()
        loadItemDetail()
    }

    private fun setupToolbar() {
        // 设置自定义Toolbar，替换系统ActionBar
        setSupportActionBar(binding.toolbar)
        // 显示返回箭头
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        // 处理返回按钮点击
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViews() {
        binding.btnFavorite.setOnClickListener {
            toggleFavorite()
        }

        binding.btnContact.setOnClickListener {
            // 打开聊天界面
            currentItem?.let { item ->
                val receiverId = item.publisher.id
                val intent = Intent(this, com.fenghaohao.a202305100107.finance.ui.chat.ChatActivity::class.java)
                intent.putExtra("receiver_id", receiverId)
                intent.putExtra("receiver_name", item.publisher.username)
                intent.putExtra("item_id", item.id)
                startActivity(intent)
            } ?: run {
                Toast.makeText(this, "无法获取卖家信息", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLocation.setOnClickListener {
            openItemLocation()
        }
    }

    private fun loadItemDetail() {
        val id = itemId ?: return

        // 首先检查网络连接
        if (!NetworkUtils.isNetworkAvailable(this)) {
            // 网络不可用时使用Mock数据
            loadMockItemDetail(id)
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getItemDetail(id)
                if (response.isSuccessful) {
                    response.body()?.let { itemResponse ->
                        displayItem(itemResponse)
                        checkFavorite()
                    } ?: run {
                        // 服务器返回空数据时使用Mock数据
                        loadMockItemDetail(id)
                    }
                } else {
                    // 网络请求失败时使用Mock数据
                    loadMockItemDetail(id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // 网络异常时使用Mock数据
                loadMockItemDetail(id)
            }
        }
    }

    /**
     * 加载Mock数据（用于网络不可用或服务器错误时的兜底方案）
     */
    private fun loadMockItemDetail(itemId: String) {
        try {
            val mockItem = MockDataProvider.getMockItemDetail(itemId)
            displayItem(mockItem)
            checkFavorite()
            Toast.makeText(this, "当前网络不可用", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "数据加载失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayItem(item: com.fenghaohao.a202305100107.finance.data.model.ApiItemResponse) {
        currentItem = item
        binding.tvTitle.text = item.title
        binding.tvDescription.text = item.description
        binding.tvPublisher.text = "发布者: ${item.publisher.username}"
        binding.tvContact.text = "联系方式: ${item.contact}"
        binding.tvLocation.text = item.location ?: "未提供位置"

        // 价格显示处理
        item.price?.let {
            binding.tvPrice.text = "¥${it}"
            binding.tvPrice.visibility = android.view.View.VISIBLE
        } ?: run {
            binding.tvPrice.visibility = android.view.View.GONE
        }

        // 加载图片（空安全处理）
        if (item.images.isNotEmpty()) {
            Glide.with(this)
                .load(item.images[0])
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background) // 添加错误占位图
                .into(binding.ivImage)
        }

        isFavorite = item.isFavorite
        updateFavoriteButton()
    }

    private fun checkFavorite() {
        val id = itemId ?: return

        lifecycleScope.launch {
            try {
                val userId = TokenManager.getInstance(this@ItemDetailActivity).getUserInfo()["user_id"] ?: "current_user"
                // 使用Repository检查收藏状态（会自动同步云端）
                isFavorite = favoriteRepository.isFavorite(userId, id)
                updateFavoriteButton()
            } catch (e: Exception) {
                e.printStackTrace()
                // 查询失败不影响主流程
                isFavorite = false
                updateFavoriteButton()
            }
        }
    }

    private fun toggleFavorite() {
        val id = itemId ?: return

        lifecycleScope.launch {
            try {
                val userId = TokenManager.getInstance(this@ItemDetailActivity).getUserInfo()["user_id"] ?: "current_user"
                
                if (isFavorite) {
                    // 取消收藏（本地优先，后台同步到云端）
                    val result = favoriteRepository.removeFavorite(userId, id)
                    if (result.isSuccess) {
                        isFavorite = false
                        Toast.makeText(this@ItemDetailActivity, "已取消收藏", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@ItemDetailActivity, "取消收藏失败", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // 添加收藏（本地优先，后台同步到云端）
                    val result = favoriteRepository.addFavorite(userId, id)
                    if (result.isSuccess) {
                        isFavorite = true
                        Toast.makeText(this@ItemDetailActivity, "已添加收藏", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@ItemDetailActivity, "添加收藏失败", Toast.LENGTH_SHORT).show()
                    }
                }
                updateFavoriteButton()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ItemDetailActivity, "操作失败：${e.message}", Toast.LENGTH_SHORT).show()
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

    private fun openItemLocation() {
        val item = currentItem ?: return
        
        try {
            val intent = Intent(this, ItemLocationActivity::class.java)
            intent.putExtra("item_id", itemId ?: "")
            intent.putExtra("item_title", item.title)
            intent.putExtra("location_name", item.location ?: "未知位置")
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.open_map_failed, e.message ?: "未知错误"), Toast.LENGTH_SHORT).show()
        }
    }

    // 兼容系统返回键
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
