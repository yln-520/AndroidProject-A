package com.fenghaohao.a202305100107.finance.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import com.amap.api.maps2d.AMap
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.MapView
import com.amap.api.maps2d.model.BitmapDescriptorFactory
import com.amap.api.maps2d.model.LatLng
import com.amap.api.maps2d.model.Marker
import com.amap.api.maps2d.model.MarkerOptions
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.data.network.MockDataProvider
import com.fenghaohao.a202305100107.finance.data.model.ApiItemResponse
import com.fenghaohao.a202305100107.finance.databinding.ActivityItemRadarBinding
import kotlin.math.*

class ItemRadarActivity : AppCompatActivity(), AMapLocationListener {
    private lateinit var binding: ActivityItemRadarBinding

    // 高德地图相关
    private var aMap: AMap? = null
    private var locationClient: AMapLocationClient? = null
    private var userMarker: Marker? = null
    private val itemMarkers = mutableListOf<Marker>()

    // 用户位置
    private var userLatitude: Double = 30.256586
    private var userLongitude: Double = 119.728266
    private var vibrator: Vibrator? = null

    // 雷达范围
    private var radarRadius = 500.0 // 500米范围
    private val maxRadarRadius = 2000.0 // 最大2公里

    // 校园内预设位置坐标（杭州附近）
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
        binding = ActivityItemRadarBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        // 开始扫描
        startRadarScan()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "物品雷达"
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

            // 显示用户位置
            showUserLocation()
            
            // 延迟启用定位
            binding.mapView.postDelayed({
                aMap?.isMyLocationEnabled = true
            }, 1000)
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "地图初始化中...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupViewEvents() {
        binding.btnScan.setOnClickListener {
            startRadarScan()
        }
        
        binding.btnIncreaseRange.setOnClickListener {
            increaseRadarRange()
        }
        
        binding.btnDecreaseRange.setOnClickListener {
            decreaseRadarRange()
        }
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
            // 延迟获取位置
            binding.mapView.postDelayed({
                getUserLocation()
            }, 500)
        }
    }

    private fun showUserLocation() {
        try {
            val userLatLng = LatLng(userLatitude, userLongitude)

            // 移除旧的用户标记
            userMarker?.remove()

            // 添加用户标记
            userMarker = aMap?.addMarker(
                MarkerOptions()
                    .position(userLatLng)
                    .title("我的位置")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                    .draggable(false)
            )

            // 移动地图中心到用户位置
            aMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))

            // 绘制雷达范围圆圈
            drawRadarCircle()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getUserLocation() {
        try {
            val locationOption = AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isOnceLocation = true
                httpTimeOut = 10000
            }

            locationClient = AMapLocationClient(this)
            locationClient?.setLocationOption(locationOption)
            locationClient?.setLocationListener(this)
            locationClient?.startLocation()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "位置获取中...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLocationChanged(location: AMapLocation?) {
        location?.let {
            if (it.errorCode == 0) {
                userLatitude = it.latitude
                userLongitude = it.longitude
                showUserLocation()
                startRadarScan()
            } else {
                Toast.makeText(this, "位置获取中，请稍候...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun drawRadarCircle() {
        try {
            // 清除之前的圆圈
            aMap?.clear()
            
            // 重新添加用户标记
            val userLatLng = LatLng(userLatitude, userLongitude)
            userMarker = aMap?.addMarker(
                MarkerOptions()
                    .position(userLatLng)
                    .title("我的位置")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                    .draggable(false)
            )
            
            // 绘制雷达范围圆圈
            val circle = com.amap.api.maps2d.model.CircleOptions()
                .center(userLatLng)
                .radius(radarRadius)
                .strokeColor(android.graphics.Color.parseColor("#4CAF50"))
                .fillColor(android.graphics.Color.parseColor("#4CAF5033"))
                .strokeWidth(2f)
            
            aMap?.addCircle(circle)
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startRadarScan() {
        try {
            // 清除之前的物品标记
            itemMarkers.forEach { it.remove() }
            itemMarkers.clear()

            // 获取模拟物品数据
            val items = MockDataProvider.getItems()
            val nearbyItems = mutableListOf<ApiItemResponse>()

            items.forEach { item ->
                try {
                    // 处理可能为null的坐标
                    val itemLat = item.latitude ?: return@forEach
                    val itemLng = item.longitude ?: return@forEach
                    
                    val distance = calculateDistance(
                        userLatitude, userLongitude,
                        itemLat, itemLng
                    )
                    
                    if (distance <= radarRadius) {
                        nearbyItems.add(item)
                        
                        // 在地图上添加物品标记
                        val itemLatLng = LatLng(itemLat, itemLng)
                        val marker = aMap?.addMarker(
                            MarkerOptions()
                                .position(itemLatLng)
                                .title(item.title)
                                .snippet("¥${item.price ?: "免费"} - ${distance.toInt()}米")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                                .draggable(false)
                        )
                        marker?.let { itemMarkers.add(it) }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // 跳过有问题的物品，继续处理其他物品
                }
            }

            // 更新UI显示
            updateRadarInfo(nearbyItems)
            
            // 振动提醒
            if (nearbyItems.isNotEmpty()) {
                vibrate()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "扫描失败，请重试", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateRadarInfo(items: List<ApiItemResponse>) {
        binding.tvRadarStatus.text = "扫描完成"
        binding.tvItemCount.text = "发现 ${items.size} 个物品"
        
        if (items.isNotEmpty()) {
            val nearestItem = items.minByOrNull { 
                val itemLat = it.latitude ?: return@minByOrNull Double.MAX_VALUE
                val itemLng = it.longitude ?: return@minByOrNull Double.MAX_VALUE
                calculateDistance(userLatitude, userLongitude, itemLat, itemLng)
            }
            nearestItem?.let {
                val itemLat = it.latitude ?: return@let
                val itemLng = it.longitude ?: return@let
                val distance = calculateDistance(userLatitude, userLongitude, itemLat, itemLng)
                binding.tvNearestItem.text = "最近: ${it.title} (${distance.toInt()}米)"
            }
        } else {
            binding.tvNearestItem.text = "附近暂无物品"
        }
    }

    private fun increaseRadarRange() {
        if (radarRadius < maxRadarRadius) {
            // 增加范围
            radarRadius = minOf(radarRadius * 1.5, maxRadarRadius)
            drawRadarCircle()
            startRadarScan()
        }
    }

    private fun decreaseRadarRange() {
        if (radarRadius > 100.0) {
            // 减少范围
            radarRadius = maxOf(radarRadius / 1.5, 100.0)
            drawRadarCircle()
            startRadarScan()
        }
    }

    private fun vibrate() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(500)
        }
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
                Toast.makeText(this, "定位权限被拒绝，无法使用雷达功能", Toast.LENGTH_SHORT).show()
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
