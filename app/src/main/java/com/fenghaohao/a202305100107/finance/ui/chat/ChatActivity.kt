package com.fenghaohao.a202305100107.finance.ui.chat

import android.os.Bundle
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        receiverId = intent.getStringExtra("receiver_id")
        currentUserId = TokenManager.getInstance(this).getUserInfo()["user_id"] ?: "current_user"

        setupToolbar()
        setupRecyclerView()
        setupSendButton()
        loadMessages()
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
        adapter = ChatAdapter()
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

    private fun sendMessage() {
        val content = binding.etMessage.text.toString().trim()
        if (content.isEmpty() || receiverId == null) return
        val otherId = receiverId ?: return

        lifecycleScope.launch {
            try {
                val messageId = System.currentTimeMillis().toString()
                val timestamp = System.currentTimeMillis()
                // 创建MessageEntity
                val entity = MessageEntity(
                    id = messageId,
                    senderId = currentUserId,
                    senderName = TokenManager.getInstance(this@ChatActivity).getUserInfo()["username"] ?: "我",
                    receiverId = otherId,
                    receiverName = intent.getStringExtra("receiver_name"),
                    content = content,
                    type = "TEXT",
                    status = "SENT",
                    timestamp = timestamp,
                    isRead = false,
                    synced = false
                )

                withContext(Dispatchers.IO) { messageDao.insertMessage(entity) }
                binding.etMessage.setText("")

                // 尝试同步到服务器（失败不影响本地聊天）
                try {
                    val request = SendMessageRequest(otherId, content)
                    RetrofitClient.apiService.sendMessage(request)
                } catch (_: Exception) {
                }

                loadMessages()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChatActivity, "网络错误", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

