package com.balamitra.core.localization

import com.balamitra.core.model.Language

data class LocalizedHealthCategory(
    val title: String,
    val normalGuide: String,
    val observePrompt: String,
    val signs: List<String>,
    val doctorAdvice: String
)

/**
 * Complete 5-language localization for the 9-category Disease & Health Picture Gallery,
 * Health Observation Checklist, and Doctor Visit Referral alerts.
 */
object HealthGalleryStrings {

    fun galleryTitle(lang: Language) = when (lang) {
        Language.TELUGU -> "వ్యాధులు & ఆరోగ్య చిత్ర గ్యాలరీ"
        Language.HINDI -> "रोग एवं स्वास्थ्य चित्र गैलरी"
        Language.KANNADA -> "ರೋಗ ಮತ್ತು ಆರೋಗ್ಯ ಚಿತ್ರ ಗ್ಯಾಲರಿ"
        Language.MARATHI -> "आजार व आरोग्य चित्र गॅलरी"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Disease & Health Picture Gallery"
    }

    fun gallerySubtitle(lang: Language) = when (lang) {
        Language.TELUGU -> "సాధారణ vs రిఫర్ చిత్రాలు • ముందస్తు పరిశీలన మాత్రమే"
        Language.HINDI -> "सामान्य बनाम रेफर गाइड • केवल प्रारंभिक जांच"
        Language.KANNADA -> "ಸಾಮಾನ್ಯ vs ರೆಫರ್ ಮಾರ್ಗದರ್ಶಿ • ಪ್ರಾಥಮಿಕ ತಪಾಸಣೆ ಮಾತ್ರ"
        Language.MARATHI -> "सामान्य विरुद्ध संदर्भ मार्गदर्शक • प्राथमिक तपासणी"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Visual Normal vs Refer Guide • Early Screening Only"
    }

