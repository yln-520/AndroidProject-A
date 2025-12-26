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
    private lateinit var binding: ActivityHomeBinding
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化首页Fragment
        if (savedInstanceState == null) {
            // 首次创建，直接添加首页Fragment
            val homeFragment = HomeFragment()
            supportFragmentManager.beginTransaction()
                .add(binding.flContainer.id, homeFragment, "home")
                .commit()
            currentFragment = homeFragment
        } else {
            // 恢复时找到所有Fragment
            currentFragment = supportFragmentManager.findFragmentByTag("home")
                ?: supportFragmentManager.findFragmentByTag("message")
                ?: supportFragmentManager.findFragmentByTag("mine")
        }

        // 底部导航切换
        binding.bottomNav.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(0)
                R.id.nav_message -> switchFragment(1)
                R.id.nav_mine -> switchFragment(2)
                else -> false
            }
        }
    }

    private fun switchFragment(position: Int): Boolean {
        try {
            val fragmentTag = when (position) {
                0 -> "home"
                1 -> "message"
                2 -> "mine"
                else -> return false
            }

            // 先尝试从FragmentManager中获取已存在的Fragment
            var fragment = supportFragmentManager.findFragmentByTag(fragmentTag)
            
            // 如果不存在，创建新的Fragment
            if (fragment == null) {
                fragment = when (position) {
                    0 -> HomeFragment()
                    1 -> MessageFragment()
                    2 -> MineFragment()
                    else -> return false
                }
            }

            // 如果当前Fragment和要切换的Fragment相同，不执行切换
            if (currentFragment == fragment && fragment.isAdded && !fragment.isHidden) {
                return true
            }

            val transaction = supportFragmentManager.beginTransaction()
            
            // 隐藏当前Fragment（如果存在且已添加）
            if (currentFragment != null && currentFragment!!.isAdded) {
                transaction.hide(currentFragment!!)
            }
            
            // 如果Fragment已经添加，显示它；否则添加并显示
            if (fragment.isAdded) {
                transaction.show(fragment)
            } else {
                transaction.add(binding.flContainer.id, fragment, fragmentTag)
            }
            
            transaction.commitAllowingStateLoss()
            currentFragment = fragment
            
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            // 如果出错，使用简单的replace方式作为后备方案
            try {
                val fragment = when (position) {
                    0 -> HomeFragment()
                    1 -> MessageFragment()
                    2 -> MineFragment()
                    else -> return false
                }
                supportFragmentManager.beginTransaction()
                    .replace(binding.flContainer.id, fragment)
                    .commitAllowingStateLoss()
                currentFragment = fragment
                return true
            } catch (e2: Exception) {
                e2.printStackTrace()
                return false
            }
        }
    }
}