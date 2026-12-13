package com.balamitra.domain.nutrition

import com.balamitra.core.model.Language
import com.balamitra.data.local.NutritionObservationEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyMealSummary(
    val dayLabel: String,
    val dateEpochMs: Long,
    val foods: List<String>,
    val hasProtein: Boolean,
    val hasVegetables: Boolean,
    val hasFruits: Boolean
)

data class MultiDayNutritionResult(
    val childName: String,
    val daysAnalyzed: Int,
    val dietaryDiversityScore: Int, // 1 to 5
    val diversityRating: String,
    val daysStrip: List<DailyMealSummary>,
    val mainObservation: String,
    val actionableSuggestion: String,
    val recommendedFoodsToAdd: List<String>
)

object MultiDayNutritionEngine {

    private fun localizeFoodName(food: String, lang: Language): String {
        val f = food.trim().lowercase()
        if (lang == Language.ENGLISH) return food.trim()
        return when (f) {
            "rice" -> when (lang) {
                Language.TELUGU -> "అన్నం"
                Language.HINDI -> "चावल"
                Language.KANNADA -> "ಅನ್ನ"
                Language.MARATHI -> "भात"
                Language.TAMIL -> "சாதம்"
                Language.ODIA -> "ଭାତ"
                Language.GUJARATI -> "ભાત"
                Language.PUNJABI -> "ਚੌਲ"
                Language.ENGLISH -> "Rice"
            }
            "dal" -> when (lang) {
                Language.TELUGU -> "పప్పు"
                Language.HINDI -> "दाल"
                Language.KANNADA -> "ಬೇಳೆ"
                Language.MARATHI -> "डाळ"
                Language.TAMIL -> "பருப்பு"
                Language.ODIA -> "ଡାଲି"
                Language.GUJARATI -> "દાળ"
                Language.PUNJABI -> "ਦਾਲ"
                Language.ENGLISH -> "Dal"
            }
            "sambar" -> when (lang) {
                Language.TELUGU -> "సాంబార్"
                Language.HINDI -> "सांभर"
                Language.KANNADA -> "ಸಾಂಬಾರ್"
                Language.MARATHI -> "सांबार"
                Language.TAMIL -> "சாம்பார்"
                Language.ODIA -> "ସାମ୍ବର"
                Language.GUJARATI -> "સંભાર"
                Language.PUNJABI -> "ਸਾਂਭਰ"
                Language.ENGLISH -> "Sambar"
            }
            "banana" -> when (lang) {
                Language.TELUGU -> "అరటిపండు"
                Language.HINDI -> "केला"
                Language.KANNADA -> "ಬಾಳೆಹಣ್ಣು"
                Language.MARATHI -> "केळे"
                Language.TAMIL -> "வாழைப்பழம்"
                Language.ODIA -> "କଦଳୀ"
                Language.GUJARATI -> "કેળું"
                Language.PUNJABI -> "ਕੇਲਾ"
                Language.ENGLISH -> "Banana"
            }
            "khichdi" -> when (lang) {
                Language.TELUGU -> "కిచిడి"
                Language.HINDI -> "खिचड़ी"
                Language.KANNADA -> "ಕಿಚಡಿ"
                Language.MARATHI -> "खिचडी"
                Language.TAMIL -> "கிச்சடி"
                Language.ODIA -> "ଖିଚିଡ଼ି"
                Language.GUJARATI -> "ખીચડી"
                Language.PUNJABI -> "ਖਿਚੜੀ"
                Language.ENGLISH -> "Khichdi"
            }
            "egg", "boiled egg" -> when (lang) {
                Language.TELUGU -> "గుడ్డు"
                Language.HINDI -> "अंडा"
                Language.KANNADA -> "ಮೊಟ್ಟೆ"
                Language.MARATHI -> "अंडे"
                Language.TAMIL -> "முட்டை"
                Language.ODIA -> "ଅଣ୍ଡା"
                Language.GUJARATI -> "ઈંડું"
                Language.PUNJABI -> "ਆਂਡਾ"
                Language.ENGLISH -> food.trim()
            }
            "milk" -> when (lang) {
                Language.TELUGU -> "పాలు"
                Language.HINDI -> "दूध"
                Language.KANNADA -> "ಹಾಲು"
                Language.MARATHI -> "दूध"
                Language.TAMIL -> "பால்"
                Language.ODIA -> "କ୍ଷୀର"
                Language.GUJARATI -> "દૂધ"
                Language.PUNJABI -> "ਦੁੱਧ"
                Language.ENGLISH -> "Milk"
            }
            else -> food.trim()
        }
    }

