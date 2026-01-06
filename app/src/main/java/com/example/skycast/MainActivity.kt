package com.example.skycast

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.*
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var cityInput: EditText
    private lateinit var getWeatherBtn: Button
    private lateinit var weatherResult: TextView
    private lateinit var progressBar: ProgressBar

    private val apiKey = "f2a06777b8ac29b8087bd69a4ddaf415"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityInput = findViewById(R.id.cityInput)
        getWeatherBtn = findViewById(R.id.getWeatherBtn)
        weatherResult = findViewById(R.id.weatherResult)
        progressBar = findViewById(R.id.progressBar)

        getWeatherBtn.setOnClickListener {
            val city = cityInput.text.toString().trim()

            if (city.isEmpty()) {
                cityInput.error = "Enter a city name"
                return@setOnClickListener
            }

            fetchWeather(city)
        }
    }

    private fun fetchWeather(city: String) {
        progressBar.visibility = View.VISIBLE
        weatherResult.text = ""

        val client = OkHttpClient()
        val url =
            "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey&units=metric"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    weatherResult.text = "❌ Network error"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread { progressBar.visibility = View.GONE }

                if (!response.isSuccessful) {
                    runOnUiThread {
                        weatherResult.text = "⚠️ City not found"
                    }
                    return
                }

                val jsonData = response.body?.string() ?: return
                val json = JSONObject(jsonData)

                val name = json.getString("name")
                val temp = json.getJSONObject("main").getDouble("temp")
                val humidity = json.getJSONObject("main").getInt("humidity")
                val condition = json.getJSONArray("weather")
                    .getJSONObject(0).getString("description")

                val result = """
                    📍 $name
                    🌡 Temperature: $temp °C
                    💧 Humidity: $humidity%
                    ☁ Condition: ${condition.replaceFirstChar { it.uppercase() }}
                """.trimIndent()

                runOnUiThread {
                    weatherResult.text = result
                }
            }
        })
    }
}
