package com.fenghaohao.a202305100107.finance.ui

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.databinding.ActivityPublishBinding
import com.fenghaohao.a202305100107.finance.model.Item

class PublishActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPublishBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityPublishBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupToolbar()
            setupTypeSelection()
            setupPublishButton()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "初始化失败: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupToolbar() {
        try {
            setSupportActionBar(binding.toolbar)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            binding.toolbar.setNavigationOnClickListener {
                finish()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupTypeSelection() {
        try {
            // 默认选择商品
            binding.rgType.check(binding.rbProduct.id)
            
            binding.rgType.setOnCheckedChangeListener { _, checkedId ->
                // 根据类型显示/隐藏价格输入框
                if (checkedId == binding.rbProduct.id) {
                    binding.llPrice.visibility = View.VISIBLE
                } else {
                    binding.llPrice.visibility = View.GONE
                    binding.etPrice.setText("")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupPublishButton() {
        binding.btnPublish.setOnClickListener {
            if (validateInput()) {
                publishItem()
            }
        }
    }

    private fun validateInput(): Boolean {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val contact = binding.etContact.text.toString().trim()
        
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show()
            binding.etTitle.requestFocus()
            return false
        }
        
        if (description.isEmpty()) {
            Toast.makeText(this, "请输入描述", Toast.LENGTH_SHORT).show()
            binding.etDescription.requestFocus()
            return false
        }
        
        if (contact.isEmpty()) {
            Toast.makeText(this, "请输入联系方式", Toast.LENGTH_SHORT).show()
            binding.etContact.requestFocus()
            return false
        }
        
        // 如果是商品，验证价格
        if (binding.rbProduct.isChecked) {
            val priceText = binding.etPrice.text.toString().trim()
            if (priceText.isEmpty()) {
                Toast.makeText(this, "请输入价格", Toast.LENGTH_SHORT).show()
                binding.etPrice.requestFocus()
                return false
            }
            try {
                val price = priceText.toDouble()
                if (price < 0) {
                    Toast.makeText(this, "价格不能为负数", Toast.LENGTH_SHORT).show()
                    binding.etPrice.requestFocus()
                    return false
                }
            } catch (e: NumberFormatException) {
                Toast.makeText(this, "请输入有效的价格", Toast.LENGTH_SHORT).show()
                binding.etPrice.requestFocus()
                return false
            }
        }
        
        return true
    }

    private fun publishItem() {
        val type = if (binding.rbProduct.isChecked) {
            Item.ItemType.PRODUCT
        } else {
            Item.ItemType.LOST_FOUND
        }
        
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val contact = binding.etContact.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        
        val price = if (type == Item.ItemType.PRODUCT) {
            try {
                binding.etPrice.text.toString().trim().toDouble()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
        
        // TODO: 这里应该将数据保存到数据库或发送到服务器
        // 目前只是模拟发布成功
        val item = Item(
            id = System.currentTimeMillis().toString(),
            title = title,
            description = description,
            price = price,
            type = type,
            publisher = "当前用户", // TODO: 从登录信息获取
            publishTime = System.currentTimeMillis(),
            contact = contact,
            location = if (location.isEmpty()) null else location
        )
        
        Toast.makeText(this, "发布成功！", Toast.LENGTH_SHORT).show()
        
        // 延迟关闭，让用户看到成功提示
        binding.root.postDelayed({
            finish()
        }, 1000)
    }
}