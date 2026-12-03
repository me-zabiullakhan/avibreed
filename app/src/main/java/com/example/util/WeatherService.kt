package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class HourlyForecastItem(
    val label: String,
    val tempC: Double,
    val weatherCode: Int,
    val rainChancePct: Int,
)

data class WeatherAirInfo(
    val locationName: String,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val highC: Double,
    val lowC: Double,
    val conditionLabel: String,
    val weatherCode: Int,
    val humidityPct: Int,
    val nightLowC: Double,
    val rainChancePct: Int,
    val daylightText: String,
    val aqiValue: Int,
    val aqiLabel: String,
    val advisory: String,
    val hourly: List<HourlyForecastItem>,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Ready(val info: WeatherAirInfo) : WeatherUiState
    data class Error(val message: String, val needsLocationPermission: Boolean = false) : WeatherUiState
}

object WeatherService {
    private const val TAG = "WeatherService"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun fetchCurrentLocationWeather(context: Context): WeatherUiState {
        if (!hasLocationPermission(context)) {
            return WeatherUiState.Error(
                message = "Allow approximate location or search your city to view live temperature and air quality.",
                needsLocationPermission = true
            )
        }
        return try {
            val coords = withTimeout(12_000L) { getDeviceCoordinates(context) }
            if (coords == null) {
                WeatherUiState.Error("Location unavailable right now. Search your city manually.")
            } else {
                val placeName = resolveCityName(context, coords.first, coords.second)
                val info = fetchWeatherAndAqi(coords.first, coords.second, placeName)
                WeatherUiState.Ready(info)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed fetching location weather", e)
            WeatherUiState.Error(e.localizedMessage ?: "Could not load local weather.")
        }
    }

    suspend fun fetchWeatherByCity(cityQuery: String): WeatherUiState {
        val clean = cityQuery.trim()
        if (clean.isBlank()) {
            return WeatherUiState.Error("Enter a city name to search.")
        }
        return try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val geoJson = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
            val root = JSONObject(geoJson)
            val results = root.optJSONArray("results")
            if (results == null || results.length() == 0) {
                return WeatherUiState.Error("No city found matching \"$clean\".")
            }
            val hit = results.getJSONObject(0)
            val lat = hit.getDouble("latitude")
            val lon = hit.getDouble("longitude")
            val city = hit.optString("name", clean)
            val admin = hit.optString("admin1", "")
            val country = hit.optString("country", "")
            val label = listOf(city, admin.ifBlank { country }).filter { it.isNotBlank() }.joinToString(", ").uppercase(Locale.getDefault())
            val info = fetchWeatherAndAqi(lat, lon, label)
            WeatherUiState.Ready(info)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed searching weather for city", e)
            WeatherUiState.Error(e.localizedMessage ?: "Failed to fetch weather for $clean.")
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getDeviceCoordinates(context: Context): Pair<Double, Double>? {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val last = suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
            fused.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) cont.resume(loc.latitude to loc.longitude) else cont.resume(null)
                }
                .addOnFailureListener { cont.resume(null) }
        }
        if (last != null) return last

