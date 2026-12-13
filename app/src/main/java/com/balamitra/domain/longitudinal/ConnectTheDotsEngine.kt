package com.balamitra.domain.longitudinal

import com.balamitra.core.model.ActivityOutcome
import com.balamitra.core.model.ConnectTheDotsResult
import com.balamitra.core.model.DevelopmentDomain
import com.balamitra.core.model.Language
import com.balamitra.data.local.ActivityAttemptEntity
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.DevelopmentObservationEntity

object ConnectTheDotsEngine {

    fun connectDots(
        child: ChildEntity,
        developmentHistory: List<DevelopmentObservationEntity>,
        activityAttempts: List<ActivityAttemptEntity>,
        language: Language = Language.ENGLISH
    ): ConnectTheDotsResult {
        val evidencePoints = mutableListOf<String>()

        val sequentialIssues = developmentHistory.filter {
            it.observationText.contains("instruction", ignoreCase = true) ||
                it.observationText.contains("two-step", ignoreCase = true) ||
                it.needsFollowUp
        }

        val tactileSuccess = activityAttempts.filter {
            it.outcome == ActivityOutcome.INDEPENDENT &&
                (it.materialsUsed.contains("cup", ignoreCase = true) ||
                    it.materialsUsed.contains("cap", ignoreCase = true) ||
                    it.materialsUsed.contains("pebble", ignoreCase = true))
        }

        val abstractStruggles = activityAttempts.filter {
            it.outcome != ActivityOutcome.INDEPENDENT
        }

        when (language) {
            Language.TELUGU -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("పరిశీలన: రెండు వరుస సూచనలు పాటించడంలో కొద్దిగా సహాయం అవసరమైంది.")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("గత కార్యాచరణ విజయం: కప్పులు, మూతల వంటి స్పర్శ వస్తువులతో స్వతంత్రంగా పూర్తి చేశారు.")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("గత కార్యాచరణ సవాలు: అమూర్త వర్గీకరణ ఆటలో మాటల సహాయం అవసరమైంది.")
                }
            }
            Language.HINDI -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("अवलोकन: दो-चरणीय निर्देश समझने में थोड़ी सहायता की आवश्यकता पड़ी।")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("पिछली सफलता (स्वयं किया): कप और ढक्कन जैसी वस्तुओं से पूरा ध्यान दिखाकर काम किया।")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("पिछली चुनौती: अमूर्त वर्गीकरण खेल में मौखिक सहायता जरूरी रही।")
                }
            }
            Language.KANNADA -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("ಗಮನಿಕೆ: ಎರಡು ಹಂತದ ಸೂಚನೆಗಳನ್ನು ಅನುಸರಿಸಲು ಸ್ವಲ್ಪ ಸಹಾಯ ಅಗತ್ಯವಾಯಿತು.")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("ಹಿಂದಿನ ಯಶಸ್ಸು: ಕಪ್ ಮತ್ತು ಮುಚ್ಚಳಗಳಂತಹ ವಸ್ತುಗಳೊಂದಿಗೆ ಸ್ವತಂತ್ರವಾಗಿ ಪೂರ್ಣಗೊಳಿಸಿದ್ದಾರೆ.")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("ಹಿಂದಿನ ಸವಾಲು: ವಿಂಗಡಣೆ ಚಟುವಟಿಕೆಯಲ್ಲಿ ಮೌಖಿಕ ಮಾರ್ಗದರ್ಶನ ಅಗತ್ಯವಿತ್ತು.")
                }
            }
            Language.MARATHI -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("निरीक्षण: दोन टप्प्यांच्या सूचना समजून घेताना थोडी मदत लागली.")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("मागील यश: कप व झाकणे वापरून उपक्रम स्वतः आनंदाने पूर्ण केला.")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("मागील आव्हान: वर्गीकरण खेळात तोंडी मदतीची आवश्यकता होती.")
                }
            }
            Language.TAMIL -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("கவனிப்பு: இரண்டு-படி கட்டளைகளைப் பின்பற்ற சிறிய உதவி தேவைப்பட்டது.")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("முந்தைய வெற்றி: கப் மற்றும் மூடிகள் போன்ற பொருட்களுடன் தானாகச் செய்தார்.")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("முந்தைய சவால்: வகைப்படுத்தும் விளையாட்டில் வாய்மொழி வழிகாட்டல் தேவைப்பட்டது.")
                }
            }
            Language.ODIA -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("ପର୍ଯ୍ୟବେକ୍ଷଣ: ଦୁଇଟି କ୍ରମିକ ନିର୍ଦ୍ଦେଶ ପାଳନ କରିବାରେ ସାମାନ୍ୟ ସାହାଯ୍ୟ ଆବଶ୍ୟକ ହୋଇଥିଲା।")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("ପୂର୍ବ ସଫଳତା: କପ୍ ଓ ଢାଙ୍କୁଣୀ ଭଳି ବସ୍ତୁ ସହ ନିଜେ କାର୍ଯ୍ୟ ସମ୍ପୂର୍ଣ୍ଣ କରିଛନ୍ତି।")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("ପୂର୍ବ ଚ୍ୟାଲେଞ୍ଜ: ସଜାଡ଼ିବା ଖେଳରେ ମୌଖିକ ସହାୟତା ଦରକାର ହୋଇଥିଲା।")
                }
            }
            Language.GUJARATI -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("નિરીક્ષણ: બે-પગલાની સૂચનાઓ સમજવામાં થોડી મદદની જરૂર પડી.")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("અગાઉની સફળતા: કપ અને ઢાંકણ જેવી વસ્તુઓથી જાતે પ્રવૃત્તિ પૂરી કરી.")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("અગાઉનો પડકાર: વર્ગીકરણ રમતમાં મૌખિક મદદ જરૂરી હતી.")
                }
            }
            Language.PUNJABI -> {
                if (sequentialIssues.isNotEmpty()) {
                    evidencePoints.add("ਨਿਰੀਖਣ: ਦੋ-ਪੜਾਵੀ ਹਦਾਇਤਾਂ ਨੂੰ ਸਮਝਣ ਵਿੱਚ ਥੋੜ੍ਹੀ ਮਦਦ ਦੀ ਲੋੜ ਪਈ।")
                }
                tactileSuccess.forEach {
                    evidencePoints.add("ਪਿਛਲੀ ਸਫਲਤਾ: ਕੱਪ ਅਤੇ ਢੱਕਣ ਵਰਗੀਆਂ ਚੀਜ਼ਾਂ ਨਾਲ ਗਤੀਵਿਧੀ ਖੁਦ ਪੂਰੀ ਕੀਤੀ।")
                }
                abstractStruggles.forEach {
                    evidencePoints.add("ਪਿਛਲੀ ਚੁਣੌਤੀ: ਛਾਂਟੀ ਵਾਲੀ ਖੇਡ ਵਿੱਚ ਜ਼ੁਬਾਨੀ ਸਹਾਇਤਾ ਦੀ ਲੋੜ ਸੀ।")
                }
            }
            Language.ENGLISH -> {
                sequentialIssues.forEach { obs ->
                    evidencePoints.add("Observation: \"${obs.observationText}\"")
                }
                tactileSuccess.forEach { attempt ->
                    evidencePoints.add("Previous Activity Success: Completed independently using physical objects (${attempt.materialsUsed})")
                }
                abstractStruggles.forEach { attempt ->
                    evidencePoints.add("Previous Activity Challenge: Needed verbal assistance with sorting task (${attempt.materialsUsed})")
                }
            }
        }

        val hasSeq = sequentialIssues.isNotEmpty()
        val hasTac = tactileSuccess.isNotEmpty()

        val patternSummary = when (language) {
            Language.TELUGU -> when {
                hasSeq && hasTac -> "${child.name} గత పరిశీలనలలో రెండు వరుస సూచనలకు సహాయం తీసుకున్నా, కప్పులు వంటి భౌతిక వస్తువులతో ఆటలో పూర్తి ఏకాగ్రతతో స్వయంగా చేశారు."
                hasSeq -> "${child.name} చురుకైన ఆసక్తి చూపుతున్నా, ఒకేసారి బహుళ సూచనలు విన్నప్పుడు కొద్దిగా ఆగుతున్నారు."
                else -> "${child.name} మోటార్ మరియు భాషా కార్యకలాపాలలో స్థిరమైన పురోగతిని ప్రదర్శిస్తున్నారు."
            }
            Language.HINDI -> when {
                hasSeq && hasTac -> "${child.name} को दो-चरणीय निर्देशों में थोड़ी मदद की ज़रूरत पड़ी, पर ठोस वस्तुओं (कप व ढक्कन) के साथ पूरा ध्यान और स्वतंत्र सफलता दिखाई।"
                hasSeq -> "${child.name} सक्रिय जिज्ञासा दिखाते हैं, लेकिन एक साथ कई मौखिक चरण सुनते समय थोड़ा रुकते हैं।"
                else -> "${child.name} शारीरिक व भाषाई गतिविधियों में संतुलित प्रगति दिखा रहे हैं।"
            }
            Language.KANNADA -> when {
                hasSeq && hasTac -> "${child.name} ಎರಡು ಹಂತದ ಸೂಚನೆಗಳಲ್ಲಿ ಸಹಾಯ ಪಡೆದರೂ, ಕಪ್-ಮುಚ್ಚಳದಂತಹ ಭೌತಿಕ ವಸ್ತುಗಳೊಂದಿಗೆ ಸ್ವತಂತ್ರವಾಗಿ ಉತ್ತಮ ಗಮನ ತೋರಿಸಿದ್ದಾರೆ."
                hasSeq -> "${child.name} ಸಕ್ರಿಯ ಆಸಕ್ತಿ ತೋರಿಸುತ್ತಿದ್ದಾರೆ, ಆದರೆ ಅನೇಕ ಮೌಖಿಕ ಹಂತಗಳನ್ನು ಒಟ್ಟಿಗೆ ಕೇಳುವಾಗ ಸ್ವಲ್ಪ ವಿರಾಮ ತೆಗೆದುಕೊಳ್ಳುತ್ತಾರೆ."
                else -> "${child.name} ಚಲನಾ ಮತ್ತು ಭಾಷಾ ಚಟುವಟಿಕೆಗಳಲ್ಲಿ ಸಮತೋಲಿತ ಪ್ರಗತಿ ತೋರಿಸುತ್ತಿದ್ದಾರೆ."
            }
            Language.MARATHI -> when {
                hasSeq && hasTac -> "${child.name} ला दोन-टप्प्याच्या सूचनांत थोडी मदत लागली, पण कप व झाकणांसारख्या प्रत्यक्ष वस्तूंसह उत्तम एकाग्रतेने स्वतः काम केले."
                hasSeq -> "${child.name} सक्रिय कुतूहल दाखवत आहे, परंतु एकाच वेळी अनेक तोंडी सूचना ऐकताना थोडा वेळ घेतो."
                else -> "${child.name} शारीरिक आणि भाषिक उपक्रमांत सातत्यपूर्ण प्रगती दाखवत आहे."
            }
            Language.TAMIL -> when {
                hasSeq && hasTac -> "${child.name} இரண்டு-படி கட்டளைகளில் உதவி தேவைப்பட்டாலும், கப் மற்றும் மூடிகள் போன்ற பொருட்களுடன் சிறந்த கவனத்துடன் தானாகச் செய்தார்."
                hasSeq -> "${child.name} ஆர்வத்துடன் உள்ளார், ஆனால் பல வாய்மொழி படிகளை ஒரே நேரத்தில் கேட்கும்போது சற்று தாமதிக்கிறார்."
                else -> "${child.name} இயக்க மற்றும் மொழி செயல்பாடுகளில் நிலையான முன்னேற்றம் காட்டுகிறார்."
            }
            Language.ODIA -> when {
                hasSeq && hasTac -> "${child.name} ଦୁଇ-ପର୍ଯ୍ୟାୟ ନିର୍ଦ୍ଦେଶରେ ସାହାଯ୍ୟ ଦରକାର କଲେ ମଧ୍ୟ କପ୍ ଓ ଢାଙ୍କୁଣୀ ଭଳି ବସ୍ତୁ ସହ ଏକାଗ୍ରତାର ସହ ନିଜେ ସଫଳ ହୋଇଛନ୍ତି।"
                hasSeq -> "${child.name} ଆଗ୍ରହ ଦେଖାଉଛନ୍ତି, କିନ୍ତୁ ଏକାସାଙ୍ଗରେ ଅନେକ ମୌଖିକ ନିର୍ଦ୍ଦେଶ ଶୁଣିଲେ ଟିକିଏ ଅଟକୁଛନ୍ତି।"
                else -> "${child.name} ଶାରୀରିକ ଓ ଭାଷା କାର୍ଯ୍ୟକଳାପରେ ସନ୍ତୁଳିତ ଅଗ୍ରଗତି ଦେଖାଉଛନ୍ତି।"
            }
            Language.GUJARATI -> when {
                hasSeq && hasTac -> "${child.name} ને બે-પગલાની સૂચનાઓમાં મદદની જરૂર પડી, પરંતુ કપ અને ઢાંકણ જેવી નક્કર વસ્તુઓ સાથે ઊંડા ધ્યાનથી જાતે સફળ રહ્યા."
                hasSeq -> "${child.name} સક્રિય જિજ્ઞાસા બતાવે છે, પણ એકસાથે વધુ મૌખિક સૂચનાઓ સાંભળતી વખતે થોડું અટકે છે."
                else -> "${child.name} શારીરિક અને ભાષાકીય પ્રવૃત્તિઓમાં સંતુલિત પ્રગતિ કરી રહ્યા છે."
            }
            Language.PUNJABI -> when {
                hasSeq && hasTac -> "${child.name} ਨੂੰ ਦੋ-ਪੜਾਵੀ ਹਦਾਇਤਾਂ ਵਿੱਚ ਮਦਦ ਦੀ ਲੋੜ ਪਈ, ਪਰ ਕੱਪ ਤੇ ਢੱਕਣ ਵਰਗੀਆਂ ਚੀਜ਼ਾਂ ਨਾਲ ਪੂਰੇ ਧਿਆਨ ਅਤੇ ਖੁਦਮੁਖਤਿਆਰੀ ਨਾਲ ਸਫਲਤਾ ਦਿਖਾਈ।"
                hasSeq -> "${child.name} ਸਰਗਰਮ ਉਤਸੁਕਤਾ ਦਿਖਾਉਂਦੇ ਹਨ, ਪਰ ਇੱਕੋ ਸਮੇਂ ਕਈ ਜ਼ੁਬਾਨੀ ਹਦਾਇਤਾਂ ਸੁਣਦਿਆਂ ਥੋੜ੍ਹਾ ਰੁਕਦੇ ਹਨ।"
                else -> "${child.name} ਸਰੀਰਕ ਅਤੇ ਭਾਸ਼ਾਈ ਗਤੀਵਿਧੀਆਂ ਵਿੱਚ ਸੰਤੁਲਿਤ ਤਰੱਕੀ ਕਰ ਰਹੇ ਹਨ।"
            }
            Language.ENGLISH -> when {
                hasSeq && hasTac -> "${child.name} has needed support with two-step instructions across recent observations, but responded with significantly higher focus and independent success to activities involving concrete physical objects."
                hasSeq -> "${child.name} consistently demonstrates active curiosity, but pauses when processing multiple verbal steps simultaneously."
                else -> "${child.name} is demonstrating steady, balanced exploration across motor and language activities."
            }
        }

        val recommendation = when (language) {
            Language.TELUGU -> if (hasSeq) "కప్పులు మరియు మూతల వంటి వస్తువులతో 5 నిమిషాల 2-దశల ఆట నిర్వహించండి. భౌతిక వస్తువులు జ్ఞాపకశక్తిని పెంచుతాయి." else "సహచరులతో కలిసి పరస్పర ఆటలు ఆడేలా ప్రోత్సహించండి."
            Language.HINDI -> if (hasSeq) "परिचित वस्तुओं (कप और ढक्कन) के साथ 5 मिनट का 2-चरणीय खेल कराएं। वस्तुओं को छूने से याददाश्त मजबूत होती है।" else "कक्षा में साथियों के साथ साझा खेल को प्रोत्साहित करें।"
            Language.KANNADA -> if (hasSeq) "ಕಪ್ ಮತ್ತು ಮುಚ್ಚಳಗಳಂತಹ ವಸ್ತುಗಳೊಂದಿಗೆ 5 ನಿಮಿಷಗಳ 2-ಹಂತದ ಆಟ ಆಡಿಸಿ. ವಸ್ತುಗಳನ್ನು ಮುಟ್ಟುವುದರಿಂದ ನೆನಪಿನ ಶಕ್ತಿ ಹೆಚ್ಚುತ್ತದೆ." else "ಸಹಪಾಠಿಗಳೊಂದಿಗೆ ಸಂವಾದಾತ್ಮಕ ಆಟಗಳನ್ನು ಪ್ರೋತ್ಸಾಹಿಸಿ."
            Language.MARATHI -> if (hasSeq) "कप आणि झाकणे वापरून 5 मिनिटांचा दोन-टप्प्यांचा खेळ घ्या. प्रत्यक्ष वस्तू हाताळल्याने स्मरणशक्ती वाढते." else "मित्रांसोबत गटात खेळण्यास प्रोत्साहन द्या."
            Language.TAMIL -> if (hasSeq) "கப் மற்றும் மூடிகள் கொண்டு 5 நிமிட இரண்டு-படி விளையாட்டை நடத்தவும். பொருட்களைத் தொடுவதால் நினைவாற்றல் வலுப்பெறும்." else "சக குழந்தைகளுடன் இணைந்து விளையாட ஊக்குவிக்கவும்."
            Language.ODIA -> if (hasSeq) "କପ୍ ଓ ଢାଙ୍କୁଣୀ ସହ ୫ ମିନିଟ୍ ର ୨-ପର୍ଯ୍ୟାୟ ଖେଳ କରାନ୍ତୁ। ବସ୍ତୁ ଛୁଇଁଲେ ସ୍ମରଣଶକ୍ତି ବଢ଼େ।" else "ସାଥୀମାନଙ୍କ ସହ ମିଳିତ ଖେଳକୁ ଉତ୍ସାହିତ କରନ୍ତୁ।"
            Language.GUJARATI -> if (hasSeq) "કપ અને ઢાંકણ સાથે 5 મિનિટની 2-પગલાની રમત રમાડો. નક્કર વસ્તુઓ સ્પર્શવાથી યાદશક્તિ મજબૂત બને છે." else "સાથીઓ સાથે મળીને રમતો રમવા પ્રોત્સાહિત કરો."
            Language.PUNJABI -> if (hasSeq) "ਕੱਪ ਅਤੇ ਢੱਕਣਾਂ ਨਾਲ 5 ਮਿੰਟ ਦੀ 2-ਪੜਾਵੀ ਖੇਡ ਕਰਵਾਓ। ਚੀਜ਼ਾਂ ਨੂੰ ਛੂਹਣ ਨਾਲ ਯਾਦਦਾਸ਼ਤ ਮਜ਼ਬੂਤ ਹੁੰਦੀ ਹੈ।" else "ਸਾਥੀਆਂ ਨਾਲ ਮਿਲ ਕੇ ਖੇਡਣ ਲਈ ਉਤਸ਼ਾਹਿਤ ਕਰੋ।"
            Language.ENGLISH -> if (hasSeq) "Consider a short 5-minute activity pairing two sequential instructions with familiar tactile items (e.g. cups and bottle caps). Physical touch anchors verbal memory." else "Encourage peer-based interactive play with shared classroom objects."
        }

        val title = when (language) {
            Language.TELUGU -> "${child.name} అభివృద్ధి నమూనా"
            Language.HINDI -> "${child.name} के लिए पहचाना गया पैटर्न"
            Language.KANNADA -> "${child.name} ಅವರ ಪ್ರಗತಿ ಮಾದರಿ"
            Language.MARATHI -> "${child.name} साठी ओळखलेला नमुना"
            Language.TAMIL -> "${child.name} வளர்ச்சி முறை"
            Language.ODIA -> "${child.name} ଙ୍କ ଚିହ୍ନଟ ଧାରା"
            Language.GUJARATI -> "${child.name} માટે ઓળખાયેલી પેટર્ન"
            Language.PUNJABI -> "${child.name} ਲਈ ਪਛਾਣਿਆ ਪੈਟਰਨ"
            Language.ENGLISH -> "Pattern Identified for ${child.name}"
        }

        val defaultEvidence = when (language) {
            Language.TELUGU -> listOf("ఇటీవలి రోజుల్లో ప్రాథమిక అభివృద్ధి పరిశీలనలు నమోదు చేయబడ్డాయి.")
            Language.HINDI -> listOf("हाल के दिनों में बुनियादी विकासात्मक अवलोकन दर्ज किए गए हैं।")
            Language.KANNADA -> listOf("ಇತ್ತೀಚಿನ ದಿನಗಳಲ್ಲಿ ಮೂಲಭೂತ ಬೆಳವಣಿಗೆ ವೀಕ್ಷಣೆಗಳನ್ನು ದಾಖಲಿಸಲಾಗಿದೆ.")
            Language.MARATHI -> listOf("अलीकडच्या दिवसांत मूलभूत विकासात्मक नोंदी घेतल्या आहेत.")
            Language.TAMIL -> listOf("சமீப நாட்களில் அடிப்படை வளர்ச்சி அவதானிப்புகள் பதிவு செய்யப்பட்டுள்ளன.")
            Language.ODIA -> listOf("ସାମ୍ପ୍ରତିକ ଦିନରେ ମୌଳିକ ବିକାଶ ପର୍ଯ୍ୟବେକ୍ଷଣ ପଞ୍ଜୀକୃତ ହୋଇଛି।")
            Language.GUJARATI -> listOf("તાજેતરના દિવસોમાં મૂળભૂત વિકાસલક્ષી નિરીક્ષણો નોંધાયા છે.")
            Language.PUNJABI -> listOf("ਪਿਛਲੇ ਦਿਨਾਂ ਵਿੱਚ ਮੁੱਢਲੇ ਵਿਕਾਸ ਨਿਰੀਖਣ ਦਰਜ ਕੀਤੇ ਗਏ ਹਨ।")
            Language.ENGLISH -> listOf("Baseline developmental observations logged across recent days.")
        }

        return ConnectTheDotsResult(
            title = title,
            patternIdentified = patternSummary,
            historicalEvidence = evidencePoints.ifEmpty { defaultEvidence },
            recommendation = recommendation,
            domain = DevelopmentDomain.LANGUAGE_COGNITIVE
        )
    }
}
