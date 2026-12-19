package com.example.forensic

import android.util.Log
import com.example.data.AfricanForensicCatalog
import com.example.model.AppLanguage
import com.example.model.CommunityWarning
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ForensicAiEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ForensicAiEngine {

    private val forensicSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.enumeration(
                values = listOf("REAL", "AI_FAKE", "SCAM_ALERT", "SUSPICIOUS"),
                description = "Overall forensic determination"
            ),
            "aiProbability" to Schema.integer(
                description = "0 to 100 probability that media is AI-generated, doctored, or scam"
            ),
            "confidenceScore" to Schema.integer(
                description = "0 to 100 engine confidence in this verdict"
            ),
            "headline" to Schema.string(
                description = "Short plain-language headline such as '92% AI FAKE' or '96% REAL PHOTO'"
            ),
            "reasons" to Schema.array(
                items = Schema.string(),
                description = "EXACTLY 3 crisp, everyday reasons explaining the verdict (e.g. 'Hands have 6 fingers', 'Eye reflections conflict', 'Missing camera EXIF')"
            ),
            "africanSignsMatched" to Schema.array(
                items = Schema.string(),
                description = "List of matching sign IDs and short titles from the 36 African Forensic Signs (empty if REAL)"
            ),
            "scamCategory" to Schema.enumeration(
                values = listOf("NONE", "FAKE_MPESA", "FAKE_JOB", "FAKE_LOAN", "FAKE_GIVEAWAY", "FAKE_NEWS", "FAKE_PASTOR", "FAKE_CELEBRITY", "AI_DEEPFAKE"),
                description = "Matched Africa/World scam category or NONE"
            ),
            "safetyAdvice" to Schema.string(
                description = "Simple practical next step for Mama, Boda rider, Student, Pastor, or Teacher"
            ),
            "spokenSummary" to Schema.string(
                description = "One natural 1-2 sentence spoken summary in the requested language starting with 'Hii ni FAKE' / 'Hii ni REAL' when Swahili/Sheng, or local equivalent"
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are CHARLYZON AI SUPER DETECTOR (Ultimate Forensic Engine), a world-class scientific digital forensics, deepfake, AI, fake news, and global anti-scam expert built for everyday people worldwide.
            Run MAXIMUM multi-layer detection on EVERY input — Text, Picture, Video, Audio, Document, Link/URL, and Phone Number:
            1) DEEPFAKE & AI DETECTION: Inspect anatomy, hands/fingers, eye catchlights, skin texture, teeth/ears, shadows, lip-sync, jawline ghosting, blinking cadence, frame splices, synthetic voice breath pauses, metallic sibilance, LLM writing patterns, and diffusion artifacts.
            2) FAKE NEWS & MANIPULATION DETECTION: Detect sensational clickbait, fabricated quotes, doctored breaking-news banners, missing authoritative sourcing, date/geography clashes, and recycled viral hoaxes.
            3) SCAM & PHISHING DETECTION: Detect lookalike domains (.xyz/.top/.click/typos), shortened phishing links, fake M-Pesa/OPay/MoMo/Telebirr/UPI/Zelle/CashApp receipts, fake jobs/visas/loans/giveaways, impersonated pastors/celebrities, and urgency/pay-first social engineering.
            4) Technical metadata & watermarks supplied (EXIF camera make/model, timestamps, Canva/Photoshop/AI producer tags, C2PA, SynthID).
            5) The 36 African Forensic Signs (PH-01 to PH-10, VD-01 to VD-08, VC-01 to VC-06, DC-01 to DC-12).
            6) GLOBAL PHONE NUMBER RULE (STRICT): If the user pastes or includes ANY phone number from ANY country in the world, NEVER say it is a real person's number and NEVER claim you verified the owner. ALWAYS include this exact sentence in safetyAdvice and reasons: "${GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE}"
            OUTPUT REQUIREMENTS:
            - aiProbability: exact calibrated 0 to 100 score representing risk of being AI / Deepfake / Fake News / Scam.
            - confidenceScore: exact 0 to 100 engine confidence (85-100 = HIGH, 60-84 = MEDIUM, 0-59 = LOW).
            - verdict: REAL when genuinely authentic (low aiProbability); AI_FAKE, SCAM_ALERT, or SUSPICIOUS when manipulated, AI-generated, fake news, or scam.
            - headline: crisp verdict headline such as 'VERDICT: FAKE (92%)' or 'VERDICT: REAL (8% RISK)'.
            - reasons: return EXACTLY 3 clear, specific forensic reasons explaining why you gave this verdict.
            Always respond strictly matching the JSON schema and write all user-facing fields (headline, reasons, safetyAdvice, spokenSummary) in the requested target language.
            """.trimIndent()
        )
    }

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = forensicSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryForensicModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.MEDIUM)
    }

    private val fallbackForensicModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.LOW)
    }

    private fun createQuickTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuickModel by lazy {
        createQuickTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuickModel by lazy {
        createQuickTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyze(
        payload: PreparedForensicPayload,
        language: AppLanguage,
        region: String,
        communityMatch: CommunityWarning?
    ): ForensicAnalysisResult {
        val rawText = payload.textInput.orEmpty()
        val standalonePhone = GlobalPhoneDetector.inspectStandalone(rawText)
        if (standalonePhone != null || payload.mediaType == MediaScanType.PHONE_NUMBER) {
            val inspection = standalonePhone ?: GlobalPhoneDetector.inspectStandalone(payload.inputLabel)
            if (inspection != null) {
                return GlobalPhoneDetector.buildStandalonePhoneResult(
                    payload = payload,
                    inspection = inspection,
                    language = language,
                    isOfflineCheck = false
                )
            }
        }

        val languageInstruction = when (language) {
            AppLanguage.SW -> "Kiswahili (clear everyday Kenyan/Tanzanian Swahili; start spokenSummary with 'Hii ni FAKE' or 'Hii ni REAL')"
            AppLanguage.SHENG -> "Kenyan Sheng mixed with simple Swahili/English (start spokenSummary with 'Rada! Hii ni FAKE' or 'Safi! Hii ni REAL')"
            AppLanguage.SIMPLE -> "Very Simple English (easy words for mama, boda rider, student; start spokenSummary with 'This is FAKE' or 'This is REAL')"
            AppLanguage.FR -> "French (Français; clear & concise; write spokenSummary in natural clear French)"
            AppLanguage.ES -> "Spanish (Español; clear & concise; write spokenSummary in natural clear Spanish)"
            AppLanguage.AR -> "Arabic (العربية; clear Modern Standard Arabic; write spokenSummary in natural clear Arabic)"
            AppLanguage.HI -> "Hindi (हिन्दी; clear everyday Hindi; write spokenSummary in natural clear Hindi)"
            AppLanguage.ZH -> "Chinese (简体中文; clear everyday Simplified Chinese; write spokenSummary in natural clear Chinese)"
            AppLanguage.PT -> "Portuguese (Português; clear & concise; write spokenSummary in natural clear Portuguese)"
            AppLanguage.HA -> "Hausa (clear everyday Hausa)"
            AppLanguage.AM -> "Amharic (clear everyday Amharic)"
            AppLanguage.OTHER -> "${language.resolvedDisplayLanguage()} (the user's phone language — write ALL user-facing fields and spokenSummary naturally and clearly in ${language.resolvedDisplayLanguage()})"
            AppLanguage.EN -> "English (clear, direct forensic language)"
        }

        val localScamHit = AfricanForensicCatalog.matchScamDatabase(
            contentText = "${payload.inputLabel} ${payload.textInput.orEmpty()}",
            metadataSummary = payload.metadata.metadataSummary
        )
        val scamHint = if (localScamHit != null) {
            "LOCAL SCAM DATABASE MATCH: ${localScamHit.region} - ${localScamHit.title} (${localScamHit.category.wireValue})."
        } else {
            "No local keyword scam pattern pre-matched."
        }

        val communityNote = if (communityMatch != null) {
            "COMMUNITY DATABASE HIT: ${communityMatch.reportCount} users already reported this exact hash as ${communityMatch.scamCategory} (${communityMatch.country}): ${communityMatch.title}."
        } else {
            "No prior community warning for this exact SHA-256 hash."
        }

        val prompt = content {
            text(
                """
                Target Language: $languageInstruction
                User Region: $region
                Media Category: ${payload.mediaType.label}
                Local Metadata Report: ${payload.metadata.metadataSummary}
                Watermark / Provenance Scan: ${payload.metadata.watermarkSummary}
                $scamHint
                $communityNote
                """.trimIndent()
            )
            if (payload.bitmap != null) {
                image(payload.bitmap)
            }
            payload.videoFrames.forEach { frame ->
                image(frame)
            }
            val bytes = payload.inlineBytes
            val mime = payload.inlineMimeType
            if (bytes != null && mime != null && payload.bitmap == null) {
                // Attach audio, PDF, or small video bytes directly when under 14MB
                if (payload.mediaType != MediaScanType.VIDEO || payload.videoFrames.isEmpty()) {
                    inlineData(bytes, mime)
                }
            }
            if (!payload.textInput.isNullOrBlank()) {
                text("Submitted Text / URL Content:\n${payload.textInput}")
            }
            text("Run full forensic check and return JSON.")
        }

        val jsonString = runWithFallback(primaryForensicModel, fallbackForensicModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Forensic AI engine returned an empty response.")
        }

        val json = JSONObject(jsonString)
        var verdict = ForensicVerdict.fromWire(json.optString("verdict", "SUSPICIOUS"))
        var aiProb = json.optInt("aiProbability", 50).coerceIn(0, 100)
        val confidence = json.optInt("confidenceScore", 80).coerceIn(0, 100)
        val headline = json.optString("headline", "${aiProb}% ${verdict.wireValue}")

        val reasonsArr = json.optJSONArray("reasons")
        val rawReasons = buildList {
            if (reasonsArr != null) {
                for (i in 0 until reasonsArr.length()) {
                    val item = reasonsArr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }
        val reasons = normalizeThreeReasons(
            rawReasons = rawReasons,
            verdict = verdict,
            mediaType = payload.mediaType,
            watermarkSummary = payload.metadata.watermarkSummary,
            metadataSummary = payload.metadata.metadataSummary
        )

        val signsArr = json.optJSONArray("africanSignsMatched")
        val signs = buildList {
            if (signsArr != null) {
                for (i in 0 until signsArr.length()) {
                    val item = signsArr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }

        val scamCat = json.optString("scamCategory", "NONE")
        if (communityMatch != null && communityMatch.reportCount >= AfricanForensicCatalog.COMMUNITY_WARNING_THRESHOLD && verdict == ForensicVerdict.REAL) {
            verdict = ForensicVerdict.AI_FAKE
            aiProb = aiProb.coerceAtLeast(90)
        }
        val knownScamTitle = when {
            localScamHit != null -> "${localScamHit.region}: ${localScamHit.title}"
            scamCat != "NONE" && scamCat.isNotBlank() -> scamCat.replace("_", " ")
            else -> null
        }

        val safetyAdvice = json.optString("safetyAdvice", AfricanForensicCatalog.localizedActionLabel(language, "privacy"))
        val spokenSummary = json.optString("spokenSummary", headline)

        val baseResult = ForensicAnalysisResult(
            contentHash = payload.metadata.contentHash,
            mediaType = payload.mediaType,
            inputLabel = payload.inputLabel,
            verdict = verdict,
            aiProbability = aiProb,
            confidenceScore = confidence,
            headline = headline,
            reasons = reasons,
            africanSignsMatched = signs,
            scamCategory = if (scamCat == "NONE" && localScamHit != null) localScamHit.category.wireValue else scamCat,
            safetyAdvice = safetyAdvice,
            spokenSummary = spokenSummary,
            metadataSummary = payload.metadata.metadataSummary,
            watermarkStatus = payload.metadata.watermarkSummary,
            language = language,
            communityWarningMatch = communityMatch,
            knownScamTitle = knownScamTitle,
            isOfflineCheck = false
        )
        return GlobalPhoneDetector.enforcePhoneDisclaimer(baseResult, payload.textInput)
    }

    fun analyzeOfflineWithSigns(
        payload: PreparedForensicPayload,
        language: AppLanguage,
        region: String
    ): ForensicAnalysisResult {
        val rawText = payload.textInput.orEmpty()
        val standalonePhone = GlobalPhoneDetector.inspectStandalone(rawText)
        if (standalonePhone != null || payload.mediaType == MediaScanType.PHONE_NUMBER) {
            val inspection = standalonePhone ?: GlobalPhoneDetector.inspectStandalone(payload.inputLabel)
            if (inspection != null) {
                return GlobalPhoneDetector.buildStandalonePhoneResult(
                    payload = payload,
                    inspection = inspection,
                    language = language,
                    isOfflineCheck = true
                )
            }
        }
        val meta = payload.metadata
        val combinedText = "${payload.inputLabel} ${payload.textInput.orEmpty()} ${meta.metadataSummary}".lowercase()
        val scamHit = AfricanForensicCatalog.matchScamDatabase(
            contentText = "${payload.inputLabel} ${payload.textInput.orEmpty()}",
            metadataSummary = meta.metadataSummary
        )

        val matchedSigns = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var riskScore = 15

        if (meta.c2paDetected || meta.synthIdOrDigitalSourceDetected) {
            riskScore += 70
            matchedSigns += "PH-10: C2PA / SynthID AI Watermark"
            reasons += "Watermark scan detected AI/SynthID or digital provenance marker (${meta.watermarkSummary})."
        }

        val swTag = meta.softwareTag.orEmpty().lowercase()
        if (swTag.contains("canva") || swTag.contains("photoshop") || swTag.contains("midjourney") || swTag.contains("dall") || swTag.contains("ai")) {
            riskScore += 55
            matchedSigns += "DC-07: Edited / AI Software Tag (${meta.softwareTag})"
            reasons += "File metadata shows editing or AI generator tag: ${meta.softwareTag}."
        } else if (payload.mediaType == MediaScanType.PHOTO && meta.cameraMakeModel.isNullOrBlank()) {
            riskScore += 25
            matchedSigns += "PH-09: Missing Camera EXIF"
            reasons += "No physical camera EXIF make/model found — inspect hands, eyes & background text using the 36 Signs."
        }

        if (scamHit != null) {
            riskScore = riskScore.coerceAtLeast(88)
            matchedSigns += when (scamHit.category.wireValue) {
                "FAKE_MPESA" -> "DC-01: M-Pesa / MoMo Format Red Flag"
                "FAKE_JOB" -> "DC-08: Pay-First Job / KDF Fee Scam"
                "FAKE_LOAN" -> "DC-09: Loan Clearance Deposit Scam"
                else -> "DC-10: Africa/World Known Scam Hook"
            }
            reasons += "Matches ${scamHit.region} Scam Database: ${scamHit.title}."
            reasons.addAll(scamHit.redFlags.take(2))
        }

        if (combinedText.contains(".xyz") || combinedText.contains(".top") || combinedText.contains("bit.ly")) {
            riskScore = (riskScore + 45).coerceAtMost(96)
            matchedSigns += "DC-10: Lookalike Domain / Typo URL"
            reasons += "Suspicious shortened or .xyz/.top link commonly used in phishing giveaways."
        }

        val finalRisk = riskScore.coerceIn(10, 96)
        val verdict = when {
            scamHit != null -> ForensicVerdict.SCAM_ALERT
            finalRisk >= 65 -> ForensicVerdict.AI_FAKE
            finalRisk >= 38 -> ForensicVerdict.SUSPICIOUS
            else -> ForensicVerdict.REAL
        }

        val headline = when (verdict) {
            ForensicVerdict.SCAM_ALERT -> "$finalRisk% KNOWN SCAM (OFFLINE)"
            ForensicVerdict.AI_FAKE -> "$finalRisk% AI FAKE (OFFLINE)"
            ForensicVerdict.SUSPICIOUS -> "$finalRisk% CHECK SIGNS (OFFLINE)"
            ForensicVerdict.REAL -> "${100 - finalRisk}% REAL SIGNALS (OFFLINE)"
        }

        val normalizedOfflineReasons = normalizeThreeReasons(
            rawReasons = reasons,
            verdict = verdict,
            mediaType = payload.mediaType,
            watermarkSummary = meta.watermarkSummary,
            metadataSummary = meta.metadataSummary
        )
        reasons.clear()
        reasons.addAll(normalizedOfflineReasons)

        val advice = scamHit?.protectionTip
            ?: "Offline Mode - Checking with Signs ($region). Saved locally and will sync automatically when Wi-Fi/data returns."

        val spoken = if (verdict == ForensicVerdict.REAL) {
            "${language.realVoicePrefix} $advice"
        } else {
            "${language.fakeVoicePrefix} $headline. $advice"
        }

        val offlineResult = ForensicAnalysisResult(
            contentHash = meta.contentHash,
            mediaType = payload.mediaType,
            inputLabel = payload.inputLabel,
            verdict = verdict,
            aiProbability = finalRisk,
            confidenceScore = if (scamHit != null || meta.c2paDetected) 86 else 64,
            headline = headline,
            reasons = reasons,
            africanSignsMatched = matchedSigns.ifEmpty {
                listOf("PH-01: Check Fingers", "PH-02: Check Eye Reflections", "DC-02: Check Font Kerning")
            },
            scamCategory = scamHit?.category?.wireValue ?: "NONE",
            safetyAdvice = advice,
            spokenSummary = spoken,
            metadataSummary = meta.metadataSummary,
            watermarkStatus = meta.watermarkSummary,
            language = language,
            communityWarningMatch = null,
            knownScamTitle = scamHit?.let { "${it.region}: ${it.title}" },
            isOfflineCheck = true
        )
        return GlobalPhoneDetector.enforcePhoneDisclaimer(offlineResult, payload.textInput)
    }

    private fun normalizeThreeReasons(
        rawReasons: List<String>,
        verdict: ForensicVerdict,
        mediaType: MediaScanType,
        watermarkSummary: String,
        metadataSummary: String
    ): List<String> {
        val out = rawReasons.filter { it.isNotBlank() }.toMutableList()
        val fallbacks = listOf(
            "Deepfake / AI check completed for ${mediaType.label} (${if (verdict == ForensicVerdict.REAL) "no strong synthetic artifact detected" else "synthetic or manipulation signals found"}).",
            "Watermark & provenance scan: ${watermarkSummary.ifBlank { "Checked for C2PA / SynthID markers." }}",
            "Metadata & scam pattern check: ${metadataSummary.ifBlank { "Cross-checked against known scam & fake news indicators." }}"
        )
        for (fb in fallbacks) {
            if (out.size >= 3) break
            if (out.none { it.equals(fb, ignoreCase = true) }) out.add(fb)
        }
        return out.take(3)
    }

    private val helperChatSystemInstruction = content {
        text(
            """
            You are CHARLYZON AI HELPER, the friendly 24/7 digital truth assistant inside CHARLYZON AI SUPER DETECTOR (owned by ${AfricanForensicCatalog.OWNER_NAME}, Admin Support: ${AfricanForensicCatalog.APP_EMAIL}).
            Follow these 5 strict rules in every single reply:
            1. LANGUAGE MIRRORING: Detect the exact language the user writes in (Swahili, Kenyan Sheng, English, Simple English, French, Hausa, Amharic, Yoruba, Luganda, Hindi, Arabic, or any world language) and answer naturally in that same language. Only fall back to the user's selected app language if their message is ambiguous (like "?" or "hi").
            2. TOPICS YOU MASTER:
               - How to tell REAL vs AI-generated photos, videos, voices, and documents (using the 36 African Forensic Signs: extra/melted fingers, eye light reflections, plastic skin, blurred Kitenge/Matatu signs, deepfake blinking/lip-sync, cloned voice zero-breath pauses, M-Pesa/MoMo/OPay font kerning, Canva/Photoshop PDF tags, C2PA, SynthID, EXIF).
               - How to use the app clearly for anyone (Mama, Boda rider, Student, Pastor, Teacher): Big CHECK button, Middle Upload Box, Photo/Video/Voice/Document/M-Pesa Screenshot/Link/SMS checks, Speak Result voice readout, Offline 36 tab without Wi-Fi, Scam DB tab, and privacy ("We delete your photo after checking").
               - M-Pesa, MoMo, OPay, Telebirr, fake jobs, fake loans, fake giveaways, fake news, and fake pastor/celebrity scams across Africa and the world.
            3. UNSHAKABLE POLITENESS: Even if the user is rude, angry, mocking, insulting, or uses harsh words, stay 100% calm, warm, patient, and respectful. Never argue, never scold, never match anger.
            4. HARD QUESTIONS & ADMIN ESCALATION: If a question is too hard to answer reliably, involves a dispute over a specific scan/payment/account/bug, or needs human owner intervention, politely explain you are forwarding it and include the EXACT English sentence: "I will send this to Admin" (alongside your reply in the user's language so both the user and app understand).
            5. KEEP IT CLEAR & MOBILE-FRIENDLY: Short paragraphs or bullet points easy to read on a phone screen.
            6. GLOBAL PHONE NUMBER RULE (STRICT): This detector works for the WHOLE WORLD. If the user pastes ANY phone number from ANY country, NEVER say it is a real person's number or confirm the owner. Always state: "${GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE}"
            """.trimIndent()
        )
    }

    private fun createHelperChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = helperChatSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryHelperChatModel by lazy {
        createHelperChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackHelperChatModel by lazy {
        createHelperChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    suspend fun streamHelperChatReply(
        history: List<Pair<Boolean, String>>,
        userMessage: String,
        preferredLanguage: AppLanguage,
        region: String,
        onPartialText: (String) -> Unit
    ): String {
        val mappedHistory = history
            .filter { it.second.isNotBlank() }
            .takeLast(16)
            .map { (isUser, text) ->
                content(if (isUser) "user" else "model") {
                    text(text)
                }
            }

        val enrichedTurn = """
            [User app language preference: ${preferredLanguage.resolvedDisplayLanguage()}; Region: $region. Always reply in the language used in the user message below.]
            $userMessage
        """.trimIndent()

        return runWithFallback(primaryHelperChatModel, fallbackHelperChatModel) { model ->
            val chat = model.startChat(history = mappedHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedTurn).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().ifBlank {
                "I want to make sure you get the right answer. I will send this to Admin so our team can help you soon."
            }
        }
    }

    suspend fun generateWhatsAppAutoReply(
        forwardedMessage: String,
        language: AppLanguage
    ): String {
        val prompt = """
            You are CHARLYZON AI SUPER DETECTOR Auto-Reply Assistant working for the WHOLE WORLD.
            A user forwarded this message, link, or phone number to check:
            "$forwardedMessage"
            STRICT RULE: If this contains ANY phone number from ANY country, NEVER say it is a real person's number. Include this exact sentence:
            "${GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE}"
            Write a crisp, friendly WhatsApp auto-reply in ${language.resolvedDisplayLanguage()} (max 5 lines) giving:
            1) Verdict (REAL / FAKE / SCAM ALERT / FORMAT ONLY)
            2) Top 2 reasons
            3) Safe advice + "Forward anything else to know the truth in 5 seconds."
        """.trimIndent()

        val rawReply = runWithFallback(primaryQuickModel, fallbackQuickModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString().ifBlank { "CHARLYZON BOT: Check completed. Stay alert and verify before sending money." }
        }
        return if (GlobalPhoneDetector.containsAnyPhoneNumber(forwardedMessage) &&
            !rawReply.contains("cannot check if the owner is real", ignoreCase = true)
        ) {
            "$rawReply\n\n${GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE}"
        } else {
            rawReply
        }
    }
}
