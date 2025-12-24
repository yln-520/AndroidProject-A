package com.fenghaohao.a202305100107.finance.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.databinding.ActivityHomeBinding
import com.fenghaohao.a202305100107.finance.ui.home.HomeFragment
import com.fenghaohao.a202305100107.finance.ui.message.MessageFragment
import com.fenghaohao.a202305100107.finance.ui.mine.MineFragment

class HomeActivity : AppCompatActivity() {
    // 确保Binding类名是ActivityHomeBinding（对应activity_home.xml）
    private lateinit var binding: ActivityHomeBinding
    private val fragmentList = listOf<Fragment>(
        HomeFragment(),
        MessageFragment(),
        MineFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 初始化Binding
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化首页Fragment
        supportFragmentManager.beginTransaction()
            .replace(binding.flContainer.id, fragmentList[0]) // 匹配布局中flContainer的ID
            .commit()

        // 底部导航切换
        binding.bottomNav.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(0) // 匹配bottom_nav_menu.xml中的item ID
                R.id.nav_message -> switchFragment(1)
                R.id.nav_mine -> switchFragment(2)
                else -> false
            }
        }
    }

    private fun switchFragment(position: Int): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(binding.flContainer.id, fragmentList[position])
            .commit()
        return true
    }
}