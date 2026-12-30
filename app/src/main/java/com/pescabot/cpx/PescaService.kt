package com.pescabot.cpx

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class PescaService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    private val tarefa = object : Runnable {
        override fun run() {
            val config = getSharedPreferences("pesca_config", MODE_PRIVATE)

            if (config.getBoolean("ativo", false)) {
                val x = config.getInt("x", 0)
                val y = config.getInt("y", 0)
                val intervalo = config.getLong("intervalo", 1000)

                if (x > 0 && y > 0) {
                    val caminho = Path().apply {
                        moveTo(x.toFloat(), y.toFloat())
                        lineTo(x.toFloat() + 1, y.toFloat())
                    }

                    val gesto = GestureDescription.Builder()
                        .addStroke(
                            GestureDescription.StrokeDescription(
                                caminho, 0, 100
                            )
                        )
                        .build()

                    dispatchGesture(gesto, null, null)
                }

                handler.postDelayed(this, intervalo)
            } else {
                handler.postDelayed(this, 500)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(tarefa)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        handler.removeCallbacks(tarefa)
    }
}
