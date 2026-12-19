package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val ttsLocale: Locale,
    val fakeVoicePrefix: String,
    val realVoicePrefix: String
) {
    EN("EN", "English", Locale.US, "Warning! This looks FAKE.", "Verified! This looks REAL."),
    SW("SW", "Kiswahili", Locale("sw", "KE"), "Tahadhari! Hii ni FAKE.", "Imethibitishwa! Hii ni REAL."),
    FR("FR", "Français", Locale.FRANCE, "Attention! Ceci semble FAUX.", "Vérifié! Ceci semble RÉEL."),
    ES("ES", "Español", Locale("es", "ES"), "¡Atención! Esto parece FALSO.", "¡Verificado! Esto parece REAL."),
    AR("AR", "العربية", Locale("ar"), "تحذير! هذا يبدو مزيفًا.", "تم التحقق! هذا يبدو حقيقيًا."),
    HI("HI", "हिन्दी", Locale("hi", "IN"), "सावधान! यह नकली लगता है।", "सत्यापित! यह असली लगता है।"),
    ZH("ZH", "中文", Locale.SIMPLIFIED_CHINESE, "警告！这看起来是假的。", "已验证！这看起来是真的。"),
    PT("PT", "Português", Locale("pt", "BR"), "Atenção! Isto parece FALSO.", "Verificado! Isto parece REAL."),
    SIMPLE("SIMPLE", "Simple English", Locale.US, "Careful! This is FAKE.", "Good news! This is REAL."),
    SHENG("SHENG", "Sheng (KE)", Locale("sw", "KE"), "Rada! Hii kitu ni FAKE buda.", "Safi! Hii iko REAL msee."),
    HA("HA", "Hausa", Locale("ha", "NG"), "Hattara! Wannan karya ne, FAKE.", "Tabbatacce! Wannan gaskiya ne, REAL."),
    AM("AM", "Amharic", Locale("am", "ET"), "ማስጠንቀቂያ! ይህ ሐሰተኛ (FAKE) ነው።", "ተረጋግጧል! ይህ እውነተኛ (REAL) ነው።"),
    OTHER("OTHER", "Phone Language", Locale.getDefault(), "Warning! This looks FAKE.", "Verified! This looks REAL.");

    fun resolvedTtsLocale(): Locale = if (this == OTHER) Locale.getDefault() else ttsLocale

    fun resolvedDisplayLanguage(): String =
        if (this == OTHER) {
            Locale.getDefault().getDisplayLanguage(Locale.ENGLISH).ifBlank { "English" }
        } else {
            displayName
        }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class MediaScanType(val wireValue: String, val label: String) {
    PHOTO("PHOTO", "Photo"),
    VIDEO("VIDEO", "Video"),
    AUDIO("AUDIO", "Voice / Audio"),
    TEXT("TEXT", "Text / SMS"),
    DOCUMENT("DOCUMENT", "Document / PDF"),
    MPESA_SCREENSHOT("MPESA_SCREENSHOT", "M-Pesa / Bank"),
    LINK("LINK", "Link / URL"),
    PHONE_NUMBER("PHONE_NUMBER", "Phone Number");

    companion object {
        fun fromWire(value: String?): MediaScanType =
            entries.firstOrNull { it.wireValue == value } ?: PHOTO
    }
}

enum class ForensicVerdict(val wireValue: String) {
    REAL("REAL"),
    AI_FAKE("AI_FAKE"),
    SCAM_ALERT("SCAM_ALERT"),
    SUSPICIOUS("SUSPICIOUS");

    companion object {
        fun fromWire(value: String?): ForensicVerdict =
            entries.firstOrNull { it.wireValue == value } ?: SUSPICIOUS
    }
}

enum class PaymentMode(
    val wireValue: String,
    val title: String,
    val subtitle: String,
    val regionTag: String
) {
    M_PESA(
        wireValue = "M_PESA",
        title = "M-Pesa",
        subtitle = "Kenya & East Africa (KES Mobile Money)",
        regionTag = "Kenya / East Africa"
    ),
    PAYONEER(
        wireValue = "PAYONEER",
        title = "Payoneer",
        subtitle = "Global & International (USD / EUR / GBP / Card & Bank)",
        regionTag = "Global / Worldwide"
    );

    companion object {
        fun fromWire(value: String?): PaymentMode =
            entries.firstOrNull { it.wireValue == value } ?: M_PESA
    }
}

enum class SignCategory(val label: String, val countLabel: String) {
    PHOTO("Photo", "10 Signs"),
    VIDEO("Video", "8 Signs"),
    VOICE("Voice", "6 Signs"),
    DOCUMENT("Document", "12 Signs")
}

data class ForensicSign(
    val id: String,
    val category: SignCategory,
    val title: String,
    val simpleTip: String,
    val swahiliTip: String
)

enum class ScamCategory(val wireValue: String, val label: String) {
    FAKE_MPESA("FAKE_MPESA", "Fake M-Pesa / Mobile Money"),
    FAKE_JOB("FAKE_JOB", "Fake Jobs"),
    FAKE_LOAN("FAKE_LOAN", "Fake Loans"),
    FAKE_GIVEAWAY("FAKE_GIVEAWAY", "Fake Giveaways"),
    FAKE_NEWS("FAKE_NEWS", "Fake News"),
    FAKE_PASTOR("FAKE_PASTOR", "Fake Pastors / Miracles"),
    FAKE_CELEBRITY("FAKE_CELEBRITY", "Fake Celebrities"),
    AI_DEEPFAKE("AI_DEEPFAKE", "AI Deepfake");

    companion object {
        fun fromWire(value: String?): ScamCategory =
            entries.firstOrNull { it.wireValue == value } ?: AI_DEEPFAKE
    }
}

data class ScamPatternEntry(
    val id: String,
    val category: ScamCategory,
    val region: String,
    val title: String,
    val redFlags: List<String>,
    val exampleHook: String,
    val protectionTip: String
)

data class LocalMetadataReport(
    val contentHash: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val cameraMakeModel: String?,
    val captureDate: String?,
    val softwareTag: String?,
    val durationMs: Long?,
    val c2paDetected: Boolean,
    val synthIdOrDigitalSourceDetected: Boolean,
    val watermarkSummary: String,
    val metadataSummary: String
)

data class ForensicAnalysisResult(
    val contentHash: String,
    val mediaType: MediaScanType,
    val inputLabel: String,
    val verdict: ForensicVerdict,
    val aiProbability: Int,
    val confidenceScore: Int,
    val headline: String,
    val reasons: List<String>,
    val africanSignsMatched: List<String>,
    val scamCategory: String,
    val safetyAdvice: String,
    val spokenSummary: String,
    val metadataSummary: String,
    val watermarkStatus: String,
    val language: AppLanguage,
    val communityWarningMatch: CommunityWarning? = null,
    val knownScamTitle: String? = null,
    val isOfflineCheck: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Charlyzon User",
    val phoneNumber: String = "",
    val region: String = "Kenya",
    val language: String = "EN",
    val dailyChecksUsed: Long = 0L,
    val lastCheckDay: String = "",
    val testUnlimitedEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScanRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentHash: String = "",
    val mediaType: String = "PHOTO",
    val inputLabel: String = "",
    val verdict: String = "SUSPICIOUS",
    val aiProbability: Long = 0L,
    val confidenceScore: Long = 0L,
    val reasons: List<String> = emptyList(),
    val africanSignsMatched: List<String> = emptyList(),
    val metadataSummary: String = "",
    val watermarkStatus: String = "",
    val language: String = "EN",
    val reportedWrong: Boolean = false,
    val humanReviewRequested: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityWarning(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentHash: String = "",
    val scamCategory: String = "FAKE_MPESA",
    val country: String = "Kenya",
    val title: String = "",
    val summary: String = "",
    val reportCount: Long = 1L,
    @get:PropertyName("isPublicWarning")
    @PropertyName("isPublicWarning")
    val isPublicWarning: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HumanReviewTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scanId: String = "",
    val contentHash: String = "",
    val reason: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
