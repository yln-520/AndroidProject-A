package com.fenghaohao.a202305100107.finance.ui.mine

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.fenghaohao.a202305100107.finance.databinding.FragmentMineBinding
import com.fenghaohao.a202305100107.finance.model.User

class MineFragment : Fragment() {
    private var _binding: FragmentMineBinding? = null
    private val binding get() = _binding!!
    
    private var currentUser: User? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            setupViews()
            loadUserInfo()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupViews() {
        binding.btnLogin.setOnClickListener {
            try {
                // TODO: 实现登录/注册功能
                // 模拟登录
                currentUser = User(
                    id = "1",
                    name = "冯浩浩",
                    studentId = "202305100107",
                    phone = "13800138000",
                    email = "student@example.com"
                )
                loadUserInfo()
                Toast.makeText(requireContext(), "登录成功", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        binding.menuMyItems.setOnClickListener {
            try {
                val intent = android.content.Intent(requireContext(), 
                    com.fenghaohao.a202305100107.finance.ui.mine.MyItemsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
                android.widget.Toast.makeText(requireContext(), "打开失败: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        binding.menuSettings.setOnClickListener {
            try {
                // TODO: 实现设置页面
                Toast.makeText(requireContext(), "设置", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadUserInfo() {
        try {
            if (currentUser != null) {
                binding.tvUserName.text = currentUser!!.name
                binding.tvStudentId.text = "学号: ${currentUser!!.studentId}"
                binding.btnLogin.text = "退出登录"
                binding.btnLogin.setOnClickListener {
                    try {
                        currentUser = null
                        loadUserInfo()
                        Toast.makeText(requireContext(), "已退出登录", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else {
                binding.tvUserName.text = "未登录"
                binding.tvStudentId.text = ""
                binding.btnLogin.text = "登录/注册"
                binding.btnLogin.setOnClickListener {
                    try {
                        // 重新设置登录点击事件
                        currentUser = User(
                            id = "1",
                            name = "冯浩浩",
                            studentId = "202305100107",
                            phone = "13800138000",
                            email = "student@example.com"
                        )
                        loadUserInfo()
                        Toast.makeText(requireContext(), "登录成功", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}