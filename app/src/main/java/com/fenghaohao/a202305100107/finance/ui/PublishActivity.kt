package com.fenghaohao.a202305100107.finance.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.adapter.ImagePickerAdapter
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.model.ApiCreateItemRequest
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.databinding.ActivityPublishBinding
import com.fenghaohao.a202305100107.finance.model.Item
import com.fenghaohao.a202305100107.finance.utils.ImageCompressor
import com.fenghaohao.a202305100107.finance.utils.TokenManager
// 图片选择器和权限管理库的导入
// 如果库未正确同步，可以使用 Android 原生 API
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class PublishActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPublishBinding
    private lateinit var imageAdapter: ImagePickerAdapter
    private val selectedImageUris = mutableListOf<Uri>()
    private val compressedImageFiles = mutableListOf<File>()
    private val categories = listOf("电子产品", "书籍资料", "生活用品", "运动器材", "服装配饰", "其他")
    private val database = AppDatabase.getDatabase(this)
    private val tokenManager = TokenManager.getInstance(this)
    
    // 图片选择器
    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                selectedImageUris.add(uri)
                imageAdapter.addImage(uri)
                // 压缩图片
                lifecycleScope.launch {
                    compressImage(uri)
                }
            }
        }
    }
    
    // 权限请求
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, "需要存储和相机权限才能选择图片", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityPublishBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupToolbar()
            setupTypeSelection()
            setupCategorySpinner()
            setupImagePicker()
            setupPublishButton()
            
            // 初始化RetrofitClient
            RetrofitClient.init(this)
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

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupImagePicker() {
        imageAdapter = ImagePickerAdapter(
            maxImages = 9,
            onImageClick = { position ->
                if (position == imageAdapter.itemCount - 1 && selectedImageUris.size < 9) {
                    // 点击添加图片按钮
                    requestImagePicker()
                }
            },
            onRemoveClick = { position ->
                if (position < selectedImageUris.size) {
                    selectedImageUris.removeAt(position)
                    if (position < compressedImageFiles.size) {
                        compressedImageFiles.removeAt(position)
                    }
                }
            }
        )
        
        binding.rvImages.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvImages.adapter = imageAdapter
    }

    private fun requestImagePicker() {
        // Android 13+使用READ_MEDIA_IMAGES，旧版本使用READ_EXTERNAL_STORAGE
        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.CAMERA)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA)
        }
        
        // 检查权限
        val allPermissionsGranted = permissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
        
        if (allPermissionsGranted) {
            openImagePicker()
        } else {
            // 请求权限
            requestPermissionLauncher.launch(permissions)
        }
    }
    
    private fun openImagePicker() {
        // 使用 Android 原生的图片选择器
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        imagePickerLauncher.launch(intent)
    }

    private suspend fun compressImage(uri: Uri) {
        withContext(Dispatchers.IO) {
            try {
                val compressedFile = ImageCompressor.compressImage(this@PublishActivity, uri)
                compressedFile?.let {
                    compressedImageFiles.add(it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PublishActivity, "图片压缩失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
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
        val category = binding.spinnerCategory.selectedItem.toString()
        
        val price = if (type == Item.ItemType.PRODUCT) {
            try {
                binding.etPrice.text.toString().trim().toDouble()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
        
        // 显示加载提示
        binding.btnPublish.isEnabled = false
        binding.btnPublish.text = "发布中..."
        
        lifecycleScope.launch {
            try {
                val userInfo = tokenManager.getUserInfo()
                val userId = userInfo["user_id"] ?: "unknown"
                val username = userInfo["username"] ?: "用户"
                val token = tokenManager.getToken()
                
                android.util.Log.d("PublishActivity", "发布商品: userId=$userId, username=$username, token=${token?.take(20)}...")
                
                // 1. 先创建商品（不包含图片）
                val createRequest = ApiCreateItemRequest(
                    title = title,
                    description = description,
                    price = price,
                    type = if (type == Item.ItemType.PRODUCT) "PRODUCT" else "LOST_FOUND",
                    category = category,
                    contact = contact,
                    location = if (location.isEmpty()) null else location,
                    latitude = null, // TODO: 可以添加位置选择功能
                    longitude = null
                )
                
                var itemId: String? = null
                try {
                    android.util.Log.d("PublishActivity", "发送创建商品请求到服务器...")
                    val createResponse = RetrofitClient.apiService.createItem(createRequest)
                    if (createResponse.isSuccessful) {
                        itemId = createResponse.body()?.id
                        val createdItem = createResponse.body()
                        android.util.Log.d("PublishActivity", "商品创建成功: itemId=$itemId, publisher.id=${createdItem?.publisher?.id}, publisher.username=${createdItem?.publisher?.username}")
                    } else {
                        android.util.Log.e("PublishActivity", "商品创建失败: code=${createResponse.code()}, message=${createResponse.message()}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PublishActivity", "创建商品异常: ${e.message}", e)
                    e.printStackTrace()
                    // 网络失败，使用本地ID
                }
                
                // 如果网络创建失败，使用本地ID
                if (itemId == null) {
                    itemId = System.currentTimeMillis().toString()
                }
                
                // 2. 上传图片（如果有）
                val imageUrls = mutableListOf<String>()
                if (compressedImageFiles.isNotEmpty() && itemId != null) {
                    try {
                        val imageParts = compressedImageFiles.map { file ->
                            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                            MultipartBody.Part.createFormData("images", file.name, requestFile)
                        }
                        
                        val uploadResponse = RetrofitClient.apiService.uploadItemImages(itemId, imageParts)
                        if (uploadResponse.isSuccessful) {
                            imageUrls.addAll(uploadResponse.body()?.images ?: emptyList())
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // 图片上传失败不影响主流程
                    }
                }
                
                // 3. 保存到本地数据库
                val itemEntity = com.fenghaohao.a202305100107.finance.data.local.entity.ItemEntity(
                    id = itemId,
                    title = title,
                    description = description,
                    price = price,
                    type = if (type == Item.ItemType.PRODUCT) "PRODUCT" else "LOST_FOUND",
                    category = category,
                    images = imageUrls,
                    publisherId = userId,
                    publisherName = username,
                    publishTime = System.currentTimeMillis(),
                    updateTime = System.currentTimeMillis(),
                    contact = contact,
                    location = if (location.isEmpty()) null else location,
                    latitude = null,
                    longitude = null,
                    status = "ACTIVE",
                    viewCount = 0,
                    favoriteCount = 0,
                    synced = itemId != null
                )
                
                withContext(Dispatchers.IO) {
                    database.itemDao().insertItem(itemEntity)
                }
                
                // 4. 清理临时文件
                compressedImageFiles.forEach { it.delete() }
                
                Toast.makeText(this@PublishActivity, "发布成功！", Toast.LENGTH_SHORT).show()
                
                // 延迟关闭，让用户看到成功提示
                binding.root.postDelayed({
                    finish()
                }, 1000)
                
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@PublishActivity, "发布失败: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnPublish.isEnabled = true
                binding.btnPublish.text = "发布"
            }
        }
    }

    // ImagePicker使用回调方式处理结果，不需要重写onActivityResult
    // 但如果需要兼容性，可以保留此方法
}