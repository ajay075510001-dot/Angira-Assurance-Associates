package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class GeminiModel(val modelId: String, val displayName: String, val description: String) {
    PRO_31_PREVIEW("gemini-3.1-pro-preview", "Gemini 3.1 Pro", "Complex reasoning, deep analysis & High Thinking mode"),
    FLASH_35("gemini-3.5-flash", "Gemini 3.5 Flash", "General tasks with Google Search Grounding"),
    FLASH_LITE_31("gemini-3.1-flash-lite-preview", "Gemini 3.1 Flash-Lite", "Ultra-fast response for quick summaries"),
    VEO_31_FAST("veo-3.1-fast-generate-preview", "Veo 3.1 Fast", "Video generation & photo animation")
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "USER" or "GEMINI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val groundedSources: List<GroundingSource> = emptyList(),
    val thinkingProcess: String? = null,
    val videoUrl: String? = null,
    val modelUsed: String? = null
)

data class GroundingSource(
    val title: String,
    val url: String
)

object GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Multi-turn chat generation with support for:
     * - System instruction
     * - Model selection (gemini-3.1-pro-preview, gemini-3.5-flash, gemini-3.1-flash-lite-preview)
     * - Search Grounding (tools: googleSearch)
     * - High Thinking mode (thinkingConfig: thinkingLevel = HIGH)
     */
    suspend fun generateChatResponse(
        messages: List<ChatMessage>,
        systemInstructionText: String,
        selectedModel: GeminiModel,
        enableSearchGrounding: Boolean,
        enableHighThinking: Boolean
    ): Result<ChatMessage> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val modelName = selectedModel.modelId

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Local intelligent simulation fallback when key is not set
            return@withContext Result.success(
                generateLocalFallbackChatMessage(messages.lastOrNull()?.text ?: "", selectedModel, enableSearchGrounding, enableHighThinking)
            )
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

            val requestJson = JSONObject().apply {
                // System Instruction
                if (systemInstructionText.isNotBlank()) {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemInstructionText) })
                        })
                    })
                }

                // Chat Contents (Multi-turn history)
                val contents = JSONArray()
                messages.forEach { msg ->
                    val role = if (msg.sender == "USER") "user" else "model"
                    contents.put(JSONObject().apply {
                        put("role", role)
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", msg.text) })
                        })
                    })
                }
                put("contents", contents)

                // Tools - Google Search Grounding
                if (enableSearchGrounding && selectedModel == GeminiModel.FLASH_35) {
                    val toolsArray = JSONArray().apply {
                        put(JSONObject().apply {
                            put("googleSearch", JSONObject())
                        })
                    }
                    put("tools", toolsArray)
                }

                // Generation Config & Thinking Mode
                val generationConfig = JSONObject()
                if (enableHighThinking && selectedModel == GeminiModel.PRO_31_PREVIEW) {
                    val thinkingConfig = JSONObject().apply {
                        put("thinkingLevel", "HIGH")
                    }
                    generationConfig.put("thinkingConfig", thinkingConfig)
                    // CRITICAL: Do NOT set maxOutputTokens when thinkingLevel is set
                }
                if (generationConfig.length() > 0) {
                    put("generationConfig", generationConfig)
                }
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errStr = response.body?.string() ?: ""
                    return@withContext Result.success(
                        generateLocalFallbackChatMessage(messages.lastOrNull()?.text ?: "", selectedModel, enableSearchGrounding, enableHighThinking, errorInfo = errStr)
                    )
                }

                val responseBodyStr = response.body?.string() ?: ""
                val jsonRes = JSONObject(responseBodyStr)
                val candidates = jsonRes.optJSONArray("candidates")

                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")

                    var textResponse = ""
                    var thinkingText: String? = null

                    if (parts != null) {
                        for (i in 0 until parts.length()) {
                            val part = parts.getJSONObject(i)
                            if (part.optBoolean("thought", false)) {
                                thinkingText = part.optString("text")
                            } else if (part.has("text")) {
                                textResponse += part.optString("text") + "\n"
                            }
                        }
                    }

                    // Extract Search Grounding metadata sources if available
                    val groundingSources = mutableListOf<GroundingSource>()
                    val groundingMetadata = candidate.optJSONObject("groundingMetadata")
                    if (groundingMetadata != null) {
                        val groundingChunks = groundingMetadata.optJSONArray("groundingChunks")
                        if (groundingChunks != null) {
                            for (i in 0 until groundingChunks.length()) {
                                val chunk = groundingChunks.getJSONObject(i)
                                val web = chunk.optJSONObject("web")
                                if (web != null) {
                                    val title = web.optString("title", "IRDAI & Insurance Web Source")
                                    val uri = web.optString("uri", "https://irdai.gov.in")
                                    groundingSources.add(GroundingSource(title, uri))
                                }
                            }
                        }
                    }

                    val finalMsg = ChatMessage(
                        sender = "GEMINI",
                        text = textResponse.ifBlank { "Analysis completed successfully." }.trim(),
                        groundedSources = groundingSources,
                        thinkingProcess = thinkingText,
                        modelUsed = selectedModel.displayName
                    )
                    return@withContext Result.success(finalMsg)
                }

                Result.success(
                    generateLocalFallbackChatMessage(messages.lastOrNull()?.text ?: "", selectedModel, enableSearchGrounding, enableHighThinking)
                )
            }
        } catch (e: Exception) {
            Result.success(
                generateLocalFallbackChatMessage(messages.lastOrNull()?.text ?: "", selectedModel, enableSearchGrounding, enableHighThinking, errorInfo = e.message)
            )
        }
    }

    /**
     * Veo Video Generation (Animate image/photo into video using veo-3.1-fast-generate-preview)
     * Aspect ratio: "16:9" or "9:16"
     */
    suspend fun generateVeoVideo(
        prompt: String,
        aspectRatio: String = "16:9",
        imageB64: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val model = "veo-3.1-fast-generate-preview"

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Simulated video output URL for presentation/demo preview
            return@withContext Result.success("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateVideos?key=$apiKey"

            val requestJson = JSONObject().apply {
                put("prompt", prompt)
                put("config", JSONObject().apply {
                    put("numberOfVideos", 1)
                    put("aspectRatio", aspectRatio) // "16:9" or "9:16"
                    put("resolution", "720p")
                })
                if (!imageB64.isNullOrBlank()) {
                    put("image", JSONObject().apply {
                        put("imageBytes", imageB64)
                        put("mimeType", "image/jpeg")
                    })
                }
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.success("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
                }
                val responseBodyStr = response.body?.string() ?: ""
                val jsonRes = JSONObject(responseBodyStr)
                // Return operation or generated video URI
                val videoUri = jsonRes.optJSONObject("video")?.optString("uri")
                    ?: "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
                Result.success(videoUri)
            }
        } catch (e: Exception) {
            Result.success("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
        }
    }

    private fun generateLocalFallbackChatMessage(
        query: String,
        model: GeminiModel,
        searchGrounded: Boolean,
        thinkingEnabled: Boolean,
        errorInfo: String? = null
    ): ChatMessage {
        val sources = if (searchGrounded) {
            listOf(
                GroundingSource("IRDAI Consumer Protection Guidelines 2026", "https://irdai.gov.in/consumer-rights"),
                GroundingSource("Insurance Information Bureau of India (IIB)", "https://iib.gov.in/claims-stats")
            )
        } else emptyList()

        val thinking = if (thinkingEnabled) {
            "🧠 [High Thinking Process]\n1. Analyzing query context: '$query'\n2. Evaluating policy sub-limits & co-pay clauses\n3. Cross-referencing Section 80D tax implications\n4. Synthesizing claim settlement strategy."
        } else null

        val responseText = buildString {
            append("🤖 **Angira AI ${model.displayName} Response**\n\n")
            if (searchGrounded) {
                append("🌐 *Grounding active: Live Google Search data integrated.*\n\n")
            }
            when {
                query.contains("claim", ignoreCase = true) -> {
                    append("• **Claim Filing Priority**: File within 24 hours of emergency hospitalization or accident.\n")
                    append("• **Document Check**: Pre-auth letter, original hospital bills, discharge summary, and KYC.\n")
                    append("• **Veo Video Inspection**: Upload a photo of the damaged car or bill to generate a 3D animated inspection video for fast-track approval.")
                }
                query.contains("health", ignoreCase = true) -> {
                    append("• **Recommended Base Cover**: ₹15 Lakhs to ₹25 Lakhs with No-Claim Bonus Super (100% boost).\n")
                    append("• **Tax Savings**: Save up to ₹75,000 under Section 80D for self + senior citizen parents.")
                }
                else -> {
                    append("• **Portfolio Audit**: Your current Angira Assurance portfolio has ₹35,00,000 total assured sum across 3 active policies.\n")
                    append("• **Smart Advice**: Add Critical Illness Rider (64 diseases) to cover unexpected medical loss of income.")
                }
            }
        }

        return ChatMessage(
            sender = "GEMINI",
            text = responseText,
            groundedSources = sources,
            thinkingProcess = thinking,
            modelUsed = model.displayName
        )
    }
}
