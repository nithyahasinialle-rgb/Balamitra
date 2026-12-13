package com.balamitra.ai

import com.balamitra.core.model.Language
import java.util.Locale

object ParentExplanationGenerator {

    fun generateExplanation(
        childName: String,
        targetLanguage: Language,
        hasInstructionNeed: Boolean,
        latestWeightKg: Double? = null,
        latestMealSummary: String = "",
        needsSpeechSupport: Boolean = false
    ): Pair<String, String> {
        val wStr = latestWeightKg?.let { String.format(Locale.US, "%.1f kg", it) } ?: ""
        return when (targetLanguage) {
            Language.TELUGU -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" తాజా బరువు: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" భోజనం: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " మాటల ఉచ్చారణకు చిత్రపటాల ఆటలతో సహాయం చేస్తున్నాము." else ""
                val message = if (hasInstructionNeed) {
                    "ఈరోజు $childName అంగన్‌వాడీలో కప్పులు మరియు రంగులతో చాలా ఉత్సాహంగా ఆడారు. వరుసగా రెండు సూచనలు పాటించడం సాధన చేశారు.$stats$speechNote ఇంకా కొంచెం అభ్యాసం అవసరం."
                } else {
                    "ఈరోజు $childName అంగన్‌వాడీలో స్నేహితులతో చాలా చురుగ్గా పాల్గొన్నారు. రంగులు మరియు వస్తువులను చక్కగా గుర్తించారు.$stats$speechNote"
                }
                val homeTip = "ఇంట్లో సరళమైన ఆట: '$childName, స్పూన్ తీసి ప్లేటులో పెట్టు' వంటి రెండు చిన్న సూచనలను రోజూ ఆటగా చెప్పండి. పప్పు, ఆకుకూరలు, గుడ్డు లేదా పాలు పెట్టండి."
                Pair(message, homeTip)
            }
            Language.HINDI -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" ताज़ा वजन: $wStr।")
                    if (latestMealSummary.isNotBlank()) append(" भोजन: $latestMealSummary।")
                }
                val speechNote = if (needsSpeechSupport) " बोलने के अभ्यास के लिए चित्र कार्ड खेल जारी है।" else ""
                val message = if (hasInstructionNeed) {
                    "आज $childName ने आंगनवाड़ी में कप और रंगों के साथ बहुत उत्साह से खेला। उन्होंने एक साथ दो निर्देश पूरे करने का अभ्यास किया।$stats$speechNote थोड़ा और अभ्यास उपयोगी रहेगा।"
                } else {
                    "आज $childName ने केंद्र की सभी गतिविधियों में खुशी से भाग लिया और रंगों व वस्तुओं को अच्छे से पहचाना।$stats$speechNote"
                }
                val homeTip = "घर पर 5 मिनट का खेल: बच्चे से कहें 'चम्मच उठाओ और थाली में रखो'। इससे ध्यान व बोलने की क्षमता बढ़ती है। दाल, हरी सब्जी व फल दें।"
                Pair(message, homeTip)
            }
            Language.KANNADA -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" ಇತ್ತೀಚಿನ ತೂಕ: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" ಆಹಾರ: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " ಮಾತು ಸ್ಪಷ್ಟವಾಗಲು ಚಿತ್ರ ಕಾರ್ಡ್ ಚಟುವಟಿಕೆ ನೀಡಲಾಗುತ್ತಿದೆ." else ""
                val message = if (hasInstructionNeed) {
                    "ಇಂದು $childName ಅಂಗನವಾಡಿಯಲ್ಲಿ ಕಪ್ ಮತ್ತು ಬಣ್ಣಗಳ ಆಟದಲ್ಲಿ ಉತ್ಸಾಹದಿಂದ ಭಾಗವಹಿಸಿದ್ದಾರೆ. ಎರಡು ಸಣ್ಣ ಸೂಚನೆಗಳನ್ನು ಅನುಸರಿಸುವ ಅಭ್ಯಾಸ ಮಾಡಿದ್ದಾರೆ.$stats$speechNote ಇನ್ನಷ್ಟು ಅಭ್ಯಾಸ ಸಹಕಾರಿಯಾಗಿದೆ."
                } else {
                    "ಇಂದು $childName ಅಂಗನವಾಡಿಯ ಎಲ್ಲಾ ಚಟುವಟಿಕೆಗಳಲ್ಲಿ ಸಂತೋಷದಿಂದ ಭಾಗವಹಿಸಿ ಬಣ್ಣಗಳು ಮತ್ತು ವಸ್ತುಗಳನ್ನು ಚೆನ್ನಾಗಿ ಗುರುತಿಸಿದ್ದಾರೆ.$stats$speechNote"
                }
                val homeTip = "ಮನೆಯಲ್ಲಿ ಸರಳ ಆಟ: '$childName, ಚಮಚ ಎತ್ತಿ ತಟ್ಟೆಯಲ್ಲಿ ಇಡು' ಎಂದು ಹೇಳಿ ಆಡಿಸಿ. ಪ್ರತಿದಿನ ಬೇಳೆ, ಸೊಪ್ಪು, ಮೊಟ್ಟೆ ಅಥವಾ ಹಾಲು ನೀಡಿ."
                Pair(message, homeTip)
            }
            Language.MARATHI -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" अलीकडील वजन: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" आहार: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " बोलण्याच्या सरावासाठी चित्र कार्ड खेळ घेतला जात आहे." else ""
                val message = if (hasInstructionNeed) {
                    "आज $childName ने अंगणवाडीत कप व रंगांच्या खेळात उत्साहाने भाग घेतला. एकामागून एक दोन सूचना पाळण्याचा सराव केला.$stats$speechNote थोडा अधिक सराव मदत करेल."
                } else {
                    "आज $childName ने केंद्रातील सर्व उपक्रमांत आनंदाने सहभाग घेतला आणि रंग व वस्तू छान ओळखल्या.$stats$speechNote"
                }
                val homeTip = "घरी 5 मिनिटांचा खेळ: '$childName, चमचा उचल आणि ताटात ठेव' असे सांगा. दररोज डाळ, पालेभाजी, फळे किंवा दूध द्या."
                Pair(message, homeTip)
            }
            Language.TAMIL -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" சமீபத்திய எடை: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" உணவு: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " பேச்சுப் பயிற்சிக்காக பட அட்டை விளையாட்டு வழங்கப்படுகிறது." else ""
                val message = if (hasInstructionNeed) {
                    "இன்று $childName அங்கன்வாடியில் கப் மற்றும் வண்ண விளையாட்டில் ஆர்வத்துடன் பங்கேற்றார். இரண்டு சிறிய கட்டளைகளை தொடர்ந்து செய்யும் பயிற்சி பெற்றார்.$stats$speechNote சிறிது கூடுதல் பயிற்சி உதவும்."
                } else {
                    "இன்று $childName அனைத்து மைய செயல்பாடுகளிலும் மகிழ்ச்சியுடன் கலந்துகொண்டு வண்ணங்களையும் பொருட்களையும் நன்றாக அடையாளம் கண்டார்.$stats$speechNote"
                }
                val homeTip = "வீட்டில் எளிய விளையாட்டு: '$childName, கரண்டியை எடுத்து தட்டில் வை' எனச் சொல்லி விளையாடுங்கள். தினமும் பருப்பு, கீரை, முட்டை அல்லது பால் கொடுங்கள்."
                Pair(message, homeTip)
            }
            Language.ODIA -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" ସଦ୍ୟ ଓଜନ: $wStr।")
                    if (latestMealSummary.isNotBlank()) append(" ଖାଦ୍ୟ: $latestMealSummary।")
                }
                val speechNote = if (needsSpeechSupport) " କଥା କହିବା ଅଭ୍ୟାସ ପାଇଁ ଚିତ୍ର କାର୍ଡ ଖେଳ ଦିଆଯାଉଛି।" else ""
                val message = if (hasInstructionNeed) {
                    "ଆଜି $childName ଅଙ୍ଗନବାଡ଼ିରେ କପ୍ ଓ ରଙ୍ଗ ଖେଳରେ ଆଗ୍ରହର ସହ ଭାଗ ନେଇଛନ୍ତି। ଏକାସାଙ୍ଗରେ ଦୁଇଟି ଛୋଟ ନିର୍ଦ୍ଦେଶ ପାଳନ ଅଭ୍ୟାସ କରିଛନ୍ତି।$stats$speechNote ଆଉ ଟିକେ ଅଭ୍ୟାସ ଉପଯୋଗୀ ହେବ।"
                } else {
                    "ଆଜି $childName କେନ୍ଦ୍ରର ସମସ୍ତ କାର୍ଯ୍ୟକଳାପରେ ଖୁସିରେ ଅଂଶଗ୍ରହଣ କରି ରଙ୍ଗ ଓ ବସ୍ତୁ ଭଲ ଭାବରେ ଚିହ୍ନିଛନ୍ତି।$stats$speechNote"
                }
                val homeTip = "ଘରେ ୫ ମିନିଟ୍ ଖେଳ: '$childName, ଚାମଚ ଉଠାଇ ଥାଳିରେ ରଖ' କୁହନ୍ତୁ। ପ୍ରତିଦିନ ଡାଲି, ଶାଗ, ଅଣ୍ଡା କିମ୍ବା କ୍ଷୀର ଦିଅନ୍ତୁ।"
                Pair(message, homeTip)
            }
            Language.GUJARATI -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" તાજેતરનું વજન: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" ખોરાક: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " બોલવાની પ્રેક્ટિસ માટે ચિત્ર કાર્ડ પ્રવૃત્તિ ચાલુ છે." else ""
                val message = if (hasInstructionNeed) {
                    "આજે $childName એ આંગણવાડીમાં કપ અને રંગોની રમતમાં ઉત્સાહથી ભાગ લીધો. ક્રમશઃ બે નાની સૂચનાઓનું પાલન કરવાનો અભ્યાસ કર્યો.$stats$speechNote થોડો વધુ મહાવરો મદદરૂપ થશે."
                } else {
                    "આજે $childName એ કેન્દ્રની બધી પ્રવૃત્તિઓમાં આનંદથી ભાગ લીધો અને રંગો તથા વસ્તુઓ સરસ ઓળખી.$stats$speechNote"
                }
                val homeTip = "ઘરે સરળ રમત: '$childName, ચમચી ઉપાડી થાળીમાં મૂક' એમ કહો. દરરોજ દાળ, લીલા શાકભાજી, ફળ કે દૂધ આપો."
                Pair(message, homeTip)
            }
            Language.PUNJABI -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" ਤਾਜ਼ਾ ਭਾਰ: $wStr।")
                    if (latestMealSummary.isNotBlank()) append(" ਭੋਜਨ: $latestMealSummary।")
                }
                val speechNote = if (needsSpeechSupport) " ਬੋਲਣ ਦੇ ਅਭਿਆਸ ਲਈ ਤਸਵੀਰ ਕਾਰਡ ਖੇਡ ਕਰਵਾਈ ਜਾ ਰਹੀ ਹੈ।" else ""
                val message = if (hasInstructionNeed) {
                    "ਅੱਜ $childName ਨੇ ਆਂਗਨਵਾੜੀ ਵਿੱਚ ਕੱਪ ਅਤੇ ਰੰਗਾਂ ਦੀ ਖੇਡ ਵਿੱਚ ਉਤਸ਼ਾਹ ਨਾਲ ਹਿੱਸਾ ਲਿਆ। ਲਗਾਤਾਰ ਦੋ ਛੋਟੀਆਂ ਹਦਾਇਤਾਂ ਮੰਨਣ ਦਾ ਅਭਿਆਸ ਕੀਤਾ।$stats$speechNote ਥੋੜ੍ਹਾ ਹੋਰ ਅਭਿਆਸ ਮਦਦਗਾਰ ਰਹੇਗਾ।"
                } else {
                    "ਅੱਜ $childName ਨੇ ਕੇਂਦਰ ਦੀਆਂ ਸਾਰੀਆਂ ਗਤੀਵਿਧੀਆਂ ਵਿੱਚ ਖੁਸ਼ੀ ਨਾਲ ਭਾਗ ਲਿਆ ਅਤੇ ਰੰਗ ਤੇ ਚੀਜ਼ਾਂ ਵਧੀਆ ਪਛਾਣੀਆਂ।$stats$speechNote"
                }
                val homeTip = "ਘਰ ਵਿੱਚ ਸੌਖੀ ਖੇਡ: '$childName, ਚਮਚਾ ਚੁੱਕ ਕੇ ਥਾਲੀ ਵਿੱਚ ਰੱਖੋ' ਕਹੋ। ਰੋਜ਼ ਦਾਲ, ਹਰੀ ਸਬਜ਼ੀ, ਫਲ ਜਾਂ ਦੁੱਧ ਦਿਓ।"
                Pair(message, homeTip)
            }
            Language.ENGLISH -> {
                val stats = buildString {
                    if (wStr.isNotBlank()) append(" Latest weight: $wStr.")
                    if (latestMealSummary.isNotBlank()) append(" Meal recorded: $latestMealSummary.")
                }
                val speechNote = if (needsSpeechSupport) " Guided picture-card speech practice is underway." else ""
                val message = if (hasInstructionNeed) {
                    "Today $childName played an interactive game with cups and colors. They practiced following two short instructions in sequence and are making steady progress.$stats$speechNote"
                } else {
                    "Today $childName participated happily in all center activities and identified familiar colors and objects with confidence.$stats$speechNote"
                }
                val homeTip = "Simple 5-minute game at home: Ask '$childName, pick up the spoon and put it on the plate'. Offer dal, leafy greens, egg or milk regularly."
                Pair(message, homeTip)
            }
        }
    }
}
