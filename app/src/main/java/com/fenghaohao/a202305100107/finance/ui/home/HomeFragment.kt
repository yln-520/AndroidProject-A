package com.fenghaohao.a202305100107.finance.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.adapter.ItemAdapter
import com.fenghaohao.a202305100107.finance.databinding.FragmentHomeBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.ui.PublishActivity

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
            binding.rvItems.layoutManager = LinearLayoutManager(requireContext())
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
                    location = "教学楼附近"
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
                )
            ))
            // 确保adapter已初始化后再更新
            if (::adapter.isInitialized) {
                adapter.notifyDataSetChanged()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}