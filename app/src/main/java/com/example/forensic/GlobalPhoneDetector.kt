package com.example.forensic

import com.example.model.AppLanguage
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType

data class PhoneInspectionResult(
    val rawText: String,
    val normalizedNumber: String,
    val callingCode: String?,
    val countryLabel: String,
    val digitCount: Int,
    val isValidFormat: Boolean,
    val isStandalone: Boolean
)

object GlobalPhoneDetector {

    /**
     * Exact mandatory warning required whenever a user checks any phone number
     * from any country in the world. Never claim a phone number belongs to a real person.
     */
    const val OWNER_CANNOT_VERIFY_MESSAGE =
        "This looks like a real phone format for that country, but I cannot check if the owner is real. Only the phone company in that country can check that."

    private const val INVALID_FORMAT_OWNER_NOTE =
        "This does not look like a valid phone number format for any country, and even for valid numbers I cannot check if the owner is real. Only the phone company in that country can check that."

    // Characters allowed when a user pastes a standalone phone number
    private val STANDALONE_ALLOWED_REGEX = Regex("^[+0-9()\\-./\\s]{5,28}$")
    // Exclude plain ISO dates like 2026-12-19 or 19/12/2026
    private val DATE_LIKE_REGEX = Regex("^\\d{4}[-/.]\\d{1,2}[-/.]\\d{1,2}$|^\\d{1,2}[-/.]\\d{1,2}[-/.]\\d{4}$")
    // Find phone-like sequences inside longer SMS / WhatsApp messages
    private val EMBEDDED_PHONE_REGEX = Regex(
        "(?<![\\w+])(?:\\+|00)?\\d[\\d\\s().\\-]{5,20}\\d(?!\\w)"
    )

