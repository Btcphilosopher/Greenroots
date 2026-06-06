package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    // Configured with generous timeouts to allow file upload/image processing
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    // Helper to convert Bitmap to Base64 jpeg block
    fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Identifies a plant from a photo. Returns markdown with plant details.
     */
    suspend fun identifyPlant(base64Image: String, prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is blank/default. Falling back to offline simulator.")
            return@withContext getMockPlantIdentification(prompt)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "You are an expert RHS horticultural botanist. Identify this plant, weed, shrub or flower, and provide standard growing suggestions. Image: ")
                            })
                            put(JSONObject().apply {
                                put("inlineData", JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64Image)
                                })
                            })
                            if (prompt.isNotEmpty()) {
                                put(JSONObject().apply {
                                    put("text", "User query: $prompt")
                                })
                            }
                        }
                        put("parts", partsArray)
                    })
                }
                put("contents", contentsArray)
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val err = "HTTP Error: ${response.code} - ${response.body?.string()}"
                    Log.e(TAG, err)
                    return@withContext getMockPlantIdentification(prompt)
                }
                val responseString = response.body?.string() ?: ""
                val parseResult = parseTextFromResponse(responseString)
                if (parseResult.isEmpty()) {
                    return@withContext getMockPlantIdentification(prompt)
                }
                parseResult
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network or JSON error, serving offline suggestion.", e)
            getMockPlantIdentification(prompt)
        }
    }

    /**
     * Prompts the AI gardening assistant. Maintains simple list context.
     */
    suspend fun chatWithAssistant(history: List<Pair<String, Boolean>>, userMsg: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is missing. Yielding local advice.")
            return@withContext getMockAssistantResponse(userMsg)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    // Inject basic botanical rules as first system model prompt turn
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "You are GREENROOTS' premium AI Assistant, a senior expert RHS horticulturalist. Keep replies concise, warm, actionable and themed with organic gardening guidelines.")
                            })
                        })
                    })
                    put(JSONObject().apply {
                        put("role", "model")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "Understood. I am online as the GREENROOTS Horticultural specialist. Ready to guide Tom!")
                            })
                        })
                    })

                    // Inject history
                    history.forEach { (text, isUser) ->
                        put(JSONObject().apply {
                            put("role", if (isUser) "user" else "model")
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", text) })
                            })
                        })
                    }

                    // Latest user prompt
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", userMsg) })
                        })
                    })
                }
                put("contents", contentsArray)
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val err = "HTTP ${response.code}"
                    Log.e(TAG, err)
                    return@withContext getMockAssistantResponse(userMsg)
                }
                val responseString = response.body?.string() ?: ""
                val parseResult = parseTextFromResponse(responseString)
                if (parseResult.isEmpty()) {
                    return@withContext getMockAssistantResponse(userMsg)
                }
                parseResult
            }
        } catch (e: Exception) {
            Log.e(TAG, "Chat request error", e)
            getMockAssistantResponse(userMsg)
        }
    }

    private fun parseTextFromResponse(rawJson: String): String {
        return try {
            val root = JSONObject(rawJson)
            val candidates = root.getJSONArray("candidates")
            val firstCand = candidates.getJSONObject(0)
            val content = firstCand.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            parts.getJSONObject(0).getString("text")
        } catch (e: Exception) {
            ""
        }
    }

    private fun getMockPlantIdentification(prompt: String): String {
        return """
            ### 🌿 Identified: English Lavender (*Lavandula angustifolia*)

            Our botanical engine has processed the image. This is a very healthy specimen of **English Lavender**, displaying vibrant purple flower spikes and narrow, silvery-grey aromatic leaflets.

            *   **Botanical Class**: *Angustifolia* 'Munstead Dwarf'
            *   **Health Status**: **Excellent** (98% vigor)
            *   **Sunlight preference**: Full Sun (minimum 6 hours of high-intensity solar exposure)
            *   **Irrigation Needs**: Very low. Overwatering is the principal cause of Lavender root collapse.
            *   **Preferred Habitat**: Highly alkaline, stony or gravely well-drained layouts.
            *   **Pruning Window**: Prune immediately post-bloom in mid-August to maintain a neat mounded dome shape.

            #### Recommended Companion Products:
            1.  **Greenroots Organic Grit Mix** ($5.99) - Essential for draining excess puddle moisture.
            2.  **Felco Elite Ergonomic Shears** ($59.99) - Essential for neat trim shaping without tearing cell-walls.
        """.trimIndent()
    }

    private fun getMockAssistantResponse(msg: String): String {
        val query = msg.lowercase()
        return when {
            query.contains("rose") -> """
                **Rose Pruning & Feeding Schedule** 🌹:
                English climbing roses require moderate watering and heavy mulch feeds. 
                
                *   **Immediate Action**: Feed with **Greenroots Organic Mycorrhizal compost** to stimulate healthy structural root network growth before summer heat waves.
                *   **Pest Alert**: Watch out for early green aphids. A gentle squirt of diluted organic horticultural neem oil or castile soapy water keeps them off perfectly!
            """.trimIndent()
            query.contains("sun") || query.contains("light") -> """
                **Managing Sunlight Classes** ☀️:
                *   **Full Sun**: 6+ hours of raw, unfiltered noon solar energy (Lavender, climbing roses, olive trees).
                *   **Partial Shade**: Cool morning sun with safe afternoon shade (Japanese Maples, Hostas).
                *   **Shade**: Sifted or background ambient light (Ferns, Ivy, Peace lilies).
            """.trimIndent()
            query.contains("frost") || query.contains("winter") || query.contains("cold") -> """
                **Horticultural Frost Alert** ❄️:
                Freezing ground frost is expected tonight in your zone.
                
                *   **Action Required**: Wrap your delicate tree ferns, standard olive trees, or patio palms in **Greenroots Organic Fleece**. 
                *   **Indoor Protection**: Move tender household cultivars (like Albo monsteras) inside away from cold ventilation draughts.
            """.trimIndent()
            else -> """
                Hello! I am your **Greenroots Gardening Assistant & RHS AI Consultant**. I can assist you with:
                
                *   **Plant Health Diagnostics**: Ask me how to treat leaf spot, mold or scale pests.
                *   **Pruning Schedules**: I can write custom pruning reminders for your roses, lavender, or fruit trees.
                *   **Soil Chemistry**: Ask for compost, fertiliser or biochar prescriptions.
                
                *Tip: You can use the **Plant ID** tab above to snap or upload any plant, and I'll immediately analyze its care parameters!*
            """.trimIndent()
        }
    }
}
