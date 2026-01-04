package com.example.weatherapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var cityInput: EditText
    private lateinit var getWeatherBtn: Button
    private lateinit var weatherResult: TextView
    private lateinit var weatherIcon: ImageView

    private val apiKey = "f2a06777b8ac29b8087bd69a4ddaf415" // Replace with your OpenWeatherMap API key

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityInput = findViewById(R.id.cityInput)
        getWeatherBtn = findViewById(R.id.getWeatherBtn)
        weatherResult = findViewById(R.id.weatherResult)
        weatherIcon = findViewById(R.id.weatherIcon)

        getWeatherBtn.setOnClickListener {
            val city = cityInput.text.toString()
            if (city.isNotEmpty()) {
                getWeather(city)
            } else {
                Toast.makeText(this, "Please enter a city", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getWeather(city: String) {
        val client = OkHttpClient()
        val url = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey&units=metric"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    weatherResult.text = "Error: ${e.message}"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val jsonData = response.body?.string()
                    try {
                        val jsonObject = JSONObject(jsonData!!)
                        val cityName = jsonObject.getString("name")
                        val temp = jsonObject.getJSONObject("main").getDouble("temp")
                        val condition = jsonObject.getJSONArray("weather")
                            .getJSONObject(0).getString("description")

                        val iconRes = when {
                            condition.contains("sun", true) || condition.contains("clear", true) -> R.drawable.ic_sunny
                            condition.contains("cloud", true) -> R.drawable.ic_cloud
                            condition.contains("rain", true) -> R.drawable.ic_rain
                            condition.contains("storm", true) || condition.contains("thunder", true) -> R.drawable.ic_storm
                            else -> R.drawable.ic_weather_app
                        }

                        val result = "$cityName\nTemperature: $temp °C\nCondition: $condition"

                        runOnUiThread {
                            weatherResult.text = result
                            weatherIcon.setImageResource(iconRes)

                            // Fade-in animation
                            weatherIcon.alpha = 0f
                            weatherIcon.animate().alpha(1f).setDuration(800).start()
                            weatherResult.alpha = 0f
                            weatherResult.animate().alpha(1f).setDuration(800).start()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            weatherResult.text = "Parsing error: ${e.message}"
                        }
                    }
                } else {
                    runOnUiThread {
                        weatherResult.text = "API error: ${response.code}"
                    }
                }
            }
        })
    }
}
