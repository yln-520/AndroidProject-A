package com.fenghaohao.a202305100107.finance.ui.mine

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.adapter.ItemAdapter
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.databinding.ActivityMyItemsBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MyItemsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyItemsBinding
    private val database = AppDatabase.getDatabase(this)
    private val itemDao = database.itemDao()
    private lateinit var adapter: ItemAdapter
    private val tokenManager = TokenManager.getInstance(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyItemsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        loadMyItems()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_my_items, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_delete_test_data -> {
                showDeleteTestDataDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    /**
     * 显示删除测试数据的确认对话框
     */
    private fun showDeleteTestDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("删除测试数据")
            .setMessage("确定要删除所有本地测试数据吗？\n\n注意：此操作只会删除本地数据库中的数据，不会删除服务器上的数据。")
            .setPositiveButton("删除") { _, _ ->
                deleteTestData()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    /**
     * 删除所有测试数据
     */
    private fun deleteTestData() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                
                val userId = tokenManager.getUserInfo()["user_id"] ?: run {
                    Toast.makeText(this@MyItemsActivity, "无法获取用户ID", Toast.LENGTH_SHORT).show()
                    binding.progressBar.visibility = android.view.View.GONE
                    return@launch
                }
                
                val normalizedUserId = userId.removePrefix("mock_").removePrefix("user_")
                
                // 删除本地数据库中该用户发布的所有物品
                val deletedCount = withContext(Dispatchers.IO) {
                    // 先获取所有本地物品，找出需要删除的
                    val allLocalItems = itemDao.getItems(limit = 1000, offset = 0)
                    val itemsToDelete = allLocalItems.filter { entity ->
                        val publisherNormalized = entity.publisherName?.removePrefix("mock_")?.removePrefix("user_") ?: ""
                        entity.publisherId == userId ||
                        entity.publisherId == "mock_$normalizedUserId" ||
                        entity.publisherId == "user_$normalizedUserId" ||
                        entity.publisherId == normalizedUserId ||
                        entity.publisherName == userId ||
                        entity.publisherName == "mock_$normalizedUserId" ||
                        entity.publisherName == "user_$normalizedUserId" ||
                        entity.publisherName == normalizedUserId ||
                        publisherNormalized == normalizedUserId
                    }
                    
                    android.util.Log.d("MyItemsActivity", "找到 ${itemsToDelete.size} 条需要删除的测试数据")
                    
                    // 删除找到的物品
                    var count = 0
                    itemsToDelete.forEach { item ->
                        try {
                            itemDao.deleteItemById(item.id)
                            count++
                            android.util.Log.d("MyItemsActivity", "已删除: ${item.title} (ID: ${item.id})")
                        } catch (e: Exception) {
                            android.util.Log.e("MyItemsActivity", "删除物品失败: ${item.id}, ${e.message}")
                        }
                    }
                    
                    // 同时尝试通过publisherId和publisherName批量删除（作为补充）
                    val publisherNames = listOf(
                        userId,
                        "mock_$normalizedUserId",
                        "user_$normalizedUserId",
                        normalizedUserId
                    )
                    
                    publisherNames.forEach { name ->
                        try {
                            itemDao.deleteItemsByPublisherName(name)
                            itemDao.deleteItemsByPublisherId(name)
                        } catch (e: Exception) {
                            // 忽略错误，因为可能没有匹配的记录
                        }
                    }
                    
                    count
                }
                
                binding.progressBar.visibility = android.view.View.GONE
                
                Toast.makeText(
                    this@MyItemsActivity,
                    "已删除 $deletedCount 条测试数据",
                    Toast.LENGTH_SHORT
                ).show()
                
                // 重新加载列表
                loadMyItems()
                
            } catch (e: Exception) {
                e.printStackTrace()
                binding.progressBar.visibility = android.view.View.GONE
                Toast.makeText(
                    this@MyItemsActivity,
                    "删除失败: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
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
            onFavoriteClick = null // 我的发布页面不需要收藏功能
        )
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
    }
    
    private fun loadMyItems() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = android.view.View.VISIBLE
                
                val userId = tokenManager.getUserInfo()["user_id"] ?: return@launch
                android.util.Log.d("MyItemsActivity", "开始加载我的发布，当前用户ID: $userId")
                
                // 1. 从服务器获取所有商品
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitClient.apiService.getItems(page = 1, limit = 100)
                    } catch (e: Exception) {
                        android.util.Log.e("MyItemsActivity", "获取商品列表失败: ${e.message}")
                        null
                    }
                }
                
                if (response != null && response.isSuccessful) {
                    val apiItemsResponse = response.body()
                    val allItems = apiItemsResponse?.items ?: emptyList()
                    android.util.Log.d("MyItemsActivity", "从服务器获取到 ${allItems.size} 条商品")
                    
                    // 打印所有商品的发布者ID，用于调试
                    allItems.forEach { item ->
                        android.util.Log.d("MyItemsActivity", "商品ID: ${item.id}, 发布者ID: ${item.publisher.id}, 发布者名: ${item.publisher.username}")
                    }
                    
                    // 2. 过滤出当前用户发布的商品（根据publisher.id匹配）
                    // 处理不同的userId格式：mock_xxx, user_xxx, 或直接匹配
                    val normalizedUserIdForServer = userId.removePrefix("mock_").removePrefix("user_")
                    val myItems = allItems.filter { item ->
                        val publisherId = item.publisher.id
                        val publisherNormalized = publisherId.removePrefix("mock_").removePrefix("user_")
                        val matches = publisherId == userId || 
                        publisherId == "mock_$normalizedUserIdForServer" ||
                        publisherId == "user_$normalizedUserIdForServer" ||
                        publisherId == normalizedUserIdForServer ||
                        publisherNormalized == normalizedUserIdForServer ||
                        publisherNormalized == userId.removePrefix("mock_").removePrefix("user_")
                        
                        if (matches) {
                            android.util.Log.d("MyItemsActivity", "匹配成功: 商品ID=${item.id}, publisherId=$publisherId, userId=$userId")
                        }
                        matches
                    }
                    
                    android.util.Log.d("MyItemsActivity", "当前用户ID: $userId, normalizedUserId: $normalizedUserIdForServer, 找到 ${myItems.size} 条发布")
                    
                    // 获取baseUrl用于拼接相对路径的图片URL
                    val baseUrl = com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper.getBaseUrl(this@MyItemsActivity)
                    
                    // 3. 转换为Item模型
                    val uiItems = myItems.map { apiItem ->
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
                        
                        Item(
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
                            isFavorite = false
                        )
                    }
                    
                    // 4. 同时从本地数据库加载，合并数据（去重）
                    val localItems = withContext(Dispatchers.IO) {
                        itemDao.getItems(limit = 200, offset = 0)
                    }
                    android.util.Log.d("MyItemsActivity", "从本地数据库获取到 ${localItems.size} 条商品")
                    
                    val normalizedUserIdForLocal = userId.removePrefix("mock_").removePrefix("user_")
                    val localMyItems = localItems.filter { entity ->
                        val publisherNormalized = entity.publisherName?.removePrefix("mock_")?.removePrefix("user_") ?: ""
                        val matches = entity.publisherName == userId ||
                        entity.publisherName == "mock_$normalizedUserIdForLocal" ||
                        entity.publisherName == "user_$normalizedUserIdForLocal" ||
                        entity.publisherName == normalizedUserIdForLocal ||
                        publisherNormalized == normalizedUserIdForLocal
                        
                        if (matches) {
                            android.util.Log.d("MyItemsActivity", "本地匹配成功: 商品ID=${entity.id}, publisherName=${entity.publisherName}")
                        }
                        matches
                    }.map { entity ->
                        // 过滤空字符串，取第一个有效的图片URL
                        val imageUrl = entity.images.firstOrNull { it.isNotBlank() }
                        Item(
                            id = entity.id,
                            title = entity.title,
                            description = entity.description,
                            price = entity.price,
                            type = if (entity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                            imageUrl = imageUrl,
                            publisher = entity.publisherName ?: "未知",
                            publishTime = entity.publishTime,
                            contact = entity.contact,
                            location = entity.location,
                            isFavorite = false
                        )
                    }
                    
                    // 合并服务器和本地数据，按ID去重（优先使用服务器数据）
                    val allMyItems = (uiItems + localMyItems).distinctBy { it.id }
                    android.util.Log.d("MyItemsActivity", "合并后共 ${allMyItems.size} 条发布（服务器: ${uiItems.size}, 本地: ${localMyItems.size}）")
                    
                    val finalItems = allMyItems

                    adapter = ItemAdapter(
                        items = finalItems,
                        onItemClick = { item ->
                            val intent = Intent(this@MyItemsActivity, ItemDetailActivity::class.java)
                            intent.putExtra("item_id", item.id)
                            startActivity(intent)
                        },
                        onFavoriteClick = null // 我的发布页面不需要收藏功能
                    )
                    binding.rvItems.adapter = adapter
                    
                    if (finalItems.isEmpty()) {
                        binding.tvEmpty.visibility = android.view.View.VISIBLE
                        binding.tvEmpty.text = "暂无发布"
                    } else {
                        binding.tvEmpty.visibility = android.view.View.GONE
                        android.util.Log.d("MyItemsActivity", "已加载 ${finalItems.size} 条发布")
                    }
                } else {
                    // 如果服务器加载失败，尝试从本地数据库加载
                    android.util.Log.d("MyItemsActivity", "服务器加载失败，尝试从本地加载")
                    try {
                        val localItems = withContext(Dispatchers.IO) {
                            itemDao.getItems(limit = 200, offset = 0)
                        }
                        android.util.Log.d("MyItemsActivity", "从本地数据库获取到 ${localItems.size} 条商品")
                        
                        val normalizedUserIdForLocal = userId.removePrefix("mock_").removePrefix("user_")
                        localItems.forEach { entity ->
                            android.util.Log.d("MyItemsActivity", "本地商品ID: ${entity.id}, 发布者名: ${entity.publisherName}")
                        }
                        
                        val myLocalItems = localItems.filter { entity ->
                            val publisherNormalized = entity.publisherName?.removePrefix("mock_")?.removePrefix("user_") ?: ""
                            val matches = entity.publisherName == userId ||
                            entity.publisherName == "mock_$normalizedUserIdForLocal" ||
                            entity.publisherName == "user_$normalizedUserIdForLocal" ||
                            entity.publisherName == normalizedUserIdForLocal ||
                            publisherNormalized == normalizedUserIdForLocal
                            
                            if (matches) {
                                android.util.Log.d("MyItemsActivity", "本地匹配成功: 商品ID=${entity.id}, publisherName=${entity.publisherName}")
                            }
                            matches
                        }.map { entity ->
                            // 过滤空字符串，取第一个有效的图片URL
                            val imageUrl = entity.images.firstOrNull { it.isNotBlank() }
                            Item(
                                id = entity.id,
                                title = entity.title,
                                description = entity.description,
                                price = entity.price,
                                type = if (entity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                                imageUrl = imageUrl,
                                publisher = entity.publisherName,
                                publishTime = entity.publishTime,
                                contact = entity.contact,
                                location = entity.location,
                                isFavorite = false
                            )
                        }
                        
                        adapter = ItemAdapter(
                            items = myLocalItems,
                            onItemClick = { item ->
                                val intent = Intent(this@MyItemsActivity, ItemDetailActivity::class.java)
                                intent.putExtra("item_id", item.id)
                                startActivity(intent)
                            },
                            onFavoriteClick = null
                        )
                        binding.rvItems.adapter = adapter
                        
                        if (myLocalItems.isEmpty()) {
                            binding.tvEmpty.visibility = android.view.View.VISIBLE
                            binding.tvEmpty.text = "暂无发布"
                        } else {
                            binding.tvEmpty.visibility = android.view.View.GONE
                            android.util.Log.d("MyItemsActivity", "从本地加载了 ${myLocalItems.size} 条发布")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MyItemsActivity", "本地加载失败: ${e.message}")
                        Toast.makeText(this@MyItemsActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MyItemsActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
}