        val cts = CancellationTokenSource()
        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { cts.cancel() }
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) cont.resume(loc.latitude to loc.longitude) else cont.resume(null)
                }
                .addOnFailureListener { cont.resume(null) }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityName(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) return@withContext "%.2f, %.2f".format(lat, lon)
                val geocoder = Geocoder(context, Locale.getDefault())
                val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            cont.resume(list.firstOrNull())
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }
                val parts = listOfNotNull(
                    address?.subLocality?.takeIf { it.isNotBlank() },
                    address?.locality?.takeIf { it.isNotBlank() } ?: address?.subAdminArea?.takeIf { it.isNotBlank() },
                )
                if (parts.isNotEmpty()) parts.joinToString(", ").uppercase(Locale.getDefault())
                else address?.adminArea?.uppercase(Locale.getDefault()) ?: "CURRENT AREA"
            } catch (_: Exception) {
                "CURRENT AREA"
            }
        }

    private suspend fun fetchWeatherAndAqi(lat: Double, lon: Double, locationName: String): WeatherAirInfo {
        val weatherUrl = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,precipitation_probability" +
            "&hourly=temperature_2m,weather_code,precipitation_probability" +
            "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max" +
            "&timezone=auto&forecast_days=2"
        val aqiUrl = "https://air-quality-api.open-meteo.com/v1/air-quality" +
            "?latitude=$lat&longitude=$lon&current=us_aqi&timezone=auto"

        val weatherRaw = withTimeout(15_000L) { httpGet(weatherUrl) }
        val aqiRaw = runCatching { withTimeout(12_000L) { httpGet(aqiUrl) } }.getOrNull()

        val wRoot = JSONObject(weatherRaw)
        val current = wRoot.getJSONObject("current")
        val tempC = current.getDouble("temperature_2m")
        val feelsC = current.optDouble("apparent_temperature", tempC)
        val humidity = current.optInt("relative_humidity_2m", 55)
        val wCode = current.optInt("weather_code", 0)
        val currentTimeStr = current.optString("time", "")

        val daily = wRoot.getJSONObject("daily")
        val highC = daily.getJSONArray("temperature_2m_max").optDouble(0, tempC)
        val lowC = daily.getJSONArray("temperature_2m_min").optDouble(0, tempC)
        val rainMax = daily.optJSONArray("precipitation_probability_max")?.optInt(0, current.optInt("precipitation_probability", 0))
            ?: current.optInt("precipitation_probability", 0)
        val sunrise = daily.optJSONArray("sunrise")?.optString(0, "") ?: ""
        val sunset = daily.optJSONArray("sunset")?.optString(0, "") ?: ""
        val daylight = computeDaylight(sunrise, sunset)

        val hourlyObj = wRoot.getJSONObject("hourly")
        val hTimes = hourlyObj.getJSONArray("time")
        val hTemps = hourlyObj.getJSONArray("temperature_2m")
        val hCodes = hourlyObj.getJSONArray("weather_code")
        val hRain = hourlyObj.optJSONArray("precipitation_probability")

        val startIdx = findClosestHourIndex(hTimes, currentTimeStr)
        val hourlyItems = buildList {
            for (offset in 0 until 6) {
                val idx = startIdx + offset
                if (idx >= hTimes.length()) break
                val timeStr = hTimes.getString(idx)
                val label = if (offset == 0) "Now" else formatHourLabel(timeStr)
                add(
                    HourlyForecastItem(
                        label = label,
                        tempC = hTemps.optDouble(idx, tempC),
                        weatherCode = hCodes.optInt(idx, wCode),
                        rainChancePct = hRain?.optInt(idx, rainMax) ?: rainMax
                    )
                )
            }
        }

        val aqiVal = aqiRaw?.let {
            runCatching { JSONObject(it).getJSONObject("current").optInt("us_aqi", 35) }.getOrNull()
        } ?: 35
        val aqiLabel = when {
            aqiVal <= 50 -> "Good air"
            aqiVal <= 100 -> "Moderate air"
            aqiVal <= 150 -> "Sensitive air"
            else -> "Poor air"
        }

        val conditionLabel = describeWeatherCode(wCode)
        val advisory = buildAdvisory(tempC, humidity, rainMax, wCode, aqiVal)

        return WeatherAirInfo(
            locationName = locationName,
            temperatureC = tempC,
            feelsLikeC = feelsC,
            highC = highC,
            lowC = lowC,
            conditionLabel = conditionLabel,
            weatherCode = wCode,
            humidityPct = humidity,
            nightLowC = lowC,
            rainChancePct = rainMax,
            daylightText = daylight,
            aqiValue = aqiVal,
            aqiLabel = aqiLabel,
            advisory = advisory,
            hourly = hourlyItems
        )
    }

    private suspend fun httpGet(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("Weather service HTTP ${resp.code}")
            }
            resp.body?.string() ?: throw IllegalStateException("Empty weather response")
        }
    }

    private fun findClosestHourIndex(times: org.json.JSONArray, currentIso: String): Int {
        val prefix = currentIso.take(13)
        for (i in 0 until times.length()) {
            if (times.optString(i).startsWith(prefix)) return i
        }
        return 0
    }

    private fun formatHourLabel(iso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val date: Date = parser.parse(iso) ?: return iso.takeLast(5)
            SimpleDateFormat("h a", Locale.US).format(date)
        } catch (_: Exception) {
            iso.takeLast(5)
        }
    }

    private fun computeDaylight(sunriseIso: String, sunsetIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val sr = parser.parse(sunriseIso)
            val ss = parser.parse(sunsetIso)
            if (sr != null && ss != null && ss.after(sr)) {
                val mins = ((ss.time - sr.time) / 60_000L).toInt()
                "${mins / 60}h ${mins % 60}m"
            } else "12h 0m"
        } catch (_: Exception) {
            "12h 0m"
        }
    }

    fun describeWeatherCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Mild"
    }

    private fun buildAdvisory(
        tempC: Double,
        humidity: Int,
        rainPct: Int,
        wCode: Int,
        aqiVal: Int,
    ): String = when {
        aqiVal > 150 -> "Poor air (AQI $aqiVal) — keep breeding pairs, nests & small chicks inside filtered indoor cages."
        humidity >= 75 -> "High humidity ($humidity%) — increase ventilation to prevent nest-box mold and damp egg shells."
        humidity <= 30 -> "Dry air ($humidity% RH) — offer bird baths or light misting so incubating eggs stay hydrated."
        wCode in listOf(61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) || rainPct >= 45 ->
            "Rain likely ($rainPct%) — shield outdoor breeding cages from cold drafts and keep nest boxes dry."
        tempC >= 33.0 -> "High heat (${tempC.roundToInt()}°C) — shade aviaries, refresh cool water twice daily, and pause heavy nesting if panting."
        tempC <= 15.0 -> "Cool weather (${tempC.roundToInt()}°C) — add extra nesting fiber, block night drafts, and check brooder warmth."
        else -> "Great breeding conditions (${tempC.roundToInt()}°C, $humidity% RH) — ideal temperature & humidity for pairing, egg laying, and incubation."
    }
}
