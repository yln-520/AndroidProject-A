package com.fenghaohao.a202305100107.finance.ui.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.fenghaohao.a202305100107.finance.adapter.MessageAdapter
import com.fenghaohao.a202305100107.finance.databinding.FragmentMessageBinding
import com.fenghaohao.a202305100107.finance.model.Message

class MessageFragment : Fragment() {
    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!
    
    private val messages = mutableListOf<Message>()
    private lateinit var adapter: MessageAdapter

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
        loadSampleData()
    }

    private fun setupRecyclerView() {
        adapter = MessageAdapter(messages) { message ->
            // 点击消息的处理
            // TODO: 实现消息详情或聊天界面
            // 标记为已读
            val index = messages.indexOfFirst { it.id == message.id }
            if (index >= 0) {
                messages[index] = message.copy(isRead = true)
                adapter.notifyItemChanged(index)
            }
        }
        binding.rvMessages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMessages.adapter = adapter
        
        updateEmptyState()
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