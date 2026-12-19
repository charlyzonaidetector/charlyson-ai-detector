package com.example.data

import com.example.model.AppLanguage
import com.example.model.ForensicSign
import com.example.model.ScamCategory
import com.example.model.ScamPatternEntry
import com.example.model.SignCategory

object AfricanForensicCatalog {

    const val OWNER_NAME = "Comrades Charlyson"
    const val SLOGAN = "Forward It. Know The Truth In 5 Seconds."
    const val APP_EMAIL = "charlyzonaisuperdetector@gmail.com"
    const val ADMIN_SUPPORT_EMAIL = APP_EMAIL
    const val PAYONEER_MERCHANT_EMAIL = "charlyzonaidetector@gmail.com"
    const val PAYONEER_RETURN_SCHEME = "charlyzon"
    const val PAYONEER_RETURN_HOST = "payment"
    const val PAYONEER_RETURN_SUCCESS_PATH = "/payoneer/success"
    const val PAYONEER_RETURN_CANCEL_PATH = "/payoneer/cancel"
    const val PAYONEER_RETURN_SUCCESS_URL = "charlyzon://payment/payoneer/success"
    const val PRO_PRICE_KES_MONTHLY = 100
    const val SHOW_PAYONEER_PAYMENT = true
    const val COMMUNITY_WARNING_THRESHOLD = 10L