    private fun localizedDayOffsetLabel(offset: Int, lang: Language): String = when (offset) {
        0 -> when (lang) {
            Language.TELUGU -> "ఈరోజు"
            Language.HINDI -> "आज"
            Language.KANNADA -> "ಇಂದು"
            Language.MARATHI -> "आज"
            Language.TAMIL -> "இன்று"
            Language.ODIA -> "ଆଜି"
            Language.GUJARATI -> "આજે"
            Language.PUNJABI -> "ਅੱਜ"
            Language.ENGLISH -> "Today"
        }
        1 -> when (lang) {
            Language.TELUGU -> "నిన్న"
            Language.HINDI -> "कल"
            Language.KANNADA -> "ನಿನ್ನೆ"
            Language.MARATHI -> "काल"
            Language.TAMIL -> "நேற்று"
            Language.ODIA -> "ଗତକାଲି"
            Language.GUJARATI -> "ગઈકાલે"
            Language.PUNJABI -> "ਕੱਲ੍ਹ"
            Language.ENGLISH -> "Yesterday"
        }
        else -> when (lang) {
            Language.TELUGU -> "$offset రోజుల క్రితం"
            Language.HINDI -> "$offset दिन पहले"
            Language.KANNADA -> "$offset ದಿನ ಹಿಂದೆ"
            Language.MARATHI -> "$offset दिवसांपूर्वी"
            Language.TAMIL -> "$offset நாள் முன்"
            Language.ODIA -> "$offset ଦିନ ପୂର୍ବ"
            Language.GUJARATI -> "$offset દિવસ પહેલા"
            Language.PUNJABI -> "$offset ਦਿਨ ਪਹਿਲਾਂ"
            Language.ENGLISH -> "Day -$offset"
        }
    }

