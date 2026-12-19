package com.example.data

import com.example.model.AppLanguage

data class PolicyCopy(
    val title: String,
    val summaryText: String,
    val checkboxPrivacy: String,
    val checkboxTerms: String,
    val checkboxAge13: String,
    val acceptButton: String,
    val tickAllHint: String,
    val privacyPolicyLink: String,
    val termsOfUseLink: String,
    val privacyPolicyFull: String,
    val termsOfUseFull: String,
    val closeLabel: String
)

object PolicyTranslations {

    val OFFICIAL_PRIVACY_POLICY_EN = """
        PRIVACY POLICY - CHARLYZON SUPER AI DETECTOR
        Last Updated: 19 December 2026

        1. We respect your privacy.

        2. WHAT WE CHECK: If YOU choose to pick a photo, video, or audio from your phone to check if it is AI or real, we will read ONLY that file you picked. We do NOT read your other photos, videos, or gallery without your permission.

        3. SCAN HISTORY: If you turn ON Save History, we save your past scans to your account so you can see them later. If you turn it OFF, we delete them. You can delete history anytime in Settings.

        4. TEXT: Text you paste is checked and not shared with others.

        5. PHONE NUMBER: M-Pesa number only used to confirm payment. We do NOT sell it.

        6. DO NOT COPY: This app is owned by Charlyzon. If you copy or republish this app without permission, you will face legal action and your copy will be reported to Google Play.

        7. By using this app, you agree to this policy.

        Support: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
    """.trimIndent()

