package com.nutritrack.app.data

import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Multimodal AI Vision nutrition label reader powered by Google Gemini (gemini-3.8-flash).
 * When the user configures a Gemini API key in Settings, gallery & camera label photos are
 * analyzed with full visual table understanding (handling curved, creased, tilted, and
 * multi-column international labels with near-100% accuracy).
 * Automatically falls back to on-device ML Kit OCR when no API key is configured or offline.
 */
object GeminiLabelVisionService {

    private const val MODEL_ID = "gemini-3.8-flash"

    @Volatile
    var apiKey: String? = null

    val isConfigured: Boolean
        get() = !apiKey.isNullOrBlank()

    suspend fun analyzeNutritionLabel(bitmap: Bitmap): ParsedNutritionLabel? = withContext(Dispatchers.IO) {
        val key = apiKey?.trim()
        if (key.isNullOrBlank()) return@withContext null

        try {
            val scaled = downscaleBitmap(bitmap, maxDim = 1024)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            val base64Jpeg = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

            val prompt = """
                You are a precision nutrition label reader. Read the nutrition facts table in this photo carefully.
                Return ONLY a valid JSON object with these exact fields (numbers only, no units, use 0 if not listed):
                {
                  "name": "Product name if clearly visible, otherwise empty string",
                  "servingWeightGrams": 100,
                  "servingDescription": "e.g. 100g or 40g",
                  "valuesArePer100g": true,
                  "calories": 0,
                  "proteinGrams": 0.0,
                  "carbsGrams": 0.0,
                  "fatGrams": 0.0,
                  "saturatedFatGrams": 0.0,
                  "sugarsGrams": 0.0,
                  "fiberGrams": 0.0,
                  "sodiumMg": 0.0,
                  "potassiumMg": 0.0,
                  "calciumMg": 0.0,
                  "ironMg": 0.0
                }
                Rules:
                - Prefer the per-100g column when both per-100g and per-serving columns are present, and set valuesArePer100g=true.
                - NEVER read %VD / %DV percentage columns as nutrient grams or mg.
                - If Salt (Sal) is given in grams instead of Sodium (Sódio), convert: sodiumMg = saltGrams * 393.4.
                - Verify Atwater sanity: calories should roughly match protein*4 + carbs*4 + fat*9.
            """.trimIndent()

            val requestBody = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray()
                                .put(JSONObject().put("text", prompt))
                                .put(
                                    JSONObject().put(
                                        "inline_data",
                                        JSONObject()
                                            .put("mime_type", "image/jpeg")
                                            .put("data", base64Jpeg)
                                    )
                                )
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                        .put("responseMimeType", "application/json")
                        .put(
                            "thinkingConfig",
                            JSONObject().put("thinkingLevel", "LOW")
                        )
                )
            }

            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL_ID:generateContent?key=$key")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 12_000
                readTimeout = 25_000
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            conn.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }

            if (conn.responseCode != 200) return@withContext null

            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(responseText)
            val parts = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: return@withContext null

            var textContent: String? = null
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (part.optBoolean("thought", false)) continue
                val text = part.optString("text", "").trim()
                if (text.isNotEmpty()) {
                    textContent = text
                    break
                }
            }
            if (textContent == null) return@withContext null

            val cleanedJson = textContent
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val obj = JSONObject(cleanedJson)
            val cal = obj.optDouble("calories", 0.0).roundToInt().coerceIn(0, 5000)
            val pro = round1(obj.optDouble("proteinGrams", 0.0).coerceIn(0.0, 100.0))
            val carb = round1(obj.optDouble("carbsGrams", 0.0).coerceIn(0.0, 100.0))
            val fat = round1(obj.optDouble("fatGrams", 0.0).coerceIn(0.0, 100.0))
            val sat = round1(obj.optDouble("saturatedFatGrams", 0.0).coerceIn(0.0, 100.0))
            val sug = round1(obj.optDouble("sugarsGrams", 0.0).coerceIn(0.0, 100.0))
            val fib = round1(obj.optDouble("fiberGrams", 0.0).coerceIn(0.0, 100.0))
            val sod = round1(obj.optDouble("sodiumMg", 0.0).coerceAtLeast(0.0))
            val pot = round1(obj.optDouble("potassiumMg", 0.0).coerceAtLeast(0.0))
            val calc = round1(obj.optDouble("calciumMg", 0.0).coerceAtLeast(0.0))
            val iron = round1(obj.optDouble("ironMg", 0.0).coerceAtLeast(0.0))
            val servingW = obj.optDouble("servingWeightGrams", 100.0).coerceIn(5.0, 2500.0)
            val servingDesc = obj.optString("servingDescription", "").ifBlank { "${servingW.roundToInt()}g" }
            val per100 = obj.optBoolean("valuesArePer100g", true)
            val name = obj.optString("name", "").trim().ifBlank { "Scanned Nutrition Label" }

            if (cal == 0 && pro == 0.0 && carb == 0.0 && fat == 0.0) return@withContext null

            ParsedNutritionLabel(
                suggestedName = name,
                servingWeightGrams = servingW,
                servingDescription = servingDesc,
                calories = cal,
                proteinGrams = pro,
                carbsGrams = carb,
                fatGrams = fat,
                saturatedFatGrams = sat,
                sugarsGrams = sug,
                fiberGrams = fib,
                sodiumMg = sod,
                potassiumMg = pot,
                calciumMg = calc,
                ironMg = iron,
                valuesArePer100g = per100
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun downscaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxDim) return bitmap
        val scale = maxDim.toFloat() / longest.toFloat()
        val w = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0
}
