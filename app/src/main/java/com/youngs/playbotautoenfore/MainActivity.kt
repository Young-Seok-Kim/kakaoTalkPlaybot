package com.youngs.playbotautoenfore

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etTargetLevel = findViewById<EditText>(R.id.etTargetLevel)
        val switchAuto = findViewById<Switch>(R.id.switchAuto)
        val btnPermission = findViewById<Button>(R.id.btnPermission)

        val sharedPref = getSharedPreferences("Settings", Context.MODE_PRIVATE)

        // 1. 기존 설정값 로드
        etTargetLevel.setText(sharedPref.getInt("targetLevel", 10).toString())
        switchAuto.isChecked = sharedPref.getBoolean("isAutoEnabled", false)

        // 2. 숫자 입력 시 실시간 저장 (TextWatcher 추가)
        etTargetLevel.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val target = s.toString().toIntOrNull() ?: 0
                sharedPref.edit().putInt("targetLevel", target).apply()
                // 로그캣으로 실시간 저장 확인 가능
            }
        })

        // 3. 스위치 변경 시 실시간 저장
        switchAuto.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("isAutoEnabled", isChecked).apply()
            Toast.makeText(this, if(isChecked) "자동 강화 시작" else "자동 강화 정지", Toast.LENGTH_SHORT).show()
        }

        btnPermission.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}