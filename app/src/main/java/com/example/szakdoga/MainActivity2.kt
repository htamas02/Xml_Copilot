package com.example.szakdoga

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
class MainActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.secondapp)

        val adat1 = findViewById<EditText>(R.id.elso)
        val adat2 = findViewById<EditText>(R.id.maso)
        val adat3 = findViewById<EditText>(R.id.harm)
        val adat4 = findViewById<EditText>(R.id.negy)
        val adat5 = findViewById<EditText>(R.id.otod)
        val adat6 = findViewById<EditText>(R.id.hato)
        val adat7 = findViewById<EditText>(R.id.hete)
        val adat8 = findViewById<EditText>(R.id.nyolc)
        val adat9 = findViewById<EditText>(R.id.kile)
        val button = findViewById<Button>(R.id.button4)
        var kuld = findViewById<Button>(R.id.kuldes)
        lateinit var config: ConfigData
        button.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)

        }

        fun getConfigfrom(){
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("http://192.168.0.37:5000/get_config")
                .build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    val body = response.body?.string()
                    println(body)
                    if (body !=null){
                        val gson = Gson()
                        config = gson.fromJson(body, ConfigData::class.java)
                        runOnUiThread{
                            adat1.setText(config.moistureThreshold.toString())
                            adat2.setText(config.wateringDuration.toString())
                            adat3.setText(config.lightOnTime.toString())
                            adat4.setText(config.lightOffTime.toString())
                            adat5.setText(config.humidityOn.toString())
                            adat6.setText(config.humidityOff.toString())
                            adat7.setText(config.sendInterval.toString())
                            adat8.setText(config.manualLight.toString())
                            adat9.setText(config.manualWatering.toString())


                        }
                    }
                }
            })
        }
        fun sendConfig(configData: ConfigData){
            val client = OkHttpClient()
            val gson = Gson()
            val json = gson.toJson(configData)
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("http://192.168.0.37:5000/set_config")
                .post(body)
                .build()
            client.newCall(request).enqueue(object : Callback{
                override fun onFailure(call: Call, e: IOException) {
                    e.printStackTrace()
                }

                override fun onResponse(call: Call, response: Response) {
                    runOnUiThread {
                        ->
                        if (response.isSuccessful) {
                            Toast.makeText(this@MainActivity2, "Konfiguráció elküldve!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@MainActivity2, "Hiba a szerver felé: ${response.code}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

            })
        }

        getConfigfrom()
        kuld.setOnClickListener {
            val updatedConfig = ConfigData(
                moistureThreshold = adat1.text.toString().toInt(),
                wateringDuration = adat2.text.toString().toInt(),
                lightOnTime = adat3.text.toString(),
                lightOffTime = adat4.text.toString(),
                humidityOn = adat5.text.toString().toInt(),
                humidityOff = adat6.text.toString().toInt(),
                sendInterval = adat7.text.toString().toInt(),
                manualLight = adat8.text.toString().toInt(),
                manualWatering = adat9.text.toString().toBoolean()
            )
            sendConfig(updatedConfig)
        }



    }
}

data class ConfigData(
    @SerializedName("moisture_threshold")
    val moistureThreshold: Int,

    @SerializedName("watering_duration")
    val wateringDuration: Int,

    @SerializedName("light_on_time")
    val lightOnTime: String,

    @SerializedName("light_off_time")
    val lightOffTime: String,

    @SerializedName("HUMIDITY_ON")
    val humidityOn: Int,

    @SerializedName("HUMIDITY_OFF")
    val humidityOff: Int,

    @SerializedName("send_interval")
    val sendInterval: Int,

    @SerializedName("manual_light")
    val manualLight: Int,

    @SerializedName("manual_watering")
    val manualWatering: Boolean
)