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
import com.fenghaohao.a202305100107.finance.databinding.ActivityMapBinding
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MapActivity : AppCompatActivity(), AMapLocationListener {
    // 使用DataBinding 保持和原有框架一致
    private lateinit var binding: ActivityMapBinding

    // 高德地图相关
    private var aMap: AMap? = null
    private var locationClient: AMapLocationClient? = null
    private var userMarker: Marker? = null
    private var cabinetMarker: Marker? = null

    // 导航相关参数
    private var cabinetId: String = ""
    private var cabinetLatitude: Double = 0.0
    private var cabinetLongitude: Double = 0.0
    private var userLatitude: Double = 0.0
    private var userLongitude: Double = 0.0
    private var isNavigating = false
    private val reachThreshold = 50.0 // 到达阈值（米）
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // DataBinding初始化 保持和原有框架一致
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 获取传参（对应小程序的options）
        cabinetId = intent.getStringExtra("cabinetId") ?: ""
        cabinetLatitude = intent.getDoubleExtra("latitude", 0.0)
        cabinetLongitude = intent.getDoubleExtra("longitude", 0.0)

        // 初始化Toolbar 保持和原有框架一致
        setupToolbar()

        // 初始化地图
        setupMap(savedInstanceState)

        // 初始化控件事件
        setupViewEvents()

        // 初始化定位
        checkPermissions()

        // 初始化振动器（到达提醒）
        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator

        // 设置柜子ID
        binding.tvCabinetId.text = String.format(getString(R.string.cabinet_title), cabinetId)
    }

    /**
     * 初始化Toolbar 保持和原有MapActivity一致的风格
     */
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

    /**
     * 初始化地图 - 对应小程序的initMap
     */
    private fun setupMap(savedInstanceState: Bundle?) {
        binding.mapView.onCreate(savedInstanceState)
        aMap = binding.mapView.map
        aMap?.uiSettings?.apply {
            isMyLocationButtonEnabled = true
            isZoomControlsEnabled = true
            isCompassEnabled = true
        }
        aMap?.isMyLocationEnabled = true
        
        // 立即显示柜子位置标记（不等待用户定位）
        if (cabinetLatitude != 0.0 && cabinetLongitude != 0.0) {
            updateCabinetMarker()
            // 移动地图到柜子位置
            val cabinetLatLng = LatLng(cabinetLatitude, cabinetLongitude)
            aMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(cabinetLatLng, 14f))
        }
    }

    /**
     * 初始化控件点击事件
     */
    private fun setupViewEvents() {
        binding.btnStartNavigation.setOnClickListener { startNavigation() }
        binding.btnStopNavigation.setOnClickListener { stopNavigation() }
        binding.btnRefreshLocation.setOnClickListener { getUserLocation() }
    }

    /**
     * 检查定位权限
     */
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
            getUserLocation()
        }
    }

    /**
     * 获取用户当前位置（对应小程序的wx.getLocation）
     */
    private fun getUserLocation() {
        val locationOption = AMapLocationClientOption().apply {
            locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
            isOnceLocation = true
        }

        locationClient = AMapLocationClient(this)
        locationClient?.setLocationOption(locationOption)
        locationClient?.setLocationListener(this)
        locationClient?.startLocation()
    }

    /**
     * 定位结果回调（对应小程序的getLocation success和onLocationChange）
     */
    override fun onLocationChanged(location: AMapLocation?) {
        location?.let {
            if (it.errorCode == 0) {
                userLatitude = it.latitude
                userLongitude = it.longitude

                // 更新用户位置标记（对应小程序中的markers更新）
                updateUserMarker(it.latitude, it.longitude)

                // 确保柜子标记已显示
                if (cabinetMarker == null) {
                    updateCabinetMarker()
                }

                // 计算距离和预计时间（对应小程序中的calculateDistance）
                val distance = calculateDistance(
                    userLatitude, userLongitude,
                    cabinetLatitude, cabinetLongitude
                )
                val duration = calculateDuration(distance)

                // 更新导航信息（对应小程序中的destination更新）
                updateNavigationInfo(distance, duration)

                // 调整地图视角，同时显示用户位置和柜子位置（对应小程序中的includePoints）
                adjustMapView()

                // 如果正在导航，检查是否到达（对应小程序中的isNavigating判断）
                if (isNavigating && distance <= reachThreshold) {
                    handleArrival()
                }
            } else {
                // 定位失败处理
                val errorMsg = when (it.errorCode) {
                    1 -> "定位服务启动失败，请检查GPS是否开启"
                    2 -> "定位失败，请检查网络连接"
                    3 -> "定位超时，请重试"
                    4 -> "定位服务被拒绝，请授予定位权限"
                    7 -> "定位权限被拒绝"
                    else -> "定位失败：${it.errorInfo}"
                }
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }
        } ?: run {
            Toast.makeText(this, "定位服务未响应", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 更新用户位置标记（对应小程序中的userMarker）
     */
    private fun updateUserMarker(lat: Double, lng: Double) {
        val userLatLng = LatLng(lat, lng)

        // 移除旧标记
        userMarker?.remove()

        // 添加新标记（对应小程序中的markers[0]）
        userMarker = aMap?.addMarker(
            MarkerOptions()
                .position(userLatLng)
                .title("我的位置")
                .snippet("当前位置")
        )
    }

    /**
     * 更新柜子标记（对应小程序中的cabinetMarker）
     */
    private fun updateCabinetMarker() {
        if (cabinetLatitude == 0.0 || cabinetLongitude == 0.0) return
        
        val cabinetLatLng = LatLng(cabinetLatitude, cabinetLongitude)

        // 移除旧标记
        cabinetMarker?.remove()

        // 添加新标记（对应小程序中的markers[1]）
        cabinetMarker = aMap?.addMarker(
            MarkerOptions()
                .position(cabinetLatLng)
                .title("${cabinetId}号柜子")
                .snippet("目标位置")
        )
    }
    
    /**
     * 调整地图视角，同时显示用户位置和柜子位置（对应小程序中的includePoints）
     */
    private fun adjustMapView() {
        if (userLatitude == 0.0 || userLongitude == 0.0) return
        if (cabinetLatitude == 0.0 || cabinetLongitude == 0.0) return
        
        val userLatLng = LatLng(userLatitude, userLongitude)
        val cabinetLatLng = LatLng(cabinetLatitude, cabinetLongitude)
        
        // 计算两个点之间的中心点和合适的缩放级别
        val centerLat = (userLatitude + cabinetLatitude) / 2
        val centerLng = (userLongitude + cabinetLongitude) / 2
        val centerLatLng = LatLng(centerLat, centerLng)
        
        // 计算距离以确定合适的缩放级别
        val distance = calculateDistance(userLatitude, userLongitude, cabinetLatitude, cabinetLongitude)
        val zoom = when {
            distance < 100 -> 18f  // 100米内，放大
            distance < 500 -> 16f  // 500米内
            distance < 2000 -> 14f  // 2公里内
            else -> 12f  // 更远
        }
        
        // 移动地图到中心位置
        aMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(centerLatLng, zoom))
    }

    /**
     * 计算两点距离（米）- 对应小程序的calculateDistance
     */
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

    /**
     * 角度转弧度 - 对应小程序的toRad
     */
    private fun toRad(degree: Double): Double {
        return degree * Math.PI / 180.0
    }

    /**
     * 计算预计时间（分钟）- 假设步行速度1.2m/s
     */
    private fun calculateDuration(distance: Double): Int {
        return Math.ceil((distance / 1.2) / 60).toInt()
    }

    /**
     * 更新导航信息展示
     */
    private fun updateNavigationInfo(distance: Double, duration: Int) {
        binding.tvDestinationTitle.text = String.format(getString(R.string.cabinet_title), cabinetId)
        binding.tvDistance.text = String.format(
            "%.2f %s",
            distance / 1000,
            getString(R.string.kilometer)
        )
        binding.tvDuration.text = String.format(
            "%d %s",
            duration,
            getString(R.string.minutes)
        )
        binding.navigationInfoLayout.visibility = android.view.View.VISIBLE
    }

    // 加载对话框
    private var loadingDialog: android.app.ProgressDialog? = null

    /**
     * 开始导航 - 对应小程序的startNavigation
     */
    private fun startNavigation() {
        isNavigating = true
        binding.btnStartNavigation.visibility = android.view.View.GONE
        binding.btnStopNavigation.visibility = android.view.View.VISIBLE

        // 显示加载提示（对应小程序的wx.showLoading）
        loadingDialog = android.app.ProgressDialog(this).apply {
            setMessage("开启导航中...")
            setCancelable(false)
            show()
        }

        try {
            // 1. 打开高德地图导航（对应小程序的wx.openLocation）
            openAMapNavigation()

            // 2. 开启持续定位监听（对应小程序的wx.startLocationUpdate和wx.onLocationChange）
            val locationOption = AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isOnceLocation = false  // 持续定位
                interval = 2000  // 2秒更新一次（对应小程序的位置更新频率）
                isNeedAddress = false  // 不需要地址信息，提高性能
            }

            // 停止之前的定位客户端
            locationClient?.stopLocation()
            locationClient?.onDestroy()

            // 创建新的定位客户端
            locationClient = AMapLocationClient(this)
            locationClient?.setLocationOption(locationOption)
            locationClient?.setLocationListener(this)
            locationClient?.startLocation()

            // 延迟隐藏加载提示，确保定位已启动
            binding.root.postDelayed({
                loadingDialog?.dismiss()
                loadingDialog = null
                Toast.makeText(this, "导航已开启", android.widget.Toast.LENGTH_SHORT).show()
            }, 500)
        } catch (e: Exception) {
            // 隐藏加载提示
            loadingDialog?.dismiss()
            loadingDialog = null
            
            e.printStackTrace()
            Toast.makeText(this, "开启导航失败：${e.message}", android.widget.Toast.LENGTH_LONG).show()
            isNavigating = false
            binding.btnStartNavigation.visibility = android.view.View.VISIBLE
            binding.btnStopNavigation.visibility = android.view.View.GONE
        }
    }

    /**
     * 打开高德地图导航 - 支持多种导航方式
     */
    private fun openAMapNavigation() {
        val destinationName = String.format(getString(R.string.cabinet_title), cabinetId)
        
        // 1. 优先尝试打开高德地图APP导航
        try {
            val amapUri = Uri.parse(
                "amapuri://route/plan/?dlat=$cabinetLatitude&dlon=$cabinetLongitude" +
                        "&dname=$destinationName&dev=0&t=1"
            )
            val amapIntent = Intent(Intent.ACTION_VIEW, amapUri).apply {
                setPackage("com.autonavi.minimap")
            }
            startActivity(amapIntent)
            return
        } catch (e: Exception) {
            // 高德地图未安装，继续尝试其他方式
        }

        // 2. 尝试打开百度地图APP导航
        try {
            val baiduUri = Uri.parse(
                "baidumap://map/direction?destination=latlng:$cabinetLatitude,$cabinetLongitude|name:$destinationName&mode=walking"
            )
            val baiduIntent = Intent(Intent.ACTION_VIEW, baiduUri).apply {
                setPackage("com.baidu.BaiduMap")
            }
            startActivity(baiduIntent)
            return
        } catch (e: Exception) {
            // 百度地图未安装，继续尝试其他方式
        }

        // 3. 尝试打开腾讯地图APP导航
        try {
            val tencentUri = Uri.parse(
                "qqmap://map/routeplan?type=walk&to=$destinationName&tocoord=$cabinetLatitude,$cabinetLongitude"
            )
            val tencentIntent = Intent(Intent.ACTION_VIEW, tencentUri).apply {
                setPackage("com.tencent.map")
            }
            startActivity(tencentIntent)
            return
        } catch (e: Exception) {
            // 腾讯地图未安装，继续尝试其他方式
        }

        // 4. 使用系统地图（Google Maps或Web地图）
        try {
            val geoUri = Uri.parse(
                "geo:$cabinetLatitude,$cabinetLongitude?q=$cabinetLatitude,$cabinetLongitude($destinationName)"
            )
            val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
            startActivity(geoIntent)
            return
        } catch (e: Exception) {
            // 系统地图不可用
        }

        // 5. 最后尝试使用Web地图
        try {
            val webUri = Uri.parse(
                "https://uri.amap.com/marker?position=$cabinetLongitude,$cabinetLatitude&name=$destinationName"
            )
            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
            startActivity(webIntent)
        } catch (e: Exception) {
            // 所有方式都失败
            Toast.makeText(this, "无法打开导航，请安装地图应用（高德地图/百度地图/腾讯地图）", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * 停止导航 - 对应小程序的stopNavigation
     */
    private fun stopNavigation() {
        isNavigating = false
        binding.btnStartNavigation.visibility = android.view.View.VISIBLE
        binding.btnStopNavigation.visibility = android.view.View.GONE

        // 停止定位（对应小程序的wx.stopLocationUpdate和wx.offLocationChange）
        locationClient?.stopLocation()

        Toast.makeText(this, "导航已结束", android.widget.Toast.LENGTH_SHORT).show()
    }

    /**
     * 到达目的地处理 - 对应小程序的handleArrival
     */
    private fun handleArrival() {
        // 防止重复触发
        if (!isNavigating) return
        
        // 振动提醒（对应小程序的wx.vibrateLong）
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(1000)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 弹窗提示（对应小程序的wx.showModal）
        AlertDialog.Builder(this)
            .setTitle("到达目的地")
            .setMessage("您已到达目标柜子附近，是否结束导航？")
            .setPositiveButton("结束导航") { _, _ ->
                stopNavigation()
            }
            .setNegativeButton("取消", null)
            .setCancelable(false)
            .show()
    }

    /**
     * 权限申请结果回调
     */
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
                Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * 地图生命周期管理 保持和原有MapActivity一致
     */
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
        // 页面卸载时清理（对应小程序的onUnload）
        stopNavigation()
        loadingDialog?.dismiss()
        loadingDialog = null
        binding.mapView.onDestroy()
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