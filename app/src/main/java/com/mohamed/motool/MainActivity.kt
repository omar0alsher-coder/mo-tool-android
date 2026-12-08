package com.mohamed.motool

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private val serverUrl = "https://mo-tool-api-production.up.railway.app"
    private val apiKey = "MOHAMED_SECRET_909"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNumber = findViewById<EditText>(R.id.etNumber)
        val etCount = findViewById<EditText>(R.id.etCount)
        val btnSend = findViewById<Button>(R.id.btnSend)
        val btnTest = findViewById<Button>(R.id.btnTest)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val btnStartService = findViewById<Button>(R.id.btnStartService)

        btnTest.setOnClickListener {
            tvStatus.text = "جاري فحص الاتصال..."
            val request = Request.Builder().url("$serverUrl/").build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { tvStatus.text = "❌ السيرفر غير متصل" }
                }
                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string() ?: ""
                    runOnUiThread {
                        tvStatus.text = if (body.contains("running")) "✅ السيرفر متصل" else "⚠️ رد غير متوقع"
                    }
                }
            })
        }

        btnSend.setOnClickListener {
            val number = etNumber.text.toString().trim()
            val count = etCount.text.toString().toIntOrNull() ?: 1
            if (number.isEmpty()) {
                Toast.makeText(this, "أدخل الرقم", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            tvStatus.text = "جاري الإرسال..."
            val json = JSONObject().apply {
                put("key", apiKey)
                put("number", number)
                put("count", count)
            }
            val body = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$serverUrl/send")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { tvStatus.text = "❌ فشل الاتصال: ${e.message}" }
                }
                override fun onResponse(call: Call, response: Response) {
                    val responseBody = response.body?.string() ?: ""
                    runOnUiThread { tvStatus.text = "✅ النتيجة: $responseBody" }
                }
            })
        }

        btnStartService.setOnClickListener {
            val intent = Intent(this, BackgroundService::class.java)
            startForegroundService(intent)
            Toast.makeText(this, "الخدمة اشتغلت في الخلفية", Toast.LENGTH_SHORT).show()
        }
    }
}
