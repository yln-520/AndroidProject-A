package com.fenghaohao.a202305100107.finance.ui
import com.fenghaohao.a202305100107.finance.R

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.databinding.ActivityPublishBinding

class PublishActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPublishBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 初始化Binding（对应activity_publish.xml）
        binding = ActivityPublishBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 给TextView设置文本（修正getstring的写法）
        binding.tvPublishTitle.text = getString(R.string.publish_title)
    }
}