package com.fenghaohao.a202305100107.finance.ui.chat

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.MessageEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.data.model.ApiSendMessageRequest as SendMessageRequest
import com.fenghaohao.a202305100107.finance.data.model.Message
import com.fenghaohao.a202305100107.finance.data.model.MessageStatus
import com.fenghaohao.a202305100107.finance.data.model.MessageType
import com.fenghaohao.a202305100107.finance.databinding.ActivityChatBinding
import com.fenghaohao.a202305100107.finance.utils.NetworkUtils
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.fenghaohao.a202305100107.finance.utils.TokenManager

class ChatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChatBinding
    private val database = AppDatabase.getDatabase(this)
    private val messageDao = database.messageDao()
    private var receiverId: String? = null
    private lateinit var adapter: ChatAdapter
    private var currentUserId: String = "current_user"
    private val handler = Handler(Looper.getMainLooper())
    private var refreshRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val receivedReceiverId = intent.getStringExtra("receiver_id")
        receiverId = receivedReceiverId
        currentUserId = TokenManager.getInstance(this).getUserInfo()["user_id"] ?: "current_user"
        
        // 验证 receiverId（使用局部变量进行验证）
        val validReceiverId = receivedReceiverId
        if (validReceiverId.isNullOrBlank() || validReceiverId == "unknown" || validReceiverId == "user_unknown") {
            android.util.Log.e("ChatActivity", "无效的receiverId: $validReceiverId")
            Toast.makeText(this, "无法获取接收者信息", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // 检查是否是自己联系自己（允许，用于测试或记录）
        val normalizedCurrentUserId = currentUserId.removePrefix("mock_").removePrefix("user_")
        val normalizedReceiverId = validReceiverId.removePrefix("mock_").removePrefix("user_")
        val isSelfChat = currentUserId == validReceiverId || 
                        normalizedCurrentUserId == normalizedReceiverId ||
                        validReceiverId == "user_$normalizedCurrentUserId" ||
                        validReceiverId == "mock_$normalizedCurrentUserId"
        
        if (isSelfChat) {
            android.util.Log.d("ChatActivity", "检测到自己联系自己，允许继续")
            // 可以显示提示，但不阻止
            // Toast.makeText(this, "这是您自己的商品", Toast.LENGTH_SHORT).show()
        }
        
        android.util.Log.d("ChatActivity", "初始化聊天: receiverId=$validReceiverId, currentUserId=$currentUserId, isSelfChat=$isSelfChat")

        setupToolbar()
        setupRecyclerView()
        setupSendButton()
        loadMessages()
        startAutoRefresh()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopAutoRefresh()
    }
    
    override fun onResume() {
        super.onResume()
        loadMessages() // 每次恢复时刷新消息
    }
    
    private var serverMessageApiAvailable = true // 标记服务器消息接口是否可用
    
    private fun startAutoRefresh() {
        // 每3秒刷新一次消息（仅在网络可用且服务器接口可用时）
        refreshRunnable = object : Runnable {
            override fun run() {
                // 只在网络可用且服务器接口可用时才尝试从服务器加载
                if (NetworkUtils.isNetworkAvailable(this@ChatActivity) && serverMessageApiAvailable) {
                    loadMessagesFromServer()
                }
                handler.postDelayed(this, 3000) // 3秒后再次执行
            }
        }
        handler.postDelayed(refreshRunnable!!, 3000)
    }
    
    private fun stopAutoRefresh() {
        refreshRunnable?.let {
            handler.removeCallbacks(it)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        // 设置接收者名称
        val receiverName = intent.getStringExtra("receiver_name") ?: "用户"
        supportActionBar?.title = receiverName
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(currentUserId)
        binding.recyclerViewMessages.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMessages.adapter = adapter
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun loadMessages() {
        receiverId ?: return
        loadMessagesFromLocal()
        // 只在网络可用时才从服务器加载
        if (NetworkUtils.isNetworkAvailable(this)) {
            loadMessagesFromServer()
        }
    }
    
    private fun loadMessagesFromLocal() {
        receiverId ?: return

        lifecycleScope.launch {
            try {
                val otherId = receiverId ?: return@launch
                val messageEntities = withContext(Dispatchers.IO) {
                    messageDao.getChatMessages(currentUserId, otherId, limit = 200, offset = 0)
                }
                // 转换为Message模型
                val messages = messageEntities.map { entity ->
                    Message(
                        id = entity.id,
                        senderId = entity.senderId,
                        receiverId = entity.receiverId,
                        content = entity.content,
                        type = MessageType.valueOf(entity.type),
                        status = MessageStatus.valueOf(entity.status),
                        timestamp = entity.timestamp,
                        isRead = entity.isRead
                    )
                }
                adapter.submitList(messages)
                if (messages.isNotEmpty()) {
                    binding.recyclerViewMessages.scrollToPosition(adapter.itemCount - 1)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun loadMessagesFromServer() {
        receiverId ?: return
        
        // 检查网络状态
        if (!NetworkUtils.isNetworkAvailable(this)) {
            return // 无网络时不尝试连接
        }
        
        lifecycleScope.launch {
            try {
                val otherId = receiverId ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitClient.apiService.getChatMessages(otherId, page = 1, limit = 100)
                    } catch (e: java.net.UnknownHostException) {
                        android.util.Log.e("ChatActivity", "无法连接到服务器: ${e.message}")
                        null
                    } catch (e: java.net.ConnectException) {
                        android.util.Log.e("ChatActivity", "连接被拒绝: ${e.message}")
                        null
                    } catch (e: Exception) {
                        android.util.Log.e("ChatActivity", "获取消息异常: ${e.message}")
                        null
                    }
                }
                
                if (response != null && response.isSuccessful) {
                    val chatMessagesResponse = response.body()
                    val serverMessages = chatMessagesResponse?.messages ?: emptyList()
                    
                    // 将服务器消息保存到本地数据库
                    withContext(Dispatchers.IO) {
                        serverMessages.forEach { msgResponse ->
                            // 检查消息是否已存在
                            val existingMessages = messageDao.getChatMessages(
                                currentUserId, 
                                otherId, 
                                limit = 200, 
                                offset = 0
                            )
                            if (existingMessages.none { it.id == msgResponse.id }) {
                                val entity = MessageEntity(
                                    id = msgResponse.id,
                                    senderId = msgResponse.sender.id,
                                    senderName = msgResponse.sender.username,
                                    receiverId = msgResponse.receiver.id,
                                    receiverName = msgResponse.receiver.username,
                                    content = msgResponse.content,
                                    type = "TEXT",
                                    status = if (msgResponse.isRead) "READ" else "SENT",
                                    timestamp = msgResponse.time,
                                    isRead = msgResponse.isRead,
                                    synced = true
                                )
                                messageDao.insertMessage(entity)
                            }
                        }
                    }
                    
                    // 重新加载本地消息
                    loadMessagesFromLocal()
                } else if (response != null && response.code() == 404) {
                    // 404表示接口不存在，切换到本地模式
                    serverMessageApiAvailable = false
                    android.util.Log.d("ChatActivity", "消息接口不存在（404），切换到本地聊天模式")
                    // 停止自动刷新，因为服务器不支持
                    stopAutoRefresh()
                }
            } catch (e: Exception) {
                // 网络错误不影响本地消息显示，静默处理
                android.util.Log.d("ChatActivity", "获取消息失败: ${e.message}")
            }
        }
    }

    private fun sendMessage() {
        val content = binding.etMessage.text.toString().trim()
        if (content.isEmpty() || receiverId == null) return
        val otherId = receiverId ?: return

        lifecycleScope.launch {
            try {
                val messageId = System.currentTimeMillis().toString()
                val timestamp = System.currentTimeMillis()
                val itemId = intent.getStringExtra("item_id") // 获取关联的商品ID
                val receiverName = intent.getStringExtra("receiver_name") ?: "用户"
                val senderName = TokenManager.getInstance(this@ChatActivity).getUserInfo()["username"] ?: "我"
                
                // 创建MessageEntity，确保包含完整的用户信息
                val entity = MessageEntity(
                    id = messageId,
                    senderId = currentUserId,
                    senderName = senderName,
                    receiverId = otherId,
                    receiverName = receiverName,
                    content = content,
                    type = "TEXT",
                    status = "SENDING", // 先标记为发送中
                    timestamp = timestamp,
                    isRead = false,
                    itemId = itemId, // 保存关联的商品ID
                    synced = false
                )
                
                android.util.Log.d("ChatActivity", "发送消息: senderId=$currentUserId, senderName=$senderName, receiverId=$otherId, receiverName=$receiverName, itemId=$itemId")

                // 先保存到本地，立即显示
                withContext(Dispatchers.IO) { messageDao.insertMessage(entity) }
                binding.etMessage.setText("")
                loadMessagesFromLocal() // 立即刷新显示

                // 尝试同步到服务器（仅在网络可用时）
                if (NetworkUtils.isNetworkAvailable(this@ChatActivity)) {
                    try {
                        val request = SendMessageRequest(otherId, content)
                        val response = withContext(Dispatchers.IO) {
                            try {
                                RetrofitClient.apiService.sendMessage(request)
                            } catch (e: java.net.UnknownHostException) {
                                android.util.Log.e("ChatActivity", "无法连接到服务器: ${e.message}")
                                null
                            } catch (e: java.net.ConnectException) {
                                android.util.Log.e("ChatActivity", "连接被拒绝: ${e.message}")
                                null
                            } catch (e: Exception) {
                                android.util.Log.e("ChatActivity", "发送消息异常: ${e.message}")
                                null
                            }
                        }
                        
                        if (response != null && response.isSuccessful) {
                            // 更新消息状态为已发送
                            val updatedEntity = entity.copy(
                                status = "SENT",
                                synced = true,
                                id = response.body()?.id ?: messageId // 使用服务器返回的ID
                            )
                            withContext(Dispatchers.IO) {
                                messageDao.updateMessage(updatedEntity)
                            }
                        } else {
                            // 发送失败，但如果是404（接口不存在），标记为已发送（本地模式）
                            if (response != null && response.code() == 404) {
                                // 服务器没有消息接口，切换到本地模式
                                serverMessageApiAvailable = false
                                val updatedEntity = entity.copy(
                                    status = "SENT",
                                    synced = false // 标记为未同步，因为服务器不支持
                                )
                                withContext(Dispatchers.IO) {
                                    messageDao.updateMessage(updatedEntity)
                                }
                                android.util.Log.d("ChatActivity", "消息接口不存在（404），切换到本地聊天模式")
                                // 停止自动刷新
                                stopAutoRefresh()
                            } else {
                                // 其他错误，标记为失败状态
                                val failedEntity = entity.copy(status = "FAILED")
                                withContext(Dispatchers.IO) {
                                    messageDao.updateMessage(failedEntity)
                                }
                                if (response == null) {
                                    // 静默处理，不显示错误提示
                                    android.util.Log.d("ChatActivity", "无法连接到服务器，消息已保存到本地")
                                } else {
                                    android.util.Log.e("ChatActivity", "发送失败: ${response.code()} ${response.message()}")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // 网络错误，标记为已发送（本地模式）
                        android.util.Log.d("ChatActivity", "发送消息异常: ${e.message}，使用本地模式")
                        val updatedEntity = entity.copy(
                            status = "SENT",
                            synced = false // 本地模式，未同步到服务器
                        )
                        withContext(Dispatchers.IO) {
                            messageDao.updateMessage(updatedEntity)
                        }
                    }
                } else {
                    // 无网络时，标记为已发送（本地模式）
                    val updatedEntity = entity.copy(
                        status = "SENT",
                        synced = false
                    )
                    withContext(Dispatchers.IO) {
                        messageDao.updateMessage(updatedEntity)
                    }
                }
                
                loadMessagesFromLocal() // 刷新显示
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChatActivity, "发送失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

