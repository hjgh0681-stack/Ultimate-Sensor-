package com.ultimatesensor.app

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private lateinit var list: LinearLayout
    private val rows = mutableMapOf<Int, TextView>()
    private val latest = mutableMapOf<Int, String>()

    private val sensorNames = mapOf(
        Sensor.TYPE_ACCELEROMETER to "مقياس التسارع",
        Sensor.TYPE_GYROSCOPE to "الجيروسكوب",
        Sensor.TYPE_MAGNETIC_FIELD to "المجال المغناطيسي",
        Sensor.TYPE_LIGHT to "شدة الإضاءة",
        Sensor.TYPE_PROXIMITY to "مستشعر القرب",
        Sensor.TYPE_PRESSURE to "الضغط الجوي",
        Sensor.TYPE_RELATIVE_HUMIDITY to "الرطوبة",
        Sensor.TYPE_AMBIENT_TEMPERATURE to "درجة حرارة الجو",
        Sensor.TYPE_GRAVITY to "الجاذبية",
        Sensor.TYPE_ROTATION_VECTOR to "اتجاه الهاتف",
        Sensor.TYPE_STEP_COUNTER to "عداد الخطوات",
        Sensor.TYPE_STEP_DETECTOR to "كاشف الخطوات"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(10, 15, 27))
            setPadding(20, 24, 20, 20)
        }

        val title = TextView(this).apply {
            text = "ULTIMATE SENSOR"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 6)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "قراءات مستشعرات هاتفك مباشرة"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 0, 8, 20)
        }
        root.addView(subtitle)

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val note = TextView(this).apply {
            text = "تنبيه: النتائج تعتمد على المستشعرات الموجودة فعلياً في الهاتف. التطبيق لا يكشف الذهب أو المعادن المدفونة أو الغازات."
            textSize = 12f
            setTextColor(Color.rgb(255, 204, 120))
            setPadding(10, 16, 10, 8)
        }
        root.addView(note)
        setContentView(root)
        showAvailableSensors()
    }

    private fun showAvailableSensors() {
        list.removeAllViews()
        rows.clear()
        val all = sensorManager.getSensorList(Sensor.TYPE_ALL)
        val wanted = sensorNames.keys
        for (type in wanted) {
            val sensor = sensorManager.getDefaultSensor(type)
            val name = sensorNames[type] ?: "مستشعر"
            val row = TextView(this).apply {
                text = if (sensor == null) "$name\nغير متوفر في هذا الهاتف"
                       else "$name\nبانتظار القراءة..."
                textSize = 16f
                setTextColor(if (sensor == null) Color.GRAY else Color.WHITE)
                setBackgroundColor(Color.rgb(25, 34, 52))
                setPadding(16, 14, 16, 14)
            }
            val params = LinearLayout.LayoutParams(-1, -2)
            params.setMargins(0, 0, 0, 10)
            list.addView(row, params)
            if (sensor != null && all.any { it.type == type }) rows[type] = row
        }
    }

    override fun onResume() {
        super.onResume()
        for (type in rows.keys) {
            sensorManager.getDefaultSensor(type)?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val name = sensorNames[event.sensor.type] ?: event.sensor.name
        val values = event.values.joinToString("  ") {
            String.format(Locale.US, "%.3f", it)
        }
        val unit = when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> " lx"
            Sensor.TYPE_PRESSURE -> " hPa"
            Sensor.TYPE_RELATIVE_HUMIDITY -> " %"
            Sensor.TYPE_AMBIENT_TEMPERATURE -> " °C"
            Sensor.TYPE_MAGNETIC_FIELD -> " µT"
            Sensor.TYPE_PROXIMITY -> " cm"
            else -> ""
        }
        rows[event.sensor.type]?.text = "$name\n$values$unit"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