    // 36 African + Global Forensic Signs: 10 Photo + 8 Video + 6 Voice + 12 Document
    val thirtySixSigns: List<ForensicSign> = listOf(
        // PHOTO (10)
        ForensicSign("PH-01", SignCategory.PHOTO, "Extra or Melted Fingers", "Count fingers & thumbs — AI often draws 6 fingers or fused knuckles.", "Hesabu vidole — AI huweka vidole 6 au vilivyoungana."),
        ForensicSign("PH-02", SignCategory.PHOTO, "Mismatched Eye Catchlights", "Check white light reflections in both pupils; real eyes mirror the same sun/lamp.", "Angalia mwangaza ndani ya macho yote mawili; ya kweli yanafanana."),
        ForensicSign("PH-03", SignCategory.PHOTO, "Plastic / Wax Skin Texture", "Skin pores disappear under smooth plastic sheen while hair edges float.", "Ngozi inaonekana kama plastiki bila vinyweleo vya kawaida."),
        ForensicSign("PH-04", SignCategory.PHOTO, "Garbled Shop & Matatu Signs", "Zoom into background shop boards, plate numbers, or T-shirt letters for gibberish.", "Kuza maandishi ya nyuma kama mabango au namba za gari."),
        ForensicSign("PH-05", SignCategory.PHOTO, "Broken Jewelry & Glasses", "Earrings, chains, and spectacle frames melt into skin or lose symmetry.", "Hereni, cheni au miwani huonekana imepinda au kuingia ngozini."),
        ForensicSign("PH-06", SignCategory.PHOTO, "Shadow Direction Conflict", "Person's shadow points left while trees or boda shadows point right.", "Vivuli vya watu na vitu vinaelekea pande tofauti."),
        ForensicSign("PH-07", SignCategory.PHOTO, "Uniform Tooth Blobs", "Teeth merge into one smooth white strip without natural gaps.", "Meno yanaonekana kama mstari mmoja mweupe bila nafasi."),
        ForensicSign("PH-08", SignCategory.PHOTO, "African Print Pattern Drift", "Kitenge / Ankara / Maasai shuka patterns warp impossibly across folds.", "Mifumo ya kitenge au shuka hubadilika ghafla katikati ya nguo."),
        ForensicSign("PH-09", SignCategory.PHOTO, "Missing Camera EXIF & AI Software Tag", "Original phone photos carry camera model & date; AI exports strip EXIF or tag Midjourney/DALL-E.", "Picha halisi ina jina la simu/kamera na tarehe; za AI hukosa."),
        ForensicSign("PH-10", SignCategory.PHOTO, "C2PA / SynthID AI Watermark", "Hidden cryptographic provenance or SynthID pixels prove AI generation.", "Alama ya siri ya C2PA au SynthID inaonyesha imetengenezwa na AI."),

        // VIDEO (8)
        ForensicSign("VD-01", SignCategory.VIDEO, "Unnatural Blinking Rhythm", "Deepfake faces rarely blink, or blink in robotic double-flashes.", "Uso wa deepfake haupepesi macho kawaida."),
        ForensicSign("VD-02", SignCategory.VIDEO, "Lip-Sync & Jawline Ghosting", "Mouth edges blur or shimmer when speaking fast Swahili, Pidgin, or English.", "Mdomo na taya vinatetemeka au kuchelewa sauti."),
        ForensicSign("VD-03", SignCategory.VIDEO, "Face-Edge Halo Blur", "A soft ring blurs where a swapped face meets hair, hijab, or collar.", "Kuna ukungu kando ya uso pale unapokutana na nywele au shingo."),
        ForensicSign("VD-04", SignCategory.VIDEO, "Static Background Crowd", "People behind a fake politician or pastor freeze or warp unnaturally.", "Watu wa nyuma hawasogei kawaida au wanayeyuka."),
        ForensicSign("VD-05", SignCategory.VIDEO, "Flickering Teeth & Tongue", "Inside of mouth turns black or flickers frame-by-frame.", "Meno na ulimi hubadilika rangi kila sekunde."),
        ForensicSign("VD-06", SignCategory.VIDEO, "Head Turn Distortion", "Profile view stretches nose or ear when speaker turns sideways.", "Kichwa kikigeuka upande, pua au sikio linavutika."),
        ForensicSign("VD-07", SignCategory.VIDEO, "Lighting Disconnect on Face", "Studio-lit face pasted onto dim outdoor rally or church scene.", "Mwanga wa usoni haulingani na mwanga wa mazingira."),
        ForensicSign("VD-08", SignCategory.VIDEO, "Frame-Drop Compression Splice", "Sudden 2-frame jump right before a celebrity or pastor endorses a scam.", "Video inaruka ghafla kabla ya tangazo la pesa au zawadi."),

        // VOICE (6)
        ForensicSign("VC-01", SignCategory.VOICE, "Zero Breath & Micro-Pauses", "AI cloned voices speak long urgent sentences without natural inhaling.", "Sauti ya AI haivuti pumzi kawaida katikati ya maneno."),
        ForensicSign("VC-02", SignCategory.VOICE, "Metallic Robotic Sibilance", "'S', 'Sh', and 'Ch' sounds buzz with metallic ringing artifacts.", "Herufi za S na Sh zinalia kama chuma au redio mbovu."),
        ForensicSign("VC-03", SignCategory.VOICE, "Flat Local Accent Cadence", "Swahili, Sheng, Pidgin, Yoruba, Hausa, or Amharic tones sound overly flat or mis-stressed.", "Lafudhi ya Kiswahili, Sheng au lugha za nyumbani inasikika si ya asili."),
        ForensicSign("VC-04", SignCategory.VOICE, "Dead Silence Noise Floor", "Background drops to pure 0dB digital silence between words instead of room air.", "Kuna ukimya wa bandia katikati ya maneno bila sauti ya mazingira."),
        ForensicSign("VC-05", SignCategory.VOICE, "Urgent Kidnap / Boss Money Script", "Cloned relative/boss voice demanding instant M-Pesa/MoMo without answering personal questions.", "Sauti ya jamaa au bosi inaomba pesa kwa haraka bila kukubali swali la siri."),
        ForensicSign("VC-06", SignCategory.VOICE, "Spliced Waveform Jumps", "Volume and pitch snap abruptly between stitched phrases.", "Kiwango cha sauti kinaruka ghafla kati ya sentensi."),

        // DOCUMENT (12)
        ForensicSign("DC-01", SignCategory.DOCUMENT, "M-Pesa / MoMo Code Format Error", "Fake transaction IDs fail Safaricom/MTN/Airtel date-prefix checksum rules.", "Namba ya muamala wa M-Pesa au MoMo haiendani na mfumo rasmi."),
        ForensicSign("DC-02", SignCategory.DOCUMENT, "Font Kerning & Baseline Shift", "Edited Ksh/Naira/GHS/USD amount digits sit slightly higher or thicker than surrounding text.", "Namba za pesa zina ukubwa au mpangilio tofauti na maneno mengine."),
        ForensicSign("DC-03", SignCategory.DOCUMENT, "Wrong Sender Header / Shortcode", "Fake SMS comes from a 10-digit phone number instead of official MPESA / Bank sender ID.", "Ujumbe umetoka kwa namba ya kawaida badala ya MPESA au Benki."),
        ForensicSign("DC-04", SignCategory.DOCUMENT, "Balance Math Mismatch", "New balance plus transaction cost does not equal the previous balance.", "Hesabu ya salio jipya na makato haifanani."),
        ForensicSign("DC-05", SignCategory.DOCUMENT, "Pixelated / Re-compressed Stamp", "Official seal, court stamp, or ministry logo is blurry compared to sharp PDF text.", "Mhuri au nembo ina ukungu kuliko maandishi ya waraka."),
        ForensicSign("DC-06", SignCategory.DOCUMENT, "Crooked Signature Paste", "Signature has a faint white rectangular box around it from copy-paste.", "Sahihi ina kisanduku cheupe pembeni kama imebandikwa."),
        ForensicSign("DC-07", SignCategory.DOCUMENT, "PDF Producer Tag = Canva / Photo Editor", "Official bank statement or certificate shows 'Canva' or 'Photoshop' in PDF metadata.", "Faili la PDF linaonyesha limetengenezwa na Canva au Photoshop."),
        ForensicSign("DC-08", SignCategory.DOCUMENT, "Pay-First Job / Visa Fee Demand", "Appointment letter asks for medical, uniform, or processing fee via personal number.", "Barua ya kazi inaomba utume pesa ya fomu au usajili kwanza."),
        ForensicSign("DC-09", SignCategory.DOCUMENT, "Loan Clearance / Collateral Deposit", "Fake loan approval certificate asks for 'activation deposit' before releasing cash.", "Cheti cha mkopo kinaomba uweke pesa ya dhamana kwanza."),
        ForensicSign("DC-10", SignCategory.DOCUMENT, "Lookalike Domain / Typo URL", "Links use '.xyz', '.top', or misspelled brands like 'safar1com-bonus.com'.", "Kiungo kinatumia anwani bandia kama .xyz au herufi zilizokosewa."),
        ForensicSign("DC-11", SignCategory.DOCUMENT, "Grammar & Date Format Clash", "Official-looking letter mixes US/UK dates or broken grammar on government headers.", "Tarehe na sarufi zina makosa kwenye barua inayodai ni ya serikali."),
        ForensicSign("DC-12", SignCategory.DOCUMENT, "Missing QR / Verification Hash Mismatch", "QR code on certificate points to a dead link or unrelated WhatsApp number.", "QR code ya cheti haipeleki kwenye tovuti rasmi ya uthibitisho.")
    )

