package com.fenghaohao.a202305100107.finance.ui.message

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.adapter.MessageAdapter
import com.fenghaohao.a202305100107.finance.data.local.database.AppDatabase
import com.fenghaohao.a202305100107.finance.data.local.entity.MessageEntity
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import com.fenghaohao.a202305100107.finance.databinding.FragmentMessageBinding
import com.fenghaohao.a202305100107.finance.model.Message
import com.fenghaohao.a202305100107.finance.ui.chat.ChatActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MessageFragment : Fragment() {
    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!
    
    private val messages = mutableListOf<Message>()
    private lateinit var adapter: MessageAdapter
    // 使用 lazy 延迟初始化，确保在 Fragment 附加到 Activity 后才访问 context
    private val database by lazy { AppDatabase.getDatabase(requireContext()) }
    private val messageDao by lazy { database.messageDao() }
    private val tokenManager by lazy { TokenManager.getInstance(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        loadConversations()
    }
    
    override fun onResume() {
        super.onResume()
        loadConversations() // 每次显示时刷新会话列表
    }

    private fun setupRecyclerView() {
        adapter = MessageAdapter(messages) { message ->
            // 点击消息，打开聊天界面
            if (message.type == Message.MessageType.CHAT) {
                try {
                    val receiverId = message.sender // message.sender 已经是对方用户ID
                    val receiverName = message.title // message.title 是对方用户名
                    
                    android.util.Log.d("MessageFragment", "点击消息: receiverId=$receiverId, receiverName=$receiverName")
                    
                    // 验证接收者ID是否有效（排除系统消息和无效ID）
                    if (receiverId.isNullOrBlank() || 
                        receiverId == "系统" || 
                        receiverId == "unknown" || 
                        receiverId == "user_unknown") {
                        android.widget.Toast.makeText(requireContext(), "无法打开聊天：无效的用户ID", android.widget.Toast.LENGTH_SHORT).show()
                        android.util.Log.e("MessageFragment", "无效的receiverId: $receiverId")
                        return@MessageAdapter
                    }
                    
                    val intent = Intent(requireContext(), ChatActivity::class.java)
                    intent.putExtra("receiver_id", receiverId)
                    intent.putExtra("receiver_name", receiverName ?: "用户")
                    startActivity(intent)
                    android.util.Log.d("MessageFragment", "成功打开聊天界面: receiverId=$receiverId")
                } catch (e: Exception) {
                    e.printStackTrace()
                    android.widget.Toast.makeText(requireContext(), "无法打开聊天: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                    android.util.Log.e("MessageFragment", "打开聊天失败: ${e.message}", e)
                }
            } else {
                // 系统消息，不打开聊天
                android.util.Log.d("MessageFragment", "点击了系统消息，不打开聊天")
            }
        }
        binding.rvMessages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMessages.adapter = adapter
        
        updateEmptyState()
    }

    private fun loadConversations() {
        lifecycleScope.launch {
            try {
                val currentUserId = tokenManager.getUserInfo()["user_id"] ?: return@launch
                
                // 从本地数据库加载所有消息（需要查询所有可能的会话）
                // 获取所有包含当前用户的消息（作为发送者或接收者）
                val allMessagesFromDb = withContext(Dispatchers.IO) {
                    messageDao.getAllMessagesByUserId(currentUserId)
                }
                
                android.util.Log.d("MessageFragment", "从本地数据库加载: 共 ${allMessagesFromDb.size} 条消息")
                
                // 获取所有消息
                val allMessages = mutableListOf<MessageEntity>()
                allMessages.addAll(allMessagesFromDb)
                
                // 尝试从服务器获取会话列表
                try {
                    val response = withContext(Dispatchers.IO) {
                        RetrofitClient.apiService.getConversations()
                    }
                    if (response.isSuccessful) {
                        val conversations = response.body()?.data ?: emptyList()
                        // 将服务器会话转换为本地消息格式
                        conversations.forEach { conversation ->
                            val lastMsg = conversation.lastMessage
                            if (lastMsg != null) {
                                val entity = MessageEntity(
                                    id = lastMsg.id,
                                    senderId = lastMsg.senderId,
                                    senderName = conversation.participant.username,
                                    receiverId = lastMsg.receiverId,
                                    receiverName = tokenManager.getUserInfo()["username"] ?: "我",
                                    content = lastMsg.content,
                                    type = "TEXT",
                                    status = if (lastMsg.isRead) "READ" else "SENT",
                                    timestamp = lastMsg.timestamp,
                                    isRead = lastMsg.isRead,
                                    synced = true
                                )
                                allMessages.add(entity)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // 服务器获取失败，只使用本地数据
                    e.printStackTrace()
                }
                
                // 获取所有会话的对方用户ID
                val conversationMap = mutableMapOf<String, MessageEntity>()
                allMessages.forEach { msg ->
                    val otherUserId = if (msg.senderId == currentUserId) msg.receiverId else msg.senderId
                    val otherUserName = if (msg.senderId == currentUserId) msg.receiverName else msg.senderName
                    
                    // 只保留每个会话的最新消息
                    if (!conversationMap.containsKey(otherUserId) || 
                        conversationMap[otherUserId]!!.timestamp < msg.timestamp) {
                        conversationMap[otherUserId] = msg.copy(
                            receiverId = otherUserId,
                            receiverName = otherUserName ?: "用户"
                        )
                    }
                }
                
                // 转换为Message模型
                messages.clear()
                val chatMessages = conversationMap.values.map { entity ->
                    val otherUserId = if (entity.senderId == currentUserId) {
                        entity.receiverId // 我发送的，对方是receiver
                    } else {
                        entity.senderId // 对方发送的，对方是sender
                    }
                    val otherUserName = if (entity.senderId == currentUserId) {
                        entity.receiverName ?: "用户"
                    } else {
                        entity.senderName ?: "用户"
                    }
                    
                    android.util.Log.d("MessageFragment", "创建消息: otherUserId=$otherUserId, otherUserName=$otherUserName, currentUserId=$currentUserId")
                    
                    Message(
                        id = entity.id,
                        title = otherUserName, // 对方用户名
                        content = entity.content,
                        sender = otherUserId, // 对方用户ID（用于打开聊天）
                        time = entity.timestamp,
                        isRead = entity.isRead,
                        type = Message.MessageType.CHAT
                    )
                }.filter { 
                    // 过滤掉无效的用户ID
                    it.sender.isNotBlank() && 
                    it.sender != "系统" && 
                    it.sender != "unknown" && 
                    it.sender != "user_unknown"
                }.sortedByDescending { it.time }
                
                messages.addAll(chatMessages)
                
                // 添加系统消息示例
                messages.add(0, Message(
                    id = "system_1",
                    title = "系统通知",
                    content = "欢迎使用校园二手交易平台！",
                    sender = "系统",
                    time = System.currentTimeMillis() - 86400000,
                    isRead = true,
                    type = Message.MessageType.SYSTEM
                ))
                
                adapter.notifyDataSetChanged()
                updateEmptyState()
            } catch (e: Exception) {
                e.printStackTrace()
                // 如果加载失败，显示示例数据
                loadSampleData()
            }
        }
    }

    private fun loadSampleData() {
        messages.clear()
        messages.addAll(listOf(
            Message(
                id = "1",
                title = "系统通知",
                content = "欢迎使用校园二手交易平台！",
                sender = "系统",
                time = System.currentTimeMillis() - 86400000,
                isRead = false,
                type = Message.MessageType.SYSTEM
            ),
            Message(
                id = "2",
                title = "关于您的商品",
                content = "您好，我对您发布的二手笔记本电脑很感兴趣，请问还在吗？",
                sender = "买家A",
                time = System.currentTimeMillis() - 7200000,
                isRead = false,
                type = Message.MessageType.CHAT
            ),
            Message(
                id = "3",
                title = "失物招领回复",
                content = "我找到了您的校园卡，请联系我领取",
                sender = "好心人",
                time = System.currentTimeMillis() - 3600000,
                isRead = true,
                type = Message.MessageType.CHAT
            )
        ))
        adapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        binding.tvEmpty.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
        binding.rvMessages.visibility = if (messages.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}