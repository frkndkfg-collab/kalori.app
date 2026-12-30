package com.example.data

import com.example.model.AppLanguage
import com.example.model.MarketResult
import kotlinx.coroutines.CancellationException
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt

class MarketFinderException(
    message: String,
    val isNetworkError: Boolean,
    cause: Throwable? = null
) : Exception(message, cause)

data class GeocodeLocation(
    val latitude: Double,
    val longitude: Double,
    val displayLabel: String
)

/**
 * Fetches real nearby supermarkets from OpenStreetMap (Nominatim + Overpass API).
 * Strictly filters results to ONLY these 7 allowed brands:
 *   BİM, A101, ŞOK, Çağrı, Migros, CarrefourSA, Anpa Gross
 * Preserves the original storefront name from the source in MarketResult.displayName.
 * No API key required, zero fake/mock data.
 */
class MarketFinderService(
    private val client: OkHttpClient = defaultClient
) {
    suspend fun geocodeDistrict(query: String, language: AppLanguage): GeocodeLocation =
        withContext(Dispatchers.IO) {
            val clean = query.trim()
            if (clean.isEmpty()) {
                throw MarketFinderException(
                    message = if (language == AppLanguage.TR) "Lütfen ilçe veya semt adı girin." else "Please enter a district or neighborhood.",
                    isNetworkError = false
                )
            }
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "$NOMINATIM_URL?format=json&limit=1&countrycodes=tr&accept-language=${language.code}&q=$encoded"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .get()
                .build()

            val (code, body) = executeCall(request, language)
            if (code !in 200..299) {
                throw MarketFinderException(
                    message = if (language == AppLanguage.TR) "Konum servisi hatası (HTTP $code)." else "Location lookup error (HTTP $code).",
                    isNetworkError = false
                )
            }
            val array = runCatching { JSONArray(body) }.getOrNull()
            if (array == null || array.length() == 0) {
                throw MarketFinderException(
                    message = if (language == AppLanguage.TR) {
                        "\"$clean\" için konum bulunamadı. Daha net bir ilçe/semt adı yazın."
                    } else {
                        "No location found for \"$clean\". Please enter a more specific district or neighborhood."
                    },
                    isNetworkError = false
                )
            }
            val first = array.getJSONObject(0)
            val lat = first.optString("lat").toDoubleOrNull()
            val lon = first.optString("lon").toDoubleOrNull()
            if (lat == null || lon == null) {
                throw MarketFinderException(
                    message = if (language == AppLanguage.TR) "Geçersiz konum yanıtı." else "Invalid location response.",
                    isNetworkError = false
                )
            }
            val display = first.optString("display_name")
                .split(",")
                .take(2)
                .joinToString(", ") { it.trim() }
                .ifBlank { clean }
            GeocodeLocation(lat, lon, display)
        }

    suspend fun findNearbyMarkets(
        latitude: Double,
        longitude: Double,
        language: AppLanguage,
        radiusMeters: Int = MAX_RADIUS_M
    ): List<MarketResult> = withContext(Dispatchers.IO) {
        val safeRadius = radiusMeters.coerceAtMost(MAX_RADIUS_M)
        val overpassQuery = """
            [out:json][timeout:12];
            (
              nwr["shop"~"^(supermarket|convenience|discount)$"](around:$safeRadius,$latitude,$longitude);
              nwr["brand"~"BİM|BIM|A101|A-101|ŞOK|SOK|Çağrı|Cagri|Migros|Carrefour|Anpa",i](around:$safeRadius,$latitude,$longitude);
              nwr["name"~"^(BİM|BIM|A101|A-101|ŞOK|SOK|Çağrı|Cagri|Migros|Carrefour|Anpa)",i](around:$safeRadius,$latitude,$longitude);
            );
            out center tags 120;
        """.trimIndent()

        var lastHttpCode: Int? = null
        var rawJson: String? = null
        var lastNetworkError: MarketFinderException? = null

        for (endpoint in OVERPASS_ENDPOINTS) {
            val request = Request.Builder()
                .url(endpoint)
                .header("User-Agent", USER_AGENT)
                .post(overpassQuery.toRequestBody(TEXT_MEDIA_TYPE))
                .build()
            try {
                val (code, body) = executeCall(request, language)
                if (code in 200..299) {
                    rawJson = body
                    break
                } else {
                    lastHttpCode = code
                }
            } catch (e: MarketFinderException) {
                if (e.isNetworkError) {
                    lastNetworkError = e
                } else {
                    throw e
                }
            }
        }

        if (rawJson == null) {
            if (lastNetworkError != null) throw lastNetworkError
            throw MarketFinderException(
                message = if (language == AppLanguage.TR) {
                    "Market servisi şu an yanıt vermiyor (HTTP ${lastHttpCode ?: "?"}). Lütfen tekrar deneyin."
                } else {
                    "Market service unavailable right now (HTTP ${lastHttpCode ?: "?"}). Please try again."
                },
                isNetworkError = false
            )
        }

        parseAndFilterMarkets(rawJson, latitude, longitude)
    }

    private fun parseAndFilterMarkets(
        rawJson: String,
        originLat: Double,
        originLon: Double
    ): List<MarketResult> {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return emptyList()
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val candidates = mutableListOf<MarketResult>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue

            val rawName = tags.optString("name").trim()
            val rawBrand = tags.optString("brand").trim()
            val rawOperator = tags.optString("operator").trim()

            val matchedBrand = matchAllowedBrand(rawName, rawBrand, rawOperator) ?: continue

            val center = el.optJSONObject("center")
            val lat = el.optDouble("lat", Double.NaN).takeIf { !it.isNaN() }
                ?: center?.optDouble("lat", Double.NaN)?.takeIf { !it.isNaN() }
                ?: continue
            val lon = el.optDouble("lon", Double.NaN).takeIf { !it.isNaN() }
                ?: center?.optDouble("lon", Double.NaN)?.takeIf { !it.isNaN() }
                ?: continue

            val meters = haversineMeters(originLat, originLon, lat, lon).roundToInt().coerceAtLeast(0)
            // Hard client-side filter: never display any branch beyond MAX_RADIUS_M (1500 m)
            if (meters > MAX_RADIUS_M) continue

            // Preserve original/storefront name from source instead of overwriting with canonical brand name
            val displayLabel = rawName.ifBlank { rawBrand.ifBlank { matchedBrand } }
            val id = "${el.optString("type", "n")}_${el.optLong("id", i.toLong())}"

            candidates.add(
                MarketResult(
                    id = id,
                    brand = matchedBrand,
                    displayName = displayLabel,
                    distanceMeters = meters,
                    latitude = lat,
                    longitude = lon
                )
            )
        }

        // Sort closest-first (from 0 m upward) and deduplicate overlapping OSM entries (< 25m) for same brand
        val sorted = candidates.sortedBy { it.distanceMeters }
        val deduped = mutableListOf<MarketResult>()
        for (item in sorted) {
            val isDuplicate = deduped.any { existing ->
                if (existing.brand != item.brand) return@any false
                haversineMeters(existing.latitude, existing.longitude, item.latitude, item.longitude) < 25.0
            }
            if (!isDuplicate) {
                deduped.add(item)
            }
            if (deduped.size >= MAX_RESULTS) break
        }
        return deduped
    }

    /**
     * Exact Haversine great-circle distance in meters (no lower bound, starts at 0 m).
     */
    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusMeters = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return earthRadiusMeters * c
    }

    /**
     * Strictly accepts ONLY these 7 brands:
     * BİM, A101, ŞOK, Çağrı, Migros, CarrefourSA, Anpa Gross
     * Normalizes casing, Turkish diacritics, and "Market / Express / Jet" suffixes for matching.
     */
    private fun matchAllowedBrand(name: String, brand: String, operator: String): String? {
        val combined = normalizeForMatch("$brand $name $operator")
        if (combined.isBlank()) return null

        return when {
            REGEX_ANPA_GROSS.containsMatchIn(combined) -> "Anpa Gross"
            REGEX_CARREFOUR.containsMatchIn(combined) -> "CarrefourSA"
            REGEX_A101.containsMatchIn(combined) -> "A101"
            REGEX_CAGRI.containsMatchIn(combined) -> "Çağrı"
            REGEX_MIGROS.containsMatchIn(combined) -> "Migros"
            REGEX_BIM.containsMatchIn(combined) -> "BİM"
            REGEX_SOK.containsMatchIn(combined) -> "ŞOK"
            else -> null
        }
    }

    private fun normalizeForMatch(input: String): String =
        input
            .replace('İ', 'i')
            .replace('I', 'i')
            .replace('ı', 'i')
            .replace('Ş', 's')
            .replace('ş', 's')
            .replace('Ç', 'c')
            .replace('ç', 'c')
            .replace('Ğ', 'g')
            .replace('ğ', 'g')
            .replace('Ö', 'o')
            .replace('ö', 'o')
            .replace('Ü', 'u')
            .replace('ü', 'u')
            .lowercase(Locale.ROOT)
            .replace('.', ' ')
            .replace('-', ' ')
            .replace(REGEX_SUFFIXES, " ")
            .replace(REGEX_WHITESPACE, " ")
            .trim()

    private suspend fun executeCall(request: Request, language: AppLanguage): Pair<Int, String> {
        val call = client.newCall(request)
        return try {
            withTimeout(TIMEOUT_MS) {
                suspendCancellableCoroutine<Pair<Int, String>> { continuation ->
                    continuation.invokeOnCancellation { call.cancel() }
                    call.enqueue(object : Callback {
                        override fun onFailure(call: Call, e: IOException) {
                            if (continuation.isActive) {
                                continuation.resumeWithException(e)
                            }
                        }

                        override fun onResponse(call: Call, response: Response) {
                            try {
                                response.use { res ->
                                    val body = res.body?.string().orEmpty()
                                    if (continuation.isActive) {
                                        continuation.resume(res.code to body)
                                    }
                                }
                            } catch (e: IOException) {
                                if (continuation.isActive) {
                                    continuation.resumeWithException(e)
                                }
                            }
                        }
                    })
                }
            }
        } catch (e: CancellationException) {
            call.cancel()
            throw e
        } catch (e: Exception) {
            val isNetwork = e is UnknownHostException ||
                e is ConnectException ||
                e is NoRouteToHostException ||
                e is SocketTimeoutException ||
                e is SSLException ||
                e is IOException
            throw MarketFinderException(
                message = if (language == AppLanguage.TR) {
                    "Opps! İnternet yok veya çekmiyor."
                } else {
                    "Oops! No internet or weak signal."
                },
                isNetworkError = isNetwork,
                cause = e
            )
        }
    }

    companion object {
        const val MAX_RADIUS_M = 1500
        val ALLOWED_BRANDS = listOf("BİM", "A101", "ŞOK", "Çağrı", "Migros", "CarrefourSA", "Anpa Gross")

        private const val NOMINATIM_URL = "https://nominatim.openstreetmap.org/search"
        private val OVERPASS_ENDPOINTS = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter"
        )
        private const val USER_AGENT = "FKaloriAndroid/1.0 (family-nutrition-app)"
        private const val MAX_RESULTS = 40
        private const val TIMEOUT_MS = 14_000L
        private val TEXT_MEDIA_TYPE = "text/plain; charset=utf-8".toMediaType()

        private val REGEX_SUFFIXES = Regex("""\b(market|marketi|marketler|marketleri|supermarket|express|ekspres|jet)\b""")
        private val REGEX_WHITESPACE = Regex("""\s+""")

        private val REGEX_ANPA_GROSS = Regex("""\banpa\s*gross\b|\banpagross\b|\banpa\b""")
        private val REGEX_CARREFOUR = Regex("""\bcarrefour\s*sa\b|\bcarrefour\b""")
        private val REGEX_A101 = Regex("""\ba\s*101\b""")
        private val REGEX_CAGRI = Regex("""\bcagri\b""")
        private val REGEX_MIGROS = Regex("""\bmigros\b""")
        private val REGEX_BIM = Regex("""\bbim\b|\bb\s+i\s+m\b""")
        private val REGEX_SOK = Regex("""\bsok\b|\bsokmarket\b""")

        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .callTimeout(14, TimeUnit.SECONDS)
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(14, TimeUnit.SECONDS)
                .writeTimeout(12, TimeUnit.SECONDS)
                .build()
        }
    }
}
