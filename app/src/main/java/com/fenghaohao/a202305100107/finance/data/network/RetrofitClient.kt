package com.fenghaohao.a202305100107.finance.data.network

import com.fenghaohao.a202305100107.finance.utils.TokenManager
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
    // 服务器地址配置
    // 真机测试：使用本机IP地址（确保手机和电脑在同一WiFi网络）
    // 注意：如果Spring Boot使用8081端口，请修改为8081
    private const val BASE_URL = "http://192.168.41.1:8081/"
    
    // 如果需要使用模拟器测试，请改为：
    // private const val BASE_URL = "http://10.0.2.2:8081/" // 模拟器访问本机地址
    
    // TokenManager需要Context，这里先设为null，在使用时传入
    private var tokenManager: TokenManager? = null
    private var retrofitInstance: Retrofit? = null
    private var apiServiceInstance: ApiService? = null
    
    fun init(context: android.content.Context) {
        tokenManager = TokenManager.getInstance(context)
        // 延迟创建 Retrofit 实例
        getRetrofit()
    }
    
    private fun getRetrofit(): Retrofit {
        if (retrofitInstance == null) {
            val authInterceptor = Interceptor { chain ->
                val originalRequest = chain.request()
                val token = tokenManager?.getToken()
                
                val newRequest = if (token != null) {
                    originalRequest.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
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
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            retrofitInstance = Retrofit.Builder()
                .baseUrl(BASE_URL)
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
}

