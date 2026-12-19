package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ForensicLesson(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val points: List<String>,
    val keyTakeaway: String
)

data class DailyForensicCase(
    val id: String,
    val caseTitle: String,
    val category: String,
    val scenario: String,
    val clues: List<String>,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

object ForensicLabCatalog {

    val lessons: List<ForensicLesson> = listOf(
        ForensicLesson(
            id = "lesson_fingerprint",
            title = "What is a Fingerprint?",
            category = "BASICS",
            summary = "Every person — and every digital file — has a unique fingerprint that helps investigators tell if it was changed or copied.",
            points = listOf(
                "Human Fingerprints: Tiny ridges on your fingers form loops, whorls, or arches. No two people share the exact same pattern — not even identical twins!",
                "Digital Fingerprints (SHA-256): In Charlyzon Forensic Lab, every photo, video, or document gets a unique digital code called a hash.",
                "Even if a scammer changes ONE tiny dot in a fake receipt, its digital fingerprint changes completely."
            ),
            keyTakeaway = "Just like your thumbprint identifies you, a file's SHA-256 fingerprint proves if evidence was edited."
        ),
        ForensicLesson(
            id = "lesson_fake_news",
            title = "What is Fake News?",
            category = "MEDIA LITERACY",
            summary = "Fake news is false or edited information shared to trick, scare, or scam people on WhatsApp, TikTok, Facebook, or SMS.",
            points = listOf(
                "Look for panic phrases like 'FORWARD TO 10 GROUPS NOW!' or 'Banks closing tomorrow!'",
                "Old photos are often recycled with new false headlines to start rumors.",
                "Scammers edit official logos or news screenshots to make lies look trustworthy.",
                "Always check at least 2 trusted official sources before forwarding."
            ),
            keyTakeaway = "Pause before you share: Fake news spreads fastest when people react with fear or excitement."
        ),
        ForensicLesson(
            id = "lesson_spot_ai",
            title = "How to Spot AI?",
            category = "AI DETECTION",
            summary = "AI photos, videos, and voices can look very real at first glance — but detectives check hidden visual, audio, and file clues.",
            points = listOf(
                "Hands & Fingers: Count carefully — AI often makes 6 fingers or melted knuckles.",
                "Eyes & Skin: Plastic-smooth skin with no pores, or white light reflections that don't match in both eyes.",
                "Background Text: Shop signs, number plates, or T-shirt words turn into gibberish letters.",
                "Videos & Voices: Robotic blinking, blurry lip-sync, or a cloned voice that never pauses to breathe.",
                "Hidden File Clues: Missing camera EXIF info, or hidden C2PA / SynthID AI watermarks."
            ),
            keyTakeaway = "Check hands, eyes, background text, lip-sync, and file metadata together before deciding REAL or AI."
        ),
        ForensicLesson(
            id = "lesson_scam_money",
            title = "How to Spot Fake M-Pesa / Bank Alerts",
            category = "SCAM DEFENSE",
            summary = "Fake payment screenshots and copied SMS texts trick shopkeepers, boda riders, and students every day.",
            points = listOf(
                "Check the sender: Real M-Pesa comes from 'MPESA', never a random personal phone number.",
                "Check the math: Previous balance minus payment plus fee must match the new balance.",
                "Watch for edited digits that sit slightly crooked, thicker, or blurrier than nearby text."
            ),
            keyTakeaway = "Never release goods or refund money based on a screenshot — dial *334# or open your official bank app."
        ),
        ForensicLesson(
            id = "lesson_report_evidence",
            title = "How to Save & Report Evidence",
            category = "DETECTIVE SKILLS",
            summary = "If you receive cyberbullying, fraud, or a deepfake threat, keeping clean evidence helps teachers and police act fast.",
            points = listOf(
                "Do not crop or edit the suspicious screenshot — keep the original copy.",
                "Scan it inside Forensic Lab so it is saved in your Case Files with its SHA-256 fingerprint.",
                "Tap the PDF Report button to create a clean summary to share with your teacher, parent, or police."
            ),
            keyTakeaway = "Good detectives preserve the original evidence and share clear, dated reports."
        )
    )

    val dailyCases: List<DailyForensicCase> = listOf(
        DailyForensicCase(
            id = "daily_01",
            caseTitle = "The Midnight M-Pesa SMS",
            category = "PAYMENT SCAM",
            scenario = "A buyer sends you an SMS screenshot claiming Ksh 4,500 was paid to your phone. He rushes you to hand over the item before checking your phone.",
            clues = listOf(
                "The sender ID at the top is '+254 712 000 111' instead of 'MPESA'.",
                "The amount '4,500' looks blurrier than the rest of the message.",
                "Your real balance inside *334# has not changed."
            ),
            options = listOf(
                "Hand over the item because there is a screenshot",
                "Fake alert — refuse and confirm inside *334# first",
                "Send Ksh 1,000 back to test the buyer"
            ),
            correctOptionIndex = 1,
            explanation = "Official M-Pesa messages always come from 'MPESA', never a personal phone number. Blurry edited digits and rushing you are classic fake payment signs."
        ),
        DailyForensicCase(
            id = "daily_02",
            caseTitle = "The Six-Fingered School Photo",
            category = "AI IMAGE MYSTERY",
            scenario = "A shocking photo goes viral claiming a giant flood hit the town square last night. You zoom in like a detective.",
            clues = listOf(
                "A bystander holding an umbrella has 6 fingers on one hand.",
                "A shop sign behind him reads 'SHP0R GR0C3Y' with warped letters.",
                "No camera EXIF model or date is inside the image file."
            ),
            options = listOf(
                "It is 100% REAL breaking news",
                "It is likely AI-generated fake news",
                "Forward it to 5 WhatsApp groups to ask"
            ),
            correctOptionIndex = 1,
            explanation = "Extra fingers, gibberish background shop signs, and missing camera metadata are 3 strong forensic clues of an AI-generated image."
        ),
        DailyForensicCase(
            id = "daily_03",
            caseTitle = "The Urgent Voice Note",
            category = "CLONED VOICE",
            scenario = "You receive a voice note sounding like your uncle crying for Ksh 3,000 immediately to pay a hospital bill on a brand-new number.",
            clues = listOf(
                "He speaks for 20 fast seconds with zero natural breath pauses.",
                "The letter 'S' buzzes with a metallic robotic sound.",
                "He refuses to answer a live phone call or secret family question."
            ),
            options = listOf(
                "It is likely an AI cloned voice scam — call his real number first",
                "Send the money fast before anything bad happens",
                "Reply with your M-Pesa PIN for verification"
            ),
            correctOptionIndex = 0,
            explanation = "AI voice clones often miss natural breathing, sound metallic on 'S' sounds, and scammers refuse live verification calls."
        ),
        DailyForensicCase(
            id = "daily_04",
            caseTitle = "The Free Laptop Giveaway Link",
            category = "PHISHING LINK",
            scenario = "A message promises a FREE laptop for students if you click 'school-laptop-gift.xyz' and enter your password.",
            clues = listOf(
                "Domain ends in '.xyz' instead of an official school or '.gov' site.",
                "It warns: 'Offer expires in 5 minutes — forward to 10 friends!'",
                "It asks for your account password or OTP code."
            ),
            options = listOf(
                "Click quickly and enter your password",
                "Phishing scam — do not click or share passwords",
                "Forward it to classmates to help them"
            ),
            correctOptionIndex = 1,
            explanation = "Lookalike '.xyz' links, urgent countdowns, and asking for passwords or OTPs are classic phishing traps."
        ),
        DailyForensicCase(
            id = "daily_05",
            caseTitle = "The Canva Job Offer Letter",
            category = "FAKE DOCUMENT",
            scenario = "A WhatsApp contact sends a PDF job offer asking you to pay Ksh 2,500 for a medical clearance fee to a personal number.",
            clues = listOf(
                "The PDF metadata shows Creator: 'Canva Free Editor'.",
                "The official government stamp looks blurry and pixelated.",
                "They ask for a fee before you even attend an interview."
            ),
            options = listOf(
                "Pay the clearance fee immediately",
                "Fake document scam — real jobs don't use Canva stamps or demand upfront fees",
                "Share your national ID and bank password"
            ),
            correctOptionIndex = 1,
            explanation = "Official hiring letters are never designed in Canva with blurry pasted stamps, and legitimate employers never demand upfront mobile money fees."
        ),
        DailyForensicCase(
            id = "daily_06",
            caseTitle = "The Floating Blink Video",
            category = "DEEPFAKE VIDEO",
            scenario = "A short clip shows a famous leader telling everyone to send money to a secret crypto link to double it overnight.",
            clues = listOf(
                "The speaker's lips lag slightly behind the audio.",
                "A soft glowing halo blurs around his jawline when he turns his head.",
                "He never blinks during the entire 25-second clip."
            ),
            options = listOf(
                "It is a real official speech",
                "Deepfake scam video — ignore and report",
                "Send crypto right away to test it"
            ),
            correctOptionIndex = 1,
            explanation = "Jawline halo blur, lip-sync lag, lack of blinking, and 'double your money' promises are unmistakable signs of a deepfake scam video."
        ),
        DailyForensicCase(
            id = "daily_07",
            caseTitle = "The Unknown Global Number",
            category = "PHONE CHECK",
            scenario = "A stranger messages you from '+44 7700 900123' claiming to be a famous billionaire giving away prizes.",
            clues = listOf(
                "The format matches a UK (+44) phone number pattern.",
                "You have no way to confirm the real registered owner.",
                "They ask for a small shipping fee first."
            ),
            options = listOf(
                "Trust them because the UK number format looks real",
                "Format alone cannot prove the owner is real — do not send money",
                "Share your home address and card details"
            ),
            correctOptionIndex = 1,
            explanation = "Only the phone company in that country can verify who owns a number. A valid phone format never proves a stranger is telling the truth."
        )
    )

    fun todayUtcKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date())
    }

    fun todayCaseIndex(): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return (dayOfYear - 1).coerceAtLeast(0) % dailyCases.size
    }

    fun todayDailyCase(): DailyForensicCase = dailyCases[todayCaseIndex()]

    fun todayCaseNumberLabel(): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val day = cal.get(Calendar.DAY_OF_YEAR)
        return "DAILY CASE #$day"
    }
}
