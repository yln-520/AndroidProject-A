package com.fenghaohao.a202305100107.finance.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

// 空Fragment，仅保证类存在
class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 临时返回空布局（也可以创建简单的fragment_home.xml）
        return inflater.inflate(android.R.layout.simple_list_item_1, container, false)
    }
}