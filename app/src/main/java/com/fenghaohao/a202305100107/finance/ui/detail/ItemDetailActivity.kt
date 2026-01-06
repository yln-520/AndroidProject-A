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
            val item = currentItem
            if (item != null) {
                val receiverId = item.publisher.id
                val receiverName = item.publisher.username
                val currentUserId = TokenManager.getInstance(this).getUserInfo()["user_id"]
                val currentToken = TokenManager.getInstance(this).getToken()
                
                android.util.Log.d("ItemDetailActivity", "=== 联系卖家调试信息 ===")
                android.util.Log.d("ItemDetailActivity", "当前登录用户ID: $currentUserId")
                android.util.Log.d("ItemDetailActivity", "当前Token: ${currentToken?.take(30)}...")
                android.util.Log.d("ItemDetailActivity", "商品ID: ${item.id}")
                android.util.Log.d("ItemDetailActivity", "发布者ID: $receiverId")
                android.util.Log.d("ItemDetailActivity", "发布者用户名: $receiverName")
                android.util.Log.d("ItemDetailActivity", "是否相同: ${currentUserId == receiverId}")
                
                // 验证接收者信息
                if (receiverId.isNullOrBlank() || receiverId == "unknown" || receiverId == "user_unknown") {
                    android.util.Log.w("ItemDetailActivity", "无效的receiverId: $receiverId，尝试从本地数据库加载")
                    // 如果服务器数据无效，尝试从本地数据库加载
                    loadItemFromLocalAndContact()
                    return@setOnClickListener
                }
                
                // 检查是否是自己发布的商品
                val normalizedCurrentUserId = currentUserId?.removePrefix("mock_")?.removePrefix("user_") ?: ""
                val normalizedReceiverId = receiverId.removePrefix("mock_").removePrefix("user_")
                
                val isOwnItem = currentUserId == receiverId || 
                                normalizedCurrentUserId == normalizedReceiverId ||
                                receiverId == "user_$normalizedCurrentUserId" ||
                                receiverId == "mock_$normalizedCurrentUserId"
                
                android.util.Log.d("ItemDetailActivity", "标准化后比较: currentUserId=$normalizedCurrentUserId, receiverId=$normalizedReceiverId, 是否相同: $isOwnItem")
                
                if (isOwnItem) {
                    // 如果是自己发布的商品，显示提示或打开聊天（允许自己给自己发消息，用于测试）
                    android.util.Log.d("ItemDetailActivity", "这是自己发布的商品，允许打开聊天")
                    // 可以显示提示，但仍然允许打开聊天
                    Toast.makeText(this, "这是您发布的商品，可以查看相关消息", Toast.LENGTH_SHORT).show()
                } else {
                    android.util.Log.d("ItemDetailActivity", "这是其他用户发布的商品，打开聊天")
                }
                
                android.util.Log.d("ItemDetailActivity", "打开聊天: receiverId=$receiverId, receiverName=$receiverName, currentUserId=$currentUserId")
                
                val intent = Intent(this, com.fenghaohao.a202305100107.finance.ui.chat.ChatActivity::class.java)
                intent.putExtra("receiver_id", receiverId)
                intent.putExtra("receiver_name", receiverName ?: "用户")
                intent.putExtra("item_id", item.id)
                startActivity(intent)
            } else {
                android.util.Log.w("ItemDetailActivity", "currentItem为null，尝试从本地数据库加载")
                // 如果currentItem为null，尝试从本地数据库加载
                loadItemFromLocalAndContact()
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
                        android.util.Log.d("ItemDetailActivity", "从服务器加载商品详情成功: id=${itemResponse.id}, publisher.id=${itemResponse.publisher.id}, publisher.username=${itemResponse.publisher.username}")
                        displayItem(itemResponse)
                        checkFavorite()
                    } ?: run {
                        android.util.Log.w("ItemDetailActivity", "服务器返回空数据")
                        // 服务器返回空数据时使用Mock数据
                        loadMockItemDetail(id)
                    }
                } else {
                    android.util.Log.e("ItemDetailActivity", "服务器请求失败: code=${response.code()}, message=${response.message()}")
                    // 网络请求失败时使用Mock数据
                    loadMockItemDetail(id)
                }
            } catch (e: Exception) {
                android.util.Log.e("ItemDetailActivity", "加载商品详情异常: ${e.message}", e)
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
        val currentUserId = TokenManager.getInstance(this).getUserInfo()["user_id"]
        android.util.Log.d("ItemDetailActivity", "=== 显示商品详情 ===")
        android.util.Log.d("ItemDetailActivity", "商品ID: ${item.id}")
        android.util.Log.d("ItemDetailActivity", "发布者ID: ${item.publisher.id}")
        android.util.Log.d("ItemDetailActivity", "发布者用户名: ${item.publisher.username}")
        android.util.Log.d("ItemDetailActivity", "当前登录用户ID: $currentUserId")
        android.util.Log.d("ItemDetailActivity", "是否相同: ${currentUserId == item.publisher.id}")
        binding.tvTitle.text = item.title
        binding.tvDescription.text = item.description
        binding.tvPublisher.text = "发布者: ${item.publisher.username} (ID: ${item.publisher.id})"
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
            val imageUrl = item.images[0]
            // 如果是相对路径，拼接baseUrl
            val fullImageUrl = if (imageUrl.startsWith("/")) {
                val baseUrl = com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper.getBaseUrl(this).removeSuffix("/")
                "$baseUrl$imageUrl"
            } else {
                imageUrl
            }
            
            Glide.with(this)
                .load(fullImageUrl)
                .placeholder(R.drawable.placeholder_avatar)
                .error(R.drawable.placeholder_avatar)
                .into(binding.ivImage)
        } else {
            // 没有图片，显示占位图
            Glide.with(this)
                .load(R.drawable.placeholder_avatar)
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

    /**
     * 从本地数据库加载商品信息并打开聊天
     */
    private fun loadItemFromLocalAndContact() {
        val id = itemId ?: return
        
        lifecycleScope.launch {
            try {
                val itemEntity = withContext(Dispatchers.IO) {
                    database.itemDao().getItemById(id)
                }
                
                if (itemEntity != null) {
                    val receiverId = itemEntity.publisherId
                    val receiverName = itemEntity.publisherName
                    
                    android.util.Log.d("ItemDetailActivity", "从本地数据库加载: receiverId=$receiverId, receiverName=$receiverName")
                    
                    if (receiverId.isNullOrBlank() || receiverId == "unknown" || receiverId == "user_unknown") {
                        Toast.makeText(this@ItemDetailActivity, "无法获取卖家信息：本地数据中缺少发布者信息", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    
                    val intent = Intent(this@ItemDetailActivity, com.fenghaohao.a202305100107.finance.ui.chat.ChatActivity::class.java)
                    intent.putExtra("receiver_id", receiverId)
                    intent.putExtra("receiver_name", receiverName ?: "用户")
                    intent.putExtra("item_id", id)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@ItemDetailActivity, "无法获取商品信息，请稍后重试", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ItemDetailActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 兼容系统返回键
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
