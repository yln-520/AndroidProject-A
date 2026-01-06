package com.fenghaohao.a202305100107.finance.ui.mine

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.adapter.ItemAdapter
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.repository.FavoriteRepository
import com.fenghaohao.a202305100107.finance.databinding.ActivityFavoritesBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var adapter: ItemAdapter
    private lateinit var favoriteRepository: FavoriteRepository
    private val tokenManager = TokenManager.getInstance(this)
    private val database = AppDatabase.getDatabase(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        favoriteRepository = FavoriteRepository(database, this)
        
        setupToolbar()
        setupRecyclerView()
        loadFavorites()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = ItemAdapter(
            items = emptyList(),
            onItemClick = { item ->
                val intent = Intent(this, ItemDetailActivity::class.java)
                intent.putExtra("item_id", item.id)
                startActivity(intent)
            },
            onFavoriteClick = { item ->
                // 取消收藏
                toggleFavorite(item)
            }
        )
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
    }
    
    private fun loadFavorites() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                
                val userId = tokenManager.getUserInfo()["user_id"] ?: return@launch
                
                // 1. 从云端获取收藏列表
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitClient.apiService.getFavorites(page = 1, limit = 100)
                    } catch (e: Exception) {
                        android.util.Log.e("FavoritesActivity", "获取收藏列表失败: ${e.message}")
                        null
                    }
                }
                
                if (response != null && response.isSuccessful) {
                    val favoriteItems = response.body()?.items ?: emptyList()
                    android.util.Log.d("FavoritesActivity", "从服务器获取到 ${favoriteItems.size} 条收藏")
                    
                    // 2. 将收藏的商品ID转换为Item对象
                    val items = favoriteItems.map { favoriteItem ->
                        // 尝试从服务器获取商品详情
                        var item: Item? = null
                        try {
                            val itemResponse = withContext(Dispatchers.IO) {
                                RetrofitClient.apiService.getItemDetail(favoriteItem.id)
                            }
                            if (itemResponse.isSuccessful) {
                                val apiItem = itemResponse.body()
                                if (apiItem != null) {
                                    // 获取baseUrl用于拼接相对路径的图片URL
                                    val baseUrl = com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper.getBaseUrl(this@FavoritesActivity)
                                    
                                    // 过滤空字符串，取第一个有效的图片URL
                                    // 如果是相对路径（以/开头），拼接baseUrl
                                    val rawImageUrl = apiItem.images.firstOrNull { it.isNotBlank() }
                                    val imageUrl = if (rawImageUrl != null && rawImageUrl.startsWith("/")) {
                                        // 相对路径，拼接baseUrl
                                        val base = baseUrl.removeSuffix("/")
                                        "$base$rawImageUrl"
                                    } else {
                                        rawImageUrl
                                    }
                                    
                                    item = Item(
                                        id = apiItem.id,
                                        title = apiItem.title,
                                        description = apiItem.description,
                                        price = apiItem.price,
                                        type = if (apiItem.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                                        imageUrl = imageUrl,
                                        publisher = apiItem.publisher.username,
                                        publishTime = apiItem.publishTime ?: System.currentTimeMillis(),
                                        contact = apiItem.contact ?: "",
                                        location = apiItem.location,
                                        isFavorite = true
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            // 服务器获取失败，继续尝试其他方式
                        }
                        
                        // 如果服务器没有获取到，尝试从本地数据库获取
                        if (item == null) {
                            try {
                                val itemEntity = withContext(Dispatchers.IO) {
                                    database.itemDao().getItemById(favoriteItem.id)
                                }
                                
                                if (itemEntity != null) {
                                    // 过滤空字符串，取第一个有效的图片URL
                                    val imageUrl = itemEntity.images.firstOrNull { it.isNotBlank() }
                                    item = Item(
                                        id = itemEntity.id,
                                        title = itemEntity.title,
                                        description = itemEntity.description,
                                        price = itemEntity.price,
                                        type = if (itemEntity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                                        imageUrl = imageUrl,
                                        publisher = itemEntity.publisherName,
                                        publishTime = itemEntity.publishTime,
                                        contact = itemEntity.contact,
                                        location = itemEntity.location,
                                        isFavorite = true
                                    )
                                }
                            } catch (e: Exception) {
                                // 本地获取失败
                            }
                        }
                        
                        // 如果都没有获取到，使用收藏列表中的基本信息
                        item ?: Item(
                            id = favoriteItem.id,
                            title = favoriteItem.name ?: "商品${favoriteItem.id}",
                            description = "",
                            price = favoriteItem.price,
                            type = Item.ItemType.PRODUCT,
                            imageUrl = null,
                            publisher = "未知",
                            publishTime = System.currentTimeMillis(),
                            contact = "",
                            location = null,
                            isFavorite = true
                        )
                    }
                    
                    // 更新适配器数据
                    adapter = ItemAdapter(
                        items = items,
                        onItemClick = { item ->
                            val intent = Intent(this@FavoritesActivity, ItemDetailActivity::class.java)
                            intent.putExtra("item_id", item.id)
                            startActivity(intent)
                        },
                        onFavoriteClick = { item ->
                            toggleFavorite(item)
                        }
                    )
                    binding.rvItems.adapter = adapter
                    
                    // 更新空状态
                    if (items.isEmpty()) {
                        binding.tvEmpty.visibility = android.view.View.VISIBLE
                        binding.tvEmpty.text = "暂无收藏"
                    } else {
                        binding.tvEmpty.visibility = android.view.View.GONE
                        android.util.Log.d("FavoritesActivity", "已加载 ${items.size} 条收藏")
                    }
                } else {
                    // 如果服务器加载失败，尝试从本地数据库加载
                    android.util.Log.d("FavoritesActivity", "服务器加载失败，尝试从本地加载")
                    try {
                        // 获取所有收藏记录（使用 first() 获取 Flow 的第一个值）
                        val localFavorites = withContext(Dispatchers.IO) {
                            database.favoriteDao().getFavoritesByUserId(userId).first()
                        }
                        
                        if (localFavorites.isNotEmpty()) {
                            // 从本地收藏获取商品信息（在协程中批量获取）
                            val items = withContext(Dispatchers.IO) {
                                localFavorites.mapNotNull { favoriteEntity ->
                                    try {
                                        val itemEntity = database.itemDao().getItemById(favoriteEntity.itemId)
                                        itemEntity?.let {
                                            // 过滤空字符串，取第一个有效的图片URL
                                            val imageUrl = it.images.firstOrNull { img -> img.isNotBlank() }
                                            Item(
                                                id = it.id,
                                                title = it.title,
                                                description = it.description,
                                                price = it.price,
                                                type = if (it.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                                                imageUrl = imageUrl,
                                                publisher = it.publisherName,
                                                publishTime = it.publishTime,
                                                contact = it.contact,
                                                location = it.location,
                                                isFavorite = true
                                            )
                                        }
                                    } catch (e: Exception) {
                                        null
                                    }
                                }
                            }
                            
                            adapter = ItemAdapter(
                                items = items,
                                onItemClick = { item ->
                                    val intent = Intent(this@FavoritesActivity, ItemDetailActivity::class.java)
                                    intent.putExtra("item_id", item.id)
                                    startActivity(intent)
                                },
                                onFavoriteClick = { item ->
                                    toggleFavorite(item)
                                }
                            )
                            binding.rvItems.adapter = adapter
                            
                            if (items.isEmpty()) {
                                binding.tvEmpty.visibility = android.view.View.VISIBLE
                                binding.tvEmpty.text = "暂无收藏"
                            } else {
                                binding.tvEmpty.visibility = android.view.View.GONE
                                android.util.Log.d("FavoritesActivity", "从本地加载了 ${items.size} 条收藏")
                            }
                        } else {
                            binding.tvEmpty.visibility = android.view.View.VISIBLE
                            binding.tvEmpty.text = "暂无收藏"
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("FavoritesActivity", "本地加载失败: ${e.message}")
                        Toast.makeText(this@FavoritesActivity, "加载收藏失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@FavoritesActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun toggleFavorite(item: Item) {
        lifecycleScope.launch {
            try {
                val userId = tokenManager.getUserInfo()["user_id"] ?: return@launch
                
                android.util.Log.d("FavoritesActivity", "取消收藏: userId=$userId, itemId=${item.id}")
                
                val result = favoriteRepository.removeFavorite(userId, item.id)
                if (result.isSuccess) {
                    item.isFavorite = false
                    Toast.makeText(this@FavoritesActivity, "已取消收藏", Toast.LENGTH_SHORT).show()
                    // 重新加载列表
                    loadFavorites()
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "未知错误"
                    android.util.Log.e("FavoritesActivity", "取消收藏失败: $errorMsg")
                    Toast.makeText(this@FavoritesActivity, "取消收藏失败: $errorMsg", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("FavoritesActivity", "取消收藏异常: ${e.message}", e)
                Toast.makeText(this@FavoritesActivity, "操作失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