    // Comprehensive worldwide ITU-T E.164 calling code directory (3-digit, 2-digit, 1-digit)
    private val COUNTRY_CODES: Map<String, String> = mapOf(
        // 1-digit
        "1" to "USA / Canada / North America & Caribbean",
        "7" to "Russia / Kazakhstan",
        // 2-digit
        "20" to "Egypt",
        "27" to "South Africa",
        "30" to "Greece",
        "31" to "Netherlands",
        "32" to "Belgium",
        "33" to "France",
        "34" to "Spain",
        "36" to "Hungary",
        "39" to "Italy",
        "40" to "Romania",
        "41" to "Switzerland",
        "43" to "Austria",
        "44" to "United Kingdom",
        "45" to "Denmark",
        "46" to "Sweden",
        "47" to "Norway",
        "48" to "Poland",
        "49" to "Germany",
        "51" to "Peru",
        "52" to "Mexico",
        "53" to "Cuba",
        "54" to "Argentina",
        "55" to "Brazil",
        "56" to "Chile",
        "57" to "Colombia",
        "58" to "Venezuela",
        "60" to "Malaysia",
        "61" to "Australia",
        "62" to "Indonesia",
        "63" to "Philippines",
        "64" to "New Zealand",
        "65" to "Singapore",
        "66" to "Thailand",
        "81" to "Japan",
        "82" to "South Korea",
        "84" to "Vietnam",
        "86" to "China",
        "90" to "Turkey",
        "91" to "India",
        "92" to "Pakistan",
        "93" to "Afghanistan",
        "94" to "Sri Lanka",
        "95" to "Myanmar",
        "98" to "Iran",
        // 3-digit — Africa
        "211" to "South Sudan",
        "212" to "Morocco",
        "213" to "Algeria",
        "216" to "Tunisia",
        "218" to "Libya",
        "220" to "Gambia",
        "221" to "Senegal",
        "222" to "Mauritania",
        "223" to "Mali",
        "224" to "Guinea",
        "225" to "Côte d'Ivoire",
        "226" to "Burkina Faso",
        "227" to "Niger",
        "228" to "Togo",
        "229" to "Benin",
        "230" to "Mauritius",
        "231" to "Liberia",
        "232" to "Sierra Leone",
        "233" to "Ghana",
        "234" to "Nigeria",
        "235" to "Chad",
        "236" to "Central African Republic",
        "237" to "Cameroon",
        "238" to "Cabo Verde",
        "239" to "São Tomé and Príncipe",
        "240" to "Equatorial Guinea",
        "241" to "Gabon",
        "242" to "Republic of the Congo",
        "243" to "DR Congo",
        "244" to "Angola",
        "245" to "Guinea-Bissau",
        "246" to "British Indian Ocean Territory",
        "248" to "Seychelles",
        "249" to "Sudan",
        "250" to "Rwanda",
        "251" to "Ethiopia",
        "252" to "Somalia",
        "253" to "Djibouti",
        "254" to "Kenya",
        "255" to "Tanzania",
        "256" to "Uganda",
        "257" to "Burundi",
        "258" to "Mozambique",
        "260" to "Zambia",
        "261" to "Madagascar",
        "262" to "Réunion / Mayotte",
        "263" to "Zimbabwe",
        "264" to "Namibia",
        "265" to "Malawi",
        "266" to "Lesotho",
        "267" to "Botswana",
        "268" to "Eswatini",
        "269" to "Comoros",
        "290" to "Saint Helena",
        "291" to "Eritrea",
        "297" to "Aruba",
        "298" to "Faroe Islands",
        "299" to "Greenland",
        // 3-digit — Europe
        "350" to "Gibraltar",
        "351" to "Portugal",
        "352" to "Luxembourg",
        "353" to "Ireland",
        "354" to "Iceland",
        "355" to "Albania",
        "356" to "Malta",
        "357" to "Cyprus",
        "358" to "Finland",
        "359" to "Bulgaria",
        "370" to "Lithuania",
        "371" to "Latvia",
        "372" to "Estonia",
        "373" to "Moldova",
        "374" to "Armenia",
        "375" to "Belarus",
        "376" to "Andorra",
        "377" to "Monaco",
        "378" to "San Marino",
        "380" to "Ukraine",
        "381" to "Serbia",
        "382" to "Montenegro",
        "383" to "Kosovo",
        "385" to "Croatia",
        "386" to "Slovenia",
        "387" to "Bosnia and Herzegovina",
        "389" to "North Macedonia",
        "420" to "Czech Republic",
        "421" to "Slovakia",
        "423" to "Liechtenstein",
        // 3-digit — Americas & Caribbean
        "500" to "Falkland Islands",
        "501" to "Belize",
        "502" to "Guatemala",
        "503" to "El Salvador",
        "504" to "Honduras",
        "505" to "Nicaragua",
        "506" to "Costa Rica",
        "507" to "Panama",
        "508" to "Saint Pierre and Miquelon",
        "509" to "Haiti",
        "590" to "Guadeloupe",
        "591" to "Bolivia",
        "592" to "Guyana",
        "593" to "Ecuador",
        "594" to "French Guiana",
        "595" to "Paraguay",
        "596" to "Martinique",
        "597" to "Suriname",
        "598" to "Uruguay",
        "599" to "Curaçao / Caribbean Netherlands",
        // 3-digit — SE Asia & Oceania
        "670" to "Timor-Leste",
        "672" to "Norfolk Island / Antarctica",
        "673" to "Brunei",
        "674" to "Nauru",
        "675" to "Papua New Guinea",
        "676" to "Tonga",
        "677" to "Solomon Islands",
        "678" to "Vanuatu",
        "679" to "Fiji",
        "680" to "Palau",
        "681" to "Wallis and Futuna",
        "682" to "Cook Islands",
        "683" to "Niue",
        "685" to "Samoa",
        "686" to "Kiribati",
        "687" to "New Caledonia",
        "688" to "Tuvalu",
        "689" to "French Polynesia",
        "690" to "Tokelau",
        "691" to "Micronesia",
        "692" to "Marshall Islands",
        // 3-digit — East / South Asia
        "850" to "North Korea",
        "852" to "Hong Kong",
        "853" to "Macau",
        "855" to "Cambodia",
        "856" to "Laos",
        "880" to "Bangladesh",
        "886" to "Taiwan",
        // 3-digit — Middle East & Central Asia
        "960" to "Maldives",
        "961" to "Lebanon",
        "962" to "Jordan",
        "963" to "Syria",
        "964" to "Iraq",
        "965" to "Kuwait",
        "966" to "Saudi Arabia",
        "967" to "Yemen",
        "968" to "Oman",
        "970" to "Palestine",
        "971" to "United Arab Emirates",
        "972" to "Israel",
        "973" to "Bahrain",
        "974" to "Qatar",
        "975" to "Bhutan",
        "976" to "Mongolia",
        "977" to "Nepal",
        "992" to "Tajikistan",
        "993" to "Turkmenistan",
        "994" to "Azerbaijan",
        "995" to "Georgia",
        "996" to "Kyrgyzstan",
        "998" to "Uzbekistan"
    )

