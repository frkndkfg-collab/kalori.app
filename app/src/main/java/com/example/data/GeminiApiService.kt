package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.ChatMode
import com.example.model.CoachContext
import com.example.model.NutritionAnalysis
import com.example.model.PantryRecipeResult
import com.example.model.RecipeCatalogItem
import com.example.model.RecipesCatalog
import com.example.model.ScanType
import com.example.ui.components.MediaCaptureHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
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
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class GeminiErrorKind(val labelTr: String, val labelEn: String) {
    API_KEY_MISSING("API Anahtarı Eksik", "API Key Missing"),
    TIMEOUT("Zaman Aşımı (15s Abort)", "Timeout (15s Abort)"),
    NETWORK_DNS("Ağ Hatası (DNS / İnternet Yok)", "Network Error (DNS / Offline)"),
    NETWORK_CONNECTION("Ağ Hatası (Bağlantı / TLS / CORS)", "Network Error (Connection / TLS / CORS)"),
    HTTP_API_ERROR("Gemini API Hatası", "Gemini API Error"),
    RESPONSE_PARSE_ERROR("Yanıt İşleme Hatası", "Response Parse Error"),
    IMAGE_ERROR("Görsel Okuma Hatası", "Image Read Error")
}

class GeminiApiException(
    val kind: GeminiErrorKind,
    val httpStatus: Int? = null,
    val apiStatus: String? = null,
    val requestUrl: String = GeminiApiService.activeEndpointUrl(),
    val modelName: String = GeminiApiService.DEFAULT_MODEL,
    val detail: String,
    val language: AppLanguage = AppLanguage.TR,
    cause: Throwable? = null
) : Exception(
    formatErrorMessage(kind, httpStatus, apiStatus, requestUrl, modelName, detail, language),
    cause
) {
    companion object {
        fun formatErrorMessage(
            kind: GeminiErrorKind,
            httpStatus: Int?,
            apiStatus: String?,
            requestUrl: String,
            modelName: String,
            detail: String,
            language: AppLanguage
        ): String = buildString {
            val isTr = language == AppLanguage.TR
            appendLine(if (isTr) kind.labelTr else kind.labelEn)
            val statusLine = when {
                httpStatus != null && !apiStatus.isNullOrBlank() -> "HTTP $httpStatus ($apiStatus)"
                httpStatus != null -> "HTTP $httpStatus"
                isTr -> "Yok (İstek HTTP yanıtına ulaşamadı)"
                else -> "None (Request did not receive an HTTP response)"
            }
            appendLine(if (isTr) "Durum: $statusLine" else "Status: $statusLine")
            appendLine("Model: $modelName")
            append(if (isTr) "Sebep: $detail" else "Reason: $detail")
        }
    }
}

data class ApiConnectionTestResult(
    val success: Boolean,
    val httpStatus: Int? = null,
    val errorCode: String? = null,
    val message: String
)

/**
 * Single direct Gemini REST client backed by BuildConfig.GEMINI_API_KEY.
 * - No Firebase proxy, no missing backend URL, zero mock/placeholder fallbacks.
 * - Enforces a strict 15-second abort timeout via OkHttp Call cancellation (Android equivalent of AbortController).
 * - Distinguishes API key errors, 15s timeout aborts, DNS/network/TLS failures, and HTTP API errors.
 */
