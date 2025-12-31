package com.fenghaohao.a202305100107.finance.ui.map

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
// 移除地图相关导入，简化功能
// import com.amap.api.maps2d.AMap
// import com.amap.api.maps2d.CameraUpdateFactory
// import com.amap.api.maps2d.MapView
// import com.amap.api.maps2d.model.LatLng
// import com.amap.api.maps2d.model.Marker
// import com.amap.api.maps2d.model.MarkerOptions
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.FavoriteEntity
import com.fenghaohao.a202305100107.finance.databinding.ActivityItemLocationBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.*

class ItemLocationActivity : AppCompatActivity(), AMapLocationListener {
    private lateinit var binding: ActivityItemLocationBinding

    // 定位相关（简化版，不显示地图）
    private var locationClient: AMapLocationClient? = null

    // 物品位置相关参数
    private var itemId: String = ""
    private var itemTitle: String = ""
    private var itemLatitude: Double = 0.0
    private var itemLongitude: Double = 0.0
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0
    private val reachThreshold = 50.0 // 到达阈值（米）
    private var vibrator: Vibrator? = null
    private val database = AppDatabase.getDatabase(this)
    private val favoriteDao = database.favoriteDao()
    private var isFavorite: Boolean = false

    // 校园内预设位置坐标（杭州附近，经度：119.728266，纬度：30.256586）
    private val campusLocations = mapOf(
        "宿舍楼A座" to Pair(30.256586, 119.728266),
        "宿舍楼B座" to Pair(30.257586, 119.729266),
        "图书馆" to Pair(30.258586, 119.730266),
        "教学楼" to Pair(30.259586, 119.731266),
        "食堂" to Pair(30.260586, 119.732266),
        "体育馆" to Pair(30.261586, 119.733266),
        "实验楼" to Pair(30.262586, 119.734266),
        "行政楼" to Pair(30.263586, 119.735266),
        "学生活动中心" to Pair(30.264586, 119.736266),
        "校医院" to Pair(30.265586, 119.737266)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityItemLocationBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // 获取传参
            itemId = intent.getStringExtra("item_id") ?: ""
            itemTitle = intent.getStringExtra("item_title") ?: "未知物品"
            val locationName = intent.getStringExtra("location_name") ?: ""

            // 根据位置名称获取预设坐标
            val coordinates = campusLocations[locationName] ?: campusLocations["图书馆"]!!
            itemLatitude = coordinates.first
            itemLongitude = coordinates.second

            // 初始化Toolbar
            setupToolbar()

            // 初始化控件事件
            setupViewEvents()

            // 初始化定位（用于计算距离）
            checkPermissions()
            
            // 显示位置信息
            updateLocationInfo()

            // 初始化振动器
            try {
                vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    getSystemService(Vibrator::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(VIBRATOR_SERVICE) as Vibrator
                }
            } catch (e: Exception) {
                android.util.Log.w("ItemLocationActivity", "振动器初始化失败: ${e.message}")
            }

            // 设置物品信息
            binding.tvItemTitle.text = String.format(Locale.getDefault(), "物品：%s", itemTitle)
            binding.tvLocationName.text = String.format(Locale.getDefault(), "位置：%s", locationName)

            // 检查收藏状态
            checkFavoriteStatus()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "初始化失败: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupToolbar() {
        try {
            setSupportActionBar(binding.toolbar)
            supportActionBar?.apply {
                setDisplayHomeAsUpEnabled(true)
                setDisplayShowHomeEnabled(true)
            }
            binding.toolbar.setNavigationOnClickListener {
                finish()
            }
        } catch (e: Exception) {
            android.util.Log.e("ItemLocationActivity", "Toolbar设置失败: ${e.message}")
            // 即使Toolbar设置失败，也不影响其他功能
        }
    }

    /**
     * 更新位置信息（简化版，不显示地图）
     */
    private fun updateLocationInfo() {
        binding.tvItemTitle.text = String.format(Locale.getDefault(), "物品：%s", itemTitle)
        binding.tvLocationName.text = String.format(Locale.getDefault(), "位置：%s", 
            intent.getStringExtra("location_name") ?: "未知位置")
        binding.tvDistance.text = "点击刷新位置计算距离"
        binding.tvDuration.text = "点击刷新位置计算时间"
    }