    // Africa + World Scam Database
    val globalScamDatabase: List<ScamPatternEntry> = listOf(
        ScamPatternEntry(
            id = "KE-MPESA-01",
            category = ScamCategory.FAKE_MPESA,
            region = "Kenya",
            title = "Fake 'Confirmed You Have Received' SMS + Reversal Call",
            redFlags = listOf(
                "Sent from a random personal line instead of 'MPESA'",
                "Caller begs you to refund 'wrongly sent' money immediately",
                "Transaction code fails date prefix check (e.g. U/T year code mismatch)"
            ),
            exampleHook = "UJD89K12P Confirmed. Ksh 4,500 received from JOHN. New M-Pesa balance is...",
            protectionTip = "Never refund until you dial *334# or open the official M-Pesa app to check real balance."
        ),
        ScamPatternEntry(
            id = "KE-JOB-01",
            category = ScamCategory.FAKE_JOB,
            region = "Kenya",
            title = "Fake KDF / Military / Police / Govt Recruitment Jobs",
            redFlags = listOf(
                "Asks for Ksh 1,500–15,000 for 'KDF calling letter, medical, or clearance'",
                "Uses Gmail/WhatsApp instead of official .go.ke or Ministry of Defence notice",
                "PDF calling letter metadata shows Canva or edited stamp"
            ),
            exampleHook = "Congratulations! You are shortlisted for KDF / Police Intake 2026. Pay Ksh 3,500 clearance to Till...",
            protectionTip = "KDF, Police, and real government agencies never charge M-Pesa fees for calling letters or recruitment."
        ),
        ScamPatternEntry(
            id = "KE-LOAN-01",
            category = ScamCategory.FAKE_LOAN,
            region = "Kenya",
            title = "Fake Instant Loan 'Security Deposit' Scam",
            redFlags = listOf(
                "Promises Ksh 50,000 loan in 5 minutes with zero CRB check",
                "Demands Ksh 500–2,000 'processing or savings deposit' first",
                "Fake Fuliza/Tala/Branch logo screenshot"
            ),
            exampleHook = "Your Ksh 45,000 loan is approved! Send Ksh 750 registration to unlock disbursement.",
            protectionTip = "Legitimate CBK-licensed lenders deduct fees from the loan, never upfront via personal till."
        ),
        ScamPatternEntry(
            id = "KE-GIVE-01",
            category = ScamCategory.FAKE_GIVEAWAY,
            region = "Kenya",
            title = "Fake Safaricom / Supermarket / Politician Promo",
            redFlags = listOf(
                "Link ends in .xyz, .top, or blogspot instead of official site",
                "Asks you to forward to 10 WhatsApp groups to claim prize",
                "Asks for M-Pesa PIN or OTP code to receive cash"
            ),
            exampleHook = "Safaricom 26th Anniversary! Claim Ksh 10,000 bonus before midnight: safaricom-gift.xyz",
            protectionTip = "Never share your M-Pesa PIN or OTP, and never click promo links forwarded in groups."
        ),
        ScamPatternEntry(
            id = "NG-BANK-01",
            category = ScamCategory.FAKE_MPESA,
            region = "Nigeria",
            title = "Fake OPay / PalmPay / Bank Transfer Alert Screenshot",
            redFlags = listOf(
                "Blurry Naira amount font compared to crisp header",
                "Buyer rushes merchant at shop/POS to release goods before credit alert",
                "Timestamp shows future or edited AM/PM spacing"
            ),
            exampleHook = "Transfer Successful: NGN 85,000 sent to your account. Network is slow, check later.",
            protectionTip = "Confirm credit directly inside your own banking app before handing over cash or goods."
        ),
        ScamPatternEntry(
            id = "NG-PASTOR-01",
            category = ScamCategory.FAKE_PASTOR,
            region = "Nigeria",
            title = "AI Deepfake Famous Pastor / Miracle Seed Video",
            redFlags = listOf(
                "Lip-sync lag and face-edge halo on famous general overseer clip",
                "Promises 10x financial breakthrough if you send MoMo/transfer",
                "WhatsApp number in caption differs from official church channels"
            ),
            exampleHook = "God told me to bless 50 people tonight. Sow your seed on this WhatsApp number now!",
            protectionTip = "Verify directly on the church's verified YouTube or official website before sending any money."
        ),
        ScamPatternEntry(
            id = "GH-MOMO-01",
            category = ScamCategory.FAKE_MPESA,
            region = "Ghana",
            title = "Fake MTN MoMo Reversal / Cash-Out Prompt",
            redFlags = listOf(
                "Unsolicited approval prompt triggered while caller distracts you",
                "Fake SMS claiming 'You won MTN MoMo Reward'",
                "Caller claims to be MTN agent asking you to dial *170# code"
            ),
            exampleHook = "Hello, I am calling from MTN office to help reverse a failed GHS 1,200 transfer...",
            protectionTip = "Hang up immediately if anyone guides you through *170# or asks you to approve a prompt."
        ),
        ScamPatternEntry(
            id = "ZA-JOB-01",
            category = ScamCategory.FAKE_JOB,
            region = "South Africa",
            title = "Fake SASSA Grant / Mining & Retail Job Link",
            redFlags = listOf(
                "Promises instant R350/R700 grant top-up or mine job via WhatsApp",
                "Requests ID copy + eWallet/Capitec fee for uniform",
                "Domain is not .gov.za"
            ),
            exampleHook = "SASSA Bonus Payout Open! Enter your ID and bank pin to verify...",
            protectionTip = "Only use official .gov.za portals and never pay upfront for mining or retail jobs."
        ),
        ScamPatternEntry(
            id = "TZ-UG-01",
            category = ScamCategory.FAKE_GIVEAWAY,
            region = "Tanzania & Uganda",
            title = "Fake Airtel Money / Tigo Pesa / MTN Jackpot",
            redFlags = listOf(
                "Claims you won Tsh 5,000,000 or UGX 3,000,000 without entering",
                "Asks for tax/unlock fee via personal mobile money number",
                "Voice sounds rushed or robotic"
            ),
            exampleHook = "Hongera! Umeshinda Tsh 5,000,000! Tuma Tsh 35,000 ya kodi kupokea...",
            protectionTip = "Real lotteries deduct taxes automatically and never ask winners to send mobile money first."
        ),
        ScamPatternEntry(
            id = "ET-BANK-01",
            category = ScamCategory.FAKE_LOAN,
            region = "Ethiopia",
            title = "Fake Telebirr / CBE Bonus & Diaspora Visa Scam",
            redFlags = listOf(
                "Promises instant Birr loan or DV lottery fast-track for upfront transfer",
                "Uses edited PDF stamps and blurry QR codes",
                "Asks for Telebirr PIN verification code"
            ),
            exampleHook = "Telebirr Special Gift! Confirm your OTP code to unlock 20,000 ETB...",
            protectionTip = "Never share Telebirr OTP codes or pay agents claiming they can guarantee visas."
        ),
        ScamPatternEntry(
            id = "WORLD-CELEB-01",
            category = ScamCategory.FAKE_CELEBRITY,
            region = "USA, UK, India & Global",
            title = "AI Celebrity / Crypto / Elon & Bollywood Giveaway Deepfake",
            redFlags = listOf(
                "SynthID or C2PA watermark present, or robotic mouth blur",
                "Promises 'Send 1, get 2 back' crypto or instant stock doubling",
                "Sponsored social ad linking to lookalike news site"
            ),
            exampleHook = "Breaking News: Celebrity reveals secret AI trading platform making $5,000/day...",
            protectionTip = "No celebrity or billionaire doubles money sent to unknown wallets or links."
        ),
        ScamPatternEntry(
            id = "WORLD-NEWS-01",
            category = ScamCategory.FAKE_NEWS,
            region = "Africa & Whole World",
            title = "AI-Generated Fake Breaking News & Panic Voice Notes",
            redFlags = listOf(
                "Sensational 'Forward before they delete!' urgency",
                "AI-generated dramatic photo with 6-finger crowd or gibberish street signs",
                "Voice note claims inside government/curfew secret with zero official source"
            ),
            exampleHook = "URGENT: Forward to every group right now! Banks closing tomorrow...",
            protectionTip = "Check trusted national broadcasters before forwarding panic alerts to family groups."
        ),
        ScamPatternEntry(
            id = "IN-US-UK-01",
            category = ScamCategory.FAKE_GIVEAWAY,
            region = "USA, UK, India & Global",
            title = "Fake UPI / HMRC / IRS / Royal Mail & WhatsApp Gift Link",
            redFlags = listOf(
                "Promises instant Rs 5,000 UPI cashback, $750 CashApp, or £500 UK grant",
                "Uses lookalike domain (.xyz, .top, bit.ly) instead of .gov or official bank app",
                "Asks for PIN, OTP, CVV, or 'verification payment'"
            ),
            exampleHook = "Official Relief Bonus! Tap gift-claim-2026.xyz to verify your UPI / CashApp / Bank card.",
            protectionTip = "Never enter bank cards, UPI PINs, or OTPs on forwarded promo or courier links."
        )
    )

