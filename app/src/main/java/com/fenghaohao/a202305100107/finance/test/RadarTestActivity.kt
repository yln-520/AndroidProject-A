package com.fenghaohao.a202305100107.finance.test

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.fenghaohao.a202305100107.finance.R
import com.fenghaohao.a202305100107.finance.ui.map.ItemRadarActivity

class RadarTestActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_radar_test)
        
        val btnOpenRadar = findViewById<Button>(R.id.btnOpenRadar)
        btnOpenRadar.setOnClickListener {
            startActivity(Intent(this, ItemRadarActivity::class.java))
        }
    }
}
