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
import com.amap.api.maps2d.AMap
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.MapView
import com.amap.api.maps2d.model.LatLng
import com.amap.api.maps2d.model.Marker
import com.amap.api.maps2d.model.MarkerOptions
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

    // 高德地图相关
    private var aMap: AMap? = null
    private var locationClient: AMapLocationClient? = null
    private var userMarker: Marker? = null
    private var itemMarker: Marker? = null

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

        // 初始化地图
        setupMap(savedInstanceState)

        // 初始化控件事件
        setupViewEvents()

        // 初始化定位
        checkPermissions()

        // 初始化振动器
        vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            getSystemService(Vibrator::class.java)
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        // 设置物品信息
        binding.tvItemTitle.text = String.format(Locale.getDefault(), "物品：%s", itemTitle)
        binding.tvLocationName.text = String.format(Locale.getDefault(), "位置：%s", locationName)

        // 检查收藏状态
        checkFavoriteStatus()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupMap(savedInstanceState: Bundle?) {
        try {
            binding.mapView.onCreate(savedInstanceState)
            aMap = binding.mapView.map

            // 优化地图设置
            aMap?.uiSettings?.apply {
                isMyLocationButtonEnabled = true
                isZoomControlsEnabled = true
                isCompassEnabled = true
                isScaleControlsEnabled = true
            }

            // 立即显示物品位置，不等待定位
            showItemLocation()
            
            // 延迟启用定位，避免初始化卡顿
            binding.mapView.postDelayed({
                aMap?.isMyLocationEnabled = true
            }, 1000)
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "地图初始化中...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupViewEvents() {
        binding.btnNavigation.setOnClickListener { startNavigation() }
        binding.btnRefreshLocation.setOnClickListener { getUserLocation() }
        binding.btnShareLocation.setOnClickListener { shareLocation() }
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
            binding.mapView.postDelayed({
                getUserLocation()
            }, 500)
        }
    }

    /**
     * 立即显示物品位置，不等待用户定位
     */
    private fun showItemLocation() {
        try {
            val itemLatLng = LatLng(itemLatitude, itemLongitude)

            // 移除旧的物品标记
            itemMarker?.remove()

            // 添加物品标记
            itemMarker = aMap?.addMarker(
                MarkerOptions()
                    .position(itemLatLng)
                    .title(itemTitle)
                    .snippet("物品位置")
                    .draggable(false)
            )

            // 移动地图中心到物品位置
            aMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(itemLatLng, 16f))

            // 显示默认距离信息
            binding.tvDistance.text = "计算中..."
            binding.tvDuration.text = "计算中..."
            
            // 显示导航信息卡片
            binding.navigationInfoLayout.visibility = android.view.View.VISIBLE

        } catch (e: Exception) {
            e.printStackTrace()
            // 即使标记添加失败，也要显示信息卡片
            binding.navigationInfoLayout.visibility = android.view.View.VISIBLE
            binding.tvDistance.text = "准备中..."
            binding.tvDuration.text = "准备中..."
        }
    }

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
            binding.mapView.postDelayed({
                if (userLatitude == 0.0 && userLongitude == 0.0) {
                    // 定位超时，使用默认位置
                    userLatitude = itemLatitude + 0.001
                    userLongitude = itemLongitude + 0.001
                    updateUserMarker(userLatitude, userLongitude)
                    updateItemMarker()
                    calculateAndUpdateInfo()

                    Toast.makeText(this, "正在获取位置信息...", Toast.LENGTH_SHORT).show()
                }
            }, 12000) // 12秒后检查
        } catch (e: Exception) {
            e.printStackTrace()
            // 定位失败时使用默认位置
            userLatitude = itemLatitude + 0.001
            userLongitude = itemLongitude + 0.001
            updateUserMarker(userLatitude, userLongitude)
            updateItemMarker()
            calculateAndUpdateInfo()
        }
    }

    override fun onLocationChanged(location: AMapLocation?) {
        location?.let {
            if (it.errorCode == 0) {
                userLatitude = it.latitude
                userLongitude = it.longitude

                // 更新用户位置标记
                updateUserMarker(it.latitude, it.longitude)

                // 更新物品标记
                updateItemMarker()

                // 计算并更新信息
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
                updateUserMarker(userLatitude, userLongitude)
                updateItemMarker()
                calculateAndUpdateInfo()

                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        } ?: run {
            // location为null，使用默认位置
            userLatitude = itemLatitude + 0.001
            userLongitude = itemLongitude + 0.001
            updateUserMarker(userLatitude, userLongitude)
            updateItemMarker()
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

    private fun updateUserMarker(lat: Double, lng: Double) {
        val userLatLng = LatLng(lat, lng)

        // 移除旧标记
        userMarker?.remove()

        // 添加新标记
        userMarker = aMap?.addMarker(
            MarkerOptions()
                .position(userLatLng)
                .title("我的位置")
                .draggable(false)
        )

        // 移动地图视角到用户和物品的中间位置
        val boundsBuilder = com.amap.api.maps2d.model.LatLngBounds.Builder()
        boundsBuilder.include(userLatLng)
        boundsBuilder.include(LatLng(itemLatitude, itemLongitude))
        val bounds = boundsBuilder.build()
        aMap?.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
    }

    private fun updateItemMarker() {
        val itemLatLng = LatLng(itemLatitude, itemLongitude)

        // 移除旧标记
        itemMarker?.remove()

        // 添加新标记
        itemMarker = aMap?.addMarker(
            MarkerOptions()
                .position(itemLatLng)
                .title(itemTitle)
                .snippet(binding.tvLocationName.text.toString())
                .draggable(false)
        )
    }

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
        binding.navigationInfoLayout.visibility = android.view.View.VISIBLE
    }

    /**
     * 开始导航
     */
    private fun startNavigation() {
        try {
            // 打开高德地图导航
            val uri = Uri.parse("amapuri://route/plan/?dlat=${itemLatitude}&dlon=${itemLongitude}&dev=0&t=0")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.autonavi.minimap")
            startActivity(intent)

            Toast.makeText(this, "导航已开启", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "导航开启失败", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 刷新位置
     */
    private fun refreshLocation() {
        getUserLocation()
    }

    /**
     * 分享位置
     */
    private fun shareLocation() {
        try {
            val shareText = "我在校园二手交易平台发现了一个物品：$itemTitle\n" +
                    "位置：${binding.tvLocationName.text}\n" +
                    "坐标：$itemLatitude, $itemLongitude"

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "分享位置"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "分享失败", Toast.LENGTH_SHORT).show()
        }
    }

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
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDestroy()
        locationClient?.stopLocation()
        locationClient?.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.mapView.onSaveInstanceState(outState)
    }

    // 兼容系统返回键
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
