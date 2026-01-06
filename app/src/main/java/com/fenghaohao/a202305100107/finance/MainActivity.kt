package com.fenghaohao.a202305100107.finance

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.SurfaceHolder
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.databinding.ActivityMainBinding
import com.fenghaohao.a202305100107.finance.ui.HomeActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager

/**
 * 启动页（Splash Activity）
 * 
 * 功能：
// * 1. 显示应用LOGO和品牌信息
 * 2. 展示学号和姓名（从TokenManager获取用户信息）
 * 3. 播放背景视频（可选）
 * 4. 自动跳转到首页或登录页
 * 
 * @author 冯浩浩
 * @date 2025
 */
class MainActivity : AppCompatActivity(), SurfaceHolder.Callback {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenManager: TokenManager
    private val handler = Handler(Looper.getMainLooper())
    
    // 启动页显示时长（毫秒）
    private val SPLASH_DISPLAY_DURATION = 2000L
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 初始化TokenManager
        tokenManager = TokenManager.getInstance(this)
        
        // 加载并显示用户信息（学号和姓名）
        loadAndDisplayUserInfo()
        
        // 设置进入按钮点击事件
        binding.btnEnter.setOnClickListener {
            navigateToNextScreen()
        }
        
        // 绑定视频播放逻辑（可选，如果视频文件存在则播放）
        try {
            binding.vvBackground.holder.addCallback(this)
        } catch (e: Exception) {
            // 如果VideoView不存在或出错，不影响其他功能
            android.util.Log.w("MainActivity", "VideoView初始化失败: ${e.message}")
        }
        
        // 自动跳转：延迟后自动进入首页
        handler.postDelayed({
            navigateToNextScreen()
        }, SPLASH_DISPLAY_DURATION)
    }
    
    /**
     * 加载并显示用户信息（学号和姓名）
     * 如果用户已登录，显示真实信息；否则显示默认信息
     */
    private fun loadAndDisplayUserInfo() {
        try {
            if (tokenManager.isLoggedIn()) {
                // 用户已登录，显示真实信息
                val userInfo = tokenManager.getUserInfo()
                val studentId = userInfo["student_id"] ?: "202305100107"
                val username = userInfo["username"] ?: "冯浩浩"
                
                // 格式化显示：学号 + 姓名
                val displayText = "${getString(R.string.app_name)}\n\n学号：$studentId\n姓名：$username"
                binding.tvStudentInfo.text = displayText
            } else {
                // 用户未登录，显示默认信息
                val defaultText = "${getString(R.string.app_name)}\n\n学号：202305100107\n姓名：冯浩浩"
                binding.tvStudentInfo.text = defaultText
            }
        } catch (e: Exception) {
            // 异常处理：显示默认信息
            android.util.Log.e("MainActivity", "加载用户信息失败: ${e.message}")
            binding.tvStudentInfo.text = getString(R.string.splash_student_info)
        }
    }
    
    /**
     * 导航到下一个屏幕
     * 根据登录状态决定跳转到首页还是登录页
     */
    private fun navigateToNextScreen() {
        val intent = if (tokenManager.isLoggedIn()) {
            // 已登录，直接进入首页
            Intent(this, HomeActivity::class.java)
        } else {
            // 未登录，进入登录页（如果需要的话，可以改为LoginActivity）
            Intent(this, HomeActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
    
    /**
     * 视频Surface创建完成后初始化播放
     * 实现SurfaceHolder.Callback接口
     */
    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            // 设置视频路径（res/raw目录下的bg.mp4）
            val videoUri = Uri.parse("android.resource://${packageName}/${R.raw.bg}")
            binding.vvBackground.setVideoURI(videoUri)
            
            // 视频准备好后循环播放
            binding.vvBackground.setOnPreparedListener { mediaPlayer ->
                mediaPlayer.isLooping = true // 循环播放
                mediaPlayer.start() // 开始播放
            }
            
            // 视频播放完成后重新播放（兜底）
            binding.vvBackground.setOnCompletionListener { it.start() }
        } catch (e: Exception) {
            // 防止视频文件缺失导致崩溃
            android.util.Log.w("MainActivity", "视频播放失败: ${e.message}")
        }
    }
    
    /**
     * Surface尺寸改变时的回调
     * 实现SurfaceHolder.Callback接口
     */
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        // 无需特殊处理
    }
    
    /**
     * Surface销毁时的回调
     * 实现SurfaceHolder.Callback接口
     * 页面销毁时停止视频播放，释放资源
     */
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        try {
            binding.vvBackground.stopPlayback()
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "停止视频播放失败: ${e.message}")
        }
    }
    
    /**
     * Activity恢复时继续播放视频
     */
    override fun onResume() {
        super.onResume()
        try {
            if (::binding.isInitialized && binding.vvBackground.isPlaying.not()) {
                binding.vvBackground.start()
            }
        } catch (e: Exception) {
            // 忽略异常
        }
    }
    
    /**
     * Activity暂停时暂停视频播放
     */
    override fun onPause() {
        super.onPause()
        try {
            if (::binding.isInitialized && binding.vvBackground.isPlaying) {
                binding.vvBackground.pause()
            }
        } catch (e: Exception) {
            // 忽略异常
        }
    }
    
    /**
     * Activity销毁时清理资源
     */
    override fun onDestroy() {
        super.onDestroy()
        // 移除所有待处理的Handler消息
        handler.removeCallbacksAndMessages(null)
    }
}