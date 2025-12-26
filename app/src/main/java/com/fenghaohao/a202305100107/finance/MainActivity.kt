package com.fenghaohao.a202305100107.finance

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.SurfaceHolder
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.databinding.ActivityMainBinding
import com.fenghaohao.a202305100107.finance.ui.HomeActivity

class MainActivity : AppCompatActivity(), SurfaceHolder.Callback {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. 保留你原有按钮点击跳转逻辑（核心，确保能跳转）
        binding.btnEnter.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        // 2. 添加视频播放逻辑（不影响按钮点击）
        // 绑定VideoView的SurfaceHolder监听，确保视频加载完成后播放
        binding.vvBackground.holder.addCallback(this)
    }

    // 视频Surface创建完成后初始化播放
    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            // 设置视频路径（res/raw目录下的bg_video.mp4，需确保文件存在）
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
            // 防止视频文件缺失导致崩溃，不影响按钮点击
            e.printStackTrace()
        }
    }

    // 以下两个方法是SurfaceHolder.Callback的必实现方法，空实现即可
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    // 页面销毁时停止视频播放，释放资源
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        binding.vvBackground.stopPlayback()
    }

    // 回到页面时继续播放视频
    override fun onResume() {
        super.onResume()
        if (binding.vvBackground.isPlaying.not()) {
            binding.vvBackground.start()
        }
    }

    // 离开页面时暂停视频
    override fun onPause() {
        super.onPause()
        if (binding.vvBackground.isPlaying) {
            binding.vvBackground.pause()
        }
    }
}