    fun matchScamDatabase(contentText: String, metadataSummary: String = ""): ScamPatternEntry? {
        val combined = "$contentText $metadataSummary".lowercase()
        return when {
            combined.contains("kdf") || combined.contains("recruitment") ||
                combined.contains("calling letter") || combined.contains("shortlisted") && combined.contains("fee") ->
                globalScamDatabase.firstOrNull { it.id == "KE-JOB-01" }
            combined.contains("mpesa") || combined.contains("m-pesa") ||
                combined.contains("confirmed. ksh") || combined.contains("new m-pesa balance") ->
                globalScamDatabase.firstOrNull { it.id == "KE-MPESA-01" }
            combined.contains("opay") || combined.contains("palmpay") || combined.contains("ngn") ->
                globalScamDatabase.firstOrNull { it.id == "NG-BANK-01" }
            combined.contains("momo") || combined.contains("*170#") ->
                globalScamDatabase.firstOrNull { it.id == "GH-MOMO-01" }
            combined.contains("sassa") ->
                globalScamDatabase.firstOrNull { it.id == "ZA-JOB-01" }
            combined.contains("telebirr") || combined.contains("birr") ->
                globalScamDatabase.firstOrNull { it.id == "ET-BANK-01" }
            combined.contains("loan") && (combined.contains("deposit") || combined.contains("approved") || combined.contains("registration")) ->
                globalScamDatabase.firstOrNull { it.id == "KE-LOAN-01" }
            combined.contains("pastor") || combined.contains("miracle") || combined.contains("sow your seed") ->
                globalScamDatabase.firstOrNull { it.id == "NG-PASTOR-01" }
            combined.contains("safaricom") && (combined.contains(".xyz") || combined.contains("bonus") || combined.contains("claim")) ->
                globalScamDatabase.firstOrNull { it.id == "KE-GIVE-01" }
            combined.contains(".xyz") || combined.contains(".top") || combined.contains("upi") ||
                combined.contains("cashapp") || combined.contains("hmrc") ->
                globalScamDatabase.firstOrNull { it.id == "IN-US-UK-01" }
            combined.contains("double") && (combined.contains("crypto") || combined.contains("celebrity") || combined.contains("elon")) ->
                globalScamDatabase.firstOrNull { it.id == "WORLD-CELEB-01" }
            combined.contains("forward before") || combined.contains("banks closing") ->
                globalScamDatabase.firstOrNull { it.id == "WORLD-NEWS-01" }
            else -> null
        }
    }

