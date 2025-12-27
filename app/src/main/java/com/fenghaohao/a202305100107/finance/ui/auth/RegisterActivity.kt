package com.fenghaohao.a202305100107.finance.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.model.RegisterRequest
import com.fenghaohao.a202305100107.finance.databinding.ActivityRegisterBinding
import com.fenghaohao.a202305100107.finance.ui.HomeActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val tokenManager = TokenManager.getInstance(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityRegisterBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            // 初始化 RetrofitClient（如果还未初始化）
            try {
                RetrofitClient.init(this)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            setupViews()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "初始化失败: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupViews() {
        binding.btnRegister.setOnClickListener {
            register()
        }
        
        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
    
    private fun register() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val studentId = binding.etStudentId.text.toString().trim()
        
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (password != confirmPassword) {
            Toast.makeText(this, "两次密码输入不一致", Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.btnRegister.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val request = RegisterRequest(
                    username = username,
                    password = password,
                    email = if (email.isEmpty()) null else email,
                    studentId = if (studentId.isEmpty()) null else studentId
                )
                val response = RetrofitClient.apiService.register(request)
                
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
                        
                        Toast.makeText(this@RegisterActivity, "注册成功", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@RegisterActivity, HomeActivity::class.java))
                        finish()
                        return@launch
                    }
                } else {
                    // 网络请求失败，使用模拟注册
                    handleMockRegister(username, password, email, studentId)
                }
            } catch (e: java.net.UnknownHostException) {
                e.printStackTrace()
                handleMockRegister(username, password, email, studentId)
            } catch (e: java.net.ConnectException) {
                e.printStackTrace()
                handleMockRegister(username, password, email, studentId)
            } catch (e: Exception) {
                e.printStackTrace()
                handleMockRegister(username, password, email, studentId)
            } finally {
                binding.btnRegister.isEnabled = true
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun handleMockRegister(username: String, password: String, email: String = "", studentId: String = "") {
        // 模拟注册逻辑（用于演示）
        if (username.isNotEmpty() && password.isNotEmpty()) {
            val mockToken = "mock_token_${System.currentTimeMillis()}"
            tokenManager.saveToken(mockToken)
            
            // 保存模拟用户信息
            tokenManager.saveUserInfo(
                userId = "mock_${System.currentTimeMillis()}",
                username = username,
                email = if (email.isNotEmpty()) email else "$username@example.com",
                phone = null,
                studentId = if (studentId.isNotEmpty()) studentId else if (username.contains("2023")) username else null,
                avatar = null
            )
            
            Toast.makeText(this, "注册成功（演示模式）", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "注册失败：请输入用户名和密码", Toast.LENGTH_SHORT).show()
        }
    }
}

