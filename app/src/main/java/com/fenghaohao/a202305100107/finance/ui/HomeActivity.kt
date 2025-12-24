package com.fenghaohao.a202305100107.finance.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.ui.home.HomeFragment
import com.fenghaohao.a202305100107.finance.ui.message.MessageFragment
import com.fenghaohao.a202305100107.finance.ui.mine.MineFragment

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding

    private val fragmentList = listOf<Fragment>(
        HomeFragment(),
        MessageFragment(),
        MineFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化首页Fragment
        supportFragmentManager.beginTransaction()
            .replace(binding.flContainer.id, fragmentList[0])
            .commit()

        // 底部导航切换
        binding.bottomNav.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(0)
                R.id.nav_message -> switchFragment(1)
                R.id.nav_mine -> switchFragment(2)
                else -> false
            }
        }

        // 发布按钮跳转
        binding.fabPublish.setOnClickListener {
            startActivity(Intent(this, PublishActivity::class.java))
        }
    }

    private fun switchFragment(position: Int): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(binding.flContainer.id, fragmentList[position])
            .commit()
        return true
    }
}