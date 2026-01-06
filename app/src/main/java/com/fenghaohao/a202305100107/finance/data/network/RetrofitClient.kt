package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.utils.TokenManager
import com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端配置
 */
object RetrofitClient {
    // TokenManager需要Context，这里先设为null，在使用时传入
    private var tokenManager: TokenManager? = null
    private var context: android.content.Context? = null
    private var retrofitInstance: Retrofit? = null
    private var apiServiceInstance: ApiService? = null
    
    // 动态获取BASE_URL
    private fun getBaseUrl(): String {
        return context?.let { NetworkConfigHelper.getBaseUrl(it) } 
            ?: "http://192.168.142.190:8081/" // 默认地址（真机使用，如果context为null则使用此地址）
    }
    
    fun init(context: android.content.Context) {
        this.context = context.applicationContext
        tokenManager = TokenManager.getInstance(context)
        // 延迟创建 Retrofit 实例
        getRetrofit()
    }
    
    /**
     * 检查是否已初始化
     */
    fun isInitialized(): Boolean {
        return context != null && tokenManager != null
    }
    
    /**
     * 设置服务器地址（用于运行时修改）
     */
    fun setBaseUrl(url: String) {
        context?.let { NetworkConfigHelper.setBaseUrl(it, url) }
        // 清除现有实例，强制重新创建
        retrofitInstance = null
        apiServiceInstance = null
        getRetrofit()
    }
    
    private fun getRetrofit(): Retrofit {
        if (retrofitInstance == null) {
            val authInterceptor = Interceptor { chain ->
                val originalRequest = chain.request()
                val token = tokenManager?.getToken()
                val userId = tokenManager?.getUserInfo()?.get("user_id")
                
                android.util.Log.d("RetrofitClient", "请求URL: ${originalRequest.url}")
                android.util.Log.d("RetrofitClient", "当前Token: ${token?.take(30)}...")
                android.util.Log.d("RetrofitClient", "当前用户ID: $userId")
                
                val newRequest = if (token != null) {
                    originalRequest.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    android.util.Log.w("RetrofitClient", "Token为空，未添加Authorization头")
                    originalRequest
                }
                
                chain.proceed(newRequest)
            }
            
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(Interceptor { chain ->
                    val request = chain.request()
                    val response = chain.proceed(request)
                    // 如果请求失败，记录错误信息
                    if (!response.isSuccessful) {
                        android.util.Log.e("RetrofitClient", "请求失败: ${request.url} - ${response.code} ${response.message}")
                    }
                    response
                })
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val baseUrl = getBaseUrl()
            android.util.Log.d("RetrofitClient", "使用服务器地址: $baseUrl")
            
            retrofitInstance = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofitInstance!!
    }
    
    val apiService: ApiService
        get() {
            if (apiServiceInstance == null) {
                apiServiceInstance = getRetrofit().create(ApiService::class.java)
            }
            return apiServiceInstance!!
        }
    
    val itemApi: ItemApi
        get() {
            return getRetrofit().create(ItemApi::class.java)
        }
}

