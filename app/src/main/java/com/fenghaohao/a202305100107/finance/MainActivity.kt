package com.fenghaohao.a202305100107.finance

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.databinding.ActivityMainBinding
import com.fenghaohao.a202305100107.finance.ui.HomeActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 只保留核心跳转逻辑（先确保页面能打开）
        binding.btnEnter.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

}
