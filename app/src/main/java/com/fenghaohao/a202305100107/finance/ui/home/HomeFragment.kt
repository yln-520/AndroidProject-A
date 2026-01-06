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
                        
                        // 获取baseUrl用于拼接相对路径的图片URL
                        val baseUrl = com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper.getBaseUrl(requireContext())
                        
                        serverItems.forEach { apiItem ->
                            // 检查是否已存在（避免重复）
                            if (allDataItems.none { it.id == apiItem.id }) {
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
                                
                                allDataItems.add(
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
                            // 过滤空字符串，取第一个有效的图片URL
                            val imageUrl = entity.images.firstOrNull { it.isNotBlank() }
                            allDataItems.add(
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
                title = "MacBook Pro 13寸",
                description = "2021款M1芯片，16GB内存，512GB存储。主要用于编程学习，运行流畅，电池健康度95%。因换新电脑出售，包装盒和充电器齐全。",
                price = 6800.0,
                type = Item.ItemType.PRODUCT,
                publisher = "冯浩浩",
                publishTime = System.currentTimeMillis() - 3600000,
                contact = "微信: fhh202305100107",
                location = "宿舍楼A座"
            ),
            Item(
                id = "2",
                title = "寻找丢失的校园卡",
                description = "今天下午在图书馆三楼自习区丢失，学号：202305100107，姓名：冯浩浩。卡套是蓝色的，里面有饭卡和门禁卡。拾到请联系，非常感谢！",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "冯浩浩",
                publishTime = System.currentTimeMillis() - 7200000,
                contact = "电话: 13800138000 或 微信: fhh202305100107",
                location = "图书馆"
            ),
            Item(
                id = "3",
                title = "山地自行车",
                description = "美利达公爵600，21速变速，前后碟刹。骑了两年，保养良好，适合校园代步。送锁和打气筒。",
                price = 800.0,
                type = Item.ItemType.PRODUCT,
                publisher = "陈同学",
                publishTime = System.currentTimeMillis() - 10800000,
                contact = "微信: chen_student",
                location = "教学楼"
            ),
            Item(
                id = "4",
                title = "丢失的宿舍钥匙",
                description = "昨天在食堂吃饭时可能掉落了，是一串钥匙，包含宿舍A座301的钥匙和一把小钥匙。拾到请联系，必有感谢！",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "刘同学",
                publishTime = System.currentTimeMillis() - 14400000,
                contact = "电话: 13600136000",
                location = "食堂"
            ),
            Item(
                id = "5",
                title = "篮球和球鞋",
                description = "斯伯丁TF-1000篮球，几乎全新，只打过几次。还有一双42码的篮球鞋，适合打球的同学。一起买更优惠。",
                price = 280.0,
                type = Item.ItemType.PRODUCT,
                publisher = "张同学",
                publishTime = System.currentTimeMillis() - 18000000,
                contact = "微信: zhang_basketball",
                location = "体育馆"
            ),
            Item(
                id = "6",
                title = "大学物理实验报告",
                description = "上学期整理的物理实验报告，包含所有实验的详细记录和数据分析。格式规范，可以直接参考。适合需要补实验报告的同学。",
                price = 35.0,
                type = Item.ItemType.PRODUCT,
                publisher = "王同学",
                publishTime = System.currentTimeMillis() - 21600000,
                contact = "QQ: 87654321",
                location = "实验楼"
            ),
            Item(
                id = "7",
                title = "iPhone 13 Pro",
                description = "128GB，深空灰色，9成新，无拆修，功能完好。原装充电器和数据线都在。因换新手机出售。",
                price = 4200.0,
                type = Item.ItemType.PRODUCT,
                publisher = "周同学",
                publishTime = System.currentTimeMillis() - 25200000,
                contact = "电话: 13700137000",
                location = "宿舍楼B座"
            ),
            Item(
                id = "8",
                title = "丢失的眼镜",
                description = "黑色半框眼镜，在食堂二楼丢失。镜框是金属的，镜片是防蓝光的。拾到请联系，很重要！",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "吴同学",
                publishTime = System.currentTimeMillis() - 28800000,
                contact = "微信: wu_glasses",
                location = "食堂"
            ),
            Item(
                id = "9",
                title = "考研数学复习资料",
                description = "张宇18讲、1000题、真题解析全套，还有自己整理的错题本和笔记。已经上岸，资料转给需要的同学。",
                price = 150.0,
                type = Item.ItemType.PRODUCT,
                publisher = "郑同学",
                publishTime = System.currentTimeMillis() - 32400000,
                contact = "QQ: 111111111",
                location = "图书馆"
            ),
            Item(
                id = "10",
                title = "寻找丢失的书包",
                description = "黑色Nike双肩包，昨天在教学楼A座丢失。里面有高数课本、笔记本和一支黑色水笔。拾到请联系，谢谢！",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "王同学",
                publishTime = System.currentTimeMillis() - 36000000,
                contact = "电话: 13600136000",
                location = "教学楼"
            ),
            Item(
                id = "11",
                title = "民谣吉他",
                description = "雅马哈F310，9成新，音色不错，适合初学者。送调音器和备用琴弦。因为要专心学习，所以出售。",
                price = 580.0,
                type = Item.ItemType.PRODUCT,
                publisher = "李同学",
                publishTime = System.currentTimeMillis() - 39600000,
                contact = "微信: li_guitar",
                location = "宿舍楼C座"
            ),
            Item(
                id = "12",
                title = "丢失的U盘",
                description = "32GB SanDisk U盘，在计算机实验室丢失。里面有课程作业和项目代码，非常重要！拾到请联系，必有重谢！",
                price = null,
                type = Item.ItemType.LOST_FOUND,
                publisher = "张同学",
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