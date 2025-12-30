package com.fenghaohao.a202305100107.finance.ui.mine

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.adapter.ItemAdapter
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.databinding.ActivityMyItemsBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MyItemsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyItemsBinding
    private val database = AppDatabase.getDatabase(this)
    private val itemDao = database.itemDao()
    private lateinit var adapter: ItemAdapter
    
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
    
    private fun setupRecyclerView() {
        adapter = ItemAdapter(emptyList()) { item ->
            val intent = Intent(this, ItemDetailActivity::class.java)
            intent.putExtra("item_id", item.id)
            startActivity(intent)
        }
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adapter
    }
    
    private fun loadMyItems() {
        lifecycleScope.launch {
            try {
                // 从本地 Room 数据库加载
                val localItems = withContext(Dispatchers.IO) {
                    itemDao.getItems(limit = 200, offset = 0)
                }

                val uiItems = localItems.map { entity ->
                    Item(
                        id = entity.id,
                        title = entity.title,
                        description = entity.description,
                        price = entity.price,
                        type = if (entity.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                        imageUrl = entity.images.firstOrNull(),
                        publisher = entity.publisherName,
                        publishTime = entity.publishTime,
                        contact = entity.contact,
                        location = entity.location
                    )
                }

                adapter = ItemAdapter(uiItems) { item ->
                    val intent = Intent(this@MyItemsActivity, ItemDetailActivity::class.java)
                    intent.putExtra("item_id", item.id)
                    startActivity(intent)
                }
                binding.rvItems.adapter = adapter
                
                // 从服务器同步
                val response = RetrofitClient.apiService.getItems()
                if (response.isSuccessful) {
                    val apiItemsResponse = response.body()
                    apiItemsResponse?.items?.let { items ->
                        // 这里应该根据当前用户ID过滤，暂时显示所有
                        Toast.makeText(this@MyItemsActivity, "已加载${items.size}条发布", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MyItemsActivity, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

