package com.happycharge.app

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.*
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var battery: BatteryManager
    private lateinit var info: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        battery = getSystemService(BATTERY_SERVICE) as BatteryManager

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(25, 40, 25, 25)
        layout.setBackgroundColor(Color.rgb(10,14,18))

        val title = TextView(this)
        title.text = "⚡ happy Charge"
        title.textSize = 28f
        title.setTextColor(Color.WHITE)
        layout.addView(title)

        info = TextView(this)
        info.textSize = 19f
        info.setTextColor(Color.GREEN)
        info.setPadding(0,40,0,0)
        layout.addView(info)

        setContentView(layout)

        registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return

            val level = intent.getIntExtra("level", 0)
            val scale = intent.getIntExtra("scale", 100)
            val percent = level * 100 / scale

            val voltage = intent.getIntExtra("voltage", 0) / 1000.0
            val temp = intent.getIntExtra("temperature", 0) / 10.0

            val current = battery.getIntProperty(
                BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
            )

            val currentMa = if (current == Int.MIN_VALUE) {
                "Unavailable"
            } else {
                String.format(Locale.US, "%.0f mA", kotlin.math.abs(current / 1000))
            }

            info.text = """
                Battery: $percent%

                Voltage: $voltage V

                Current: $currentMa

                Temperature: $temp °C

                Charging: ${
                    if (intent.getIntExtra("status", 0) == 2)
                    "Charging" else "Not Charging"
                }
            """.trimIndent()
        }
    }
}
