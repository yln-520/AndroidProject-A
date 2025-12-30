package com.fenghaohao.a202305100107.finance.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.adapter.ItemAdapter
import com.fenghaohao.a202305100107.finance.databinding.FragmentHomeBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.ui.map.MapActivity
import com.fenghaohao.a202305100107.finance.ui.PublishActivity
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val allItems = mutableListOf<Item>()
    private var currentFilter: Item.ItemType? = null
    private var currentSort: SortType = SortType.TIME_DESC
    private var searchKeyword: String = ""
    private lateinit var adapter: ItemAdapter
    
    enum class SortType {
        PRICE_ASC, PRICE_DESC, TIME_DESC
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            setupRecyclerView()
            setupCategoryButtons()
            setupSearch()
            setupSortButtons()
            setupFab()
            setupNavigation()
            loadSampleData()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        try {
            adapter = ItemAdapter(allItems) { item ->
                // 跳转到详情页
                val intent = android.content.Intent(requireContext(), 
                    com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity::class.java)
                intent.putExtra("item_id", item.id)
                startActivity(intent)
            }
            // 使用瀑布流布局，2列
            binding.rvItems.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            binding.rvItems.adapter = adapter
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupCategoryButtons() {
        binding.btnAll.setOnClickListener { filterItems(null) }
        binding.btnProduct.setOnClickListener { filterItems(Item.ItemType.PRODUCT) }
        binding.btnLostFound.setOnClickListener { filterItems(Item.ItemType.LOST_FOUND) }
    }
    
    private fun setupSearch() {
        binding.etSearch.setOnEditorActionListener { _, _, _ ->
            searchKeyword = binding.etSearch.text.toString().trim()
            applyFilters()
            true
        }
    }
    
    private fun setupSortButtons() {
        binding.btnSortPrice.setOnClickListener {
            currentSort = if (currentSort == SortType.PRICE_ASC) {
                SortType.PRICE_DESC
            } else {
                SortType.PRICE_ASC
            }
            binding.btnSortPrice.text = if (currentSort == SortType.PRICE_ASC) "价格↑" else "价格↓"
            applyFilters()
        }
        
        binding.btnSortTime.setOnClickListener {
            currentSort = SortType.TIME_DESC
            binding.btnSortTime.text = "时间↓"
            applyFilters()
        }
    }

    private fun setupNavigation() {
        binding.btnNavigation.setOnClickListener {
            try {
                // 示例数据：跳转到导航页面，目标柜子A001，位置为学校某个坐标
                val intent = Intent(requireContext(), MapActivity::class.java)
                intent.putExtra("cabinetId", "A001")
                intent.putExtra("latitude", 39.9042)  // 示例坐标（天安门）
                intent.putExtra("longitude", 116.4074) // 示例坐标（天安门）
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupFab() {
        binding.fabPublish.setOnClickListener {
            try {
                val intent = Intent(requireContext(), PublishActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun filterItems(type: Item.ItemType?) {
        currentFilter = type
        applyFilters()
    }
    
    private fun applyFilters() {
        var filtered: List<Item> = allItems
        
        // 类型筛选
        currentFilter?.let { type ->
            filtered = filtered.filter { it.type == type }
        }
        
        // 关键词搜索
        if (searchKeyword.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(searchKeyword, ignoreCase = true) ||
                it.description.contains(searchKeyword, ignoreCase = true)
            }
        }
        
        // 排序
        filtered = when (currentSort) {
            SortType.PRICE_ASC -> filtered.sortedBy { it.price ?: Double.MAX_VALUE }
            SortType.PRICE_DESC -> filtered.sortedByDescending { it.price ?: 0.0 }
            SortType.TIME_DESC -> filtered.sortedByDescending { it.publishTime }
        }
        
        adapter = ItemAdapter(filtered) { item ->
            val intent = android.content.Intent(requireContext(), 
                com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity::class.java)
            intent.putExtra("item_id", item.id)
            startActivity(intent)
        }
        binding.rvItems.adapter = adapter
    }

    private fun loadSampleData() {
        try {
            // 尝试从本地数据库加载数据
            lifecycleScope.launch {
                try {
                    val database = AppDatabase.getDatabase(requireContext())
                    val itemDao = database.itemDao()
                    val localItems = withContext(Dispatchers.IO) {
                        itemDao.getItems(
                            type = null,
                            keyword = null,
                            limit = 50,
                            offset = 0
                        )
                    }
                    
                    if (localItems.isNotEmpty()) {
                        // 转换为Item模型（ItemEntity转换为Item）
                        allItems.clear()
                        allItems.addAll(localItems.map { entity ->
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
                        })
                        applyFilters()
                    } else {
                        // 如果没有本地数据，加载示例数据
                        loadMockData()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // 出错时加载示例数据
                    loadMockData()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            loadMockData()
        }
    }
    
    private fun loadMockData() {
        // 加载示例数据
        allItems.clear()
        allItems.addAll(listOf(
            Item(
                id = "1",
                title = "二手笔记本电脑",
                description = "9成新，配置良好，运行流畅，适合学习办公使用",
                price = 2500.0,
                type = Item.ItemType.PRODUCT,
                publisher = "张三",
                publishTime = System.currentTimeMillis() - 3600000,
                contact = "13800138000",
                location = "宿舍楼A座"
            ),
            Item(
                id = "2",
                title = "丢失的校园卡",
                description = "在图书馆附近丢失，卡号：202305100107，拾到请联系",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "李四",
                publishTime = System.currentTimeMillis() - 7200000,
                contact = "QQ: 123456789",
                location = "图书馆"
            ),
            Item(
                id = "3",
                title = "二手自行车",
                description = "7成新，功能正常，价格可议",
                price = 300.0,
                type = Item.ItemType.PRODUCT,
                publisher = "王五",
                publishTime = System.currentTimeMillis() - 10800000,
                contact = "微信: wangwu123",
                location = "教学楼"
            ),
            Item(
                id = "4",
                title = "寻找丢失的钥匙",
                description = "一串钥匙，包含宿舍钥匙和教室钥匙，拾到请归还",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "赵六",
                publishTime = System.currentTimeMillis() - 14400000,
                contact = "电话: 13900139000",
                location = "食堂"
            ),
            Item(
                id = "5",
                title = "篮球出售",
                description = "斯伯丁篮球，几乎全新，适合篮球爱好者",
                price = 150.0,
                type = Item.ItemType.PRODUCT,
                publisher = "钱七",
                publishTime = System.currentTimeMillis() - 18000000,
                contact = "微信: qianqi456",
                location = "体育馆"
            ),
            Item(
                id = "6",
                title = "实验报告模板",
                description = "物理实验报告模板，格式规范，可直接使用",
                price = 20.0,
                type = Item.ItemType.PRODUCT,
                publisher = "孙八",
                publishTime = System.currentTimeMillis() - 21600000,
                contact = "QQ: 87654321",
                location = "实验楼"
            )
        ))
        // 确保adapter已初始化后再更新
        if (::adapter.isInitialized) {
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}