
package com.rwb.routermanager

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.widget.*
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private lateinit var address: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(12, 22, 38))
        }

        fun text(s: String, size: Float = 16f) =
            TextView(this).apply {
                this.text = s
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }

        layout.addView(text("RWB Router Manager", 26f))
        layout.addView(text("إدارة راوترات Huawei و ZTE"))

        address = EditText(this).apply {
            setSingleLine()
            setText("192.168.8.1")
            setTextColor(Color.WHITE)
        }

        layout.addView(address)

        layout.addView(Button(this).apply {
            this.text = "فتح صفحة الراوتر"
            setOnClickListener {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("http://${address.text}")
                    )
                )
            }
        })

        layout.addView(Button(this).apply {
            this.text = "قياس زمن الاتصال"
            setOnClickListener { testLatency() }
        })

        result = text("لم يبدأ القياس")
        layout.addView(result)

        layout.addView(text("الإصدار الأولي للتطبيق"))

        setContentView(
            ScrollView(this).apply {
                addView(layout)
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

                    values.add(
                        System.currentTimeMillis() - start
                    )
                } catch (_: Exception) {
                }
            }

            runOnUiThread {
                result.text =
                    if (values.isEmpty()) {
                        "فشل الاتصال"
                    } else {
                        "متوسط TCP: ${values.average().toInt()} ms"
                    }
            }
        }
    }
}