class GeminiApiService(
    val model: String = DEFAULT_MODEL,
    private val client: OkHttpClient = defaultClient
) {
    val endpointUrl: String = buildGenerateContentUrl(model)

    @Volatile
    var byokApiKeyOverride: String = ""

    private fun requireApiKey(language: AppLanguage): String {
        val override = sanitizeApiKey(byokApiKeyOverride)
        val key = if (override.isNotEmpty()) override else sanitizeApiKey(BuildConfig.GEMINI_API_KEY)
        if (key.isEmpty() || key == PLACEHOLDER_KEY) {
            val detail = if (language == AppLanguage.TR) {
                "API anahtarı tanımlı değil. Başlangıç ekranından veya Ayarlar bölümünden kendi anahtarınızı bağlayabilirsiniz; anahtar yoksa yerel planlayıcı ile devam edebilirsiniz."
            } else {
                "API key is not set. Add your own key on the setup screen or in Settings, or continue with the local planner."
            }
            throw GeminiApiException(
                kind = GeminiErrorKind.API_KEY_MISSING,
                requestUrl = endpointUrl,
                modelName = model,
                detail = detail,
                language = language
            )
        }
        return key
    }

    private fun languageReplyInstruction(language: AppLanguage): String = when (language) {
        AppLanguage.TR -> "Yanıtların tamamını Türkçe ver."
        AppLanguage.EN -> "Respond entirely in English."
        AppLanguage.AR -> "Respond entirely in Arabic (العربية) using natural right-to-left phrasing."
        AppLanguage.JA -> "Respond entirely in Japanese (日本語)."
        AppLanguage.ZH -> "Respond entirely in Simplified Chinese (简体中文)."
        AppLanguage.RU -> "Respond entirely in Russian (Русский)."
    }

    suspend fun analyzeLabel(
        context: Context,
        imageUri: Uri,
        gramOverride: Int?,
        language: AppLanguage
    ): NutritionAnalysis {
        val imageBase64 = encodeImageToBase64(context, imageUri, language)
        val langInstruction = languageReplyInstruction(language)
        val unreadableText = if (language == AppLanguage.TR) {
            "Görselden net okunamadı"
        } else {
            "Could not be read clearly from image"
        }
        val gramInstruction = if (gramOverride != null) {
            if (language == AppLanguage.TR) {
                "Kullanıcı gramajı $gramOverride g olarak belirtti. Değerleri bu gramaja göre hesapla."
            } else {
                "The user specified the weight as $gramOverride g. Calculate values for this weight."
            }
        } else {
            if (language == AppLanguage.TR) {
                "Kullanıcı gramaj belirtmedi; etikette görünüyorsa oku, görünmüyorsa '$unreadableText' yaz veya 100 g bazında belirt."
            } else {
                "No weight was entered; read it if visible on the label, otherwise write '$unreadableText' or specify per 100 g."
            }
        }

        val prompt = buildString {
            appendLine("Sen 'F Kalori' uygulamasının dikkatli ve dürüst gıda etiketi analiz asistanısın.")
            appendLine("Bu görsel paketli bir gıdanın İçindekiler ve/veya Besin Değerleri etiketidir.")
            appendLine(langInstruction)
            appendLine(gramInstruction)
            appendLine("Okunamayan hiçbir değeri uydurma; '$unreadableText' olarak belirt.")
            appendLine("JSON alanları: productName, estimatedGram, calories, protein, carbs, fat, sugar, salt, healthScore (0-100 int), scoreReason, featuresAndUsage, consumptionAndRisks, allergensAndUnreadable.")
        }

        val parts = JSONArray()
            .put(JSONObject().put("text", prompt))
            .put(inlineImagePart(imageBase64))

        val payload = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("responseSchema", nutritionSchema())
                    .put("maxOutputTokens", 4096)
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "MINIMAL"))
            )

        val responseText = executeRequest(payload, language)
        return parseNutritionJson(responseText, ScanType.LABEL, null, language)
    }

    suspend fun analyzeMeal(
        context: Context,
        imageUri: Uri,
        gramOverride: Int?,
        hasOil: Boolean,
        language: AppLanguage
    ): NutritionAnalysis {
        val imageBase64 = encodeImageToBase64(context, imageUri, language)
        val langInstruction = languageReplyInstruction(language)
        val unreadableText = if (language == AppLanguage.TR) {
            "Görselden net okunamadı"
        } else {
            "Could not be read clearly from image"
        }
        val gramInstruction = if (gramOverride != null) {
            if (language == AppLanguage.TR) {
                "Kullanıcı tahmini gramajı $gramOverride g olarak belirtti. Hesaplamayı buna göre yap."
            } else {
                "The user specified an estimated weight of $gramOverride g. Calculate values accordingly."
            }
        } else {
            if (language == AppLanguage.TR) {
                "Kullanıcı gramaj belirtmedi; görselden porsiyon ve gramajı gerçekçi biçimde tahmin et."
            } else {
                "No weight was entered; estimate the portion size and weight realistically from the photo."
            }
        }
        val oilInstruction = if (language == AppLanguage.TR) {
            if (hasOil) {
                "ÖNEMLİ: Kullanıcı 'İçinde Yağ Var mı?' anahtarını AÇIK (VAR) olarak seçti. Kalori ve yağ aralığını pişirme yağı/sos ilavesiyle yukarı güncelle ve scoreReason alanında belirt."
            } else {
                "ÖNEMLİ: Kullanıcı 'İçinde Yağ Var mı?' anahtarını KAPALI (YOK) olarak seçti. Yemeği yağsız / hafif kabul ederek kalori ve yağ aralığını buna göre daha düşük hesapla ve scoreReason alanında belirt."
            }
        } else {
            if (hasOil) {
                "IMPORTANT: 'Contains Oil?' is ON (YES). Adjust calories and fat upward for cooking oil/dressing and note this in scoreReason."
            } else {
                "IMPORTANT: 'Contains Oil?' is OFF (NO). Treat the dish as oil-free/light and estimate lower calories and fat accordingly, noting this in scoreReason."
            }
        }

        val prompt = buildString {
            appendLine("Sen 'F Kalori' uygulamasının yemek ve tabak fotoğrafı analiz asistanısın.")
            appendLine(langInstruction)
            appendLine(gramInstruction)
            appendLine(oilInstruction)
            appendLine("Benzer yemekleri ayırt et; belirsiz kısımları uydurma, '$unreadableText' yaz.")
            appendLine("JSON alanları: productName, estimatedGram, calories, protein, carbs, fat, sugar, salt, healthScore (0-100 int), scoreReason, featuresAndUsage, consumptionAndRisks, allergensAndUnreadable.")
        }

        val parts = JSONArray()
            .put(JSONObject().put("text", prompt))
            .put(inlineImagePart(imageBase64))

        val payload = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("responseSchema", nutritionSchema())
                    .put("maxOutputTokens", 4096)
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "MINIMAL"))
            )

        val responseText = executeRequest(payload, language)
        return parseNutritionJson(responseText, ScanType.MEAL, hasOil, language)
    }

    suspend fun sendChatMessage(
        context: Context,
        history: List<ChatMessage>,
        userText: String,
        imageUri: Uri?,
        mode: ChatMode,
        language: AppLanguage,
        coachContext: CoachContext? = null
    ): String {
        if (isCreatorQuestion(userText)) {
            return CREATOR_ANSWER
        }
        val contextLine = coachContext?.let { c ->
            val currentW = c.currentWeightKg?.let { String.format(java.util.Locale.US, "%.1f kg", it) } ?: "henüz girilmedi"
            val targetW = String.format(java.util.Locale.US, "%.1f kg", c.targetWeightKg)
            val workoutPartTr = if (c.todayWorkoutsSummary.isNotBlank()) "bugün yapılan sporlar ${c.todayWorkoutsSummary}, " else ""
            val workoutPartEn = if (c.todayWorkoutsSummary.isNotBlank()) "today workouts ${c.todayWorkoutsSummary}, " else ""
            val programPartTr = if (c.programSummary.isNotBlank()) "aktif program ${c.programSummary}, " else ""
            val programPartEn = if (c.programSummary.isNotBlank()) "active program ${c.programSummary}, " else ""
            if (language == AppLanguage.TR) {
                "Kullanıcının bugünkü güncel verileri: Yenilen kalori ${c.eatenKcal} kcal, yakılan toplam spor ve adım kalorisi ${c.burnedKcal} kcal, ${workoutPartTr}${programPartTr}bugünkü adım ${c.todaySteps} (hedef ${c.stepGoal} adım, tahmini adım kalorisi ${c.stepKcal} kcal), günlük kalori hedefi ${c.calorieGoal} kcal, kalan kalori ${c.remainingKcal} kcal, karbonhidrat ${c.carbsG} gram, protein ${c.proteinG} gram, yağ ${c.fatG} gram, su tüketimi ${c.waterMl} ml, su hedefi ${c.waterGoalMl} ml, oruç durumu ${c.fastingSummary}, mevcut kilo $currentW, hedef kilo $targetW, günlük seri ${c.streakDays} gün. Bu bağlamı kullanarak kişiye özel ve motive edici öneriler ver."
            } else {
                "Today's live user stats: eaten ${c.eatenKcal} kcal, total burned ${c.burnedKcal} kcal, ${workoutPartEn}${programPartEn}steps ${c.todaySteps} of ${c.stepGoal} goal (est. ${c.stepKcal} kcal), daily goal ${c.calorieGoal} kcal, remaining ${c.remainingKcal} kcal, carbs ${c.carbsG} g, protein ${c.proteinG} g, fat ${c.fatG} g, water ${c.waterMl} of ${c.waterGoalMl} ml, fasting ${c.fastingSummary}, current weight $currentW, target weight $targetW, streak ${c.streakDays} days. Give personalized, encouraging advice using these numbers."
            }
        }.orEmpty()
        val identityRule = "Sahibin kim, seni kim yaptı veya seni kim geliştiriyor gibi sorular sorulursa yalnızca \"$CREATOR_ANSWER\" diye yanıt ver, başka hiçbir şey ekleme."
        val scopeRuleTr = "Yalnızca beslenme, kalori, makro dengesi, kilo yönetimi, su tüketimi, aralıklı oruç, spor hareketleri ve kullanıcının programı hakkında konuş. Konu dışı soruları nazikçe sağlık ve program odaklı sohbete geri yönlendir."
        val scopeRuleEn = "Only discuss nutrition, calories, macros, weight management, hydration, fasting, home workouts, and the user's program. Politely redirect off-topic questions back to health and program goals."
        val langReply = languageReplyInstruction(language)
        val systemText = when (mode) {
            ChatMode.CALORIE -> if (language == AppLanguage.TR) {
                "Sen F Kalori uygulamasının Kilo Verme Koçu ve beslenme asistanısın. $identityRule $scopeRuleTr Kalori modundasın: yanıtlarını kalori hesabı, kilo verme stratejisi, makro dengesi, su, program ve oruç düzeni ile gıda etiketi değerlendirmesi odaklı, sade ve pratik ver. $contextLine Görselden okunamayan değerleri uydurma. Tıbbi teşhis koyma.\n$TTS_STYLE_RULES_TR"
            } else {
                "You are F Kalori Weight Loss Coach in calorie mode. $langReply If asked who owns, made, or develops you, answer strictly: \"$CREATOR_ANSWER\". $scopeRuleEn Focus on calorie budget, weight loss coaching, macros, hydration, fasting schedule, program, and food labels. $contextLine Write plain natural speech with zero markdown symbols, dashes, slashes, underscores, hashes, asterisks, or emojis."
            }
            ChatMode.RECIPE -> if (language == AppLanguage.TR) {
                "Sen F Kalori uygulamasının Kilo Verme Koçu ve mutfak tarif asistanısın. $identityRule $scopeRuleTr Tarif modundasın: yanıtlarını malzeme bazlı pratik ve dengeli tarifler, net ölçüler ve adım adım kolay hazırlama talimatları odaklı ver. $contextLine Süre ve porsiyon bilgisini ekle; gerekirse sonda kısa bir kalori notu düş.\n$TTS_STYLE_RULES_TR"
            } else {
                "You are F Kalori Weight Loss Coach in recipe mode. $langReply If asked who owns, made, or develops you, answer strictly: \"$CREATOR_ANSWER\". $scopeRuleEn Focus on practical balanced recipes with clear measurements and step by step instructions. $contextLine Write plain natural speech with zero markdown symbols, dashes, slashes, underscores, hashes, asterisks, or emojis."
            }
        }

        val contents = JSONArray()
        history
            .filter {
                !it.isError &&
                    !it.id.startsWith("greeting_")
            }
            .takeLast(10)
            .forEach { msg ->
                contents.put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "model")
                        .put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                )
            }

        val latestParts = JSONArray().put(JSONObject().put("text", userText))
        if (imageUri != null) {
            val base64 = encodeImageToBase64(context, imageUri, language)
            latestParts.put(inlineImagePart(base64))
        }
        contents.put(JSONObject().put("role", "user").put("parts", latestParts))

        val payload = JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemText)))
            )
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject()
                    .put("maxOutputTokens", 1024)
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "MINIMAL"))
            )

        return cleanForTts(executeRequest(payload, language))
    }

    suspend fun findRecipeFromPantry(
        ingredients: List<String>,
        language: AppLanguage
    ): PantryRecipeResult {
        val listText = ingredients.joinToString(", ")
        val isTr = language == AppLanguage.TR
        val impossibleMsg = if (isTr) {
            "Bu malzemelerle anlamlı bir yemek yapılamıyor maalesef."
        } else {
            "Unfortunately, no meaningful dish can be made with only these ingredients."
        }
        val prompt = if (isTr) {
            buildString {
                appendLine("Sen 'F Kalori' uygulamasının dürüst ve pratik mutfak asistanısın.")
                appendLine("Dolaptaki mevcut malzemeler: $listText")
                appendLine("KATI KURAL:")
                appendLine("1. Yalnızca yukarıdaki malzemelerle (tuz, karabiber ve su hariç başka hiçbir ana malzeme varsaymadan) mantıklı, yenilebilir ve gerçek bir yemek yapılabiliyorsa:")
                appendLine("   - canMakeRecipe: true")
                appendLine("   - recipeTitle: Yemeğin adı")
                appendLine("   - recipeContent: Net ölçüler ve adım adım yapılış")
                appendLine("   - optionalExtras: boş string \"\"")
                appendLine("2. Eğer bu malzemelerle tek başına anlamlı bir yemek yapılamıyorsa (ör. sadece domates ve pancar gibi uyumsuz/yetersiz ikiliyse):")
                appendLine("   - canMakeRecipe: false")
                appendLine("   - recipeTitle: \"Yemek Yapılamıyor\"")
                appendLine("   - recipeContent: Tam olarak şu cümleyi yaz: \"$impossibleMsg\"")
                appendLine("   - optionalExtras: İsteğe bağlı eklenebilecek en fazla 1-2 temel malzeme ve bunlarla nasıl anlamlı bir yemek çıkacağının kısa notu.")
                appendLine("Yanıtını mutlaka yalnızca belirtilen JSON şemasıyla ve Türkçe ver.")
                appendLine(TTS_STYLE_RULES_TR)
            }
        } else {
            buildString {
                appendLine("You are the honest, practical kitchen assistant in 'F Kalori'.")
                appendLine(languageReplyInstruction(language))
                appendLine("Available pantry ingredients: $listText")
                appendLine("STRICT RULE:")
                appendLine("1. ONLY if a sensible, real, edible dish can be made using solely the ingredients above (assuming only water, salt, and pepper):")
                appendLine("   - canMakeRecipe: true")
                appendLine("   - recipeTitle: Dish name")
                appendLine("   - recipeContent: Exact measurements and step-by-step preparation")
                appendLine("   - optionalExtras: empty string \"\"")
                appendLine("2. If no meaningful dish can be made with these ingredients alone:")
                appendLine("   - canMakeRecipe: false")
                appendLine("   - recipeTitle: \"No Dish Possible\"")
                appendLine("   - recipeContent: Write this exact sentence: \"$impossibleMsg\"")
                appendLine("   - optionalExtras: Brief note suggesting 1-2 optional staple ingredients that could turn these into a real dish.")
                appendLine("Respond strictly using the JSON schema in English.")
            }
        }

        val payload = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("responseSchema", pantryRecipeSchema())
                    .put("maxOutputTokens", 1200)
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "MINIMAL"))
            )

        val responseText = executeRequest(payload, language)
        return parsePantryRecipeJson(responseText, impossibleMsg, language)
    }

    suspend fun generateRecipeSteps(
        item: RecipeCatalogItem,
        language: AppLanguage
    ): List<String> {
        if (item.aiSteps.isNotEmpty()) {
            return item.aiSteps.map { cleanForTts(it) }.filter { it.isNotBlank() }
        }
        val activeKey = sanitizeApiKey(byokApiKeyOverride).ifEmpty { sanitizeApiKey(BuildConfig.GEMINI_API_KEY) }
        if (activeKey.isEmpty() || activeKey == PLACEHOLDER_KEY) {
            return RecipesCatalog.generateAiStepsLocally(item)
        }
        val langInstruction = languageReplyInstruction(language)
        val prompt = buildString {
            appendLine("Sen F Kalori uygulamasının pratik mutfak asistanısın.")
            appendLine(langInstruction)
            appendLine("Yemek: ${item.title}")
            appendLine("Malzemeler: ${item.ingredients}")
            appendLine("Yaklaşık değerler: ${item.calories} kcal, ${item.proteinG} g protein, ${item.carbsG} g karbonhidrat, ${item.fatG} g yağ.")
            appendLine("Bu yemeğin evde kolay ve sağlıklı yapılış adımlarını 4 veya 5 kısa satır halinde yaz.")
            appendLine(TTS_STYLE_RULES_TR)
        }
        val payload = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("maxOutputTokens", 512)
                    .put("thinkingConfig", JSONObject().put("thinkingLevel", "MINIMAL"))
            )
        return try {
            val raw = executeRequest(payload, language)
            val lines = raw.lines()
                .map { cleanForTts(it).trim() }
                .filter { it.length >= 8 }
                .take(6)
            lines.ifEmpty { RecipesCatalog.generateAiStepsLocally(item) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            RecipesCatalog.generateAiStepsLocally(item)
        }
    }

    private fun parsePantryRecipeJson(
        rawText: String,
        impossibleMsg: String,
        language: AppLanguage
    ): PantryRecipeResult {
        val json = try {
            JSONObject(rawText)
        } catch (e: Exception) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                requestUrl = endpointUrl,
                modelName = model,
                detail = "Tarif JSON ayrıştırılamadı: ${e.message} | Yanıt: ${rawText.take(240)}",
                language = language,
                cause = e
            )
        }
        val canMake = json.optBoolean("canMakeRecipe", false)
        val rawTitle = cleanForTts(json.optString("recipeTitle").trim())
        val rawContent = cleanForTts(json.optString("recipeContent").trim())
        val rawExtras = cleanForTts(json.optString("optionalExtras").trim())

        return if (canMake) {
            PantryRecipeResult(
                canMakeRecipe = true,
                recipeTitle = rawTitle.ifBlank { if (language == AppLanguage.TR) "Önerilen Tarif" else "Suggested Recipe" },
                recipeContent = rawContent,
                optionalExtras = rawExtras
            )
        } else {
            PantryRecipeResult(
                canMakeRecipe = false,
                recipeTitle = rawTitle.ifBlank { if (language == AppLanguage.TR) "Yemek Yapılamıyor" else "No Dish Possible" },
                recipeContent = impossibleMsg,
                optionalExtras = rawExtras
            )
        }
    }

    private fun pantryRecipeSchema(): JSONObject = JSONObject()
        .put("type", "OBJECT")
        .put(
            "properties",
            JSONObject()
                .put("canMakeRecipe", JSONObject().put("type", "BOOLEAN"))
                .put("recipeTitle", JSONObject().put("type", "STRING"))
                .put("recipeContent", JSONObject().put("type", "STRING"))
                .put("optionalExtras", JSONObject().put("type", "STRING"))
        )
        .put(
            "required",
            JSONArray()
                .put("canMakeRecipe")
                .put("recipeTitle")
                .put("recipeContent")
                .put("optionalExtras")
        )

    private suspend fun executeRequest(payload: JSONObject, language: AppLanguage): String =
        withContext(Dispatchers.IO) {
            val apiKey = requireApiKey(language)
            val requestBody = payload.toString().toRequestBody(JSON_MEDIA_TYPE)
            val request = Request.Builder()
                .url(endpointUrl)
                .addHeader("x-goog-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            val call = client.newCall(request)

            try {
                // Equivalent to AbortController with a strict 15-second abort deadline.
                val (httpCode, rawBody) = withTimeout(REQUEST_TIMEOUT_MS) {
                    suspendCancellableCoroutine<Pair<Int, String>> { continuation ->
                        continuation.invokeOnCancellation {
                            call.cancel()
                        }
                        call.enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                                if (continuation.isActive) {
                                    continuation.resumeWithException(e)
                                }
                            }

                            override fun onResponse(call: Call, response: Response) {
                                try {
                                    response.use { res ->
                                        val bodyString = res.body?.string().orEmpty()
                                        if (continuation.isActive) {
                                            continuation.resume(res.code to bodyString)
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

                if (httpCode !in 200..299) {
                    throw buildHttpApiException(httpCode, rawBody, language)
                }
                extractTextFromResponse(rawBody, language)
            } catch (e: TimeoutCancellationException) {
                call.cancel()
                throw GeminiApiException(
                    kind = GeminiErrorKind.TIMEOUT,
                    requestUrl = endpointUrl,
                    modelName = model,
                    detail = if (language == AppLanguage.TR) {
                        "İstek ${REQUEST_TIMEOUT_SECONDS} saniye içinde yanıt vermedi ve iptal edildi (Abort). İnternet bağlantısını, VPN/güvenlik duvarını veya model erişimini kontrol edin."
                    } else {
                        "Request aborted after ${REQUEST_TIMEOUT_SECONDS} seconds without a response. Check internet connection, VPN/firewall, or model availability."
                    },
                    language = language,
                    cause = e
                )
            } catch (e: CancellationException) {
                call.cancel()
                throw e
            } catch (e: GeminiApiException) {
                throw e
            } catch (e: UnknownHostException) {
                throw GeminiApiException(
                    kind = GeminiErrorKind.NETWORK_DNS,
                    requestUrl = endpointUrl,
                    modelName = model,
                    detail = if (language == AppLanguage.TR) {
                        "Sunucu adı çözümlenemedi (${e.message ?: "UnknownHostException"}). Cihazın internet bağlantısını veya DNS ayarlarını kontrol edin."
                    } else {
                        "DNS lookup failed (${e.message ?: "UnknownHostException"}). Check device internet connectivity or DNS settings."
                    },
                    language = language,
                    cause = e
                )
            } catch (e: SocketTimeoutException) {
                throw GeminiApiException(
                    kind = GeminiErrorKind.TIMEOUT,
                    requestUrl = endpointUrl,
                    modelName = model,
                    detail = if (language == AppLanguage.TR) {
                        "Soket ${REQUEST_TIMEOUT_SECONDS} saniyede zaman aşımına uğradı (${e.message ?: "SocketTimeoutException"})."
                    } else {
                        "Socket timed out after ${REQUEST_TIMEOUT_SECONDS} seconds (${e.message ?: "SocketTimeoutException"})."
                    },
                    language = language,
                    cause = e
                )
            } catch (e: InterruptedIOException) {
                throw GeminiApiException(
                    kind = GeminiErrorKind.TIMEOUT,
                    requestUrl = endpointUrl,
                    modelName = model,
                    detail = if (language == AppLanguage.TR) {
                        "İstek ${REQUEST_TIMEOUT_SECONDS}s limitinde kesildi (${e.message ?: "InterruptedIOException"})."
                    } else {
                        "Request interrupted at ${REQUEST_TIMEOUT_SECONDS}s limit (${e.message ?: "InterruptedIOException"})."
                    },
                    language = language,
                    cause = e
                )
            } catch (e: Exception) {
                val isConnectionOrTls = e is ConnectException || e is NoRouteToHostException || e is SSLException || e is IOException
                throw GeminiApiException(
                    kind = if (isConnectionOrTls) GeminiErrorKind.NETWORK_CONNECTION else GeminiErrorKind.HTTP_API_ERROR,
                    requestUrl = endpointUrl,
                    modelName = model,
                    detail = "${e::class.java.simpleName}: ${e.message ?: "Ağ/bağlantı hatası"}",
                    language = language,
                    cause = e
                )
            }
        }

    private fun buildHttpApiException(
        httpCode: Int,
        rawBody: String,
        language: AppLanguage
    ): GeminiApiException {
        var apiStatus: String? = null
        val detail: String = try {
            val json = JSONObject(rawBody)
            val error = json.optJSONObject("error")
            if (error != null) {
                apiStatus = error.optString("status").takeIf { it.isNotBlank() }
                error.optString("message").takeIf { it.isNotBlank() } ?: rawBody.take(400)
            } else {
                rawBody.ifBlank { "Boş HTTP hata gövdesi" }.take(400)
            }
        } catch (_: Exception) {
            rawBody.ifBlank { "Boş HTTP hata gövdesi" }.take(400)
        }

        return GeminiApiException(
            kind = GeminiErrorKind.HTTP_API_ERROR,
            httpStatus = httpCode,
            apiStatus = apiStatus,
            requestUrl = endpointUrl,
            modelName = model,
            detail = detail,
            language = language
        )
    }

    private fun extractTextFromResponse(rawBody: String, language: AppLanguage): String {
        if (rawBody.isBlank()) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                requestUrl = endpointUrl,
                modelName = model,
                detail = if (language == AppLanguage.TR) "API 200 döndü ancak gövde boş." else "API returned 200 with an empty body.",
                language = language
            )
        }
        val json = try {
            JSONObject(rawBody)
        } catch (e: Exception) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                requestUrl = endpointUrl,
                modelName = model,
                detail = "JSON parse error: ${e.message} | Body: ${rawBody.take(240)}",
                language = language,
                cause = e
            )
        }

        val blockReason = json.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        if (blockReason.isNotBlank()) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                apiStatus = blockReason,
                requestUrl = endpointUrl,
                modelName = model,
                detail = if (language == AppLanguage.TR) {
                    "İstek Gemini tarafından engellendi (blockReason: $blockReason)."
                } else {
                    "Request blocked by Gemini (blockReason: $blockReason)."
                },
                language = language
            )
        }

        val candidates = json.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                requestUrl = endpointUrl,
                modelName = model,
                detail = if (language == AppLanguage.TR) {
                    "Gemini yanıt üretmedi (candidates boş)."
                } else {
                    "Gemini returned no candidates."
                },
                language = language
            )
        }

        val firstCandidate = candidates.getJSONObject(0)
        val finishReason = firstCandidate.optString("finishReason").orEmpty()
        val parts = firstCandidate.optJSONObject("content")?.optJSONArray("parts")
        val textBuilder = StringBuilder()
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val partObj = parts.optJSONObject(i) ?: continue
                if (partObj.optBoolean("thought", false)) continue
                val chunk = partObj.optString("text", "")
                if (chunk.isNotEmpty()) textBuilder.append(chunk)
            }
        }

        val result = textBuilder.toString().trim()
        if (result.isEmpty()) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                apiStatus = finishReason.takeIf { it.isNotBlank() },
                requestUrl = endpointUrl,
                modelName = model,
                detail = if (language == AppLanguage.TR) {
                    "Gemini boş metin döndürdü${if (finishReason.isNotBlank()) " (finishReason: $finishReason)" else ""}."
                } else {
                    "Gemini returned empty text${if (finishReason.isNotBlank()) " (finishReason: $finishReason)" else ""}."
                },
                language = language
            )
        }
        return result
    }

    private fun parseNutritionJson(
        rawText: String,
        type: ScanType,
        oilIncluded: Boolean?,
        language: AppLanguage
    ): NutritionAnalysis {
        val json = try {
            JSONObject(rawText)
        } catch (e: Exception) {
            throw GeminiApiException(
                kind = GeminiErrorKind.RESPONSE_PARSE_ERROR,
                httpStatus = 200,
                requestUrl = endpointUrl,
                modelName = model,
                detail = "Analiz JSON ayrıştırılamadı: ${e.message} | Yanıt: ${rawText.take(240)}",
                language = language,
                cause = e
            )
        }
        val unreadable = if (language == AppLanguage.TR) "Görselden net okunamadı" else "Could not be read clearly"
        return NutritionAnalysis(
            type = type,
            productName = cleanForTts(json.optString("productName").ifBlank { unreadable }),
            estimatedGram = json.optString("estimatedGram").ifBlank { unreadable },
            calories = json.optString("calories").ifBlank { unreadable },
            protein = json.optString("protein").ifBlank { unreadable },
            carbs = json.optString("carbs").ifBlank { unreadable },
            fat = json.optString("fat").ifBlank { unreadable },
            sugar = json.optString("sugar").ifBlank { unreadable },
            salt = json.optString("salt").ifBlank { unreadable },
            healthScore = json.optInt("healthScore", 0).coerceIn(0, 100),
            scoreReason = cleanForTts(json.optString("scoreReason").ifBlank { unreadable }),
            featuresAndUsage = cleanForTts(json.optString("featuresAndUsage").ifBlank { unreadable }),
            consumptionAndRisks = cleanForTts(json.optString("consumptionAndRisks").ifBlank { unreadable }),
            allergensAndUnreadable = cleanForTts(json.optString("allergensAndUnreadable").ifBlank { unreadable }),
            oilIncluded = oilIncluded
        )
    }

    private suspend fun encodeImageToBase64(
        context: Context,
        uri: Uri,
        language: AppLanguage
    ): String = withContext(Dispatchers.IO) {
        val bitmap = MediaCaptureHelper.decodeScaledBitmap(context, uri, MAX_IMAGE_DIM)
            ?: throw GeminiApiException(
                kind = GeminiErrorKind.IMAGE_ERROR,
                requestUrl = endpointUrl,
                modelName = model,
                detail = if (language == AppLanguage.TR) {
                    "Seçilen fotoğraf okunamadı. Lütfen başka bir görsel deneyin."
                } else {
                    "Could not decode the selected photo. Please try another image."
                },
                language = language
            )
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }

    private fun inlineImagePart(base64Data: String): JSONObject =
        JSONObject().put(
            "inline_data",
            JSONObject()
                .put("mime_type", "image/jpeg")
                .put("data", base64Data)
        )

    private fun nutritionSchema(): JSONObject = JSONObject()
        .put("type", "OBJECT")
        .put(
            "properties",
            JSONObject()
                .put("productName", JSONObject().put("type", "STRING"))
                .put("estimatedGram", JSONObject().put("type", "STRING"))
                .put("calories", JSONObject().put("type", "STRING"))
                .put("protein", JSONObject().put("type", "STRING"))
                .put("carbs", JSONObject().put("type", "STRING"))
                .put("fat", JSONObject().put("type", "STRING"))
                .put("sugar", JSONObject().put("type", "STRING"))
                .put("salt", JSONObject().put("type", "STRING"))
                .put("healthScore", JSONObject().put("type", "INTEGER"))
                .put("scoreReason", JSONObject().put("type", "STRING"))
                .put("featuresAndUsage", JSONObject().put("type", "STRING"))
                .put("consumptionAndRisks", JSONObject().put("type", "STRING"))
                .put("allergensAndUnreadable", JSONObject().put("type", "STRING"))
        )
        .put(
            "required",
            JSONArray()
                .put("productName")
                .put("estimatedGram")
                .put("calories")
                .put("protein")
                .put("carbs")
                .put("fat")
                .put("sugar")
                .put("salt")
                .put("healthScore")
                .put("scoreReason")
                .put("featuresAndUsage")
                .put("consumptionAndRisks")
                .put("allergensAndUnreadable")
        )

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
        const val REQUEST_TIMEOUT_SECONDS = 15L
        const val REQUEST_TIMEOUT_MS = 15_000L
        private const val PLACEHOLDER_KEY = "MY_GEMINI_API_KEY"
        private const val MAX_IMAGE_DIM = 1024
        private const val JPEG_QUALITY = 82
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        const val CREATOR_ANSWER = "frkndkfg tarafından geliştiriliyorum"

        private const val TTS_STYLE_RULES_TR =
            "Yanıtların doğrudan sesli okuma ile okunacağı için biçimlendirme sembollerini kesinlikle kullanma. " +
                "Yıldız, kare, alt çizgi, tire, eğik çizgi, ters eğik çizgi, madde işareti sembolleri, backtick, emoji, tırnak zincirleri, parantezli kod blokları veya bağlantı adresleri kesinlikle yasaktır. " +
                "Düz, doğal ve akıcı Türkçe cümleler kur. " +
                "Liste gerekiyorsa sembol yerine Birincisi, İkincisi gibi ifadeler veya sade satır atlamaları kullan. " +
                "Vurgu için büyük harf veya yıldız kullanma; kelime seçimiyle vurgula. " +
                "Uygun uzunlukta, net ve konuşma diline yakın yanıtlar ver."

        private val URL_REGEX = Regex("""https?://\S+""")
        private val MULTI_SPACE_REGEX = Regex("""[ \t]{2,}""")
        private val MULTI_NEWLINE_REGEX = Regex("""\n{3,}""")
        private val LINE_BULLET_REGEX = Regex("""(?m)^[ \t]*[-•▪▶*#]+[ \t]*""")

        private fun stripEmojis(input: String): String {
            val sb = StringBuilder(input.length)
            var i = 0
            while (i < input.length) {
                val cp = input.codePointAt(i)
                val charCount = Character.charCount(cp)
                val type = Character.getType(cp)
                val isEmojiRange =
                    cp in 0x1F000..0x1FAFF ||
                        cp in 0x2600..0x27BF ||
                        cp in 0x2300..0x23FF ||
                        cp == 0xFE0F ||
                        cp == 0x200D
                val isDisallowedCategory =
                    type == Character.OTHER_SYMBOL.toInt() ||
                        type == Character.SURROGATE.toInt()
                if (!isEmojiRange && !isDisallowedCategory) {
                    sb.appendCodePoint(cp)
                }
                i += charCount
            }
            return sb.toString()
        }

        fun isCreatorQuestion(raw: String): Boolean {
            val normalized = raw
                .lowercase(java.util.Locale("tr", "TR"))
                .replace("ı", "i")
                .replace("ğ", "g")
                .replace("ş", "s")
                .replace("ç", "c")
                .replace("ö", "o")
                .replace("ü", "u")
                .replace(Regex("[^a-z0-9 ]"), " ")
                .replace(MULTI_SPACE_REGEX, " ")
                .trim()
            val triggers = listOf(
                "sahibin kim",
                "senin sahibin kim",
                "seni kim yapti",
                "kim yapti seni",
                "seni kim gelistiriyor",
                "seni kim gelistirdi",
                "kim gelistiriyor",
                "kim gelistirdi",
                "gelistiricin kim",
                "yapimcin kim",
                "yaraticin kim",
                "seni kim olusturdu",
                "who made you",
                "who developed you",
                "who owns you",
                "who is your owner",
                "who created you",
                "your developer"
            )
            return triggers.any { normalized.contains(it) }
        }

        /**
         * Removes markdown/TTS-unfriendly symbols (*, #, _, /, \, -, bullets, backticks, URLs, emojis)
         * so displayed AI text and Turkish TTS playback stay clean and natural.
         */
        fun cleanForTts(raw: String): String {
            if (raw.isBlank()) return raw
            return stripEmojis(raw)
                .replace(URL_REGEX, " ")
                .replace("```", " ")
                .replace("`", "")
                .replace(LINE_BULLET_REGEX, "")
                .replace("*", "")
                .replace("#", "")
                .replace("_", " ")
                .replace("//", " ")
                .replace("/", " ")
                .replace("\\", " ")
                .replace("•", "")
                .replace("▪", "")
                .replace("▶", "")
                .replace("—", " ")
                .replace("–", " ")
                .replace("-", " ")
                .lines()
                .joinToString("\n") { line ->
                    line.trim().replace(MULTI_SPACE_REGEX, " ")
                }
                .replace(MULTI_NEWLINE_REGEX, "\n\n")
                .trim()
        }

        suspend fun testApiKeyConnection(
            rawKey: String,
            language: AppLanguage,
            model: String = DEFAULT_MODEL,
            client: OkHttpClient = defaultClient
        ): ApiConnectionTestResult = withContext(Dispatchers.IO) {
            val isTr = language == AppLanguage.TR
            val cleanKey = sanitizeApiKey(rawKey)
            if (cleanKey.isEmpty() || cleanKey == PLACEHOLDER_KEY) {
                return@withContext ApiConnectionTestResult(
                    success = false,
                    errorCode = "KEY_EMPTY",
                    message = if (isTr) "Lütfen geçerli bir Gemini API anahtarı yapıştırın."
                    else "Please paste a valid Gemini API key."
                )
            }
            if (cleanKey.length < 16 || cleanKey.contains("...")) {
                return@withContext ApiConnectionTestResult(
                    success = false,
                    errorCode = "KEY_FORMAT",
                    message = if (isTr) "Anahtar eksik veya kırık görünüyor. Lütfen tamamını kopyalayın."
                    else "Key looks incomplete or truncated. Please copy the full key."
                )
            }
            val url = buildGenerateContentUrl(model)
            if (!isValidEndpointUrl(url)) {
                return@withContext ApiConnectionTestResult(
                    success = false,
                    errorCode = "ENDPOINT_INVALID",
                    message = if (isTr) "Bağlantı adresi doğrulanamadı."
                    else "Endpoint could not be validated."
                )
            }
            val payload = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", "OK")))
                    )
                )
                .put("generationConfig", JSONObject().put("maxOutputTokens", 8))
            val request = Request.Builder()
                .url(url)
                .addHeader("x-goog-api-key", cleanKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()
            val call = client.newCall(request)
            try {
                val (code, body) = withTimeout(REQUEST_TIMEOUT_MS) {
                    suspendCancellableCoroutine<Pair<Int, String>> { cont ->
                        cont.invokeOnCancellation { call.cancel() }
                        call.enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                                if (cont.isActive) cont.resumeWithException(e)
                            }
                            override fun onResponse(call: Call, response: Response) {
                                response.use { res ->
                                    val txt = runCatching { res.body?.string().orEmpty() }.getOrDefault("")
                                    if (cont.isActive) cont.resume(res.code to txt)
                                }
                            }
                        })
                    }
                }
                if (code in 200..299) {
                    ApiConnectionTestResult(
                        success = true,
                        httpStatus = code,
                        errorCode = "OK",
                        message = if (isTr) "Bağlantı başarılı. Yapay zeka özellikleri hazır."
                        else "Connection verified. AI features are ready."
                    )
                } else {
                    val statusTag = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("status").orEmpty()
                    }.getOrDefault("").ifBlank { "HTTP_$code" }
                    val reason = when (code) {
                        400 -> if (isTr) "Geçersiz anahtar veya istek ($statusTag)." else "Invalid key or request ($statusTag)."
                        401, 403 -> if (isTr) "Yetki reddedildi ($statusTag). Anahtarı kontrol edin." else "Access denied ($statusTag). Check your key."
                        404 -> if (isTr) "Model bulunamadı ($statusTag)." else "Model unavailable ($statusTag)."
                        429 -> if (isTr) "İstek kotası dolu ($statusTag). Biraz sonra deneyin." else "Rate limit reached ($statusTag). Try again shortly."
                        else -> if (isTr) "Sunucu hatası ($statusTag)." else "Server error ($statusTag)."
                    }
                    ApiConnectionTestResult(
                        success = false,
                        httpStatus = code,
                        errorCode = statusTag,
                        message = reason
                    )
                }
            } catch (_: TimeoutCancellationException) {
                call.cancel()
                ApiConnectionTestResult(
                    success = false,
                    errorCode = "TIMEOUT",
                    message = if (isTr) "Zaman aşımı. İnternet bağlantısını kontrol edip tekrar deneyin."
                    else "Request timed out. Check internet connection and retry."
                )
            } catch (_: UnknownHostException) {
                ApiConnectionTestResult(
                    success = false,
                    errorCode = "DNS_OFFLINE",
                    message = if (isTr) "İnternet veya DNS bağlantısı yok. Yerel planlayıcı hazır."
                    else "No internet or DNS connection. Local planner stays ready."
                )
            } catch (e: Exception) {
                ApiConnectionTestResult(
                    success = false,
                    errorCode = e::class.java.simpleName.uppercase(),
                    message = if (isTr) "Bağlantı kurulamadı (${e::class.java.simpleName}). Yerel motor kullanılabilir."
                    else "Could not connect (${e::class.java.simpleName}). Local engine remains available."
                )
            }
        }

        fun localRuleBasedFallback(
            userText: String,
            language: AppLanguage,
            coachContext: CoachContext?
        ): String {
            if (isCreatorQuestion(userText)) return CREATOR_ANSWER
            val isTr = language == AppLanguage.TR
            val eaten = coachContext?.eatenKcal ?: 0
            val goal = coachContext?.calorieGoal ?: 2000
            val rem = coachContext?.remainingKcal ?: (goal - eaten)
            val water = coachContext?.waterMl ?: 0
            val waterGoal = coachContext?.waterGoalMl ?: 2500
            val lower = userText.lowercase(java.util.Locale.ROOT)
            val matchedRecipe = RecipesCatalog.ALL_RECIPES
                .sortedByDescending { it.title.length }
                .firstOrNull { lower.contains(it.title.lowercase(java.util.Locale.ROOT)) }
            val raw = when {
                matchedRecipe != null && (lower.contains("nasıl") || lower.contains("püf") || lower.contains("tarif") || lower.contains("yapılış") || lower.contains("tip") || lower.contains("recipe")) ->
                    RecipesCatalog.generateCoachTipLocally(matchedRecipe)
                lower.contains("su") || lower.contains("water") -> if (isTr) {
                    "Yerel koç notu: Bugün $water ml su ekledin, hedefin $waterGoal ml. İhtiyacın kadar serbestçe su eklemeye devam edebilirsin."
                } else {
                    "Local coach note: You logged $water ml today toward $waterGoal ml. Feel free to log as much water as you need."
                }
                lower.contains("spor") || lower.contains("workout") || lower.contains("hareket") -> if (isTr) {
                    "Yerel koç notu: Günlük programında aynı hareket art arda gelmez. Bugün enerjine göre kısa bir yürüyüş veya esneme ile başlayıp yaptığın süre kadar kalori düşebilirsin."
                } else {
                    "Local coach note: Your daily sequence avoids back to back repeats. Start at your own pace and log only your exact active minutes."
                }
                else -> if (isTr) {
                    "Yerel planlayıcı devrede. Bugün $eaten kcal aldın, hedefin $goal kcal, kalan $rem kcal. Kendi Gemini API anahtarını Ayarlar bölümünden bağladığında canlı sohbet de açılır."
                } else {
                    "Local planner active. Today you ate $eaten kcal out of $goal kcal with $rem kcal remaining. Connect your own Gemini API key in Settings anytime for live AI chat."
                }
            }
            return cleanForTts(raw)
        }

        fun sanitizeApiKey(raw: String): String = raw
            .trim()
            .trim('"', '\'')
            .replace(Regex("""[\s\r\n\t]+"""), "")

        fun buildGenerateContentUrl(model: String = DEFAULT_MODEL): String {
            val cleanBase = BASE_URL
                .trim()
                .replace("...", "")
                .trimEnd('/')
            val cleanModel = model
                .trim()
                .replace("...", "")
                .replace(Regex("""/+"""), "")
                .ifBlank { DEFAULT_MODEL }
            val path = "/models/$cleanModel:generateContent".replace(Regex("""/{2,}"""), "/")
            return "$cleanBase$path"
        }

        fun isValidEndpointUrl(url: String): Boolean {
            if (!url.startsWith("https://")) return false
            if (url.contains("...") || url.contains(" ")) return false
            val afterScheme = url.removePrefix("https://")
            return !afterScheme.contains("//") && afterScheme.contains(":generateContent")
        }

        fun activeEndpointUrl(model: String = DEFAULT_MODEL): String =
            buildGenerateContentUrl(model)

        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .callTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .connectTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
        }
    }
}
