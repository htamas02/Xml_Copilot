package com.example.szakdoga

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mainlayput)

        val ada1 = findViewById<TextView>(R.id.ada1)
        val ada2 = findViewById<TextView>(R.id.ada2)
        val ada3 = findViewById<TextView>(R.id.ada3)
        val ada4 = findViewById<TextView>(R.id.ada4)
        val szam = findViewById<TextView>(R.id.palantakszam)
        val button = findViewById<Button>(R.id.button2)
        val kep = findViewById<ImageView>(R.id.imageView)

        button.setOnClickListener {
            val intent = Intent(this, MainActivity2::class.java)
            startActivity(intent)
        }

        fun getData() {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("http://192.168.0.37:5000/latest_data")
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string()
                    if (body != null) {
                        val gson = Gson()
                        val config = gson.fromJson(body, RealData::class.java)
                        runOnUiThread {
                            ada1.text = config.humidity
                            ada2.text = config.soil_moisture
                            ada3.text = config.temperature
                            ada4.text = config.timestamp
                        }
                    }
                }
            })
        }

        fun getPicture() {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("http://192.168.0.37:5000/latest")
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        val inputStream = response.body?.byteStream()
                        val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed) {
                                if (bitmap != null) {
                                    kep.setImageBitmap(bitmap)
                                }
                            }
                        }
                    }
                }
            })
        }
        fun getdb() {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("http://192.168.0.37:5000/get_db")
                .build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string()
                    runOnUiThread {
                        if (body != null) {
                            val value = body.replace("{\"db\":", "").replace("}", "")
                            szam.text = value
                        }
                    }
                }
            })
        }

        getdb()
        getPicture()
        getData()
    }
}

data class RealData(
    @SerializedName("humidity") val humidity: String,
    @SerializedName("soil_moisture") val soil_moisture: String,
    @SerializedName("temperature") val temperature: String,
    @SerializedName("timestamp") val timestamp: String
)