    private fun setupViewEvents() {
        binding.btnNavigation.setOnClickListener { startNavigation() }
        binding.btnRefreshLocation.setOnClickListener { getUserLocation() }
        // 已删除分享位置功能
        // 添加收藏按钮事件
        binding.btnFavorite.setOnClickListener { toggleFavorite() }
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val needRequest = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needRequest) {
            ActivityCompat.requestPermissions(this, permissions, 100)
        } else {
            // 延迟获取位置，避免阻塞UI
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                getUserLocation()
            }, 500)
        }
    }

    // 移除地图显示相关方法

    private fun getUserLocation() {
        try {
            val locationOption = AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isOnceLocation = true
                httpTimeOut = 10000 // 10秒超时
            }

            locationClient = AMapLocationClient(this)
            locationClient?.setLocationOption(locationOption)
            locationClient?.setLocationListener(this)
            locationClient?.startLocation()

            // 设置定位超时处理
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (userLatitude == 0.0 && userLongitude == 0.0) {
                    // 定位超时，使用默认位置
                    userLatitude = itemLatitude + 0.001
                    userLongitude = itemLongitude + 0.001
                    calculateAndUpdateInfo()

                    Toast.makeText(this, "正在获取位置信息...", Toast.LENGTH_SHORT).show()
                }
            }, 12000) // 12秒后检查
        } catch (e: Exception) {
            e.printStackTrace()
            // 定位失败时使用默认位置
            userLatitude = itemLatitude + 0.001
            userLongitude = itemLongitude + 0.001
            calculateAndUpdateInfo()
        }
    }

    override fun onLocationChanged(location: AMapLocation?) {
        location?.let {
            if (it.errorCode == 0) {
                userLatitude = it.latitude
                userLongitude = it.longitude

                // 计算并更新信息（简化版，不显示地图）
                calculateAndUpdateInfo()

                // 检查是否到达目的地
                val distance = calculateDistance(
                    userLatitude, userLongitude,
                    itemLatitude, itemLongitude
                )
                if (distance <= reachThreshold) {
                    handleArrival()
                }
            } else {
                // 定位失败，显示错误信息
                val errorMsg = when (it.errorCode) {
                    1 -> "定位服务启动失败，请检查GPS是否开启"
                    2 -> "定位失败，请检查网络连接"
                    3 -> "定位超时，请重试"
                    4 -> "定位服务被拒绝，请授予定位权限"
                    5 -> "定位结果解析失败"
                    6 -> "定位服务异常，请检查高德地图API Key配置"
                    7 -> "定位权限被拒绝"
                    else -> "定位失败：${it.errorInfo}"
                }
                
                // 定位失败时使用默认位置（物品位置附近）
                userLatitude = itemLatitude + 0.001
                userLongitude = itemLongitude + 0.001
                calculateAndUpdateInfo()

                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        } ?: run {
            // location为null，使用默认位置
            userLatitude = itemLatitude + 0.001
            userLongitude = itemLongitude + 0.001
            calculateAndUpdateInfo()
            Toast.makeText(this, "定位服务未响应，使用默认位置", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 计算并更新导航信息
     */
    private fun calculateAndUpdateInfo() {
        val distance = calculateDistance(
            userLatitude, userLongitude,
            itemLatitude, itemLongitude
        )
        val duration = calculateDuration(distance)
        updateNavigationInfo(distance, duration)
    }

    // 移除地图标记更新方法（简化版不需要）

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0 // 地球半径（米）
        val dLat = toRad(lat2 - lat1)
        val dLon = toRad(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(toRad(lat1)) * cos(toRad(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }

    private fun toRad(degree: Double): Double {
        return degree * Math.PI / 180.0
    }

    private fun calculateDuration(distance: Double): Int {
        return Math.ceil((distance / 1.2) / 60).toInt()
    }

    private fun updateNavigationInfo(distance: Double, duration: Int) {
        binding.tvDistance.text = String.format(
            Locale.getDefault(),
            "%.2f 公里",
            distance / 1000
        )
        binding.tvDuration.text = String.format(
            Locale.getDefault(),
            "%d 分钟",
            duration
        )
    }

    /**
     * 开始导航 - 支持多种导航方式
     */
    private fun startNavigation() {
        try {
            // 1. 优先尝试打开高德地图APP导航
            try {
                val amapUri = Uri.parse("amapuri://route/plan/?dlat=${itemLatitude}&dlon=${itemLongitude}&dname=${itemTitle}&dev=0&t=0")
                val amapIntent = Intent(Intent.ACTION_VIEW, amapUri).apply {
                    setPackage("com.autonavi.minimap")
                }
                startActivity(amapIntent)
                Toast.makeText(this, "正在打开高德地图导航", Toast.LENGTH_SHORT).show()
                return
            } catch (e: Exception) {
                // 高德地图未安装，继续尝试其他方式
            }

            // 2. 尝试打开百度地图APP导航
            try {
                val baiduUri = Uri.parse("baidumap://map/direction?destination=latlng:${itemLatitude},${itemLongitude}|name:${itemTitle}&mode=walking")
                val baiduIntent = Intent(Intent.ACTION_VIEW, baiduUri).apply {
                    setPackage("com.baidu.BaiduMap")
                }
                startActivity(baiduIntent)
                Toast.makeText(this, "正在打开百度地图导航", Toast.LENGTH_SHORT).show()
                return
            } catch (e: Exception) {
                // 百度地图未安装，继续尝试其他方式
            }

            // 3. 尝试打开腾讯地图APP导航
            try {
                val tencentUri = Uri.parse("qqmap://map/routeplan?type=walk&to=${itemTitle}&tocoord=${itemLatitude},${itemLongitude}")
                val tencentIntent = Intent(Intent.ACTION_VIEW, tencentUri).apply {
                    setPackage("com.tencent.map")
                }
                startActivity(tencentIntent)
                Toast.makeText(this, "正在打开腾讯地图导航", Toast.LENGTH_SHORT).show()
                return
            } catch (e: Exception) {
                // 腾讯地图未安装，继续尝试其他方式
            }

            // 4. 使用系统地图（Google Maps或Web地图）
            try {
                val geoUri = Uri.parse("geo:${itemLatitude},${itemLongitude}?q=${itemLatitude},${itemLongitude}(${itemTitle})")
                val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
                startActivity(geoIntent)
                Toast.makeText(this, "正在打开系统地图", Toast.LENGTH_SHORT).show()
                return
            } catch (e: Exception) {
                // 系统地图不可用
            }

            // 5. 最后尝试使用Web地图
            try {
                val webUri = Uri.parse("https://uri.amap.com/marker?position=${itemLongitude},${itemLatitude}&name=${itemTitle}")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                startActivity(webIntent)
                Toast.makeText(this, "正在打开网页地图", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                // 所有方式都失败
                Toast.makeText(this, "无法打开导航，请安装地图应用（高德地图/百度地图/腾讯地图）", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "导航开启失败：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 刷新位置
     */
    private fun refreshLocation() {
        getUserLocation()
    }

    // 已删除分享位置功能

    /**
     * 处理到达目的地
     */
    private fun handleArrival() {
        // 振动提醒
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(1000)
        }

        // 弹窗提示
        AlertDialog.Builder(this)
            .setTitle("到达目的地")
            .setMessage("您已到达物品位置附近！")
            .setPositiveButton("确认") { _, _ ->
                // 可以添加到达后的操作
                Toast.makeText(this, "确认到达", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 检查收藏状态
     */
    private fun checkFavoriteStatus() {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                // 使用模拟用户ID，实际应该从TokenManager获取
                val userId = "current_user"
                val favorite = favoriteDao.getFavorite(userId, itemId)
                isFavorite = favorite != null
                runOnUiThread {
                    updateFavoriteButton()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 切换收藏状态
     */
    private fun toggleFavorite() {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                // 使用模拟用户ID，实际应该从TokenManager获取
                val userId = "current_user"
                
                if (isFavorite) {
                    // 取消收藏
                    favoriteDao.getFavorite(userId, itemId)?.let { 
                        favoriteDao.deleteFavorite(it) 
                    }
                    isFavorite = false
                    runOnUiThread {
                        Toast.makeText(this@ItemLocationActivity, "已取消收藏", Toast.LENGTH_SHORT).show()
                        updateFavoriteButton()
                    }
                } else {
                    // 添加收藏
                    val favoriteId = System.currentTimeMillis().toString()
                    val favoriteEntity = FavoriteEntity(
                        id = favoriteId,
                        userId = userId,
                        itemId = itemId,
                        addTime = System.currentTimeMillis(),
                        synced = false
                    )
                    favoriteDao.insertFavorite(favoriteEntity)
                    isFavorite = true
                    runOnUiThread {
                        Toast.makeText(this@ItemLocationActivity, "已添加收藏", Toast.LENGTH_SHORT).show()
                        updateFavoriteButton()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this@ItemLocationActivity, "操作失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 更新收藏按钮状态
     */
    private fun updateFavoriteButton() {
        binding.btnFavorite.text = if (isFavorite) "已收藏" else "收藏"
        binding.btnFavorite.setCompoundDrawablesWithIntrinsicBounds(
            if (isFavorite) R.drawable.ic_launcher_foreground else R.drawable.ic_launcher_foreground,
            0, 0, 0
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserLocation()
            } else {
                Toast.makeText(this, "定位权限被拒绝，无法使用导航功能", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 移除地图生命周期管理
    }

    override fun onPause() {
        super.onPause()
        // 移除地图生命周期管理
    }

    override fun onDestroy() {
        super.onDestroy()
        locationClient?.stopLocation()
        locationClient?.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // 移除地图状态保存
    }

    // 兼容系统返回键
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