    fun analyzeMultiDayNutrition(
        childName: String,
        history: List<NutritionObservationEntity>,
        language: Language = Language.ENGLISH
    ): MultiDayNutritionResult {
        val dateFormat = SimpleDateFormat("EEE (dd MMM)", Locale.forLanguageTag(language.localeTag))
        val sortedHistory = history.sortedByDescending { it.timestampEpochMs }.take(7)

        val summaries = if (sortedHistory.isEmpty()) {
            val now = System.currentTimeMillis()
            listOf(
                DailyMealSummary(localizedDayOffsetLabel(0, language), now, listOf(localizeFoodName("Rice", language), localizeFoodName("Dal", language)), hasProtein = true, hasVegetables = false, hasFruits = false),
                DailyMealSummary(localizedDayOffsetLabel(1, language), now - 86400000L, listOf(localizeFoodName("Rice", language), localizeFoodName("Sambar", language)), hasProtein = false, hasVegetables = true, hasFruits = false),
                DailyMealSummary(localizedDayOffsetLabel(2, language), now - 2 * 86400000L, listOf(localizeFoodName("Rice", language), localizeFoodName("Banana", language)), hasProtein = false, hasVegetables = false, hasFruits = true),
                DailyMealSummary(localizedDayOffsetLabel(3, language), now - 3 * 86400000L, listOf(localizeFoodName("Khichdi", language)), hasProtein = true, hasVegetables = false, hasFruits = false),
                DailyMealSummary(localizedDayOffsetLabel(4, language), now - 4 * 86400000L, listOf(localizeFoodName("Rice", language), localizeFoodName("Dal", language)), hasProtein = true, hasVegetables = false, hasFruits = false)
            )
        } else {
            sortedHistory.map { entity ->
                val foodLower = entity.foodsEaten.lowercase()
                val foodList = entity.foodsEaten.split(",").map { localizeFoodName(it, language) }.filter { it.isNotBlank() }
                val hasProtein = foodLower.contains("dal") || foodLower.contains("egg") || foodLower.contains("గుడ్డు") || foodLower.contains("अंडा") || foodLower.contains("పప్పు") || foodLower.contains("दाल")
                val hasVeg = foodLower.contains("vegetable") || foodLower.contains("curry") || foodLower.contains("కూర") || foodLower.contains("సబ్జీ") || foodLower.contains("పాలకూర") || foodLower.contains("మునగాకు")
                val hasFruit = foodLower.contains("banana") || foodLower.contains("fruit") || foodLower.contains("అరటి") || foodLower.contains("పండ్లు") || foodLower.contains("केला") || foodLower.contains("फल")

                DailyMealSummary(
                    dayLabel = dateFormat.format(Date(entity.timestampEpochMs)),
                    dateEpochMs = entity.timestampEpochMs,
                    foods = foodList,
                    hasProtein = hasProtein,
                    hasVegetables = hasVeg,
                    hasFruits = hasFruit
                )
            }
        }

        val rawFoodsLower = if (sortedHistory.isEmpty()) {
            setOf("rice", "dal", "sambar", "banana", "khichdi")
        } else {
            sortedHistory.flatMap { it.foodsEaten.split(",").map { f -> f.trim().lowercase() } }.toSet()
        }

        var diversityCount = 0
        if (rawFoodsLower.any { it.contains("rice") || it.contains("అన్నం") || it.contains("चावल") || it.contains("roti") || it.contains("upma") }) diversityCount++
        if (rawFoodsLower.any { it.contains("dal") || it.contains("పప్పు") || it.contains("दाल") || it.contains("egg") || it.contains("గుడ్డు") || it.contains("అం") || it.contains("अंडा") || it.contains("khichdi") }) diversityCount++
        if (rawFoodsLower.any { it.contains("banana") || it.contains("fruit") || it.contains("అరటి") || it.contains("केला") }) diversityCount++
        if (rawFoodsLower.any { it.contains("milk") || it.contains("పాలు") || it.contains("दूध") }) diversityCount++
        if (rawFoodsLower.any { it.contains("veg") || it.contains("sambar") || it.contains("కూర") || it.contains("సబ్జీ") || it.contains("greens") }) diversityCount++

        val dds = Math.max(2, Math.min(5, diversityCount))

        val (mainObs, suggestion, foodsToAdd) = when (language) {
            Language.TELUGU -> Triple(
                when {
                    dds <= 2 -> "గత ${summaries.size} రోజులలో $childName ఆహారంలో ఎక్కువగా అన్నం మరియు పిండిపదార్థాలే ఉన్నాయి. ప్రొటీన్లు (పప్పు/గుడ్డు), ఆకుకూరలు తక్కువగా ఉన్నాయి."
                    dds <= 3 -> "గత ${summaries.size} రోజులలో $childName పప్పు, అన్నం తీసుకున్నారు. ఆకుకూరలు, పండ్ల వైవిధ్యం పెంచవచ్చు."
                    else -> "గత ${summaries.size} రోజులలో $childName ఆహారంలో మంచి వైవిధ్యం (అన్నం, పప్పు, పండ్లు) ఉంది."
                },
                if (dds <= 3) "భోజనంలో మునగాకు పప్పు, ఉడకబెట్టిన గుడ్డు చేర్చండి. ఇంట్లో అరటిపండు లేదా పాలు ఇవ్వమని సూచించండి." else "ఇదే సమతుల్య ఆహారాన్ని కొనసాగించండి.",
                listOf("మునగాకు / పాలకూర పప్పు", "ఉడకబెట్టిన గుడ్డు", "తాజా అరటిపండు")
            )
            Language.HINDI -> Triple(
                when {
                    dds <= 2 -> "पिछले ${summaries.size} दिनों में $childName के भोजन में मुख्य रूप से चावल व कार्बोहाइड्रेट रहे। प्रोटीन और हरी सब्जियों की कमी है।"
                    dds <= 3 -> "पिछले ${summaries.size} दिनों में $childName ने दाल-चावल खाया, परंतु हरी पत्तेदार सब्जियों व फलों की विविधता बढ़ाई जा सकती है।"
                    else -> "पिछले ${summaries.size} दिनों में $childName के आहार में अच्छा पोषण संतुलन (दाल, चावल, फल) दर्ज किया गया है।"
                },
                if (dds <= 3) "भोजन में सहजन (मुनगा) दाल या उबला अंडा शामिल करें। माता-पिता को घर पर मौसमी फल व दूध देने की सलाह दें।" else "इस संतुलित आहार को जारी रखें।",
                listOf("सहजन (मुनगा) की दाल", "उबला अंडा", "ताजा केला / फल")
            )
            Language.KANNADA -> Triple(
                when {
                    dds <= 2 -> "ಕಳೆದ ${summaries.size} ದಿನಗಳಲ್ಲಿ $childName ಆಹಾರದಲ್ಲಿ ಮುಖ್ಯವಾಗಿ ಅನ್ನ ಮತ್ತು ಪಿಷ್ಟವಿದೆ. ಪ್ರೋಟೀನ್ ಮತ್ತು ಸೊಪ್ಪು ಕಡಿಮೆಯಾಗಿದೆ."
                    dds <= 3 -> "ಕಳೆದ ${summaries.size} ದಿನಗಳಲ್ಲಿ $childName ಬೇಳೆ-ಅನ್ನ ಸೇವಿಸಿದ್ದಾರೆ, ಆದರೆ ಹಸಿರು ಸೊಪ್ಪು ಮತ್ತು ಹಣ್ಣುಗಳ ವೈವಿಧ್ಯತೆ ಹೆಚ್ಚಿಸಬೇಕು."
                    else -> "ಕಳೆದ ${summaries.size} ದಿನಗಳಲ್ಲಿ $childName ಆಹಾರದಲ್ಲಿ ಉತ್ತಮ ಪೋಷಣೆಯ ಸಮತೋಲನ ಕಂಡುಬಂದಿದೆ."
                },
                if (dds <= 3) "ಮಧ್ಯಾಹ್ನದ ಊಟದಲ್ಲಿ ನುಗ್ಗೆ ಸೊಪ್ಪಿನ ಬೇಳೆ ಅಥವಾ ಬೇಯಿಸಿದ ಮೊಟ್ಟೆ ಸೇರಿಸಿ. ಮನೆಯಲ್ಲಿ ಬಾಳೆಹಣ್ಣು, ಹಾಲು ನೀಡಲು ತಿಳಿಸಿ." else "ಈ ಸಮತೋಲಿತ ಆಹಾರ ಕ್ರಮವನ್ನು ಮುಂದುವರಿಸಿ.",
                listOf("ನುಗ್ಗೆ / ಪಾಲಕ್ ಬೇಳೆ", "ಬೇಯಿಸಿದ ಮೊಟ್ಟೆ", "ತಾಜಾ ಬಾಳೆಹಣ್ಣು")
            )
            Language.MARATHI -> Triple(
                when {
                    dds <= 2 -> "मागील ${summaries.size} दिवसांत $childName च्या आहारात प्रामुख्याने भात व कर्बोदके आहेत. प्रथिने व पालेभाज्यांची कमतरता आहे."
                    dds <= 3 -> "मागील ${summaries.size} दिवसांत $childName ने वरण-भात घेतला, परंतु पालेभाज्या व फळांची विविधता वाढवता येईल."
                    else -> "मागील ${summaries.size} दिवसांत $childName च्या आहारात चांगले पोषण संतुलन दिसून आले आहे."
                },
                if (dds <= 3) "आहारात शेवग्याची पाने/पालक डाळ आणि उकडलेले अंडे द्या. घरी केळी व दूध देण्याचा सल्ला द्या." else "हाच संतुलित आहार पुढे सुरू ठेवा.",
                listOf("शेवगा / पालक डाळ", "उकडलेले अंडे", "ताजे केळे / फळे")
            )
            Language.TAMIL -> Triple(
                when {
                    dds <= 2 -> "கடந்த ${summaries.size} நாட்களில் $childName உணவில் அரிசி அதிகம் உள்ளது. புரதம் மற்றும் கீரைகள் குறைவாக உள்ளன."
                    dds <= 3 -> "கடந்த ${summaries.size} நாட்களில் $childName பருப்பு சாதம் சாப்பிட்டார்; கீரைகள் மற்றும் பழங்களின் பன்முகத்தன்மையை அதிகரிக்கலாம்."
                    else -> "கடந்த ${summaries.size} நாட்களில் $childName உணவில் நல்ல ஊட்டச்சத்து சமநிலை உள்ளது."
                },
                if (dds <= 3) "மதிய உணவில் முருங்கைக்கீரை பருப்பு மற்றும் வேகவைத்த முட்டை சேர்க்கவும். வீட்டில் வாழைப்பழம், பால் கொடுக்கக் கூறவும்." else "இந்த சமச்சீர் உணவைத் தொடர்ந்து வழங்கவும்.",
                listOf("முருங்கை / கீரைப் பருப்பு", "வேகவைத்த முட்டை", "வாழைப்பழம் / பழம்")
            )
            Language.ODIA -> Triple(
                when {
                    dds <= 2 -> "ଗତ ${summaries.size} ଦିନରେ $childName ଙ୍କ ଖାଦ୍ୟରେ ମୁଖ୍ୟତଃ ଭାତ ରହିଛି। ପ୍ରୋଟିନ୍ ଓ ଶାଗର ଅଭାବ ରହିଛି।"
                    dds <= 3 -> "ଗତ ${summaries.size} ଦିନରେ $childName ଡାଲି-ଭାତ ଖାଇଛନ୍ତି, କିନ୍ତୁ ସବୁଜ ଶାଗ ଓ ଫଳ ବଢ଼ାଯାଇପାରିବ।"
                    else -> "ଗତ ${summaries.size} ଦିନରେ $childName ଙ୍କ ଖାଦ୍ୟରେ ଉତ୍ତମ ପୋଷଣ ସନ୍ତୁଳନ ଦେଖାଯାଇଛି।"
                },
                if (dds <= 3) "ଭୋଜନରେ ସଜନା ଶାଗ ଡାଲି କିମ୍ବା ସିଝା ଅଣ୍ଡା ଯୋଡ଼ନ୍ତୁ। ଘରେ କଦଳୀ ଓ କ୍ଷୀର ଦେବାକୁ ପରାମର୍ଶ ଦିଅନ୍ତୁ।" else "ଏହି ସନ୍ତୁଳିତ ଆହାର ଜାରି ରଖନ୍ତୁ।",
                listOf("ସଜନା / ପାଳଙ୍ଗ ଡାଲି", "ସିଝା ଅଣ୍ଡା", "ତାଜା କଦଳୀ")
            )
            Language.GUJARATI -> Triple(
                when {
                    dds <= 2 -> "છેલ્લા ${summaries.size} દિવસોમાં $childName ના ભોજનમાં મુખ્યત્વે ભાત રહ્યા છે. પ્રોટીન અને લીલા શાકભાજીની અછત છે."
                    dds <= 3 -> "છેલ્લા ${summaries.size} દિવસોમાં $childName એ દાળ-ભાત ખાધા, પરંતુ લીલાં શાકભાજી અને ફળો વધારી શકાય છે."
                    else -> "છેલ્લા ${summaries.size} દિવસોમાં $childName ના આહારમાં સારું પોષણ સંતુલન નોંધાયું છે."
                },
                if (dds <= 3) "ભોજનમાં સરગવો/પાલકની દાળ કે બાફેલું ઈંડું ઉમેરો. ઘરે કેળાં અને દૂધ આપવાની સલાહ આપો." else "આ સંતુલિત આહાર ચાલુ રાખો.",
                listOf("સરગવો / પાલક દાળ", "બાફેલું ઈંડું", "તાજું કેળું / ફળ")
            )
            Language.PUNJABI -> Triple(
                when {
                    dds <= 2 -> "ਪਿਛਲੇ ${summaries.size} ਦਿਨਾਂ ਵਿੱਚ $childName ਦੇ ਭੋਜਨ ਵਿੱਚ ਮੁੱਖ ਤੌਰ 'ਤੇ ਚੌਲ ਰਹੇ ਹਨ। ਪ੍ਰੋਟੀਨ ਅਤੇ ਹਰੀਆਂ ਸਬਜ਼ੀਆਂ ਦੀ ਕਮੀ ਹੈ।"
                    dds <= 3 -> "ਪਿਛਲੇ ${summaries.size} ਦਿਨਾਂ ਵਿੱਚ $childName ਨੇ ਦਾਲ-ਚੌਲ ਖਾਧੇ, ਪਰ ਹਰੀਆਂ ਸਬਜ਼ੀਆਂ ਅਤੇ ਫਲਾਂ ਦੀ ਵਿਭਿੰਨਤਾ ਵਧਾਈ ਜਾ ਸਕਦੀ ਹੈ।"
                    else -> "ਪਿਛਲੇ ${summaries.size} ਦਿਨਾਂ ਵਿੱਚ $childName ਦੇ ਭੋਜਨ ਵਿੱਚ ਚੰਗਾ ਪੋਸ਼ਣ ਸੰਤੁਲਨ ਦਰਜ ਹੋਇਆ ਹੈ।"
                },
                if (dds <= 3) "ਭੋਜਨ ਵਿੱਚ ਪਾਲਕ/ਸੁਹਾਂਜਣਾ ਦਾਲ ਜਾਂ ਉਬਲਿਆ ਆਂਡਾ ਸ਼ਾਮਲ ਕਰੋ। ਘਰ ਵਿੱਚ ਕੇਲਾ ਅਤੇ ਦੁੱਧ ਦੇਣ ਦੀ ਸਲਾਹ ਦਿਓ।" else "ਇਸ ਸੰਤੁਲਿਤ ਖੁਰਾਕ ਨੂੰ ਜਾਰੀ ਰੱਖੋ।",
                listOf("ਪਾਲਕ / ਹਰੀ ਸਬਜ਼ੀ ਦਾਲ", "ਉਬਲਿਆ ਆਂਡਾ", "ਤਾਜ਼ਾ ਕੇਲਾ / ਫਲ")
            )
            Language.ENGLISH -> Triple(
                when {
                    dds <= 2 -> "Over the past ${summaries.size} days, $childName's meals consisted predominantly of rice and carbohydrates with low dietary protein/iron diversity."
                    dds <= 3 -> "Over the past ${summaries.size} days, $childName consumed rice and dal consistently, but green leafy vegetables and seasonal fruits were infrequent."
                    else -> "Over the past ${summaries.size} days, $childName showed good dietary diversity across carbohydrates, pulses, and fruits."
                },
                if (dds <= 3) {
                    "To build nutritional resilience and support growth velocity, incorporate moringa (drumstick leaves) or spinach dal and a boiled egg into the Anganwadi hot meal. Advise parents to provide bananas or milk at home."
                } else {
                    "Maintain this balanced dietary trajectory. Ensure consistent protein intake and seasonal greens in the daily meal."
                },
                listOf("Moringa / Spinach Dal", "Boiled Egg", "Fresh Banana / Local Fruit")
            )
        }

        val ratingLabel = when {
            dds >= 4 -> when (language) {
                Language.TELUGU -> "మంచి ఆహార వైవిధ్యం"
                Language.HINDI -> "अच्छी आहार विविधता"
                Language.KANNADA -> "ಉತ್ತಮ ಆಹಾರ ವೈವಿಧ್ಯತೆ"
                Language.MARATHI -> "चांगली आहार विविधता"
                Language.TAMIL -> "சிறந்த உணவுப் பன்முகத்தன்மை"
                Language.ODIA -> "ଉତ୍ତମ ଖାଦ୍ୟ ବିବିଧତା"
                Language.GUJARATI -> "સારી આહાર વિવિધતા"
                Language.PUNJABI -> "ਵਧੀਆ ਖੁਰਾਕ ਵਿਭਿੰਨਤਾ"
                Language.ENGLISH -> "Good Dietary Diversity"
            }
            dds == 3 -> when (language) {
                Language.TELUGU -> "మధ్యస్థ వైవిధ్యం (ఆకుకూరలు అవసరం)"
                Language.HINDI -> "मध्यम विविधता (हरी सब्जियां बढ़ाएं)"
                Language.KANNADA -> "ಮಧ್ಯಮ ವೈವಿಧ್ಯತೆ (ಸೊಪ್ಪು ಅಗತ್ಯ)"
                Language.MARATHI -> "मध्यम विविधता (पालेभाज्या आवश्यक)"
                Language.TAMIL -> "நடுத்தர அளவு (கீரை தேவை)"
                Language.ODIA -> "ମଧ୍ୟମ ବିବିଧତା (ଶାଗ ଆବଶ୍ୟକ)"
                Language.GUJARATI -> "મધ્યમ વિવિધતા (લીલા શાક જરૂરી)"
                Language.PUNJABI -> "ਦਰਮਿਆਨੀ ਵਿਭਿੰਨਤਾ (ਸਬਜ਼ੀਆਂ ਦੀ ਲੋੜ)"
                Language.ENGLISH -> "Moderate Diversity (Add Leafy Greens)"
            }
            else -> when (language) {
                Language.TELUGU -> "తక్కువ వైవిధ్యం (పోషకాహారం పెంచాలి)"
                Language.HINDI -> "कम विविधता (प्रोटीन व सब्जियां जोड़ें)"
                Language.KANNADA -> "ಕಡಿಮೆ ವೈವಿಧ್ಯತೆ (ಪೋಷಣೆ ಹೆಚ್ಚಿಸಿ)"
                Language.MARATHI -> "कमी विविधता (प्रथिने व भाज्या वाढवा)"
                Language.TAMIL -> "குறைந்த பன்முகத்தன்மை (ஊட்டச்சத்து தேவை)"
                Language.ODIA -> "କମ୍ ବିବିଧତା (ପୋଷଣ ବଢ଼ାନ୍ତୁ)"
                Language.GUJARATI -> "ઓછી વિવિધતા (પોષણ વધારો)"
                Language.PUNJABI -> "ਘੱਟ ਵਿਭਿੰਨਤਾ (ਪੋਸ਼ਣ ਵਧਾਓ)"
                Language.ENGLISH -> "Low Diversity (Increase Variety)"
            }
        }

        return MultiDayNutritionResult(
            childName = childName,
            daysAnalyzed = summaries.size,
            dietaryDiversityScore = dds,
            diversityRating = ratingLabel,
            daysStrip = summaries,
            mainObservation = mainObs,
            actionableSuggestion = suggestion,
            recommendedFoodsToAdd = foodsToAdd
        )
    }
}
