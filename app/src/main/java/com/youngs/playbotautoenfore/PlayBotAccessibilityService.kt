package com.youngs.playbotautoenfore

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class PlayBotAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isProcessing = false

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        if (isProcessing) return

        // 1. 설정값 확인 (스위치가 꺼져있으면 작동 안 함)
        val sharedPref = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        val isEnabled = sharedPref.getBoolean("isAutoEnabled", false)
        if (!isEnabled) return

        val rootNode = rootInActiveWindow ?: return

        // 2. 현재 강화 수치 확인 (예: [+5] 확인)
        val targetLevel = sharedPref.getInt("targetLevel", 10)
        if (isTargetReached(rootNode, targetLevel)) {
            Log.d("PlayBot", ">>> 목표 수치 도달! 중단합니다.")
            return
        }

        // 3. 강화 결과 포착 시 클릭
        val results = listOf("강화 성공", "강화 실패", "강화 유지")
        if (results.any { rootNode.findAccessibilityNodeInfosByText(it).isNotEmpty() }) {
            isProcessing = true
            handler.postDelayed({
                findAndClickTargetButton(rootInActiveWindow, "강화")
                handler.postDelayed({ isProcessing = false }, 1500)
            }, 700)
        }
    }

    private fun isTargetReached(rootNode: AccessibilityNodeInfo, target: Int): Boolean {
        // 1. 화면의 모든 노드를 검사하여 숫자를 찾습니다.
        val queue = mutableListOf<AccessibilityNodeInfo>()
        queue.add(rootNode)

        while (queue.isNotEmpty()) {
            val node = queue.removeAt(0)
            val text = node.text?.toString() ?: ""

            // 2. "[+숫자]" 패턴을 더 정밀하게 찾습니다. (공백 포함 가능성 대비)
            if (text.contains("[+")) {
                val match = Regex("""\[\+\s?(\d+)\]""").find(text)
                val currentLevel = match?.groupValues?.get(1)?.toIntOrNull()

                if (currentLevel != null) {
                    Log.d("PlayBot", "현재 수치 확인: $currentLevel (목표: $target)")
                    if (currentLevel >= target) {
                        return true // 목표치 도달 시 즉시 true 반환
                    }
                }
            }

            // 자식 노드들을 큐에 추가 (전수 조사)
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    private fun findAndClickTargetButton(rootNode: AccessibilityNodeInfo?, targetText: String) {
        val nodes = rootNode?.findAccessibilityNodeInfosByText(targetText) ?: return
        for (node in nodes) {
            if (node.text?.toString() == targetText && node.className.contains("Button")) {
                recursiveClick(node)
                return
            }
        }
    }

    private fun recursiveClick(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable) return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            current = current.parent
        }
        return false
    }

    override fun onServiceConnected() {
        Log.d("PlayBot", "✅ 서비스 연결됨")
    }

    override fun onInterrupt() {}
}