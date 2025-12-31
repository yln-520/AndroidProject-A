package com.fenghaohao.a202305100107.finance.ui.mine

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.fenghaohao.a202305100107.finance.databinding.FragmentMineBinding
import com.fenghaohao.a202305100107.finance.ui.auth.LoginActivity
import com.fenghaohao.a202305100107.finance.ui.mine.MyItemsActivity
import com.fenghaohao.a202305100107.finance.ui.mine.FavoritesActivity
import com.fenghaohao.a202305100107.finance.utils.TokenManager
import com.fenghaohao.a202305100107.finance.utils.NetworkDiagnostics
import com.fenghaohao.a202305100107.finance.utils.NetworkConfigHelper
import com.fenghaohao.a202305100107.finance.data.network.RetrofitClient
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MineFragment : Fragment() {
    private var _binding: FragmentMineBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var tokenManager: TokenManager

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
            tokenManager = TokenManager.getInstance(requireContext())
            setupViews()
            loadUserInfo()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "初始化失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // 每次显示Fragment时刷新用户信息
        loadUserInfo()
    }

    private fun setupViews() {
        // 设置登录/退出按钮点击事件
        binding.btnLogin.setOnClickListener {
            handleLoginButtonClick()
        }

        // 我的发布
        binding.menuMyItems.setOnClickListener {
            if (tokenManager.isLoggedIn()) {
                try {
                    val intent = Intent(requireContext(), MyItemsActivity::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "打开失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                startActivity(intent)
            }
        }

        // 我的收藏
        binding.menuFavorites.setOnClickListener {
            if (tokenManager.isLoggedIn()) {
                try {
                    val intent = Intent(requireContext(), FavoritesActivity::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "打开失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "请先登录", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                startActivity(intent)
            }
        }

        // 设置
        binding.menuSettings.setOnClickListener {
            Toast.makeText(requireContext(), "设置功能开发中", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun handleLoginButtonClick() {
        if (tokenManager.isLoggedIn()) {
            // 退出登录
            tokenManager.clearTokens()
            tokenManager.clearUserInfo()
            loadUserInfo()
            Toast.makeText(requireContext(), "已退出登录", Toast.LENGTH_SHORT).show()
        } else {
            // 跳转到登录页
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadUserInfo() {
        try {
            if (tokenManager.isLoggedIn()) {
                val userInfo = tokenManager.getUserInfo()
                val username = userInfo["username"] ?: "用户"
                val studentId = userInfo["student_id"]
                
                binding.tvUserName.text = username
                binding.tvStudentId.text = if (studentId != null) "学号: $studentId" else ""
                binding.btnLogin.text = "退出登录"
                
                // 如果有头像URL，可以加载头像（这里暂时使用默认图标）
                // TODO: 使用图片加载库加载头像
            } else {
                binding.tvUserName.text = "未登录"
                binding.tvStudentId.text = "点击下方按钮登录"
                binding.btnLogin.text = "登录/注册"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            binding.tvUserName.text = "加载失败"
            binding.tvStudentId.text = ""
        }
    }

    private fun showNetworkDiagnostics() {
        lifecycleScope.launch {
            try {
                val currentUrl = NetworkConfigHelper.getBaseUrl(requireContext())
                
                // 显示诊断对话框
                val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("网络诊断")
                    .setMessage("正在检测网络连接...")
                    .setCancelable(false)
                    .create()
                dialog.show()
                
                // 执行诊断
                val report = NetworkDiagnostics.generateDiagnosticReport(requireContext(), currentUrl)
                
                // 尝试自动检测服务器
                val autoDetectedUrl = NetworkDiagnostics.autoDetectServerIp(8081)
                
                dialog.dismiss()
                
                // 显示诊断结果
                val message = StringBuilder()
                message.appendLine(report)
                if (autoDetectedUrl != null && autoDetectedUrl != currentUrl) {
                    message.appendLine("\n✅ 检测到可用服务器: $autoDetectedUrl")
                    message.appendLine("\n是否切换到该地址？")
                    
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("网络诊断结果")
                        .setMessage(message.toString())
                        .setPositiveButton("切换") { _, _ ->
                            RetrofitClient.setBaseUrl(autoDetectedUrl)
                            NetworkConfigHelper.setBaseUrl(requireContext(), autoDetectedUrl)
                            Toast.makeText(requireContext(), "已切换到: $autoDetectedUrl", Toast.LENGTH_LONG).show()
                        }
                        .setNegativeButton("取消", null)
                        .show()
                } else {
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("网络诊断结果")
                        .setMessage(message.toString())
                        .setPositiveButton("确定", null)
                        .show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "诊断失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}