    fun checkingChildLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "పరిశీలిస్తున్న చిన్నారి:"
        Language.HINDI -> "जांच किए जा रहे बच्चे:"
        Language.KANNADA -> "ಪರಿಶೀಲಿಸುತ್ತಿರುವ ಮಗು:"
        Language.MARATHI -> "तपासणी करत असलेले मूल:"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Checking Child:"
    }

    fun selectChildLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "చిన్నారిని ఎంచుకోండి"
        Language.HINDI -> "बच्चा चुनें"
        Language.KANNADA -> "ಮಗುವನ್ನು ಆಯ್ಕೆಮಾಡಿ"
        Language.MARATHI -> "मूल निवडा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Select Child"
    }

    fun allCategoriesChip(lang: Language) = when (lang) {
        Language.TELUGU -> "అన్నీ (9)"
        Language.HINDI -> "सभी (9)"
        Language.KANNADA -> "ಎಲ್ಲಾ (9)"
        Language.MARATHI -> "सर्व (9)"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "All (9)"
    }

    fun zoomLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "పెద్దది చేయి"
        Language.HINDI -> "ज़ूम करें"
        Language.KANNADA -> "ಜೂಮ್"
        Language.MARATHI -> "झूम करा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Zoom"
    }

    fun tapToEnlarge(lang: Language) = when (lang) {
        Language.TELUGU -> "పెద్దగా చూడటానికి నొక్కండి"
        Language.HINDI -> "बड़ा देखने के लिए टैप करें"
        Language.KANNADA -> "ದೊಡ್ಡದಾಗಿ ನೋಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ"
        Language.MARATHI -> "मोठे पाहण्यासाठी टॅप करा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Tap to enlarge"
    }

    fun signsToWatchLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "గమనించాల్సిన లక్షణాలు:"
        Language.HINDI -> "ध्यान देने योग्य लक्षण:"
        Language.KANNADA -> "ಗಮನಿಸಬೇಕಾದ ಲಕ್ಷಣಗಳು:"
        Language.MARATHI -> "लक्ष देण्यासारखी लक्षणे:"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Signs to Watch For:"
    }

    fun foundSuggestDoctorBtn(childName: String?, lang: Language) = when (lang) {
        Language.TELUGU -> "${childName ?: "చిన్నారి"}లో ఉందా? → డాక్టర్‌కు చూపించండి"
        Language.HINDI -> "${childName ?: "बच्चे"} में दिखा? → डॉक्टर को दिखाएं"
        Language.KANNADA -> "${childName ?: "ಮಗು"}ನಲ್ಲಿ ಕಂಡುಬಂದಿದೆಯೇ? → ವೈದ್ಯರಿಗೆ ತೋರಿಸಿ"
        Language.MARATHI -> "${childName ?: "मुला"}मध्ये आढळले? → डॉक्टरांना दाखवा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Found in ${childName ?: "Child"}? → Suggest Doctor Visit"
    }

    fun doctorSuggestedFor(childName: String, lang: Language) = when (lang) {
        Language.TELUGU -> "$childName కోసం డాక్టర్ సందర్శన సూచించబడింది"
        Language.HINDI -> "$childName के लिए डॉक्टर के पास जाने की सलाह"
        Language.KANNADA -> "$childName ಅವರಿಗೆ ವೈದ್ಯರ ಭೇಟಿ ಸೂಚಿಸಲಾಗಿದೆ"
        Language.MARATHI -> "$childName साठी डॉक्टरांचा सल्ला सुचवला आहे"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Doctor Visit Suggested for $childName"
    }

    fun doctorVisitSuggestedTitle(lang: Language) = when (lang) {
        Language.TELUGU -> "డాక్టర్ సందర్శన సూచించబడింది (PHC / RBSK)"
        Language.HINDI -> "डॉक्टर से मिलने की सलाह (PHC / RBSK)"
        Language.KANNADA -> "ವೈದ್ಯರ ಭೇಟಿ ಸೂಚಿಸಲಾಗಿದೆ (PHC / RBSK)"
        Language.MARATHI -> "डॉक्टरांना दाखवण्याचा सल्ला (PHC / RBSK)"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Doctor Visit Suggested (PHC / RBSK)"
    }

    fun doctorVisitAlertBody(childName: String, lang: Language) = when (lang) {
        Language.TELUGU -> "$childName లో గమనించిన లక్షణాల కోసం తల్లిదండ్రులను PHC / RBSK / పిల్లల డాక్టర్ వద్దకు వెళ్లమని సూచించండి."
        Language.HINDI -> "$childName में दिखे लक्षणों के लिए माता-पिता को PHC / RBSK / बाल रोग विशेषज्ञ को दिखाने की सलाह दें।"
        Language.KANNADA -> "$childName ಅವರಲ್ಲಿ ಕಂಡುಬಂದ ಲಕ್ಷಣಗಳಿಗಾಗಿ ಪೋಷಕರಿಗೆ PHC / RBSK ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಲು ತಿಳಿಸಿ."
        Language.MARATHI -> "$childName मध्ये आढळलेल्या लक्षणांसाठी पालकांना PHC / RBSK / बालरोगतज्ज्ञांना दाखवण्यास सांगा."
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Concerning sign(s) observed in $childName. Please advise parents to consult a Doctor at PHC / RBSK / Pediatric clinic."
    }

    fun shareWithParent(lang: Language) = when (lang) {
        Language.TELUGU -> "తల్లిదండ్రులకు షేర్ చేయండి"
        Language.HINDI -> "माता-पिता को भेजें"
        Language.KANNADA -> "ಪೋಷಕರಿಗೆ ಹಂಚಿಕೊಳ್ಳಿ"
        Language.MARATHI -> "पालकांना पाठवा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Share with Parent"
    }

    fun openFullChecklist(lang: Language) = when (lang) {
        Language.TELUGU -> "పూర్తి చెక్‌లిస్ట్ తెరవండి"
        Language.HINDI -> "पूरी जांच सूची खोलें"
        Language.KANNADA -> "ಪೂರ್ಣ ಪಟ್ಟಿ ತೆರೆಯಿರಿ"
        Language.MARATHI -> "संपूर्ण तपासणी यादी उघडा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Open Full Checklist"
    }

    fun screeningNotesLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "అదనపు వ్రాత / వాయిస్ గమనికలు"
        Language.HINDI -> "अतिरिक्त लिखित / वॉइस नोट्स"
        Language.KANNADA -> "ಹೆಚ್ಚುವರಿ ಲಿಖಿತ / ಧ್ವನಿ ಟಿಪ್ಪಣಿಗಳು"
        Language.MARATHI -> "अतिरिक्त लेखी / आवाज नोंदी"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Additional Written / Voice Notes"
    }

    fun guardianConsentPhoto(lang: Language) = when (lang) {
        Language.TELUGU -> "ఫోటో కోసం తల్లిదండ్రుల అనుమతి తీసుకున్నాము"
        Language.HINDI -> "फोटो के लिए अभिभावक की सहमति ली गई"
        Language.KANNADA -> "ಫೋಟೋಗೆ ಪೋಷಕರ ಅನುಮತಿ ಪಡೆಯಲಾಗಿದೆ"
        Language.MARATHI -> "फोटोसाठी पालकांची संमती घेतली आहे"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Guardian consent obtained for reference photo"
    }

    fun capturePhoto(hasPhoto: Boolean, lang: Language) = when (lang) {
        Language.TELUGU -> if (hasPhoto) "మళ్ళీ ఫోటో తీయండి ✓" else "క్లినికల్ ఫోటో తీయండి"
        Language.HINDI -> if (hasPhoto) "फोटो दोबारा लें ✓" else "फोटो खींचें"
        Language.KANNADA -> if (hasPhoto) "ಮತ್ತೆ ಫೋಟೋ ತೆಗೆಯಿರಿ ✓" else "ಫೋಟೋ ತೆಗೆಯಿರಿ"
        Language.MARATHI -> if (hasPhoto) "पुन्हा फोटो काढा ✓" else "फोटो काढा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> if (hasPhoto) "Retake Photo ✓" else "Capture Clinical Photo"
    }

    fun screeningOutcomeTitle(lang: Language) = when (lang) {
        Language.TELUGU -> "పరిశీలన ఫలితం"
        Language.HINDI -> "जांच का निष्कर्ष"
        Language.KANNADA -> "ತಪಾಸಣೆಯ ಫಲಿತಾಂಶ"
        Language.MARATHI -> "तपासणीचा निष्कर्ष"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Screening Outcome"
    }

    fun outcomeNoConcern(lang: Language) = when (lang) {
        Language.TELUGU -> "1. ఆందోళనకర లక్షణాలు లేవు"
        Language.HINDI -> "1. कोई चिंताजनक लक्षण नहीं"
        Language.KANNADA -> "1. ಯಾವುದೇ ಆತಂಕಕಾರಿ ಲಕ್ಷಣಗಳಿಲ್ಲ"
        Language.MARATHI -> "1. कोणतीही चिंताजनक लक्षणे नाहीत"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "1. No concerning signs observed"
    }

    fun outcomeFollowUp(lang: Language) = when (lang) {
        Language.TELUGU -> "2. గమనిక నమోదైంది; ఫాలో-అప్ అవసరం"
        Language.HINDI -> "2. अवलोकन दर्ज; फॉलो-अप की सलाह"
        Language.KANNADA -> "2. ವೀಕ್ಷಣೆ ದಾಖಲಾಗಿದೆ; ಫಾಲೋ-ಅಪ್ ಅಗತ್ಯ"
        Language.MARATHI -> "2. नोंद झाली; पाठपुरावा आवश्यक"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "2. Observation recorded; follow-up recommended"
    }

    fun outcomeMedicalEval(lang: Language) = when (lang) {
        Language.TELUGU -> "3. డాక్టర్ పరీక్ష అవసరం (PHC/RBSK)"
        Language.HINDI -> "3. डॉक्टर की जांच आवश्यक (PHC/RBSK)"
        Language.KANNADA -> "3. ವೈದ್ಯಕೀಯ ತಪಾಸಣೆ ಅಗತ್ಯ (PHC/RBSK)"
        Language.MARATHI -> "3. वैद्यकीय तपासणी आवश्यक (PHC/RBSK)"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "3. Medical evaluation recommended (PHC/RBSK)"
    }

    fun referralCommentsLabel(lang: Language) = when (lang) {
        Language.TELUGU -> "రిఫరల్ / ఫాలో-అప్ గమనికలు"
        Language.HINDI -> "रेफरल / फॉलो-अप टिप्पणी"
        Language.KANNADA -> "ರೆಫರಲ್ / ಫಾಲೋ-ಅಪ್ ಟಿಪ್ಪಣಿ"
        Language.MARATHI -> "संदर्भ / पाठपुरावा नोंदी"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Referral / Follow-up Comments"
    }

    fun saveAndReferBtn(lang: Language) = when (lang) {
        Language.TELUGU -> "సేవ్ & రిఫరల్ నమోదు"
        Language.HINDI -> "सहेजें और रेफरल बनाएं"
        Language.KANNADA -> "ಉಳಿಸಿ ಮತ್ತು ರೆಫರಲ್ ರಚಿಸಿ"
        Language.MARATHI -> "जतन करा व संदर्भ नोंदवा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Save & Generate Referral"
    }

    fun cancelBtn(lang: Language) = when (lang) {
        Language.TELUGU -> "రద్దు"
        Language.HINDI -> "रद्द करें"
        Language.KANNADA -> "ರದ್ದು"
        Language.MARATHI -> "रद्द करा"
        Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> "Cancel"
    }

    fun category(id: String, lang: Language): LocalizedHealthCategory = when (id) {
        "head_skull" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "1. తల ఆకారం & కపాల నిర్మాణం",
                "సాధారణం: గుండ్రంగా సమానంగా ఉంటుంది; మాడు మృదువుగా సమతలంగా ఉంటుంది.",
                "తల ఆకారంలో అసమానత, అసాధారణంగా చిన్న/పెద్ద తల లేదా మాడు ఉబ్బి ఉందో గమనించండి.",
                listOf("తల ఒకవైపు చదునుగా / అసమానంగా ఉండటం", "అసాధారణంగా చిన్న లేదా పెద్ద తల", "మాడు ఉబ్బి లేదా లోతుగా ఉండటం"),
                "తల కొలత & కపాల పరీక్ష కోసం PHC / పిల్లల డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "1. सिर का आकार और खोपड़ी की बनावट",
                "सामान्य: गोल और सममित सिर; तालू (फॉन्टानेल) नरम और समतल।",
                "सिर में असमानता, असामान्य रूप से छोटा/बड़ा सिर, या उभरा हुआ तालू देखें।",
                listOf("खोपड़ी का चपटापन या असमानता", "असामान्य रूप से छोटा या बड़ा सिर", "तालू का उभरा या धंसा होना"),
                "सिर के घेरे और जांच के लिए PHC / बाल रोग विशेषज्ञ को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "1. ತಲೆಯ ಆಕಾರ ಮತ್ತು ತಲೆಬುರುಡೆ ರಚನೆ",
                "ಸಾಮಾನ್ಯ: ಸಮತೋಲಿತ ದುಂಡಗಿನ ಆಕಾರ; ನೆತ್ತಿಯ ಮೃದು ಭಾಗ ಸಮತಟ್ಟಾಗಿರುತ್ತದೆ.",
                "ತಲೆಯ ಆಕಾರದಲ್ಲಿ ಅಸಮಾನತೆ, ಅತಿಯಾದ ಚಿಕ್ಕ/ದೊಡ್ಡ ತಲೆ ಅಥವಾ ನೆತ್ತಿ ಉಬ್ಬಿರುವುದನ್ನು ಗಮನಿಸಿ.",
                listOf("ತಲೆಬುರುಡೆ ಚಪ್ಪಟೆ ಅಥವಾ ಅಸಮಾನತೆ", "ಅಸಾಮಾನ್ಯವಾಗಿ ಚಿಕ್ಕ ಅಥವಾ ದೊಡ್ಡ ತಲೆ", "ನೆತ್ತಿಯ ಮೃದು ಭಾಗ ಉಬ್ಬಿರುವುದು/ಕುಗ್ಗಿರುವುದು"),
                "ತಲೆಯ ಸುತ್ತಳತೆ ತಪಾಸಣೆಗೆ PHC / ಮಕ್ಕಳ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "1. डोक्याचा आकार आणि कवटीची रचना",
                "सामान्य: गुळगुळीत सममित गोलाकार; टाळू मऊ आणि सपाट.",
                "डोक्यात असमानता, असामान्यपणे लहान/मोठे डोके किंवा फुगलेली टाळू पहा.",
                listOf("कवटीचा सपाटपणा किंवा असमानता", "असामान्यपणे लहान किंवा मोठे डोके", "टाळू फुगलेली किंवा खोल गेलेली असणे"),
                "डोक्याचा घेर तपासण्यासाठी PHC / बालरोगतज्ज्ञांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "1. Head Shapes & Skull Structures",
                "Normal: Smooth symmetrical rounding; fontanelle soft & flat.",
                "Observe for marked asymmetry, unusually small/large head circumference, or bulging soft spot.",
                listOf("Marked skull flattening/asymmetry", "Unusually small or enlarged head", "Bulging or sunken fontanelle"),
                "Suggest Doctor Visit (PHC / Pediatrician) for head circumference & cranial evaluation."
            )
        }
        "eye" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "2. కంటి లోపాలు & ముందస్తు శుక్లాలు",
                "సాధారణం: స్పష్టమైన నల్ల కనుపాప, తెల్లని కనుగుడ్డు, స్థిరమైన చూపు.",
                "పగటి వెలుతురులో కనుపాపలో తెల్లని/మసక మచ్చ, మెల్లకన్ను లేదా నీరు కారడం గమనించండి.",
                listOf("కనుపాపలో తెల్లని/మబ్బు మచ్చ (శుక్లం సంకేతం)", "మెల్లకన్ను లేదా కళ్ళు వంకరగా ఉండటం", "పసుపు/పాలిపోయిన కళ్ళు లేదా చీము"),
                "తక్షణమే డాక్టర్‌ను సంప్రదించండి (PHC / RBSK / కంటి వైద్యులు) — ముందస్తు శుక్లాల పరీక్ష అవసరం."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "2. आंखों की समस्याएं और प्रारंभिक मोतियाबिंद",
                "सामान्य: साफ काली पुतली, सफेद श्वेतपटल, स्थिर दृष्टि।",
                "दिन के उजाले में पुतली में सफेद/धुंधलापन, भेंगापन या लगातार पानी आना देखें।",
                listOf("पुतली में सफेद/धुंधला धब्बा (मोतियाबिंद संकेत)", "भेंगापन या आंखों का तिरछा होना", "पीला/फीका नेत्र या स्राव"),
                "तुरंत डॉक्टर को दिखाएं (PHC / RBSK / नेत्र रोग विशेषज्ञ) — मोतियाबिंद जांच जरूरी है।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "2. ಕಣ್ಣಿನ ತೊಂದರೆಗಳು ಮತ್ತು ಆರಂಭಿಕ ಪೊರೆ",
                "ಸಾಮಾನ್ಯ: ಸ್ಪಷ್ಟ ಕಪ್ಪು ಕಣ್ಣುಗುಡ್ಡೆ, ಬಿಳಿ ಸ್ಕ್ಲೆರಾ, ಸ್ಥಿರ ದೃಷ್ಟಿ.",
                "ಬೆಳಕಿನಲ್ಲಿ ಕಣ್ಣುಗುಡ್ಡೆಯಲ್ಲಿ ಬಿಳಿ/ಮಸುಕು ಕಲೆ, ಮೆಳ್ಳೆಗಣ್ಣು ಅಥವಾ ನೀರು ಸುರಿಯುವುದನ್ನು ಗಮನಿಸಿ.",
                listOf("ಕಣ್ಣುಗುಡ್ಡೆಯಲ್ಲಿ ಬಿಳಿ/ಮಸುಕು ಪ್ರತಿಫಲನ (ಪೊರೆ ಲಕ್ಷಣ)", "ಮೆಳ್ಳೆಗಣ್ಣು ಅಥವಾ ಓರೆ ನೋಟ", "ಹಳದಿ/ಬಿಳುಚಿಕೊಂಡ ಕಣ್ಣು ಅಥವಾ ಸ್ರಾವ"),
                "ತಕ್ಷಣ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ (PHC / RBSK / ಕಣ್ಣಿನ ತಜ್ಞರು)."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "2. डोळ्यांचे आजार व सुरुवातीचा मोतीबिंदू",
                "सामान्य: स्वच्छ काळी बाहुली, पांढरा भाग, स्थिर नजर.",
                "दिवसाच्या प्रकाशात बाहुलीत पांढरट/धूसर डाग, तिरळेपणा किंवा सतत पाणी येणे पहा.",
                listOf("बाहुलीत पांढरा/धूसर डाग (मोतीबिंदू लक्षण)", "तिरळेपणा किंवा डोळ्यांची असमानता", "पिवळसर/फिकट डोळे किंवा स्त्राव"),
                "तातडीने डॉक्टरांना दाखवा (PHC / RBSK / नेत्रतज्ज्ञ)."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "2. Eye Abnormalities & Early Cataracts",
                "Normal: Clear black pupil, symmetrical white sclera, steady gaze.",
                "Observe in daylight for cloudy/white pupil reflex, squinting, or persistent watering.",
                listOf("White/cloudy pupil reflex (possible cataract sign)", "Crossed or misaligned eyes", "Yellowish/pale conjunctiva or discharge"),
                "Urgent Doctor Visit Suggested (PHC / RBSK / Eye Specialist) — early cataract needs prompt pediatric eye check."
            )
        }
        "tongue_oral" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "3. నాలుక రంగు & నోటి లోపాలు",
                "సాధారణం: తేమగా ఉన్న గులాబీ నాలుక, సరిగ్గా ఉన్న అంగిలి.",
                "పాలిపోయిన/తెల్లని నాలుక, నాలుక కదలికలో ఇబ్బంది (tongue-tie), లేదా చీలిక అంగిలి గమనించండి.",
                listOf("చాలా పాలిపోయిన లేదా తెల్లని పూత గల నాలుక", "నాలుక కదలిక పరిమితం (Tongue-tie)", "చీలిక పెదవి/అంగిలి లేదా నోటి పుండ్లు"),
                "రక్తహీనత, నోటి పరీక్ష లేదా Tongue-tie కోసం PHC / దంత వైద్యులను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "3. जीभ का रंग और मुंह की असामान्यताएं",
                "सामान्य: नम गुलाबी जीभ, सामान्य तालु, आसान निगलना।",
                "पीली/सफेद जीभ, जीभ के हिलने में रुकावट (टंग-टाई) या कटे होंठ/तालु देखें।",
                listOf("बहुत पीली या सफेद परत वाली जीभ", "जीभ की सीमित गति (टंग-टाई)", "कटे होंठ/तालु या मुंह के छाले"),
                "एनीमिया, मुंह की जांच या टंग-टाई के लिए PHC / दंत चिकित्सक को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "3. ನಾಲಿಗೆಯ ಬಣ್ಣ ಮತ್ತು ಬಾಯಿಯ ತೊಂದರೆಗಳು",
                "ಸಾಮಾನ್ಯ: ತೇವಾಂಶವುಳ್ಳ ಗುಲಾಬಿ ನಾಲಿಗೆ, ಸರಿಯಾದ ಅಂಗುಳ.",
                "ಬಿಳುಚಿಕೊಂಡ/ಬಿಳಿ ನಾಲಿಗೆ, ನಾಲಿಗೆ ಎತ್ತಲು ತೊಂದರೆ (Tongue-tie), ಅಥವಾ ಸೀಳು ತುಟಿ ಗಮನಿಸಿ.",
                listOf("ತುಂಬಾ ಬಿಳುಚಿಕೊಂಡ ಅಥವಾ ಬಿಳಿ ಪದರದ ನಾಲಿಗೆ", "ನಾಲಿಗೆ ಚಲನೆಗೆ ತಡೆ (Tongue-tie)", "ಸೀಳು ತುಟಿ/ಅಂಗುಳ ಅಥವಾ ಬಾಯಿ ಹುಣ್ಣು"),
                "ರಕ್ತಹೀನತೆ ಅಥವಾ ಬಾಯಿ ತಪಾಸಣೆಗೆ PHC / ದಂತ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "3. जिभेचा रंग आणि तोंडातील दोष",
                "सामान्य: ओलसर गुलाबी जीभ, अखंड टाळू.",
                "फिकट/पांढरी जीभ, जिभेची हालचाल अडखळणे (टंग-टाय) किंवा दुभंगलेले ओठ/टाळू पहा.",
                listOf("खूप फिकट किंवा पांढरी थर असलेली जीभ", "जिभेची मर्यादित हालचाल (टंग-टाय)", "दुभंगलेले ओठ/टाळू किंवा तोंडात फोड"),
                "रक्तक्षय किंवा तोंडाच्या तपासणीसाठी PHC / दंतवैद्यांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "3. Tongue Colour & Oral Abnormalities",
                "Normal: Moist pink tongue, intact palate, smooth swallowing.",
                "Observe for pale/white tongue, deep fissures, tongue-tie limiting lift, or cleft palate.",
                listOf("Very pale or coated tongue", "Restricted tongue movement (tongue-tie)", "Cleft lip/palate or oral ulcers"),
                "Suggest Doctor Visit (PHC / Dental / RBSK) for anemia, oral check, or tongue-tie/palate assessment."
            )
        }
        "syndromic_face" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "4. సిండ్రోమిక్ ముఖ లక్షణాలు",
                "సాధారణం: కుటుంబానికి తగిన సమాన ముఖ ఆకృతి.",
                "కళ్ళు పైకి/కిందికి వాలడం, చెవులు కిందికి ఉండటం లేదా చదునైన ముక్కు వంతెన గమనించండి.",
                listOf("చెవులు చాలా కిందికి ఉండటం", "కళ్ళ వాలుతో చదునైన ముక్కు వంతెన", "ముఖంలో అసాధారణ అసమానత"),
                "అభివృద్ధి & జన్యు పరీక్ష కోసం RBSK DEIC / పిల్లల డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "4. सिंड्रोमिक चेहरे के लक्षण",
                "सामान्य: परिवार के अनुरूप संतुलित चेहरे का अनुपात।",
                "आंखों का तिरछापन, नीचे स्थित कान, या चपटी नाक की हड्डी को ध्यान से देखें।",
                listOf("काफी नीचे स्थित कान", "चपटी नाक के साथ आंखों का तिरछापन", "चेहरे में असामान्य असमानता"),
                "विकास और आनुवंशिक जांच के लिए RBSK DEIC / बाल रोग विशेषज्ञ को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "4. ಸಿಂಡ್ರೋಮಿಕ್ ಮುಖದ ಲಕ್ಷಣಗಳು",
                "ಸಾಮಾನ್ಯ: ಸಮತೋಲಿತ ಮುಖದ ಆಕಾರ.",
                "ಕಣ್ಣುಗಳ ಓರೆ, ಕೆಳಮಟ್ಟದ ಕಿವಿಗಳು ಅಥವಾ ಚಪ್ಪಟೆ ಮೂಗಿನ ಸೇತುವೆಯನ್ನು ಗಮನಿಸಿ.",
                listOf("ಕೆಳಮಟ್ಟದಲ್ಲಿರುವ ಕಿವಿಗಳು", "ಚಪ್ಪಟೆ ಮೂಗು ಮತ್ತು ಕಣ್ಣಿನ ಓರೆ", "ಮುಖದ ಅಸಾಮಾನ್ಯ ಅಸಮಾನತೆ"),
                "ಬೆಳವಣಿಗೆ ಮತ್ತು ತಜ್ಞರ ತಪಾಸಣೆಗೆ RBSK / ಮಕ್ಕಳ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "4. सिंड्रोमिक चेहऱ्याची लक्षणे",
                "सामान्य: संतुलित आणि प्रमाणबद्ध चेहरा.",
                "डोळ्यांचा तिरकसपणा, खाली असलेले कान किंवा सपाट नाक पहा.",
                listOf("खूप खाली असलेले कान", "सपाट नाक आणि डोळ्यांचा तिरकसपणा", "चेहऱ्यात असामान्य असमानता"),
                "विकास व तपासणीसाठी RBSK / बालरोगतज्ज्ञांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "4. Syndromic Facial Features",
                "Normal: Proportional facial symmetry typical for family heritage.",
                "Observe gently for upward/downward eye slant, low-set ears, or flat nasal bridge.",
                listOf("Markedly low-set ears", "Distinctive eye-slant with flat nasal bridge", "Unusual facial asymmetry"),
                "Suggest Doctor Visit (RBSK District Early Intervention Centre / Pediatrician) for developmental & genetic screening."
            )
        }
        "adenoid_facies" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "5. దీర్ఘకాలిక అడినాయిడ్ ముఖ లక్షణాలు",
                "సాధారణం: పెదవులు మూసి ముక్కు ద్వారా ప్రశాంతంగా శ్వాసించడం.",
                "చిన్నారి ఎప్పుడూ నోరు తెరిచి శ్వాసిస్తున్నాడా, కళ్ళ కింద నల్లటి వలయాలు ఉన్నాయా గమనించండి.",
                listOf("నిరంతరం నోరు తెరిచి శ్వాసించడం", "బిగుసుకున్న ముక్కు రంధ్రాలు / కళ్ళ కింద వలయాలు", "నిద్రలో గురక లేదా ముక్కుతో మాట్లాడటం"),
                "శ్వాసనాళ అడ్డంకి / అడినాయిడ్ పరీక్ష కోసం PHC / ENT డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "5. क्रोनिक एडेनॉइड चेहरा (मुंह से सांस लेना)",
                "सामान्य: बंद होंठों के साथ नाक से शांत सांस लेना।",
                "देखें कि क्या बच्चा लगातार मुंह खोलकर सांस लेता है और आंखों के नीचे काले घेरे हैं।",
                listOf("लगातार मुंह खोलकर सांस लेना", "संकरी नाक / आंखों के नीचे काले घेरे", "लगातार खर्राटे या नाक से बोलना"),
                "वायुमार्ग या बढ़े हुए एडेनॉइड की जांच के लिए PHC / ENT विशेषज्ञ को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "5. ದೀರ್ಘಕಾಲದ ಅಡೆನಾಯ್ಡ್ ಮುಖ ಲಕ್ಷಣ",
                "ಸಾಮಾನ್ಯ: ತುಟಿಗಳನ್ನು ಮುಚ್ಚಿ ಮೂಗಿನಿಂದ ಶಾಂತವಾಗಿ ಉಸಿರಾಡುವುದು.",
                "ಮಗು ನಿರಂತರವಾಗಿ ಬಾಯಿ ತೆರೆದು ಉಸಿರಾಡುತ್ತಿದೆಯೇ ಮತ್ತು ಕಣ್ಣಿನ ಕೆಳಗೆ ಕಪ್ಪು ವರ್ತುಲ ಇದೆಯೇ ಗಮನಿಸಿ.",
                listOf("ನಿರಂತರ ಬಾಯಿ ತೆರೆದು ಉಸಿರಾಡುವುದು", "ಕಿರಿದಾದ ಮೂಗಿನ ಹೊಳ್ಳೆ / ಕಣ್ಣುಗಳ ಕೆಳಗೆ ಕಪ್ಪು ವರ್ತುಲ", "ನಿರಂತರ ಗೊರಕೆ ಅಥವಾ ಮೂಗಿನ ಮಾತು"),
                "PHC / ENT ತಜ್ಞರ ಬಳಿ ಉಸಿರಾಟದ ತಪಾಸಣೆ ಮಾಡಿಸಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "5. जुनाट अ‍ॅडेनॉइड चेहऱ्याची लक्षणे",
                "सामान्य: बंद ओठांनी नाकावाटे शांत श्वास घेणे.",
                "मूल सतत तोंड उघडे ठेवून श्वास घेते का व डोळ्यांखाली काळी वर्तुळे आहेत का पहा.",
                listOf("सतत तोंड उघडे ठेवून श्वास घेणे", "चिमटलेल्या नाकपुड्या / डोळ्यांखाली काळी वर्तुळे", "सतत घोरणे किंवा नाकातून बोलणे"),
                "श्वसनमार्गाच्या तपासणीसाठी PHC / ENT तज्ज्ञांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "5. Chronic Adenoid Facies Appearance",
                "Normal: Relaxed closed lips breathing quietly through the nose.",
                "Observe if child constantly breathes through an open mouth with nasal congestion.",
                listOf("Persistent open-mouth breathing", "Pinched nostrils / dark under-eye circles", "Chronic snoring or nasal speech"),
                "Suggest Doctor Visit (PHC / ENT Specialist) to evaluate airway obstruction or enlarged adenoids."
            )
        }
        "other_physical" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "6. ఇతర అసాధారణ శారీరక లక్షణాలు",
                "సాధారణం: ఐదు వేళ్ళు స్పష్టంగా, చర్మం సమాన రంగులో ఉండటం.",
                "అదనపు/అతుక్కున్న వేళ్ళు, చర్మంపై తెల్ల మచ్చలు లేదా వాపు ఉన్నాయో గమనించండి.",
                listOf("అదనపు లేదా అతుక్కున్న వేళ్ళు", "చర్మంపై అసాధారణ మచ్చలు", "మెడ/గజ్జల్లో వాపు"),
                "శారీరక & చర్మ పరీక్ష కోసం PHC / RBSK డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "6. अन्य असामान्य शारीरिक लक्षण",
                "सामान्य: पांच अलग-अलग उंगलियां, सामान्य त्वचा का रंग।",
                "अतिरिक्त/जुड़ी उंगलियां, त्वचा पर सफेद धब्बे या सूजन देखें।",
                listOf("अतिरिक्त या जुड़ी हुई उंगलियां", "त्वचा पर असामान्य या सफेद धब्बे", "गर्दन/कमर के पास सूजन"),
                "शारीरिक और त्वचा जांच के लिए PHC / RBSK डॉक्टर को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "6. ಇತರ ಅಸಾಮಾನ್ಯ ದೈಹಿಕ ಲಕ್ಷಣಗಳು",
                "ಸಾಮಾನ್ಯ: ಐದು ಪ್ರತ್ಯೇಕ ಬೆರಳುಗಳು, ಸಮನಾದ ಚರ್ಮದ ಬಣ್ಣ.",
                "ಹೆಚ್ಚುವರಿ/ಅಂಟಿಕೊಂಡ ಬೆರಳುಗಳು, ಚರ್ಮದ ಬಿಳಿ ಕಲೆಗಳು ಅಥವಾ ಊತವನ್ನು ಗಮನಿಸಿ.",
                listOf("ಹೆಚ್ಚುವರಿ ಅಥವಾ ಅಂಟಿಕೊಂಡ ಬೆರಳುಗಳು", "ಚರ್ಮದ ಮೇಲಿನ ಅಸಾಮಾನ್ಯ ಬಿಳಿ ಕಲೆಗಳು", "ಕುತ್ತಿಗೆ/ತೊಡೆಸಂದು ಊತ"),
                "ದೈಹಿಕ ಮತ್ತು ಚರ್ಮದ ತಪಾಸಣೆಗೆ PHC / RBSK ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "6. इतर असामान्य शारीरिक लक्षणे",
                "सामान्य: पाच सुटी बोटे, एकसारखा त्वचेचा रंग.",
                "जादा/चिकटलेली बोटे, त्वचेवरील पांढरे डाग किंवा सूज पहा.",
                listOf("जादा किंवा चिकटलेली बोटे", "त्वचेवरील असामान्य किंवा पांढरे डाग", "मानेजवळ किंवा जांघेत सूज"),
                "शारीरिक व त्वचा तपासणीसाठी PHC / RBSK डॉक्टरांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "6. Other Unusual Physical Features",
                "Normal: Five distinct fingers/toes, smooth skin tone.",
                "Observe for extra/fused digits, unusual skin patches, or swelling.",
                listOf("Extra or fused fingers/toes", "Unusual birthmarks or depigmented patches", "Neck/inguinal swelling"),
                "Suggest Doctor Visit (PHC / RBSK Surgeon or Dermatologist) for physical & skin evaluation."
            )
        }
        "nails" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "7. గోళ్ళ లోపాలు",
                "సాధారణం: మృదువైన గులాబీ రంగు గోళ్ళు.",
                "పాలిపోయిన/తెల్లని గోళ్ళు, చెంచా ఆకారపు గోళ్ళు (రక్తహీనత సంకేతం) గమనించండి.",
                listOf("పాలిపోయిన/తెల్లని గోళ్ళు (రక్తహీనత సంకేతం)", "చెంచా ఆకారపు సన్నని గోళ్ళు", "ఉబ్బిన లేదా పెళుసైన గోళ్ళు"),
                "హిమోగ్లోబిన్ / రక్తహీనత పరీక్ష కోసం PHC వైద్యులను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "7. नाखूनों की असामान्यताएं",
                "सामान्य: चिकने गुलाबी नाखून, हल्का उभार।",
                "पीले/सफेद नाखून या चम्मच के आकार के नाखून (एनीमिया का संकेत) देखें।",
                listOf("पीले/सफेद नाखून (एनीमिया का संकेत)", "चम्मच के आकार के पतले नाखून", "गोलाकार फूले या भंगुर नाखून"),
                "हीमोग्लोबिन / एनीमिया जांच के लिए PHC डॉक्टर को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "7. ಉಗುರುಗಳ ತೊಂದರೆಗಳು",
                "ಸಾಮಾನ್ಯ: ಮೃದುವಾದ ಗುಲಾಬಿ ಬಣ್ಣದ ಉಗುರುಗಳು.",
                "ಬಿಳುಚಿಕೊಂಡ ಉಗುರುಗಳು ಅಥವಾ ಚಮಚದ ಆಕಾರದ ಉಗುರುಗಳನ್ನು (ರಕ್ತಹೀನತೆ) ಗಮನಿಸಿ.",
                listOf("ಬಿಳುಚಿಕೊಂಡ/ಬಿಳಿ ಉಗುರುಗಳು (ರಕ್ತಹೀನತೆ)", "ಚಮಚದ ಆಕಾರದ ತೆಳುವಾದ ಉಗುರುಗಳು", "ದಪ್ಪಗಾದ ಅಥವಾ ಸುಲಭವಾಗಿ ಮುರಿಯುವ ಉಗುರುಗಳು"),
                "ಹಿಮೋಗ್ಲೋಬಿನ್ / ರಕ್ತಹೀನತೆ ಪರೀಕ್ಷೆಗೆ PHC ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "7. नखांचे दोष",
                "सामान्य: गुळगुळीत गुलाबी नखे.",
                "फिकट/पांढरी नखे किंवा चमच्याच्या आकाराची नखे (रक्तक्षय लक्षण) पहा.",
                listOf("फिकट/पांढरी नखे (रक्तक्षयाचे लक्षण)", "चमच्याच्या आकाराची पातळ नखे", "फुगलेली किंवा ठिसूळ नखे"),
                "हिमोग्लोबिन / रक्तक्षय तपासणीसाठी PHC डॉक्टरांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "7. Nail Abnormalities",
                "Normal: Smooth pink nail beds with gentle convex curve.",
                "Observe for spoon-shaped nails (koilonychia), very pale beds, or clubbing.",
                listOf("Pale/white nail beds (anemia indicator)", "Spoon-shaped thin nails", "Rounded clubbing or brittle ridges"),
                "Suggest Doctor Visit (PHC Medical Officer) for hemoglobin/iron-deficiency anemia testing."
            )
        }
        "bone_legs" -> when (lang) {
            Language.TELUGU -> LocalizedHealthCategory(
                "8. ఎముకలు & కాళ్ళ వంపు (Bow Legs / Knock Knees)",
                "సాధారణం: 2 ఏళ్ళలోపు చిన్న వంపు 3-4 ఏళ్ళకు సహజంగా సరిపోతుంది.",
                "నిలబడినప్పుడు మోకాళ్ళ మధ్య పెద్ద ఖాళీ (Bow legs) లేదా మోకాళ్ళు తగులుతూ పాదాలు దూరం ఉండటం గమనించండి.",
                listOf("3 ఏళ్ళ తర్వాత కూడా స్పష్టమైన Bow legs", "4 ఏళ్ళ తర్వాత కూడా Knock knees", "కుంటుతూ నడవడం లేదా కాళ్ళ పొడవులో తేడా"),
                "విటమిన్ D, రికెట్స్ & ఎముకల పరీక్ష కోసం PHC / ఆర్థోపెడిక్ డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "8. हड्डी और पैरों का झुकाव (Bow Legs / Knock Knees)",
                "सामान्य: 2 साल तक हल्का झुकाव 3-4 साल में अपने आप सीधा हो जाता है।",
                "खड़े होने पर घुटनों के बीच बड़ा अंतर (Bow legs) या घुटने सटने पर टखनों का दूर रहना देखें।",
                listOf("3 साल के बाद भी स्पष्ट धनुषाकार पैर (Bow legs)", "4 साल के बाद भी घुटनों का आपस में टकराना", "लंगड़ाकर चलना या पैरों की लंबाई में अंतर"),
                "विटामिन D, रिकेट्स और हड्डी की जांच के लिए PHC / हड्डी रोग विशेषज्ञ को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "8. ಮೂಳೆ ಮತ್ತು ಕಾಲುಗಳ ಆಕಾರ (Bow Legs / Knock Knees)",
                "ಸಾಮಾನ್ಯ: 2 ವರ್ಷದೊಳಗಿನ ಸಣ್ಣ ಬಾಗುವಿಕೆ 3-4 ವರ್ಷಕ್ಕೆ ನೇರವಾಗುತ್ತದೆ.",
                "ನಿಂತಾಗ ಮೊಣಕಾಲುಗಳ ನಡುವೆ ಅಂತರ (Bow legs) ಅಥವಾ ಮೊಣಕಾಲು ತಾಗಿ ಪಾದಗಳು ದೂರವಿರುವುದನ್ನು ಗಮನಿಸಿ.",
                listOf("3 ವರ್ಷದ ನಂತರವೂ ಸ್ಪಷ್ಟ ಬಾಗಿದ ಕಾಲುಗಳು", "4 ವರ್ಷದ ನಂತರವೂ Knock knees", "ಕುಂಟುವುದು ಅಥವಾ ಕಾಲುಗಳ ಉದ್ದದಲ್ಲಿ ವ್ಯತ್ಯಾಸ"),
                "ವಿಟಮಿನ್ D ಮತ್ತು ಮೂಳೆ ತಪಾಸಣೆಗೆ PHC / ಆರ್ಥೋಪೆಡಿಕ್ ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "8. हाडे व पायांची ठेवण (Bow Legs / Knock Knees)",
                "सामान्य: 2 वर्षांपर्यंतचा सौम्य वाक 3-4 वर्षांत नैसर्गिकरीत्या सरळ होतो.",
                "उभे राहिल्यावर गुडघ्यांमध्ये जास्त अंतर (Bow legs) किंवा गुडघे चिकटून घोटे दूर असणे पहा.",
                listOf("3 वर्षांनंतरही वाकडे पाय (Bow legs)", "4 वर्षांनंतरही गुडघे एकमेकांना लागणे (Knock knees)", "लंगडणे किंवा पायांच्या लांबीत फरक"),
                "व्हिटॅमिन D व हाडांच्या तपासणीसाठी PHC / अस्थिरोगतज्ज्ञांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "8. Bone & Leg Orientation (Bow Legs / Knock Knees)",
                "Normal: Mild toddler bowing (<2y) straightens naturally by age 3-4.",
                "Observe standing alignment: wide gap at knees (bow legs) or ankles apart when knees touch (knock knees).",
                listOf("Pronounced bow legs past age 3", "Marked knock knees past age 4", "Limping or asymmetric limb length"),
                "Suggest Doctor Visit (PHC / Orthopedic / RBSK) for Vitamin D, rickets, or bone alignment check."
            )
        }
        else -> when (lang) { // spinal_posture
            Language.TELUGU -> LocalizedHealthCategory(
                "9. వెన్నెముక & భంగిమ లోపాలు",
                "సాధారణం: సమాన భుజాలు, ముందుకు వంగినప్పుడు నిటారైన వెన్నెముక.",
                "వీపు అసమానత, భుజాల ఎత్తులో తేడా లేదా వెన్నెముక పక్కకు వంగడం (Scoliosis) గమనించండి.",
                listOf("భుజాలు/తుంటి ఎత్తులో తేడా", "వెన్నెముక పక్కకు వంగడం (Scoliosis సంకేతం)", "ఎక్కువగా ముందుకు వంగి కూర్చోవడం"),
                "వెన్నెముక & భంగిమ పరీక్ష కోసం PHC / RBSK ఆర్థోపెడిక్ డాక్టర్‌ను సంప్రదించండి."
            )
            Language.HINDI -> LocalizedHealthCategory(
                "9. रीढ़ की हड्डी और मुद्रा संबंधी असामान्यताएं",
                "सामान्य: बराबर कंधे और आगे झुकने पर सीधी रीढ़।",
                "पीठ की असमानता, ऊंचे-नीचे कंधे, या रीढ़ का टेढ़ापन (स्कोलियोसिस) देखें।",
                listOf("कंधे या कूल्हे की ऊंचाई में अंतर", "रीढ़ का बगल की ओर मुड़ना (स्कोलियोसिस)", "अधिक आगे झुकना या सीधे बैठने में कठिनाई"),
                "रीढ़ और मुद्रा की जांच के लिए PHC / बाल अस्थि रोग विशेषज्ञ को दिखाएं।"
            )
            Language.KANNADA -> LocalizedHealthCategory(
                "9. ಬೆನ್ನುಮೂಳೆ ಮತ್ತು ಭಂಗಿ ತೊಂದರೆಗಳು",
                "ಸಾಮಾನ್ಯ: ಸಮನಾದ ಭುಜಗಳು ಮತ್ತು ನೇರ ಬೆನ್ನುಮೂಳೆ.",
                "ಬೆನ್ನಿನ ಅಸಮಾನತೆ, ಭುಜಗಳ ಎತ್ತರದಲ್ಲಿ ವ್ಯತ್ಯಾಸ ಅಥವಾ ಬೆನ್ನುಮೂಳೆ ಬಾಗುವಿಕೆಯನ್ನು ಗಮನಿಸಿ.",
                listOf("ಭುಜ/ಸೊಂಟದ ಎತ್ತರದಲ್ಲಿ ವ್ಯತ್ಯಾಸ", "ಬೆನ್ನುಮೂಳೆ ಪಕ್ಕಕ್ಕೆ ಬಾಗಿರುವುದು (Scoliosis)", "ಹೆಚ್ಚಾಗಿ ಮುಂದಕ್ಕೆ ಬಾಗುವುದು ಅಥವಾ ನೇರ ಕೂರಲು ಕಷ್ಟ"),
                "ಬೆನ್ನುಮೂಳೆ ತಪಾಸಣೆಗೆ PHC / RBSK ವೈದ್ಯರನ್ನು ಭೇಟಿ ಮಾಡಿ."
            )
            Language.MARATHI -> LocalizedHealthCategory(
                "9. पाठीचा कणा व बसण्याची स्थिती दोष",
                "सामान्य: समान खांदे आणि पुढे वाकल्यावर सरळ पाठीचा कणा.",
                "पाठीतील असमानता, खाली-वर खांदे किंवा कण्याचा वाक (Scoliosis) पहा.",
                listOf("खांदे किंवा कंबरेच्या उंचीत फरक", "कणा बाजूला वाकलेला असणे (Scoliosis)", "खूप पुढे वाकणे किंवा ताठ बसण्यास त्रास"),
                "पाठीच्या कण्याच्या तपासणीसाठी PHC / RBSK डॉक्टरांना दाखवा."
            )
            Language.ENGLISH, Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> LocalizedHealthCategory(
                "9. Spinal & Posture Abnormalities",
                "Normal: Level shoulders and straight vertical spine when bending forward.",
                "Observe back symmetry, uneven shoulder height, or marked hunching/swayback.",
                listOf("Uneven shoulder/hip height", "Visible sideways spinal curve (scoliosis sign)", "Marked forward hunch or difficulty sitting upright"),
                "Suggest Doctor Visit (PHC / Pediatric Orthopedic / RBSK) for spinal posture assessment."
            )
        }
    }
}
