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
import com.fenghaohao.a202305100107.finance.data.repository.FavoriteRepository
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import android.widget.Toast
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
    private lateinit var favoriteRepository: FavoriteRepository
    private lateinit var tokenManager: TokenManager
    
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
            // 初始化 TokenManager 和 RetrofitClient
            tokenManager = TokenManager.getInstance(requireContext())
            com.fenghaohao.a202305100107.finance.data.network.RetrofitClient.init(requireContext())
            
            // 初始化收藏Repository
            val database = AppDatabase.getDatabase(requireContext())
            favoriteRepository = FavoriteRepository(database, requireContext())
            
            setupRecyclerView()
            setupCategoryButtons()
            setupSearch()
            setupSortButtons()
            setupFab()
            // 已删除物品雷达功能
            loadSampleData()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        try {
            adapter = ItemAdapter(
                items = allItems,
                onItemClick = { item ->
                    // 跳转到详情页
                    val intent = android.content.Intent(requireContext(), 
                        com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity::class.java)
                    intent.putExtra("item_id", item.id)
                    startActivity(intent)
                },
                onFavoriteClick = { item ->
                    // 处理收藏按钮点击
                    toggleFavorite(item)
                }
            )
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

    // 已删除物品雷达功能，此方法不再需要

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
        
        adapter = ItemAdapter(
            items = filtered,
            onItemClick = { item ->
                val intent = android.content.Intent(requireContext(), 
                    com.fenghaohao.a202305100107.finance.ui.detail.ItemDetailActivity::class.java)
                intent.putExtra("item_id", item.id)
                startActivity(intent)
            },
            onFavoriteClick = { item ->
                toggleFavorite(item)
            }
        )
        binding.rvItems.adapter = adapter
    }

    private fun loadSampleData() {
        try {
            lifecycleScope.launch {
                try {
                    // 1. 先尝试从服务器加载商品数据
                    val response = try {
                        withContext(Dispatchers.IO) {
                            com.fenghaohao.a202305100107.finance.data.network.RetrofitClient.apiService.getItems(
                                page = 1,
                                limit = 50
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // 网络连接失败，显示提示
                        android.util.Log.e("HomeFragment", "网络连接失败: ${e.message}")
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                requireContext(),
                                "无法连接到服务器，请检查：\n1. 手机和电脑是否在同一WiFi\n2. 服务器是否已启动\n3. IP地址是否正确",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        null
                    }
                    
                    // 合并所有数据源，不删除已有数据
                    val allDataItems = mutableListOf<Item>()
                    
                    // 1. 从服务器获取数据
                    if (response != null && response.isSuccessful) {
                        val apiItemsResponse = response.body()
                        val serverItems = apiItemsResponse?.items ?: emptyList()
                        
                        serverItems.forEach { apiItem ->
                            // 检查是否已存在（避免重复）
                            if (allDataItems.none { it.id == apiItem.id }) {
                                allDataItems.add(
                                    Item(
                                        id = apiItem.id,
                                        title = apiItem.title,
                                        description = apiItem.description,
                                        price = apiItem.price,
                                        type = if (apiItem.type == "PRODUCT") Item.ItemType.PRODUCT else Item.ItemType.LOST_FOUND,
                                        imageUrl = apiItem.images.firstOrNull(),
                                        publisher = apiItem.publisher.username,
                                        publishTime = apiItem.publishTime ?: System.currentTimeMillis(),
                                        contact = apiItem.contact ?: "",
                                        location = apiItem.location,
                                        isFavorite = false // 初始值，稍后检查
                                    )
                                )
                            }
                        }
                    }
                    
                    // 2. 从本地数据库加载数据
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
                    
                    localItems.forEach { entity ->
                        // 检查是否已存在（避免重复）
                        if (allDataItems.none { it.id == entity.id }) {
                            allDataItems.add(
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
                                    location = entity.location,
                                    isFavorite = false // 初始值，稍后检查
                                )
                            )
                        }
                    }
                    
                    // 3. 如果还没有数据，添加示例数据
                    if (allDataItems.isEmpty()) {
                        allDataItems.addAll(loadMockDataItems())
                    } else {
                        // 即使有数据，也添加一些示例数据（不重复的）
                        val mockItems = loadMockDataItems()
                        mockItems.forEach { mockItem ->
                            if (allDataItems.none { it.id == mockItem.id }) {
                                allDataItems.add(mockItem)
                            }
                        }
                    }
                    
                    // 4. 更新列表（保留已有数据，只添加新的）
                    val existingIds = allItems.map { it.id }.toSet()
                    val newItems = allDataItems.filter { it.id !in existingIds }
                    allItems.addAll(newItems)
                    
                    // 5. 检查收藏状态并应用筛选
                    checkFavoritesStatus()
                    applyFilters()
                } catch (e: Exception) {
                    e.printStackTrace()
                    // 出错时加载示例数据
                    loadMockData()
                    checkFavoritesStatus()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            loadMockData()
        }
    }
    
    /**
     * 加载示例数据（不删除已有数据）
     */
    private fun loadMockData() {
        val mockItems = loadMockDataItems()
        // 只添加不重复的数据
        val existingIds = allItems.map { it.id }.toSet()
        val newItems = mockItems.filter { it.id !in existingIds }
        allItems.addAll(newItems)
        
        // 确保adapter已初始化后再更新
        if (::adapter.isInitialized) {
            adapter.notifyDataSetChanged()
        }
    }
    
    /**
     * 生成示例数据列表
     */
    private fun loadMockDataItems(): List<Item> {
        return listOf(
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
            ),
            Item(
                id = "7",
                title = "二手手机",
                description = "iPhone 12，8成新，功能完好，无拆修",
                price = 2800.0,
                type = Item.ItemType.PRODUCT,
                publisher = "周九",
                publishTime = System.currentTimeMillis() - 25200000,
                contact = "电话: 13700137000",
                location = "宿舍楼B座"
            ),
            Item(
                id = "8",
                title = "丢失的眼镜",
                description = "黑色框架眼镜，在食堂丢失，拾到请联系",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "吴十",
                publishTime = System.currentTimeMillis() - 28800000,
                contact = "微信: wushi789",
                location = "食堂"
            ),
            Item(
                id = "9",
                title = "考研资料",
                description = "数学、英语、政治全套复习资料，包含真题和笔记",
                price = 120.0,
                type = Item.ItemType.PRODUCT,
                publisher = "郑十一",
                publishTime = System.currentTimeMillis() - 32400000,
                contact = "QQ: 111111111",
                location = "图书馆"
            ),
            Item(
                id = "10",
                title = "寻找丢失的书包",
                description = "黑色双肩包，内有课本和笔记本，拾到请归还",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "王十二",
                publishTime = System.currentTimeMillis() - 36000000,
                contact = "电话: 13600136000",
                location = "教学楼"
            ),
            Item(
                id = "11",
                title = "吉他出售",
                description = "民谣吉他，9成新，音色优美，适合初学者",
                price = 450.0,
                type = Item.ItemType.PRODUCT,
                publisher = "李十三",
                publishTime = System.currentTimeMillis() - 39600000,
                contact = "微信: lishisan123",
                location = "宿舍楼C座"
            ),
            Item(
                id = "12",
                title = "丢失的U盘",
                description = "32GB U盘，内有重要文件，拾到请联系，必有重谢",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "张十四",
                publishTime = System.currentTimeMillis() - 43200000,
                contact = "QQ: 222222222",
                location = "计算机实验室"
            )
        )
    }

    /**
     * 检查所有商品的收藏状态
     */
    private fun checkFavoritesStatus() {
        if (!tokenManager.isLoggedIn()) {
            return
        }

        lifecycleScope.launch {
            try {
                val userId = tokenManager.getUserInfo()["user_id"] ?: return@launch
                
                // 批量检查收藏状态
                allItems.forEach { item ->
                    item.isFavorite = withContext(Dispatchers.IO) {
                        favoriteRepository.isFavorite(userId, item.id)
                    }
                }
                
                // 更新适配器
                if (::adapter.isInitialized) {
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 切换收藏状态
     */
    private fun toggleFavorite(item: Item) {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val userId = tokenManager.getUserInfo()["user_id"] ?: "current_user"
                
                if (item.isFavorite) {
                    // 取消收藏
                    val result = favoriteRepository.removeFavorite(userId, item.id)
                    if (result.isSuccess) {
                        item.isFavorite = false
                        Toast.makeText(requireContext(), "已取消收藏", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "取消收藏失败", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // 添加收藏（云端优先，云端成功后再保存到本地）
                    val result = favoriteRepository.addFavorite(userId, item.id)
                    if (result.isSuccess) {
                        // 云端同步成功，更新UI状态
                        item.isFavorite = true
                        Toast.makeText(requireContext(), "已添加收藏", Toast.LENGTH_SHORT).show()
                        
                        // 立即更新适配器，确保UI反映最新状态
                        adapter.notifyDataSetChanged()
                    } else {
                        // 显示具体错误信息
                        val errorMsg = result.exceptionOrNull()?.message ?: "添加收藏失败"
                        Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
                
                // 不强制检查云端状态，因为本地收藏已成功
                // 云端同步会在后台自动进行，即使失败也不影响本地功能
                
                // 如果上面没有更新适配器，这里再更新一次（取消收藏的情况）
                if (item.isFavorite || !item.isFavorite) {
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "操作失败：${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}