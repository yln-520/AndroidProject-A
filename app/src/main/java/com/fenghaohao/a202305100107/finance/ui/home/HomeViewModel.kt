package com.fenghaohao.a202305100107.finance.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.data.repository.ItemRepository
import kotlinx.coroutines.launch

/**
 * 首页ViewModel
 * 
 * 职责：
 * 1. 管理首页的数据状态（商品列表、筛选条件、排序方式等）
 * 2. 处理业务逻辑（加载数据、筛选、排序、搜索）
 * 3. 通过LiveData向UI层暴露数据
 * 
 * MVVM架构说明：
 * - Model: ItemRepository（数据层）
 * - View: HomeFragment（UI层）
 * - ViewModel: HomeViewModel（逻辑层）
 * 
 * 使用说明：
 * 1. ViewModel持有LiveData，UI通过观察LiveData获取数据更新
 * 2. ViewModel不持有View的引用，避免内存泄漏
 * 3. ViewModel在配置变更（如屏幕旋转）时保持数据
 * 
 * @author 冯浩浩
 * @date 2025
 */
class HomeViewModel : ViewModel() {
    
    // 数据仓库（单例模式，需要Context，但ViewModel不应持有Context）
    // 注意：这里需要在使用时传入Context，或者使用Application Context
    private var itemRepository: ItemRepository? = null
    
    /**
     * 初始化Repository（需要在Fragment中调用）
     * @param context 上下文
     */
    fun initRepository(context: android.content.Context) {
        if (itemRepository == null) {
            itemRepository = ItemRepository.getInstance(context)
        }
    }
    
    /**
     * 检查Repository是否已初始化
     */
    private fun requireRepository(): ItemRepository {
        return itemRepository ?: throw IllegalStateException("Repository未初始化，请先调用initRepository()")
    }
    
    // 商品列表数据（使用LiveData，支持数据观察）
    private val _items = MutableLiveData<List<Item>>()
    val items: LiveData<List<Item>> = _items
    
    // 加载状态
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // 错误信息
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    // 当前筛选类型
    private val _currentFilter = MutableLiveData<Item.ItemType?>()
    val currentFilter: LiveData<Item.ItemType?> = _currentFilter
    
    // 当前排序方式
    private val _currentSort = MutableLiveData<SortType>()
    val currentSort: LiveData<SortType> = _currentSort
    
    // 搜索关键词
    private val _searchKeyword = MutableLiveData<String>()
    val searchKeyword: LiveData<String> = _searchKeyword
    
    // 排序类型枚举
    enum class SortType {
        PRICE_ASC,      // 价格升序
        PRICE_DESC,     // 价格降序
        TIME_DESC       // 时间降序（最新优先）
    }
    
    init {
        // 初始化默认值
        _currentSort.value = SortType.TIME_DESC
        _searchKeyword.value = ""
        _currentFilter.value = null
    }
    
    /**
     * 加载商品数据
     * 从Repository获取数据，并通过LiveData通知UI更新
     */
    fun loadItems() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                // 从Repository获取数据
                val repository = requireRepository()
                val itemsList = repository.getAllItems()
                
                // 应用筛选和排序
                val filteredItems = applyFilters(itemsList)
                val sortedItems = applySort(filteredItems)
                
                // 更新LiveData，触发UI更新
                _items.value = sortedItems
            } catch (e: IllegalStateException) {
                _errorMessage.value = e.message
            } catch (e: Exception) {
                _errorMessage.value = "加载失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 设置筛选条件
     * @param filterType 筛选类型（null表示显示全部）
     */
    fun setFilter(filterType: Item.ItemType?) {
        _currentFilter.value = filterType
        refreshItems()
    }
    
    /**
     * 设置排序方式
     * @param sortType 排序类型
     */
    fun setSort(sortType: SortType) {
        _currentSort.value = sortType
        refreshItems()
    }
    
    /**
     * 设置搜索关键词
     * @param keyword 搜索关键词
     */
    fun setSearchKeyword(keyword: String) {
        _searchKeyword.value = keyword
        refreshItems()
    }
    
    /**
     * 刷新商品列表
     * 重新应用筛选、排序和搜索
     */
    private fun refreshItems() {
        val currentItems = _items.value ?: emptyList()
        val filteredItems = applyFilters(currentItems)
        val sortedItems = applySort(filteredItems)
        _items.value = sortedItems
    }
    
    /**
     * 应用筛选条件
     * @param items 原始商品列表
     * @return 筛选后的商品列表
     */
    private fun applyFilters(items: List<Item>): List<Item> {
        val filter = _currentFilter.value
        val keyword = _searchKeyword.value?.trim() ?: ""
        
        return items.filter { item ->
            // 类型筛选
            val typeMatch = filter == null || item.type == filter
            
            // 关键词搜索（搜索标题和描述）
            val keywordMatch = keyword.isEmpty() || 
                    item.title.contains(keyword, ignoreCase = true) ||
                    (item.description?.contains(keyword, ignoreCase = true) == true)
            
            typeMatch && keywordMatch
        }
    }
    
    /**
     * 应用排序
     * @param items 商品列表
     * @return 排序后的商品列表
     */
    private fun applySort(items: List<Item>): List<Item> {
        return when (_currentSort.value) {
            SortType.PRICE_ASC -> items.sortedBy { it.price ?: 0.0 }
            SortType.PRICE_DESC -> items.sortedByDescending { it.price ?: 0.0 }
            SortType.TIME_DESC -> items.sortedByDescending { it.publishTime }
            null -> items
        }
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _errorMessage.value = null
    }
}