    fun forLanguage(language: AppLanguage): PolicyCopy = when (language) {
        AppLanguage.EN -> PolicyCopy(
            title = "Welcome to CHARLYZON AI SUPER DETECTOR",
            summaryText = "If you pick a photo, video, or audio, we read ONLY that file you picked. Control Save History anytime in Settings.",
            checkboxPrivacy = "I accept Privacy Policy",
            checkboxTerms = "I accept Terms of Use",
            checkboxAge13 = "I am 13 years or older",
            acceptButton = "ACCEPT",
            tickAllHint = "Please tick all 3 boxes above to continue.",
            privacyPolicyLink = "Privacy Policy",
            termsOfUseLink = "Terms of Use",
            privacyPolicyFull = OFFICIAL_PRIVACY_POLICY_EN,
            termsOfUseFull = """
                CHARLYZON AI SUPER DETECTOR — TERMS OF USE
                Last Updated: 19 December 2026
                Owner: Charlyzon (${AfricanForensicCatalog.OWNER_NAME})

                1. Forensic Guidance:
                Results show probability scores and forensic clues to help protect you against deepfakes, fake M-Pesa/MoMo alerts, fake jobs, and scams worldwide. Always confirm financial transfers directly inside your official bank or mobile money app (*334# / official app).

                2. Respectful & Lawful Use:
                Do not upload illegal content or abuse community scam reporting with false alerts.

                3. Ownership & Anti-Copy Warning:
                This app is owned by Charlyzon. Copying or republishing this app without permission will result in legal action and Google Play takedown reports. All rights reserved.

                4. Age Requirement:
                You confirm that you are 13 years or older (or have parent/guardian permission where required by local law).

                5. Contact:
                Admin Email: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            closeLabel = "Close"
        )

        AppLanguage.SW -> PolicyCopy(
            title = "Karibu CHARLYZON AI SUPER DETECTOR",
            summaryText = "Ukichagua picha, video, au sauti, tunasoma faili HILO ULILOCHAGUA pekee. Dhibiti Historia katika Mipangilio wakati wowote.",
            checkboxPrivacy = "Ninakubali Sera ya Faragha (Privacy Policy)",
            checkboxTerms = "Ninakubali Masharti ya Matumizi (Terms of Use)",
            checkboxAge13 = "Nina umri wa miaka 13 au zaidi",
            acceptButton = "KUBALI NA ENDELEA",
            tickAllHint = "Tafadhali weka alama kwenye visanduku vyote 3 ili kuendelea.",
            privacyPolicyLink = "Sera ya Faragha",
            termsOfUseLink = "Masharti ya Matumizi",
            privacyPolicyFull = """
                SERA YA FARAGHA - CHARLYZON SUPER AI DETECTOR
                Ilisasishwa mwisho: 19 Desemba 2026

                1. Tunaheshimu faragha yako.

                2. TUNACHOKAGUA: Ukichagua picha, video, au sauti kutoka kwenye simu yako ili kukagua kama ni AI au halisi, tutasoma faili HILO PEKEE ulilochagua. HATUSOMI picha, video, au galari yako nyingine bila ruhusa yako.

                3. HISTORIA YA UKAGUZI: Ukiwasha Hifadhi Historia (ON), tunahifadhi ukaguzi wako wa awali kwenye akaunti yako ili uone baadaye. Ukizima (OFF), tunafuta historia yote. Unaweza kufuta historia wakati wowote katika Mipangilio (Settings).

                4. MAANDISHI: Maandishi unayobandika yanakaguliwa na hayashirikiwi na wengine.

                5. NAMBA YA SIMU: Namba ya M-Pesa inatumika kuthibitisha malipo pekee. HATUIUZI.

                6. USINAKILI: Programu hii inamilikiwa na Charlyzon. Ukinakili au kuchapisha upya app hii bila ruhusa, utakabiliwa na hatua za kisheria na nakala yako itaripotiwa Google Play.

                7. Kwa kutumia programu hii, unakubali sera hii.

                Msaada: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                MASHARTI YA MATUMIZI — CHARLYZON AI SUPER DETECTOR
                Ilisasishwa mwisho: 19 Desemba 2026
                Mmiliki: Charlyzon (${AfricanForensicCatalog.OWNER_NAME})

                1. Mwongozo wa Usalama:
                Matokeo yanakusaidia kuepuka picha za AI, utapeli wa M-Pesa, kazi feki, mikopo feki na habari feki. Daima hakikisha salio kwenye *334# au app rasmi ya benki kabla ya kutuma pesa.

                2. Onyo la Hakimiliki:
                Usinakili au kuchapisha upya app hii bila ruhusa ya Charlyzon.

                3. Umri:
                Unathibitisha una miaka 13 au zaidi.
            """.trimIndent(),
            closeLabel = "Funga"
        )

        AppLanguage.SHENG -> PolicyCopy(
            title = "Karibu CHARLYZON AI SUPER DETECTOR",
            summaryText = "Ukiselect mbicha, vidio, ama sauti, tunacheki hiyo file MOJA tu ulichagua. Unaeza zima ama kufuta history kwa Settings.",
            checkboxPrivacy = "Nimekubali Privacy Policy",
            checkboxTerms = "Nimekubali Terms of Use",
            checkboxAge13 = "Niko na miaka 13 ama zaidi",
            acceptButton = "KUBALI NA UENDELEE",
            tickAllHint = "Weka tick kwa box zote 3 ndio uingie ndani.",
            privacyPolicyLink = "Privacy Policy",
            termsOfUseLink = "Terms of Use",
            privacyPolicyFull = """
                PRIVACY POLICY - CHARLYZON SUPER AI DETECTOR
                Updated: 19 December 2026

                1. Tunarespect privacy yako.
                2. Ukiselect photo, video, ama audio kucheck kama ni AI ama real, tunasoma hiyo file TU ulichagua. Hatuguzi gallery yako ingine bila permission.
                3. SCAN HISTORY: Ukiwasha Save History ON, tunasave past scans kwa account yako. Ukizima OFF, tunazidelete. Unaeza futa history anytime kwa Settings.
                4. Text unayopaste inachekiwa na haisharewi na watu wengine.
                5. Namba ya M-Pesa ni ya kuconfirm payment tu. Hatuuzi.
                6. USICOPY: Hii app ni ya Charlyzon. Ukicopy bila permission utachukuliwa hatua za kisheria na kuripotiwa Google Play.
                7. Kutumia app hii inamaanisha unakubali hii policy.
                Support: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                TERMS OF USE YA CHARLYZON AI SUPER DETECTOR

                • App inakuonyesha kama kitu ni REAL ama AI/Scam na sababu zake.
                • Kwa M-Pesa ama pesa, hakikisha balance na *334# kwanza kabla ya kutuma doh.
                • Usicopy hii app bila ruhusa ya Charlyzon.
            """.trimIndent(),
            closeLabel = "Funga"
        )

        AppLanguage.SIMPLE -> PolicyCopy(
            title = "Welcome to CHARLYZON AI SUPER DETECTOR",
            summaryText = "We check ONLY the photo, video, or audio you pick. Turn Save History ON or OFF anytime in Settings.",
            checkboxPrivacy = "I accept Privacy Policy",
            checkboxTerms = "I accept Terms of Use",
            checkboxAge13 = "I am 13 years or older",
            acceptButton = "ACCEPT",
            tickAllHint = "Tick all 3 boxes above to start.",
            privacyPolicyLink = "Privacy Policy",
            termsOfUseLink = "Terms of Use",
            privacyPolicyFull = OFFICIAL_PRIVACY_POLICY_EN,
            termsOfUseFull = """
                SIMPLE TERMS OF USE
                Last Updated: 19 December 2026

                1. Use this app to protect yourself, family, and friends from AI fakes and scams.
                2. Always check your real M-Pesa or bank balance before sending any money.
                3. Do not copy or republish this app — it belongs to Charlyzon.
                4. You must be 13 years or older to use this app.
            """.trimIndent(),
            closeLabel = "Close"
        )

        AppLanguage.FR -> PolicyCopy(
            title = "Bienvenue sur CHARLYZON AI SUPER DETECTOR",
            summaryText = "Nous lisons UNIQUEMENT le fichier que vous sélectionnez. Gérez ou supprimez votre historique à tout moment dans les Paramètres.",
            checkboxPrivacy = "J'accepte la Politique de confidentialité",
            checkboxTerms = "J'accepte les Conditions d'utilisation",
            checkboxAge13 = "J'ai 13 ans ou plus",
            acceptButton = "ACCEPTER ET CONTINUER",
            tickAllHint = "Veuillez cocher les 3 cases ci-dessus pour continuer.",
            privacyPolicyLink = "Politique de confidentialité",
            termsOfUseLink = "Conditions d'utilisation",
            privacyPolicyFull = """
                POLITIQUE DE CONFIDENTIALITÉ - CHARLYZON SUPER AI DETECTOR
                Dernière mise à jour : 19 décembre 2026

                1. Nous respectons votre vie privée.
                2. CE QUE NOUS VÉRIFIONS : Si VOUS choisissez une photo, vidéo ou audio sur votre téléphone, nous lisons UNIQUEMENT ce fichier sélectionné. Nous ne lisons PAS vos autres photos, vidéos ou galerie sans permission.
                3. HISTORIQUE : Si vous activez « Enregistrer l'historique », vos analyses sont sauvegardées sur votre compte. Si vous le désactivez, elles sont supprimées. Vous pouvez supprimer l'historique à tout moment dans les Paramètres.
                4. TEXTE : Le texte collé est vérifié et n'est pas partagé avec des tiers.
                5. NUMÉRO DE TÉLÉPHONE : Le numéro M-Pesa sert uniquement à confirmer le paiement. Nous ne le vendons pas.
                6. NE COPIEZ PAS : Cette application appartient à Charlyzon. Toute copie ou republication sans autorisation entraînera des poursuites judiciaires et un signalement sur Google Play.
                7. En utilisant cette application, vous acceptez cette politique.
                Support : ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                CONDITIONS D'UTILISATION — CHARLYZON AI SUPER DETECTOR

                1. L'application aide à détecter les faux contenus IA et les arnaques. Vérifiez toujours votre solde réel dans votre application bancaire officielle.
                2. Toute copie non autorisée de cette application appartenant à Charlyzon est strictement interdite.
            """.trimIndent(),
            closeLabel = "Fermer"
        )

        AppLanguage.HA -> PolicyCopy(
            title = "Barka da zuwa CHARLYZON AI SUPER DETECTOR",
            summaryText = "Muna karanta fayil DIN DA KA ZABA kadai. Zaka iya kunna ko kashe tarihin dubawa a Settings.",
            checkboxPrivacy = "Na amince da Dokar Sirri (Privacy Policy)",
            checkboxTerms = "Na amince da Sharudan Amfani (Terms of Use)",
            checkboxAge13 = "Ina da shekaru 13 ko fiye",
            acceptButton = "AMINTA & CI GABA",
            tickAllHint = "Da fatan za a danna duka akwatuna 3 don ci gaba.",
            privacyPolicyLink = "Dokar Sirri",
            termsOfUseLink = "Sharudan Amfani",
            privacyPolicyFull = """
                DOKAR SIRRI - CHARLYZON SUPER AI DETECTOR
                Sabuntawa: 19 Disamba 2026

                1. Muna girmama sirrinka.
                2. ABIN DA MUKA DUBA: Idan KA zabi hoto, bidiyo, ko sauti daga wayarka, za mu karanta fayil din KADAI. Ba ma karanta sauran hotuna ko bidiyonka ba tare da izini ba.
                3. TARIHIN DUBAWA: Idan ka kunna Save History, muna adana sakamakon dubawarka. Idan ka kashe, muna goge su. Zaka iya goge tarihi a Settings kowane lokaci.
                4. RUBUTU: Rubutun da ka saka ana dubawa kuma ba a rabawa da wasu.
                5. LAMBAR WAYA: Lambar M-Pesa ana amfani da ita ne kawai don tabbatar da biyan kudi. Ba ma sayarwa.
                6. KAR KA KWAFI: Mallakin Charlyzon ne. Kwafa ba tare da izini ba zai kai ga daukar matakin shari'a da rahoto ga Google Play.
                7. Ta hanyar amfani da wannan app, ka yarda da wannan doka.
                Tuntuba: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                SHARUDAN AMFANI — CHARLYZON AI SUPER DETECTOR

                1. Yi amfani da wannan manhaja don guje wa yaudarar kudi da labaran karya.
                2. Koyaushe duba ainihin asusun banki ko Mobile Money kafin tura kudi.
            """.trimIndent(),
            closeLabel = "Rufe"
        )

        AppLanguage.AM -> PolicyCopy(
            title = "ወደ CHARLYZON AI SUPER DETECTOR እንኳን በደህና መጡ",
            summaryText = "እርስዎ የመረጡትን ፋይል ብቻ እናነባለን። ታሪክ ማስቀመጥን በSettings ውስጥ በማንኛውም ጊዜ መቆጣጠር ይችላሉ።",
            checkboxPrivacy = "የግላዊነት ፖሊሲን (Privacy Policy) እቀበላለሁ",
            checkboxTerms = "የአጠቃቀም ውሎችን (Terms of Use) እቀበላለሁ",
            checkboxAge13 = "ዕድሜዬ 13 ዓመት ወይም ከዚያ በላይ ነው",
            acceptButton = "ተቀበል እና ቀጥል",
            tickAllHint = "ለመቀጠል እባክዎ ከላይ ያሉትን 3 ሳጥኖች ሁሉ ይምረጡ።",
            privacyPolicyLink = "የግላዊነት ፖሊሲ",
            termsOfUseLink = "የአጠቃቀም ውሎች",
            privacyPolicyFull = """
                የግላዊነት ፖሊሲ - CHARLYZON SUPER AI DETECTOR
                መጨረሻ የተሻሻለው፡ 19 ታኅሣሥ 2026

                1. ግላዊነትዎን እናከብራለን።
                2. የምንመረምረው፡ ፎቶ፣ ቪዲዮ ወይም ድምፅ ከመረጡ የመረጡትን ፋይል ብቻ እናነባለን። ሌሎች ፎቶዎችዎን ወይም ጋለሪዎን ያለ ፈቃድ አናነብም።
                3. የምርመራ ታሪክ፡ Save History ካበሩ ታሪክዎ ይቀመጣል፤ ካጠፉት ይሰረዛል። በSettings ውስጥ በማንኛውም ጊዜ መሰረዝ ይችላሉ።
                4. ጽሑፍ፡ የሚለጥፉት ጽሑፍ ይመረመራል እና ለሌሎች አይጋራም።
                5. ስልክ ቁጥር፡ የM-Pesa ቁጥር ክፍያን ለማረጋገጥ ብቻ ያገለግላል፤ አንሸጠውም።
                6. አይቅዱ፡ ይህ መተግበሪያ የCharlyzon ነው። ያለ ፈቃድ መቅዳት ህጋዊ እርምጃ እና የGoogle Play ሪፖርት ያስከትላል።
                7. ይህን መተግበሪያ በመጠቀም በዚህ ፖሊሲ ይስማማሉ።
                እውቂያ፡ ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                የአጠቃቀም ውሎች — CHARLYZON AI SUPER DETECTOR

                1. ይህ መተግበሪያ ከሀሰተኛ AI ምስሎችና የገንዘብ ማጭበርበር ለመጠበቅ ይረዳል።
                2. ገንዘብ ከመላክዎ በፊት ሁልጊዜ በይፋዊ የባንክ ወይም የሞባይል ገንዘብ መተግበሪያዎ ያረጋግጡ።
            """.trimIndent(),
            closeLabel = "ዝጋ"
        )

        AppLanguage.ES -> PolicyCopy(
            title = "Bienvenido a CHARLYZON AI SUPER DETECTOR",
            summaryText = "Leemos SOLO el archivo que tú eliges. Activa o borra el Historial cuando quieras en Ajustes.",
            checkboxPrivacy = "Acepto la Política de privacidad",
            checkboxTerms = "Acepto los Términos de uso",
            checkboxAge13 = "Tengo 13 años o más",
            acceptButton = "ACEPTAR Y CONTINUAR",
            tickAllHint = "Marca las 3 casillas para continuar.",
            privacyPolicyLink = "Política de privacidad",
            termsOfUseLink = "Términos de uso",
            privacyPolicyFull = """
                POLÍTICA DE PRIVACIDAD - CHARLYZON SUPER AI DETECTOR
                Última actualización: 19 de diciembre de 2026

                1. Respetamos tu privacidad.
                2. QUÉ REVISAMOS: Si TÚ eliges una foto, video o audio de tu teléfono, leeremos SOLO ese archivo seleccionado. NO leemos tus otras fotos, videos o galería sin tu permiso.
                3. HISTORIAL: Si activas Guardar Historial, guardamos tus escaneos en tu cuenta. Si lo desactivas, los borramos. Puedes borrar el historial en Ajustes en cualquier momento.
                4. TEXTO: El texto que pegas se verifica y no se comparte con otros.
                5. TELÉFONO: El número de M-Pesa solo se usa para confirmar el pago. NO lo vendemos.
                6. NO COPIAR: Esta app es propiedad de Charlyzon. Copiar o republicar sin permiso conlleva acciones legales y denuncia a Google Play.
                7. Al usar esta app, aceptas esta política.
                Contacto: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                TÉRMINOS DE USO — CHARLYZON AI SUPER DETECTOR

                1. Esta app ayuda a detectar contenido IA y estafas en todo el mundo.
                2. Verifica siempre tu saldo real en tu banco o app oficial antes de enviar dinero.
            """.trimIndent(),
            closeLabel = "Cerrar"
        )

        AppLanguage.AR -> PolicyCopy(
            title = "مرحباً بك في CHARLYZON AI SUPER DETECTOR",
            summaryText = "نقرأ الملف الذي تختاره أنت فقط. يمكنك تشغيل سجل الفحص أو حذفه في أي وقت من الإعدادات.",
            checkboxPrivacy = "أوافق على سياسة الخصوصية",
            checkboxTerms = "أوافق على شروط الاستخدام",
            checkboxAge13 = "عمري 13 عاماً أو أكثر",
            acceptButton = "موافق ومتابعة",
            tickAllHint = "يرجى تحديد المربعات الثلاثة أعلاه للمتابعة.",
            privacyPolicyLink = "سياسة الخصوصية",
            termsOfUseLink = "شروط الاستخدام",
            privacyPolicyFull = """
                سياسة الخصوصية - CHARLYZON SUPER AI DETECTOR
                آخر تحديث: 19 ديسمبر 2026

                1. نحترم خصوصيتك.
                2. ما نفحصه: إذا اخترت صورة أو فيديو أو صوتاً من هاتفك، فسنقرأ هذا الملف الذي اخترته فقط. لا نقرأ صورك أو فيديوهاتك الأخرى بدون إذنك.
                3. سجل الفحص: إذا فعّلت حفظ السجل، نحفظ فحوصاتك السابقة في حسابك. وإذا أوقفته، نقوم بحذفها. يمكنك حذف السجل في أي وقت من الإعدادات.
                4. النص: يتم فحص النص الذي تلصقه ولا تتم مشاركته مع الآخرين.
                5. رقم الهاتف: يُستخدم رقم M-Pesa لتأكيد الدفع فقط ولا نبيعه.
                6. يمنع النسخ: هذا التطبيق مملوك لـ Charlyzon. أي نسخ أو إعادة نشر بدون إذن يعرض صاحبه للمساءلة القانونية والإبلاغ في Google Play.
                7. باستخدام هذا التطبيق، فإنك توافق على هذه السياسة.
                الدعم: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                شروط الاستخدام — CHARLYZON AI SUPER DETECTOR

                1. يساعدك التطبيق على كشف المحتوى المزيف والاحتيال في جميع أنحاء العالم.
                2. تحقق دائماً من تطبيق البنك الرسمي قبل إرسال أي أموال.
            """.trimIndent(),
            closeLabel = "إغلاق"
        )

        AppLanguage.HI -> PolicyCopy(
            title = "CHARLYZON AI SUPER DETECTOR में आपका स्वागत है",
            summaryText = "हम केवल वही फ़ाइल पढ़ते हैं जिसे आप चुनते हैं। सेटिंग्स में कभी भी इतिहास चालू/बंद या डिलीट करें।",
            checkboxPrivacy = "मैं गोपनीयता नीति स्वीकार करता/करती हूँ",
            checkboxTerms = "मैं उपयोग की शर्तें स्वीकार करता/करती हूँ",
            checkboxAge13 = "मेरी आयु 13 वर्ष या उससे अधिक है",
            acceptButton = "स्वीकार करें और आगे बढ़ें",
            tickAllHint = "आगे बढ़ने के लिए ऊपर सभी 3 बॉक्स पर टिक करें।",
            privacyPolicyLink = "गोपनीयता नीति",
            termsOfUseLink = "उपयोग की शर्तें",
            privacyPolicyFull = """
                गोपनीयता नीति - CHARLYZON SUPER AI DETECTOR
                अंतिम अपडेट: 19 दिसंबर 2026

                1. हम आपकी गोपनीयता का सम्मान करते हैं।
                2. हम क्या जाँचते हैं: यदि आप फ़ोटो, वीडियो या ऑडियो चुनते हैं, तो हम केवल उसी चुनी हुई फ़ाइल को पढ़ते हैं। हम आपकी बाकी गैलरी बिना अनुमति नहीं पढ़ते।
                3. स्कैन इतिहास: यदि आप Save History चालू करते हैं, तो स्कैन आपके खाते में सहेजे जाते हैं। बंद करने पर वे हटा दिए जाते हैं। आप सेटिंग्स में कभी भी इतिहास मिटा सकते हैं।
                4. टेक्स्ट: पेस्ट किया गया टेक्स्ट जाँचा जाता है और दूसरों के साथ साझा नहीं किया जाता।
                5. फ़ोन नंबर: M-Pesa नंबर केवल भुगतान पुष्टि के लिए उपयोग होता है। हम इसे बेचते नहीं।
                6. कॉपी न करें: यह ऐप Charlyzon का है। बिना अनुमति कॉपी करने पर कानूनी कार्रवाई और Google Play रिपोर्ट होगी।
                7. इस ऐप का उपयोग करके आप इस नीति से सहमत हैं।
                संपर्क: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                उपयोग की शर्तें — CHARLYZON AI SUPER DETECTOR

                1. यह ऐप दुनिया भर में AI फ़ेक और धोखाधड़ी से बचने में मदद करता है।
                2. पैसे भेजने से पहले हमेशा अपने आधिकारिक बैंक ऐप में जाँच करें।
            """.trimIndent(),
            closeLabel = "बंद करें"
        )

        AppLanguage.ZH -> PolicyCopy(
            title = "欢迎使用 CHARLYZON AI SUPER DETECTOR",
            summaryText = "我们仅读取您主动选择的文件。您随时可以在设置中开关或删除检测历史。",
            checkboxPrivacy = "我接受隐私政策",
            checkboxTerms = "我接受使用条款",
            checkboxAge13 = "我已年满13岁",
            acceptButton = "接受并继续",
            tickAllHint = "请勾选以上全部3个选项以继续。",
            privacyPolicyLink = "隐私政策",
            termsOfUseLink = "使用条款",
            privacyPolicyFull = """
                隐私政策 - CHARLYZON SUPER AI DETECTOR
                最后更新：2026年12月19日

                1. 我们尊重您的隐私。
                2. 检测范围：当您选择照片、视频或音频进行检测时，我们仅读取您所选的该文件。未经许可，我们不会读取您的其他照片、视频或相册。
                3. 历史记录：开启“保存历史”后，检测记录将保存至您的账户；关闭后将被删除。您随时可以在设置中删除历史记录。
                4. 文本：您粘贴的文本仅用于检测，不会与他人分享。
                5. 电话号码：M-Pesa 号码仅用于确认付款，绝不出售。
                6. 禁止抄袭：本应用归 Charlyzon 所有。未经许可复制或重新发布将面临法律追究并被举报至 Google Play。
                7. 使用本应用即表示您同意本政策。
                联系邮箱：${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                使用条款 — CHARLYZON AI SUPER DETECTOR

                1. 本应用帮助您在全球范围内识别AI伪造内容和诈骗信息。
                2. 转账前请务必在官方银行或支付应用中核实余额。
            """.trimIndent(),
            closeLabel = "关闭"
        )

        AppLanguage.PT -> PolicyCopy(
            title = "Bem-vindo ao CHARLYZON AI SUPER DETECTOR",
            summaryText = "Lemos APENAS o arquivo que você escolhe. Ative ou apague o Histórico quando quiser em Configurações.",
            checkboxPrivacy = "Aceito a Política de Privacidade",
            checkboxTerms = "Aceito os Termos de Uso",
            checkboxAge13 = "Tenho 13 anos ou mais",
            acceptButton = "ACEITAR E CONTINUAR",
            tickAllHint = "Marque as 3 caixas acima para continuar.",
            privacyPolicyLink = "Política de Privacidade",
            termsOfUseLink = "Termos de Uso",
            privacyPolicyFull = """
                POLÍTICA DE PRIVACIDADE - CHARLYZON SUPER AI DETECTOR
                Última atualização: 19 de dezembro de 2026

                1. Respeitamos sua privacidade.
                2. O QUE VERIFICAMOS: Se VOCÊ escolher uma foto, vídeo ou áudio no seu telefone, leremos APENAS esse arquivo escolhido. NÃO lemos suas outras fotos, vídeos ou galeria sem permissão.
                3. HISTÓRICO: Se você ativar Salvar Histórico, salvamos suas verificações na sua conta. Se desativar, nós as apagamos. Você pode apagar o histórico a qualquer momento em Configurações.
                4. TEXTO: O texto colado é verificado e não é compartilhado com terceiros.
                5. TELEFONE: O número M-Pesa é usado apenas para confirmar pagamento. NÃO vendemos.
                6. NÃO COPIE: Este app pertence à Charlyzon. Copiar ou republicar sem permissão resultará em ação legal e denúncia ao Google Play.
                7. Ao usar este app, você concorda com esta política.
                Suporte: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}
            """.trimIndent(),
            termsOfUseFull = """
                TERMOS DE USO — CHARLYZON AI SUPER DETECTOR

                1. Este app ajuda a identificar fraudes e conteúdos de IA em todo o mundo.
                2. Sempre confira seu saldo real no aplicativo oficial do banco antes de enviar dinheiro.
            """.trimIndent(),
            closeLabel = "Fechar"
        )

        AppLanguage.OTHER -> forLanguage(AppLanguage.EN)
    }
}
