package com.rwb.routermanager

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private lateinit var address: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 32, 32, 32)
                setBackgroundColor(Color.rgb(12, 22, 38))
            }

            fun makeText(value: String, size: Float = 16f) =
                TextView(this).apply {
                    text = value
                    textSize = size
                    setTextColor(Color.WHITE)
                    setPadding(0, 16, 0, 16)
                }

            layout.addView(makeText("RWB Router Manager", 26f))
            layout.addView(makeText("إدارة راوترات Huawei و ZTE"))

            address = EditText(this).apply {
                setSingleLine(true)
                setText("192.168.8.1")
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
            }

            layout.addView(address)

            layout.addView(Button(this).apply {
                text = "فتح صفحة الراوتر"
                setOnClickListener {
                    try {
                        val host = address.text.toString().trim()
                        val uri = Uri.parse(
                            if (host.startsWith("http://") ||
                                host.startsWith("https://")) host
                            else "http://$host"
                        )
                        startActivity(
                            Intent(Intent.ACTION_VIEW, uri)
                        )
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "تعذر فتح صفحة الراوتر",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })

            layout.addView(Button(this).apply {
                text = "قياس زمن الاتصال"
                setOnClickListener { testLatency() }
            })

            result = makeText("لم يبدأ القياس")
            layout.addView(result)

            layout.addView(makeText("الإصدار الأولي 1.0.1"))

            setContentView(ScrollView(this).apply {
                addView(layout)
            })
} catch (e: Throwable) {
    val errorText = TextView(this).apply {
        text = "RWB ERROR\n\n${e.javaClass.name}\n\n${e.message}\n\n${e.stackTraceToString()}"
        textSize = 14f
        setTextColor(Color.WHITE)
        setPadding(24, 24, 24, 24)
    }

    setContentView(
        ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(errorText)
        }
    )
}

    private fun testLatency() {
        result.text = "جارٍ القياس..."

        thread {
            val values = mutableListOf<Long>()

            repeat(4) {
                try {
                    val start = System.currentTimeMillis()
                    Socket().use {
                        it.connect(
                            InetSocketAddress("1.1.1.1", 443),
                            2500
                        )
                    }
                    values.add(System.currentTimeMillis() - start)
                } catch (_: Exception) {
                }
            }

            runOnUiThread {
                result.text = if (values.isEmpty()) {
                    "فشل الاتصال"
                } else {
                    "متوسط TCP: ${values.average().toInt()} ms"
                }
            }
        }
    }
}
