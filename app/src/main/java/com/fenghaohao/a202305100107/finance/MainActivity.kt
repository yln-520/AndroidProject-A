package com.fenghaohao.a202305100107.finance
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.databinding.ActivityMainBinding

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 使用string资源展示学号+姓名
        binding.tvStudentInfo.text = getString(R.string.splash_student_info)

        // 手动点击跳转首页（string资源）
        binding.btnEnter.text = getString(R.string.splash_btn_enter)
        binding.btnEnter.setOnClickListener {
            jumpToHome()
        }

        // 2秒后自动跳转
        Handler(Looper.getMainLooper()).postDelayed({
            jumpToHome()
        }, 2000)
    }

    // 跳转到首页（HomeActivity）
    private fun jumpToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish() // 关闭启动页，防止返回
    }
}