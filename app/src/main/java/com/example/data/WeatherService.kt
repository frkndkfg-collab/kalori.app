package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt

data class CachedWeather(
    val temperatureC: Int,
    val rainProbability: Int,
    val conditionWord: String,
    val updatedAtMillis: Long
)

/**
 * Fetches current temperature and hourly precipitation probability from Open-Meteo (no API key needed).
 * Simplifies conditions strictly to one of: güneşli, bulutlu, yağmurlu, şimşekli.
 */
class WeatherService(
    private val client: OkHttpClient = defaultClient
) {
    suspend fun fetchWeather(latitude: Double, longitude: Double): CachedWeather? =
        withContext(Dispatchers.IO) {
            val url = "$BASE_URL?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,weather_code" +
                "&hourly=precipitation_probability" +
                "&forecast_days=1&timezone=auto"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .get()
                .build()

            val call = client.newCall(request)
            try {
                val (code, body) = withTimeout(TIMEOUT_MS) {
                    suspendCancellableCoroutine<Pair<Int, String>> { continuation ->
                        continuation.invokeOnCancellation { call.cancel() }
                        call.enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                                if (continuation.isActive) continuation.resumeWithException(e)
                            }

                            override fun onResponse(call: Call, response: Response) {
                                try {
                                    response.use { res ->
                                        val text = res.body?.string().orEmpty()
                                        if (continuation.isActive) continuation.resume(res.code to text)
                                    }
                                } catch (e: IOException) {
                                    if (continuation.isActive) continuation.resumeWithException(e)
                                }
                            }
                        })
                    }
                }
                if (code !in 200..299 || body.isBlank()) return@withContext null
                parseWeatherJson(body)
            } catch (e: CancellationException) {
                call.cancel()
                throw e
            } catch (_: Exception) {
                null
            }
        }

    private fun parseWeatherJson(rawJson: String): CachedWeather? {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val current = root.optJSONObject("current") ?: return null
        if (!current.has("temperature_2m")) return null

        val tempC = current.optDouble("temperature_2m").roundToInt()
        val wmoCode = current.optInt("weather_code", 0)
        val condition = simplifyWeatherCode(wmoCode)

        // Pick current hour precipitation probability (or max upcoming if missing)
        val hourly = root.optJSONObject("hourly")
        val probs = hourly?.optJSONArray("precipitation_probability")
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val rainProb = if (probs != null && probs.length() > 0) {
            val idx = currentHour.coerceIn(0, probs.length() - 1)
            probs.optInt(idx, 0).coerceIn(0, 100)
        } else {
            0
        }

        return CachedWeather(
            temperatureC = tempC,
            rainProbability = rainProb,
            conditionWord = condition,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    companion object {
        private const val BASE_URL = "https://api.open-meteo.com/v1/forecast"
        private const val USER_AGENT = "FKaloriAndroid/1.0 (family-nutrition-app)"
        private const val TIMEOUT_MS = 10_000L

        /**
         * Strictly maps WMO weather codes to one of the 4 allowed plain Turkish words:
         * güneşli, bulutlu, yağmurlu, şimşekli.
         */
        fun simplifyWeatherCode(wmoCode: Int): String = when (wmoCode) {
            0, 1 -> "güneşli"
            2, 3, 45, 48 -> "bulutlu"
            95, 96, 99 -> "şimşekli"
            else -> "yağmurlu"
        }

        /**
         * Time-based greeting strictly matching:
         * 05:30 to 11:59 -> Günaydın
         * 12:00 to 22:59 -> Merhaba
         * 23:00 to 05:29 -> İyi geceler
         */
        fun greetingForCurrentTime(): String {
            val cal = Calendar.getInstance()
            val minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            return when {
                minutes in (5 * 60 + 30)..(11 * 60 + 59) -> "Günaydın"
                minutes in (12 * 60)..(22 * 60 + 59) -> "Merhaba"
                else -> "İyi geceler"
            }
        }

        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .callTimeout(10, TimeUnit.SECONDS)
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        }
    }
}
