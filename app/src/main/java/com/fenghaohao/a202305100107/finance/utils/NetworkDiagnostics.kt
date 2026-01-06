package com.fenghaohao.a202305100107.finance.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * 网络诊断工具
 * 用于检测网络连接和服务器可达性
 */
object NetworkDiagnostics {
    private const val TAG = "NetworkDiagnostics"
    
    /**
     * 测试服务器连接
     */
    suspend fun testServerConnection(baseUrl: String, timeout: Int = 5000): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val testUrl = if (baseUrl.endsWith("/")) {
                    "${baseUrl}api/test/ping"
                } else {
                    "$baseUrl/api/test/ping"
                }
                
                val url = URL(testUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = timeout
                connection.readTimeout = timeout
                connection.requestMethod = "GET"
                
                val responseCode = connection.responseCode
                connection.disconnect()
                
                val success = responseCode in 200..299
                Log.d(TAG, "服务器连接测试: $testUrl - 响应码: $responseCode, 成功: $success")
                success
            } catch (e: Exception) {
                Log.e(TAG, "服务器连接测试失败: $baseUrl", e)
                false
            }
        }
    }
    
    /**
     * 自动检测可用的服务器地址
     */
    suspend fun autoDetectServerIp(port: Int = 8081): String? {
        val commonIPs = listOf(
            "192.168.155.190", // 根据你的ipconfig，WLAN的IP
            "192.168.155.216", // 根据你的ipconfig，WLAN的网关
            "192.168.137.1",   // Windows热点
            "192.168.43.1",   // 手机热点
            "192.168.173.1",   // 另一种热点
            "192.168.41.1",   // VMware VMnet1 (虚拟网卡，通常不用)
            "192.168.133.1",  // VMware VMnet8 (虚拟网卡，通常不用)
            "192.168.1.1",    // 路由器
            "192.168.0.1"     // 路由器
        )
        
        for (ip in commonIPs) {
            val baseUrl = "http://$ip:$port/"
            Log.d(TAG, "尝试连接: $baseUrl")
            if (testServerConnection(baseUrl, timeout = 3000)) {
                Log.d(TAG, "找到可用服务器: $baseUrl")
                return baseUrl
            }
        }
        
        Log.w(TAG, "未找到可用的服务器地址")
        return null
    }
    
    /**
     * 获取当前网络类型
     */
    fun getNetworkType(context: Context): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WiFi"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "移动数据"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "以太网"
                else -> "未知"
            }
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            when (networkInfo?.type) {
                ConnectivityManager.TYPE_WIFI -> "WiFi"
                ConnectivityManager.TYPE_MOBILE -> "移动数据"
                ConnectivityManager.TYPE_ETHERNET -> "以太网"
                else -> "未知"
            }
        }
    }
    
    /**
     * 检查网络是否可用
     */
    fun isNetworkAvailable(context: Context): Boolean {
        return NetworkUtils.isNetworkAvailable(context)
    }
    
    /**
     * 生成诊断报告
     */
    suspend fun generateDiagnosticReport(context: Context, currentBaseUrl: String): String {
        val networkType = getNetworkType(context)
        val isNetworkAvailable = isNetworkAvailable(context)
        val serverReachable = testServerConnection(currentBaseUrl, timeout = 5000)
        
        val report = StringBuilder()
        report.appendLine("=== 网络诊断报告 ===")
        report.appendLine("网络类型: $networkType")
        report.appendLine("网络可用: $isNetworkAvailable")
        report.appendLine("当前服务器地址: $currentBaseUrl")
        report.appendLine("服务器可达: $serverReachable")
        
        if (!serverReachable && isNetworkAvailable) {
            report.appendLine("\n建议：")
            report.appendLine("1. 检查服务器是否已启动")
            report.appendLine("2. 检查IP地址是否正确")
            report.appendLine("3. 检查防火墙设置")
            report.appendLine("4. 尝试自动检测服务器地址")
        }
        
        return report.toString()
    }
}

