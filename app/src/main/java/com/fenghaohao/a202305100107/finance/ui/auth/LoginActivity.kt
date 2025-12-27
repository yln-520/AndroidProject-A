package com.fenghaohao.a202305100107.finance.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.model.LoginRequest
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
            
            // 初始化 RetrofitClient（如果还未初始化）
            try {
                RetrofitClient.init(this)
            } catch (e: Exception) {
                e.printStackTrace()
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
                val request = LoginRequest(username, password)
                val response = RetrofitClient.apiService.login(request)
                
                if (response.isSuccessful) {
                    response.body()?.let { authResponse ->
                        tokenManager.saveToken(authResponse.token)
                        authResponse.refreshToken?.let {
                            tokenManager.saveRefreshToken(it)
                        }
                        
                        // 保存用户信息
                        tokenManager.saveUserInfo(
                            userId = authResponse.user.id,
                            username = authResponse.user.username,
                            email = authResponse.user.email,
                            phone = authResponse.user.phone,
                            studentId = authResponse.user.studentId,
                            avatar = authResponse.user.avatar
                        )
                        
                        Toast.makeText(this@LoginActivity, "登录成功", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                        return@launch
                    }
                } else {
                    // 网络请求失败，使用模拟登录（用于演示）
                    handleMockLogin(username, password)
                }
            } catch (e: java.net.UnknownHostException) {
                // 服务器不可达，使用模拟登录
                e.printStackTrace()
                handleMockLogin(username, password)
            } catch (e: java.net.ConnectException) {
                // 连接失败，使用模拟登录
                e.printStackTrace()
                handleMockLogin(username, password)
            } catch (e: Exception) {
                e.printStackTrace()
                // 其他错误，也尝试模拟登录
                handleMockLogin(username, password)
            } finally {
                binding.btnLogin.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun handleMockLogin(username: String, password: String) {
        // 模拟登录逻辑（用于演示，实际应该连接真实服务器）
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

