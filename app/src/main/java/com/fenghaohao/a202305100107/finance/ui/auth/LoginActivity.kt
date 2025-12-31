package com.fenghaohao.a202305100107.finance.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.model.ApiLoginRequest
import com.fenghaohao.a202305100107.finance.databinding.ActivityLoginBinding
import com.fenghaohao.a202305100107.finance.ui.HomeActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val tokenManager = TokenManager.getInstance(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            // 初始化 RetrofitClient（确保在使用前初始化）
            try {
                if (!RetrofitClient.isInitialized()) {
                    RetrofitClient.init(this)
                    android.util.Log.d("LoginActivity", "RetrofitClient 已初始化")
                } else {
                    android.util.Log.d("LoginActivity", "RetrofitClient 已初始化，跳过")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                android.util.Log.e("LoginActivity", "RetrofitClient 初始化失败: ${e.message}")
            }
            
            // 如果已登录，直接跳转
            if (tokenManager.isLoggedIn()) {
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
                return
            }
            
            setupViews()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "初始化失败: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupViews() {
        binding.btnLogin.setOnClickListener {
            login()
        }
        
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    
    private fun login() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.btnLogin.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE
        
        lifecycleScope.launch {
            try {
                // 尝试网络登录
                val request = ApiLoginRequest(username, password)
                val response = RetrofitClient.apiService.login(request)
                
                if (response.isSuccessful) {
                    response.body()?.let { authResponse ->
                        android.util.Log.d("LoginActivity", "=== 登录成功 ===")
                        android.util.Log.d("LoginActivity", "Token: ${authResponse.token.take(30)}...")
                        android.util.Log.d("LoginActivity", "用户ID: ${authResponse.user.id}")
                        android.util.Log.d("LoginActivity", "用户名: ${authResponse.user.username}")
                        
                        tokenManager.saveToken(authResponse.token)
                        authResponse.refreshToken?.let { tokenManager.saveRefreshToken(it) }

                        // 保存用户信息
                        val user = authResponse.user
                        tokenManager.saveUserInfo(
                            userId = user.id,
                            username = user.username,
                            email = user.email,
                            phone = user.phone,
                            studentId = user.studentId,
                            avatar = user.avatar
                        )
                        
                        // 验证保存的用户信息
                        val savedUserId = tokenManager.getUserInfo()["user_id"]
                        val savedToken = tokenManager.getToken()
                        android.util.Log.d("LoginActivity", "保存后的用户ID: $savedUserId")
                        android.util.Log.d("LoginActivity", "保存后的Token: ${savedToken?.take(30)}...")
                        
                        Toast.makeText(this@LoginActivity, "登录成功", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                        return@launch
                    }
                } else {
                    // 服务器返回错误，根据状态码处理
                    when (response.code()) {
                        401 -> {
                            // 未授权：用户名或密码错误
                            Toast.makeText(this@LoginActivity, "登录失败：用户名或密码错误", Toast.LENGTH_SHORT).show()
                        }
                        403 -> {
                            // 禁止访问
                            Toast.makeText(this@LoginActivity, "登录失败：账户已被禁用", Toast.LENGTH_SHORT).show()
                        }
                        404 -> {
                            // 用户不存在
                            Toast.makeText(this@LoginActivity, "登录失败：用户不存在", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            // 其他服务器错误
                            val errorMsg = try {
                                response.errorBody()?.string() ?: "未知错误"
                            } catch (e: Exception) {
                                "服务器错误: ${response.code()}"
                            }
                            Toast.makeText(this@LoginActivity, "登录失败: $errorMsg", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: java.net.UnknownHostException) {
                // 服务器不可达：真正的网络连接失败
                e.printStackTrace()
                Toast.makeText(this@LoginActivity, "无法连接到服务器，请检查网络连接", Toast.LENGTH_LONG).show()
                // 仅在开发模式下允许模拟登录（可选）
                // handleMockLogin(username, password)
            } catch (e: java.net.ConnectException) {
                // 连接被拒绝：服务器未启动或地址错误
                e.printStackTrace()
                Toast.makeText(this@LoginActivity, "无法连接到服务器，请检查服务器是否已启动", Toast.LENGTH_LONG).show()
                // 仅在开发模式下允许模拟登录（可选）
                // handleMockLogin(username, password)
            } catch (e: java.net.SocketTimeoutException) {
                // 连接超时
                e.printStackTrace()
                Toast.makeText(this@LoginActivity, "连接超时，请稍后重试", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                // 其他错误
                e.printStackTrace()
                Toast.makeText(this@LoginActivity, "登录失败: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnLogin.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    /**
     * 模拟登录（仅用于开发/测试环境）
     * 注意：生产环境应该移除此方法，确保所有登录都通过服务器验证
     */
    private fun handleMockLogin(username: String, password: String) {
        // 仅在开发模式下使用，可以添加条件判断
        // if (!BuildConfig.DEBUG) {
        //     Toast.makeText(this, "演示模式已禁用", Toast.LENGTH_SHORT).show()
        //     return
        // }
        
        // 模拟登录逻辑（用于演示，实际应该连接真实服务器）
        // 注意：这里没有任何密码验证，仅用于开发测试
        if (username.isNotEmpty() && password.isNotEmpty()) {
            // 生成模拟token
            val mockToken = "mock_token_${System.currentTimeMillis()}"
            tokenManager.saveToken(mockToken)
            
            // 保存模拟用户信息
            tokenManager.saveUserInfo(
                userId = "mock_${System.currentTimeMillis()}",
                username = username,
                email = "$username@example.com",
                phone = null,
                studentId = if (username.contains("2023")) username else "202305100107",
                avatar = null
            )
            
            Toast.makeText(this, "登录成功（演示模式）", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "登录失败：请输入用户名和密码", Toast.LENGTH_SHORT).show()
        }
    }
}