    fun isStandalonePhoneNumber(rawText: String): Boolean {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || trimmed.length > 28) return false
        if (trimmed.contains("http", ignoreCase = true) || trimmed.contains("www.", ignoreCase = true)) return false
        if (DATE_LIKE_REGEX.matches(trimmed)) return false
        if (!STANDALONE_ALLOWED_REGEX.matches(trimmed)) return false
        val digitsOnly = trimmed.filter { it.isDigit() }
        // Accept 5-20 digits as a phone check attempt (valid E.164 is 7-15 digits)
        return digitsOnly.length in 5..20 && trimmed.count { it == '+' } <= 1
    }

    fun inspectStandalone(rawText: String): PhoneInspectionResult? {
        if (!isStandalonePhoneNumber(rawText)) return null
        return inspectCandidate(rawText.trim(), isStandalone = true)
    }

    fun extractPhoneNumbers(rawText: String): List<PhoneInspectionResult> {
        if (rawText.isBlank()) return emptyList()
        val results = mutableListOf<PhoneInspectionResult>()
        val seen = mutableSetOf<String>()
        EMBEDDED_PHONE_REGEX.findAll(rawText).forEach { match ->
            val candidate = match.value.trim()
            if (DATE_LIKE_REGEX.matches(candidate)) return@forEach
            val parsed = inspectCandidate(candidate, isStandalone = false)
            if (parsed.isValidFormat && seen.add(parsed.normalizedNumber)) {
                results.add(parsed)
            }
        }
        return results
    }

    fun containsAnyPhoneNumber(rawText: String): Boolean {
        return isStandalonePhoneNumber(rawText) || extractPhoneNumbers(rawText).isNotEmpty()
    }

    private fun inspectCandidate(candidate: String, isStandalone: Boolean): PhoneInspectionResult {
        val trimmed = candidate.trim()
        val startsWithPlus = trimmed.startsWith("+")
        val startsWithDoubleZero = trimmed.startsWith("00")
        val digitsOnly = trimmed.filter { it.isDigit() }

        val intlDigits = when {
            startsWithPlus -> digitsOnly
            startsWithDoubleZero && digitsOnly.length > 2 -> digitsOnly.drop(2)
            else -> null
        }

        val matchedPrefix = intlDigits?.let { findCallingCode(it) }
        val isAllSameDigit = digitsOnly.isNotEmpty() && digitsOnly.all { it == digitsOnly[0] }
        val lengthLooksValid = when {
            intlDigits != null -> intlDigits.length in 7..15 && matchedPrefix != null
            else -> digitsOnly.length in 7..15
        }

        val isValidFormat = lengthLooksValid && !isAllSameDigit
        val normalized = when {
            intlDigits != null -> "+$intlDigits"
            else -> digitsOnly
        }
        val countryLabel = when {
            matchedPrefix != null -> COUNTRY_CODES[matchedPrefix] ?: "International (+$matchedPrefix)"
            intlDigits != null -> "Unknown Country Code"
            else -> "Local / National Format (no country code)"
        }

        return PhoneInspectionResult(
            rawText = trimmed,
            normalizedNumber = normalized,
            callingCode = matchedPrefix?.let { "+$it" },
            countryLabel = countryLabel,
            digitCount = intlDigits?.length ?: digitsOnly.length,
            isValidFormat = isValidFormat,
            isStandalone = isStandalone
        )
    }

    private fun findCallingCode(internationalDigits: String): String? {
        for (len in 3 downTo 1) {
            if (internationalDigits.length > len) {
                val prefix = internationalDigits.substring(0, len)
                if (COUNTRY_CODES.containsKey(prefix)) {
                    return prefix
                }
            }
        }
        return null
    }

    fun buildStandalonePhoneResult(
        payload: PreparedForensicPayload,
        inspection: PhoneInspectionResult,
        language: AppLanguage,
        isOfflineCheck: Boolean
    ): ForensicAnalysisResult {
        val message = if (inspection.isValidFormat) {
            OWNER_CANNOT_VERIFY_MESSAGE
        } else {
            INVALID_FORMAT_OWNER_NOTE
        }

        val headline = if (inspection.isValidFormat) {
            if (inspection.callingCode != null) {
                "${inspection.countryLabel} Phone Format"
            } else {
                "Phone Format Only — Owner Unverified"
            }
        } else {
            "Unrecognized Phone Format"
        }

        val reasons = buildList {
            add(message)
            if (inspection.callingCode != null) {
                add("Detected country calling code: ${inspection.callingCode} (${inspection.countryLabel}).")
            } else {
                add("No international country code (+XX) included. Add + and the country code for country lookup.")
            }
            add("Digit count checked: ${inspection.digitCount} digits (global ITU-T E.164 range is 7–15 digits).")
            add("Caller ID, WhatsApp names, and profile photos can be spoofed by scammers anywhere in the world.")
        }

        return ForensicAnalysisResult(
            contentHash = payload.metadata.contentHash,
            mediaType = MediaScanType.PHONE_NUMBER,
            inputLabel = inspection.normalizedNumber,
            verdict = ForensicVerdict.SUSPICIOUS,
            aiProbability = 50,
            confidenceScore = 100,
            headline = headline,
            reasons = reasons,
            africanSignsMatched = listOf("GLOBAL-PH: Format Only — Owner Cannot Be Verified"),
            scamCategory = "NONE",
            safetyAdvice = message,
            spokenSummary = message,
            metadataSummary = payload.metadata.metadataSummary,
            watermarkStatus = "Global phone number format check only (no carrier ownership lookup)",
            language = language,
            communityWarningMatch = null,
            knownScamTitle = null,
            isOfflineCheck = isOfflineCheck
        )
    }

    /**
     * Guarantees that any scan result whose source text included a phone number
     * NEVER claims the owner is a real person and always carries the exact required message.
     */
    fun enforcePhoneDisclaimer(
        result: ForensicAnalysisResult,
        sourceText: String?
    ): ForensicAnalysisResult {
        if (sourceText.isNullOrBlank()) return result
        val found = extractPhoneNumbers(sourceText)
        if (found.isEmpty()) return result

        val alreadyHasDisclaimer = result.reasons.any {
            it.contains("cannot check if the owner is real", ignoreCase = true)
        } || result.safetyAdvice.contains("cannot check if the owner is real", ignoreCase = true)

        val countrySummary = found.take(2).joinToString(", ") {
            if (it.callingCode != null) "${it.callingCode} (${it.countryLabel})" else it.normalizedNumber
        }

        val updatedReasons = if (alreadyHasDisclaimer) {
            result.reasons
        } else {
            result.reasons + "$OWNER_CANNOT_VERIFY_MESSAGE (Detected: $countrySummary)"
        }

        val updatedAdvice = if (result.safetyAdvice.contains("cannot check if the owner is real", ignoreCase = true)) {
            result.safetyAdvice
        } else {
            "${result.safetyAdvice.trim()} $OWNER_CANNOT_VERIFY_MESSAGE".trim()
        }

        return result.copy(
            reasons = updatedReasons,
            safetyAdvice = updatedAdvice
        )
    }
}
