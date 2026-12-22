package com.drinkcat.app.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.drinkcat.app.domain.LocationFix
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.Charset
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class LocationResolver(private val context: Context) {
    fun resolve(): LocationFix {
        deviceFix()?.let { return it }
        ipFix()?.let { return it }
        return LocationFix(placeLabel = "未知", source = "定位不可用")
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun deviceFix(): LocationFix? {
        if (!hasLocationPermission()) return null
        val location = currentLocation() ?: return null
        val label = reverseGeocode(location.latitude, location.longitude)
            .ifBlank { "当前位置" }
        return LocationFix(
            latitude = location.latitude,
            longitude = location.longitude,
            placeLabel = label,
            source = "设备定位",
        )
    }

    private fun currentLocation(): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val last = lastKnown(manager)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val fresh = requestCurrent(manager)
            if (fresh != null) return fresh
        }
        return last
    }

    private fun lastKnown(manager: LocationManager): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private fun requestCurrent(manager: LocationManager): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val provider = when {
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }
        val executor = Executors.newSingleThreadExecutor()
        return try {
            val future = java.util.concurrent.CompletableFuture<Location?>()
            manager.getCurrentLocation(provider, CancellationSignal(), executor) { location ->
                future.complete(location)
            }
            future.get(4, TimeUnit.SECONDS)
        } catch (_: Exception) {
            null
        } finally {
            executor.shutdownNow()
        }
    }

    private fun reverseGeocode(lat: Double, lon: Double): String {
        androidGeocode(lat, lon)?.let { return it }
        nominatim(lat, lon)?.let { return it }
        bigDataCloud(lat, lon)?.let { return it }
        return ""
    }

    private fun androidGeocode(lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val geocoder = Geocoder(context, Locale.SIMPLIFIED_CHINESE)
            @Suppress("DEPRECATION")
            val list = geocoder.getFromLocation(lat, lon, 1).orEmpty()
            val addr = list.firstOrNull() ?: return@runCatching null
            formatPlace(
                city = addr.locality ?: addr.subAdminArea ?: addr.adminArea,
                district = addr.subLocality,
                region = addr.adminArea,
                country = addr.countryName,
            )
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun nominatim(lat: Double, lon: Double): String? = runCatching {
        val url =
            "https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lon&format=json&accept-language=zh-CN"
        val json = JSONObject(httpGet(url, "DrinkCat-Android/1.0"))
        val address = json.optJSONObject("address") ?: return@runCatching null
        formatPlace(
            city = address.optString("city").ifBlank {
                address.optString("town").ifBlank { address.optString("municipality") }
            },
            district = address.optString("city_district").ifBlank { address.optString("suburb") },
            region = address.optString("state"),
            country = address.optString("country"),
        )
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun bigDataCloud(lat: Double, lon: Double): String? = runCatching {
        val url =
            "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$lat&longitude=$lon&localityLanguage=zh"
        val json = JSONObject(httpGet(url))
        formatPlace(
            city = json.optString("city").ifBlank { json.optString("locality") },
            district = json.optString("locality"),
            region = json.optString("principalSubdivision"),
            country = json.optString("countryName"),
        )
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun ipFix(): LocationFix? {
        pconline()?.let { return it }
        ipWho()?.let { return it }
        return null
    }

    private fun pconline(): LocationFix? = runCatching {
        val raw = httpGetBytes("https://whois.pconline.com.cn/ipJson.jsp?json=true")
        val text = decodePossiblyGbk(raw)
        val json = JSONObject(text)
        val province = json.optString("pro").trim()
        val city = json.optString("city").trim()
        val label = when {
            province.isNotBlank() && city.isNotBlank() && province != city -> "$province$city"
            city.isNotBlank() -> city
            province.isNotBlank() -> province
            else -> ""
        }
        if (label.isBlank()) return@runCatching null
        val coords = geocodeName(city.ifBlank { province })
        LocationFix(
            latitude = coords?.first,
            longitude = coords?.second,
            placeLabel = label,
            source = "IP 定位",
        )
    }.getOrNull()

    private fun ipWho(): LocationFix? = runCatching {
        val json = JSONObject(httpGet("https://ipwho.is/"))
        if (json.optBoolean("success", true).not()) return@runCatching null
        val label = formatPlace(
            city = json.optString("city"),
            district = null,
            region = json.optString("region"),
            country = json.optString("country"),
        ).ifBlank { return@runCatching null }
        LocationFix(
            latitude = json.optDouble("latitude").takeIf { json.has("latitude") },
            longitude = json.optDouble("longitude").takeIf { json.has("longitude") },
            placeLabel = label,
            source = "IP 定位",
        )
    }.getOrNull()

    private fun geocodeName(name: String): Pair<Double, Double>? {
        if (name.isBlank()) return null
        return runCatching {
            val encoded = java.net.URLEncoder.encode(name, "UTF-8")
            val json = JSONObject(
                httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=zh&format=json"),
            )
            val first = json.optJSONArray("results")?.optJSONObject(0) ?: return@runCatching null
            first.getDouble("latitude") to first.getDouble("longitude")
        }.getOrNull()
    }

    private fun formatPlace(
        city: String?,
        district: String?,
        region: String?,
        country: String?,
    ): String {
        val cityName = city?.trim().orEmpty()
        val districtName = district?.trim().orEmpty()
        val regionName = region?.trim().orEmpty()
        val countryName = country?.trim().orEmpty()
        val local = when {
            cityName.isNotBlank() && districtName.isNotBlank() && districtName != cityName &&
                !cityName.contains(districtName) -> "$cityName$districtName"
            cityName.isNotBlank() -> cityName
            regionName.isNotBlank() -> regionName
            else -> ""
        }
        return when {
            local.isNotBlank() && countryName.isNotBlank() && countryName !in listOf("中国", "China", "中华人民共和国") ->
                "$local，$countryName"
            local.isNotBlank() -> local
            countryName.isNotBlank() -> countryName
            else -> ""
        }
    }

    private fun decodePossiblyGbk(raw: ByteArray): String {
        for (charset in listOf("GBK", "GB18030", "UTF-8")) {
            val text = runCatching { String(raw, Charset.forName(charset)) }.getOrNull() ?: continue
            if (text.contains("\"ip\"") || text.contains("pro")) return text
        }
        return String(raw, Charsets.UTF_8)
    }

    private fun httpGet(url: String, userAgent: String = "DrinkCat-Android/1.0"): String =
        String(httpGetBytes(url, userAgent), Charsets.UTF_8)

    private fun httpGetBytes(url: String, userAgent: String = "DrinkCat-Android/1.0"): ByteArray {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("User-Agent", userAgent)
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.use { it.readBytes() } ?: ByteArray(0)
            if (code !in 200..299) error("HTTP $code")
            return body
        } finally {
            conn.disconnect()
        }
    }
}
