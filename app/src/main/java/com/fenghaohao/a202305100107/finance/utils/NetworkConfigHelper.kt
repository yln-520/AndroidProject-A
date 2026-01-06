package com.fenghaohao.a202305100107.finance.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

/**
 * 网络配置帮助类
 * 用于管理服务器地址配置
 */
object NetworkConfigHelper {
    private const val PREFS_NAME = "network_config"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_LAST_IP = "last_ip"
    
    // 默认配置
    // 注意：真机使用时，请将下面的IP地址改为你电脑的实际IP地址
    // 根据你的ipconfig输出：
    // - WLAN (WiFi): 192.168.155.190 (如果手机和电脑都连同一个WiFi，使用这个)
    // - VMware VMnet1: 192.168.41.1 (这是虚拟网卡，不要用)
    // - VMware VMnet8: 192.168.133.1 (这是虚拟网卡，不要用)
    // 
    // 如果连接热点：
    // - 电脑开热点: 通常是 192.168.137.1
    // - 手机开热点: 电脑在热点中的IP，查看ipconfig中对应的适配器IP
    private const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:8081/"
    
    // 根据你的网络环境，选择合适的IP：
    // 1. 如果手机和电脑都连同一个WiFi: 使用WLAN的IP (192.168.111.190)
    // 2. 如果连接热点: 使用热点对应的IP
    private const val DEFAULT_DEVICE_URL = "http://192.168.142.190:8081/" // 根据你的ipconfig，这是WLAN的IP
    
    /**
     * 获取服务器地址
     */
    fun getBaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUrl = prefs.getString(KEY_BASE_URL, null)
        
        if (savedUrl != null) {
            Log.d("NetworkConfigHelper", "使用保存的服务器地址: $savedUrl")
            return savedUrl
        }
        
        // 检测是否为模拟器
        val isEmulator = isRunningOnEmulator()
        
        val defaultUrl = if (isEmulator) {
            DEFAULT_EMULATOR_URL
        } else {
            DEFAULT_DEVICE_URL
        }
        
        Log.d("NetworkConfigHelper", "使用默认服务器地址: $defaultUrl (模拟器: $isEmulator)")
        return defaultUrl
    }
    
    /**
     * 设置服务器地址
     */
    fun setBaseUrl(context: Context, url: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, url).apply()
        Log.d("NetworkConfigHelper", "已保存服务器地址: $url")
    }
    
    /**
     * 保存最后使用的IP地址
     */
    fun saveLastIp(context: Context, ip: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_IP, ip).apply()
    }
    
    /**
     * 获取最后使用的IP地址
     */
    fun getLastIp(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_IP, null)
    }
    
    /**
     * 检测是否运行在模拟器上
     */
    private fun isRunningOnEmulator(): Boolean {
        return android.os.Build.FINGERPRINT.startsWith("generic") ||
                android.os.Build.FINGERPRINT.startsWith("unknown") ||
                android.os.Build.MODEL.contains("google_sdk") ||
                android.os.Build.MODEL.contains("Emulator") ||
                android.os.Build.MODEL.contains("Android SDK built for") ||
                android.os.Build.BRAND.startsWith("generic") && android.os.Build.DEVICE.startsWith("generic") ||
                "google_sdk" == android.os.Build.PRODUCT
    }
    
    /**
     * 生成服务器地址（根据IP和端口）
     */
    fun buildBaseUrl(ip: String, port: Int = 8081): String {
        return "http://$ip:$port/"
    }
    
    /**
     * 验证URL格式
     */
    fun isValidUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }
}