    fun localizedActionLabel(lang: AppLanguage, key: String): String = when (lang) {
        AppLanguage.SW -> when (key) {
            "slogan" -> "Tuma. Jua Ukweli Ndani ya Sekunde 5."
            "checking" -> "Inachunguza..."
            "photo" -> "Picha"
            "video" -> "Video"
            "voice" -> "Sauti"
            "doc" -> "Waraka/PDF"
            "mpesa" -> "Picha M-Pesa"
            "link" -> "Kiungo/Ujumbe"
            "share" -> "Shirikisha Rafiki"
            "speak" -> "Sema Matokeo"
            "privacy" -> "Tunafuta picha yako baada ya kuikagua. Faragha kamili."
            "report" -> "Ripoti Kama Kosa"
            "human" -> "Omba Mtaalamu"
            else -> key
        }
        AppLanguage.SHENG -> when (key) {
            "slogan" -> "Forward Tu. Jua Ukweli Kwa 5 Secs."
            "checking" -> "Tunacheki rada..."
            "photo" -> "Mbicha"
            "video" -> "Vidio"
            "voice" -> "Sauti"
            "doc" -> "Doc/PDF"
            "mpesa" -> "M-Pesa Shot"
            "link" -> "Link/SMS"
            "share" -> "Show Beshte"
            "speak" -> "Soma Matokeo"
            "privacy" -> "Hatubaki na mbicha yako, tunafuta papo hapo."
            "report" -> "Report Kama Wrong"
            "human" -> "Mtaalamu Acheck"
            else -> key
        }
        AppLanguage.SIMPLE -> when (key) {
            "slogan" -> "Send It Here. Know Truth Fast."
            "checking" -> "Checking..."
            "photo" -> "Send Photo"
            "video" -> "Send Video"
            "voice" -> "Send Voice"
            "doc" -> "Send Paper"
            "mpesa" -> "M-Pesa Photo"
            "link" -> "Check Link"
            "share" -> "Send to Friend"
            "speak" -> "Listen Out Loud"
            "privacy" -> "We delete your photo right after checking."
            "report" -> "Wrong Answer?"
            "human" -> "Ask Human Helper"
            else -> key
        }
        AppLanguage.FR -> when (key) {
            "slogan" -> "Transférez. Sachez la vérité en 5 secondes."
            "checking" -> "Analyse en cours..."
            "photo" -> "Photo"
            "video" -> "Vidéo"
            "voice" -> "Audio"
            "doc" -> "Document"
            "mpesa" -> "Capture Mobile"
            "link" -> "Lien / SMS"
            "share" -> "Partager"
            "speak" -> "Écouter"
            "privacy" -> "Nous supprimons votre photo après vérification."
            "report" -> "Signaler Erreur"
            "human" -> "Revue Humaine"
            else -> key
        }
        AppLanguage.HA -> when (key) {
            "slogan" -> "Tura shi. San Gaskiya a Sakan 5."
            "checking" -> "Ana dubawa..."
            "photo" -> "Hoto"
            "video" -> "Bidiyo"
            "voice" -> "Murya"
            "doc" -> "Takarda"
            "mpesa" -> "Hoton Kudi"
            "link" -> "Link / Sako"
            "share" -> "Aika wa Aboki"
            "speak" -> "Ji Sakamako"
            "privacy" -> "Muna goge hotonka nan take bayan dubawa."
            "report" -> "Kuskure Ne?"
            "human" -> "Taimakon Mutum"
            else -> key
        }
        AppLanguage.AM -> when (key) {
            "slogan" -> "ይላኩት። እውነቱን በ5 ሰከንድ ውስጥ ይወቁ።"
            "checking" -> "በመመርመር ላይ..."
            "photo" -> "ፎቶ"
            "video" -> "ቪዲዮ"
            "voice" -> "ድምፅ"
            "doc" -> "ሰነድ/PDF"
            "mpesa" -> "የገንዘብ ፎቶ"
            "link" -> "ሊንክ / ጽሑፍ"
            "share" -> "ለጓደኛ አጋራ"
            "speak" -> "ውጤቱን ስማ"
            "privacy" -> "ከምርመራ በኋላ ፎቶዎን ወዲያውኑ እናጠፋለን።"
            "report" -> "ስህተት ሪፖርት"
            "human" -> "የሰው ባለሙያ"
            else -> key
        }
        AppLanguage.ES -> when (key) {
            "slogan" -> "Reenvíalo. Conoce la verdad en 5 segundos."
            "checking" -> "Analizando..."
            "photo" -> "Foto"
            "video" -> "Video"
            "voice" -> "Audio"
            "doc" -> "Documento"
            "mpesa" -> "Captura Bancaria"
            "link" -> "Enlace / Texto"
            "share" -> "Compartir"
            "speak" -> "Escuchar"
            "privacy" -> "Borramos tu foto tras verificar. Cero archivos guardados."
            "report" -> "Reportar Error"
            "human" -> "Revisión Humana"
            else -> key
        }
        AppLanguage.AR -> when (key) {
            "slogan" -> "أرسلها. اعرف الحقيقة خلال 5 ثوانٍ."
            "checking" -> "جارٍ الفحص..."
            "photo" -> "صورة"
            "video" -> "فيديو"
            "voice" -> "صوت"
            "doc" -> "مستند"
            "mpesa" -> "لقطة دفع"
            "link" -> "رابط / نص"
            "share" -> "مشاركة"
            "speak" -> "استمع للنتيجة"
            "privacy" -> "نحذف صورتك فوراً بعد الفحص. خصوصية كاملة."
            "report" -> "إبلاغ عن خطأ"
            "human" -> "مراجعة بشرية"
            else -> key
        }
        AppLanguage.HI -> when (key) {
            "slogan" -> "भेजें। 5 सेकंड में सच जानें।"
            "checking" -> "जाँच हो रही है..."
            "photo" -> "फ़ोटो"
            "video" -> "वीडियो"
            "voice" -> "आवाज़"
            "doc" -> "दस्तावेज़"
            "mpesa" -> "भुगतान स्क्रीनशॉट"
            "link" -> "लिंक / संदेश"
            "share" -> "शेयर करें"
            "speak" -> "परिणाम सुनें"
            "privacy" -> "जाँच के बाद आपकी फ़ोटो तुरंत हटा दी जाती है।"
            "report" -> "गलत रिपोर्ट"
            "human" -> "विशेषज्ञ जाँच"
            else -> key
        }
        AppLanguage.ZH -> when (key) {
            "slogan" -> "转发即可。5秒辨真伪。"
            "checking" -> "正在检测..."
            "photo" -> "照片"
            "video" -> "视频"
            "voice" -> "语音"
            "doc" -> "文档/PDF"
            "mpesa" -> "支付截图"
            "link" -> "链接 / 文本"
            "share" -> "分享给朋友"
            "speak" -> "语音播报"
            "privacy" -> "检测后立即删除您的照片，绝不保存。"
            "report" -> "报告误判"
            "human" -> "人工复核"
            else -> key
        }
        AppLanguage.PT -> when (key) {
            "slogan" -> "Encaminhe. Saiba a verdade em 5 segundos."
            "checking" -> "Verificando..."
            "photo" -> "Foto"
            "video" -> "Vídeo"
            "voice" -> "Áudio"
            "doc" -> "Documento"
            "mpesa" -> "Comprovante"
            "link" -> "Link / Texto"
            "share" -> "Compartilhar"
            "speak" -> "Ouvir Resultado"
            "privacy" -> "Apagamos sua foto após a verificação."
            "report" -> "Reportar Erro"
            "human" -> "Revisão Humana"
            else -> key
        }
        AppLanguage.EN, AppLanguage.OTHER -> when (key) {
            "slogan" -> SLOGAN
            "checking" -> "Checking..."
            "photo" -> "Photo"
            "video" -> "Video"
            "voice" -> "Voice Note"
            "doc" -> "Document"
            "mpesa" -> "M-Pesa / Bank"
            "link" -> "Link / Text"
            "share" -> "Share to Friend"
            "speak" -> "Speak Result"
            "privacy" -> "We delete your photo after checking. Zero media stored."
            "report" -> "Report Wrong"
            "human" -> "Human Review"
            else -> key
        }
    }
}
