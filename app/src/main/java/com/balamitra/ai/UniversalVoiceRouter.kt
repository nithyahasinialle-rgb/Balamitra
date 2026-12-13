package com.balamitra.ai

import com.balamitra.core.model.AgeCategory
import com.balamitra.core.model.ChildSection
import com.balamitra.core.model.ChildVoiceAction
import com.balamitra.core.model.Language
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.PostnatalWomanEntity
import com.balamitra.data.local.PregnantWomanEntity

sealed class VoiceCommandResult {
    data class OpenChild(
        val child: ChildEntity,
        val spokenReply: String,
        val section: ChildSection = ChildSection.TOP,
        val action: ChildVoiceAction = ChildVoiceAction.NONE
    ) : VoiceCommandResult()
    data class OpenPregnant(val woman: PregnantWomanEntity, val spokenReply: String) : VoiceCommandResult()
    data class OpenPostnatal(val woman: PostnatalWomanEntity, val spokenReply: String) : VoiceCommandResult()
    data class Navigate(val destination: String, val spokenReply: String) : VoiceCommandResult()
    data class SearchQuery(val query: String, val spokenReply: String) : VoiceCommandResult()
    data class FilterAge(val category: AgeCategory, val spokenReply: String) : VoiceCommandResult()
    data class MarkAttendanceConfirm(val child: ChildEntity, val isPresent: Boolean, val spokenReply: String) : VoiceCommandResult()
    data class OpenHealthChecklist(val child: ChildEntity?, val spokenReply: String) : VoiceCommandResult()
    data class OpenHealthGallery(val child: ChildEntity?, val spokenReply: String) : VoiceCommandResult()
    data class DailySummary(val spokenReply: String) : VoiceCommandResult()
    data class ExportPoshanReport(val spokenReply: String) : VoiceCommandResult()
    data class VoiceDataEntryDraft(val utterance: String, val spokenReply: String) : VoiceCommandResult()
}

object UniversalVoiceRouter {

    private val multilingualAliases = mapOf(
        "raju" to listOf("raju", "రాజు", "राजू", "ರಾಜು", "ராஜு", "ରାଜୁ", "રાજુ", "ਰਾਜੂ"),
        "lakshmi" to listOf("lakshmi", "laxmi", "లక్ష్మి", "లక్ష్మీ", "लक्ष्मी", "ಲಕ್ಷ್ಮಿ", "லட்சுமி", "ଲକ୍ଷ୍ମୀ", "લક્ષ્મી", "ਲਕਸ਼ਮੀ"),
        "chitti" to listOf("chitti", "చిట్టి", "चिट्टी", "चिंटी", "चिट्टि", "ಚಿಟ್ಟಿ", "ಚಿಟ್ಟೀ", "சிட்டி", "ଚିଟ୍ଟି", "ચિટ્ટી", "ચિટી", "ਚਿੱਟੀ"),
        "suresh" to listOf("suresh", "సురేష్", "सुरेश", "ಸುರೇಶ್", "சுரேஷ்", "ସୁରେଶ", "સુરેશ", "ਸੁਰੇਸ਼"),
        "anita" to listOf("anita", "anitha", "అనిత", "అనితా", "అనీత", "अनिता", "अनीता", "ಅನಿತಾ", "ಅನಿತ", "அனிதா", "ଅନିତା", "અનિતા", "અનીતા", "ਅਨੀਤਾ"),
        "ramesh" to listOf("ramesh", "రమేష్", "रमेश", "ರಮೇಶ್", "ரமேஷ்", "ରମେଶ", "રમેશ", "ਰਮੇਸ਼"),
        "bhavani" to listOf("bhavani", "భవాని", "भवानी", "ಭವಾನಿ", "பவானி", "ଭବାନୀ", "ભવાની", "ਭਵਾਨੀ"),
        "gopi" to listOf("gopi", "గోపి", "గోపీ", "गोपी", "ಗೋಪಿ", "கோபி", "ଗୋପୀ", "ગોપી", "ਗੋਪੀ"),
        "durga" to listOf("durga", "దుర్గ", "దుర్గా", "दुर्गा", "ದುರ್ಗಾ", "துர்கா", "ଦୁର୍ଗା", "દુર્ગા", "ਦੁਰਗਾ"),
        "shiva" to listOf("shiva", "siva", "శివ", "शिव", "शिवा", "ಶಿವ", "சிவா", "ଶିବ", "શિવ", "ਸ਼ਿਵ"),
        "radha" to listOf("radha", "రాధ", "రాధా", "राधा", "ರಾಧಾ", "ராதா", "ରାଧା", "રાધા", "ਰਾਧਾ"),
        "mahesh" to listOf("mahesh", "మహేష్", "महेश", "ಮಹೇಶ್", "மகேஷ்", "ମହେଶ", "મહેશ", "ਮਹੇਸ਼"),
        "anji" to listOf("anji", "అంజి", "अंजी", "ಅಂಜಿ", "அஞ்சி", "ଅଞ୍ଜି", "અંજી", "ਅੰਜੀ"),
        "venkatesh" to listOf("venkatesh", "వెంకటేష్", "वेंकटेश", "ವೆಂಕಟೇಶ್", "வெங்கடேஷ்", "ଭେଙ୍କଟେଶ", "વેંકટેશ", "ਵੈਂਕਟੇਸ਼"),
        "swapna" to listOf("swapna", "స్వప్న", "स्वप्ना", "ಸ್ವಪ್ನ", "ஸ்வப்னா", "ସ୍ୱପ୍ନା", "સ્વપ્ના", "ਸਵਪਨਾ"),
        "aarav" to listOf("aarav", "ఆరవ్", "आरव", "ಆರವ್", "ஆரவ்", "ଆରଭ", "આરવ", "ਆਰਵ"),
        "diya" to listOf("diya", "దియా", "दिया", "ದಿಯಾ", "தியா", "ଦିଆ", "દિયા", "ਦੀਆ"),
        "karthik" to listOf("karthik", "కార్తీక్", "कार्तिक", "ಕಾರ್ತಿಕ್", "கார்த்திக்", "କାର୍ତ୍ତିକ", "કાર્તિક", "ਕਾਰਤਿਕ"),
        "sunitha" to listOf("sunitha", "sunita", "సునీత", "సునీతా", "सुनीता", "ಸುನೀತಾ", "சுனிதா", "ସୁନୀତା", "સુનીતા", "ਸੁਨੀਤਾ"),
        "kavitha" to listOf("kavitha", "kavita", "కవిత", "कविता", "ಕವಿತಾ", "கவிதா", "କବିତା", "કવિતા", "ਕਵਿਤਾ"),
        "priya" to listOf("priya", "ప్రియ", "ప్రియా", "प्रिया", "ಪ್ರಿಯಾ", "பிரியா", "ପ୍ରିୟା", "પ્રિયા", "ਪ੍ਰਿਆ"),
        "anitha" to listOf("anitha", "anita", "అనిత", "అనితా", "అనీత", "अनिता", "अनीता", "ಅನಿತಾ", "ಅನಿತ", "அனிதா", "ଅନିତା", "અનિતા", "અનીતા", "ਅਨੀਤਾ"),
        "meena" to listOf("meena", "mina", "మీనా", "మీన", "मीना", "मिना", "ಮೀನಾ", "ಮೀನ", "மீனா", "ମୀନା", "મીના", "ਮੀਨਾ"),
        "divya" to listOf("divya", "దివ్య", "దివ్యా", "दिव्या", "दिव्य", "ದಿವ್ಯ", "ದಿವ್ಯಾ", "திவ்யா", "ଦିବ୍ୟା", "દિવ્યા", "દિવ્ય", "ਦਿਵਿਆ"),
        "deepa" to listOf("deepa", "దీప", "దీపా", "दीपा", "ದೀಪಾ", "தீபா", "ଦୀପା", "દીપા", "ਦੀਪਾ")
    )

    fun route(
        utterance: String,
        lang: Language,
        children: List<ChildEntity>,
        pregnantWomen: List<PregnantWomanEntity>,
        postnatalWomen: List<PostnatalWomanEntity>,
        currentChild: ChildEntity? = null
    ): VoiceCommandResult {
        val clean = utterance.trim()
        val lower = clean.lowercase()

        // 1. Daily Summary Command
        if (containsAny(lower, "summary", "saramsam", "saaransh", "saransh", "సారాంశం", "सारांश", "ಸಾರಾಂಶ", "गोशवारा", "सुरी", "सुमरी", "சுருக்கம்", "ସାରାଂଶ", "સારાંશ", "ਸਾਰ", "daily work", "today report")) {
            return VoiceCommandResult.DailySummary(
                reply(lang, "Generating today's Anganwadi daily summary.", "నేటి అంగన్‌వాడీ సారాంశాన్ని చూపుతున్నాను.", "आज का आंगनवाड़ी सारांश दिखा रही हूँ।", "ಇಂದಿನ ಅಂಗನವಾಡಿ ಸಾರಾಂಶ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "आजचा अंगणवाडी सारांश दाखवत आहे.")
            )
        }

        // 2. Export / Report Command
        // 2. Export / Poshan Report
        if (containsAny(lower, "export", "csv", "poshan", "report", "nivedika", "ahval", "varadi", "నివేదిక", "రిపోర్ట్", "పోషణ్", "ఎగుమతి", "रिपोर्ट", "पोषण", "एक्सपोर्ट", "ವರದಿ", "ಪೋಷಣ್", "अहवाल", "அறிக்கை", "போஷன்", "ରିପୋର୍ଟ", "ପୋଷଣ", "અહેવાલ", "રિપોર્ટ", "પોષણ", "એક્સપોર્ટ", "ਰਿਪੋਰਟ", "ਪੋਸ਼ਣ", "ਐਕਸਪੋਰਟ")) {
            return VoiceCommandResult.ExportPoshanReport(
                reply(lang, "Opening Poshan Tracker & Monthly Reports.", "పోషణ్ ట్రాకర్ మరియు నెలవారీ నివేదికను తెరుస్తున్నాను.", "पोषण ट्रैकर और मासिक रिपोर्ट खोल रही हूँ।", "ಪೋಷಣ್ ಟ್ರ್ಯಾಕರ್ ವರದಿ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "पोषण ट्रॅकर अहवाल उघडत आहे.")
            )
        }

        // 3. Health Checklist Command (check BEFORE gallery so "screening/checkup/तपासणी/పరీక్ష" never misroutes)
        if (containsAny(lower, "health check", "checklist", "screening", "tapaasani", "tapasani", "పరీక్ష", "జాంచ్", "जांच", "तपासणी", "ತಪಾಸಣೆ", "பரிசோதனை", "ପରୀକ୍ଷା", "તપાસ", "ਜਾਂਚ", "ਪਰੀਖਿਆ", "referral", "రిఫరల్")) {
            val matchedChild = matchChild(lower, children)
            return VoiceCommandResult.OpenHealthChecklist(
                matchedChild,
                reply(lang, "Opening Child Health Observation Checklist.", "ఆరోగ్య పరిశీలన పట్టికను తెరుస్తున్నాను.", "बाल स्वास्थ्य जांच सूची खोल रही हूँ।", "ಮಕ್ಕಳ ಆರೋಗ್ಯ ತಪಾಸಣೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "बाल आरोग्य तपासणी यादी उघडत आहे.")
            )
        }

        // 4. Disease & Health Picture Gallery Command
        if (containsAny(lower, "gallery", "picture", "disease", "cataract", "suklam", "motiabind", "bow leg", "knock knee", "chitra", "tasveer", "bomma", "photo", "గ్యాలరీ", "చిత్ర", "వ్యాధి", "వ్యాధుల", "ఫోటో", "गैलरी", "चित्र", "रोग", "बीमारी", "फोटो", "ಗ್ಯಾಲರಿ", "ಚಿತ್ರ", "ರೋಗ", "ಗ್ಯಾಲರಿ", "फोटो", "आजार", "गॅलरी", "படம்", "படங்", "படத்த", "நோய்", "ରୋଗ", "ଚିତ୍ର", "ଗ୍ୟାଲେରୀ", "ଫଟୋ", "રોગ", "ગેલેરી", "તસવીર", "ફોટો", "ਬਿਮਾਰੀ", "ਤਸਵੀਰ", "ਗੈਲਰੀ", "ਫੋਟੋ", "arogya", "aarogya", "swasthya", "ఆరోగ్య", "स्वास्थ्य", "ಆರೋಗ್ಯ", "आरोग्य", "ஆரோக்கிய", "ସ୍ୱାସ୍ଥ୍ୟ", "આરોગ્ય", "ਸਿਹਤ")) {
            val matchedChild = matchChild(lower, children)
            return VoiceCommandResult.OpenHealthGallery(
                matchedChild,
                reply(lang, "Opening Disease & Health Picture Gallery.", "వ్యాధులు & ఆరోగ్య చిత్ర గ్యాలరీని తెరుస్తున్నాను.", "रोग एवं स्वास्थ्य चित्र गैलरी खोल रही हूँ।", "ರೋಗ ಮತ್ತು ಆರೋಗ್ಯ ಚಿತ್ರ ಗ್ಯಾಲರಿ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "आजार व आरोग्य चित्र गॅलरी उघडत आहे.")
            )
        }

        // 4b. Mark Attendance Command (check ABSENT/negations FIRST across all 9 languages + Romanized!)
        val isAbsentPhrase = containsAny(
            lower,
            "absent", "didn't come", "didnt come", "did not come", "not come", "not came", "not present", "is away", "on leave", "leave",
            "gairhaazaru", "gairhajar", "gairhaazri", "gairhajri", "gair", "anupasthit", "chhutti", "chutti",
            "raledu", "raaledu", "rale", "nahi aaya", "nahi aayi", "nahi aye", "nahi aai",
            "bandilla", "varavillai", "varala", "aala nahi", "aali nahi", "asinahi", "aavyo nathi", "aavi nathi", "nahi aaya", "vachaledu", "vachhaledu",
            "గైర్హాజరు", "గైర్హాజర్", "గైర్", "గైరు", "రాలేదు", "రాలే", "రావట్లేదు", "సెలవు", "ఆబ్సెంట్",
            "गैरहाजिर", "गैरहाज़िर", "गैर", "अनुपस्थित", "नहीं आया", "नहीं आई", "नहीं आए", "छुट्टी",
            "ಗೈರು", "ಬಂದಿಲ್ಲ", "ರಜೆ", "गैरहजर", "रजा", "रजेवर", "आला नाही", "आली नाही",
            "வரவில்லை", "வரல", "விடுமுறை", "விடுப்பில்", "ஆப்சென்ட்", "ଆସିନାହିଁ", "ଅନୁପସ୍ଥିତ", "ଛୁଟି", "આવ્યો નથી", "આવી નથી", "ગેરહાજર", "રજા", "ਨਹੀਂ ਆਇਆ", "ਨਹੀਂ ਆਈ", "ਗੈਰਹਾਜ਼ਰ", "ਛੁੱਟੀ"
        )
        val isPresentPhrase = containsAny(
            lower,
            "attendance", "present", "came today", "is here", "haazaru", "hajar", "haajar", "haazri", "hazri", "haziri", "hajir", "hazir",
            "upasthit", "upasthiti", "vachadu", "vachindi", "ochadu", "ochindi", "aayi hai", "aaya hai",
            "హాజరు", "హాజర్", "ప్రెజెంట్", "ఉపస్థితి", "వచ్చాడు", "వచ్చింది",
            "उपस्थिति", "हाजिर", "हाजिरी", "उपस्थित", "आया है", "आई है", "आज आया", "आज आई", "प्रजेंट", "प्रेजेंट", "हजर", "आला आहे", "आली आहे",
            "ಹಾಜರಾತಿ", "ಹಾಜರು", "ಹಾಜರ", "ಪ್ರೆಸೆಂಟ್", "ಬಂದಿದ್ದಾರೆ", "ಬಂದಿದ್ದಾನೆ", "ಬಂದಿದ್ದಾಳೆ", "हजेरी",
            "வருகை", "வந்திருக்கிறான்", "வந்திருக்கிறாள்", "வந்தான்", "வந்தாள்", "ஆஜர்", "பிரசன்ட்", "ଉପସ୍ଥିତି", "ଉପସ୍ଥିତ", "ଆସିଛି", "ହାଜର", "હાજરી", "હાજર", "ઉપસ્થિત", "આવ્યો છે", "આવી છે", "ਹਾਜ਼ਰੀ", "ਹਾਜ਼ਰ", "ਹਾਜਰ", "ਆਇਆ ਹੈ", "ਆਈ ਹੈ", "ਉਪਸਥਿਤ"
        )
        if (isAbsentPhrase || isPresentPhrase) {
            val matchedChild = matchChild(lower, children) ?: currentChild
            if (matchedChild != null) {
                val isAbsent = isAbsentPhrase
                return VoiceCommandResult.MarkAttendanceConfirm(
                    matchedChild,
                    !isAbsent,
                    reply(
                        lang,
                        "Confirm marking ${matchedChild.name} as ${if (!isAbsent) "Present" else "Absent"}?",
                        "${matchedChild.name} ను ${if (!isAbsent) "హాజరు" else "గైర్హాజరు (Absent)"} గా నమోదు చేయాలా?",
                        "क्या ${matchedChild.name} को ${if (!isAbsent) "उपस्थित" else "अनुपस्थित (Absent)"} दर्ज करें?",
                        "${matchedChild.name} ಅವರನ್ನು ${if (!isAbsent) "ಹಾಜರು" else "ಗೈರು (Absent)"} ಎಂದು ದಾಖಲಿಸಬೇಕೆ?",
                        "${matchedChild.name} यांची ${if (!isAbsent) "हजेरी" else "गैरहजेरी (Absent)"} नोंदवायची का?"
                    )
                )
            }
            if (!containsAny(lower, "classroom", "taragati", "kaksha", "తరగతి", "कक्षा", "ತರಗತಿ", "ವರ್ಗ", "वर्ग", "வகுப்பு", "வகுப்பறை", "ଶ୍ରେଣୀ", "વર્ગ", "ਜਮਾਤ")) {
                return VoiceCommandResult.Navigate(
                    "ATTENDANCE",
                    reply(lang, "Opening Attendance Register.", "హాజరు పట్టికను తెరుస్తున్నాను.", "उपस्थिति रजिस्टर खोल रही हूँ।", "ಹಾಜರಾತಿ ಪುಸ್ತಕ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "हजेरी नोंदवही उघडत आहे.")
                )
            }
        }

        // 4c. Data Entry Check MUST run BEFORE Child Section Queries!
        // Covers native scripts + Romanized/Hinglish/Tenglish ASR ("aarav ka vazand 7 kgs hai", "अनिता वेट 20 किलो आहे")
        if (Regex("(?<![a-z])ate(?![a-z])").containsMatchIn(lower) || containsAny(
                lower,
                "kg", "kgs", "kilo", "kilos", "kilolu", "weight", "weighed", "baruvu", "vajan", "vazand", "vajand", "wajan", "bhar", "edai", "ojon",
                "वेट", "केजी", "किग्रा", "सेमी", "cm", "height", "ettu", "unchai", "lambai", "uyaram", "uchata",
                "लंबाई", "कद", "उंची", "ఎత్తు", "ಎತ್ತರ", "உயரம்", "ଉଚ୍ଚତା", "ઊંચાઈ", "ਲੰਬਾਈ", "ਕੱਦ", "ਸੈਂਟੀਮੀਟਰ", "ਸੈਮੀ", "ಸೆಂಟಿಮೀಟರ್", "ಸೆಮಿ", "சென்டிமீட்டர்", "ସେମି", "ସେଣ୍ଟିମିଟର", "સેમી", "સેન્ટીમીટર", "સેંટીમીટર",
                "rice", "dal", "egg", "milk", "banana", "khichdi", "roti", "meal", "food",
                "annam", "pappu", "guddu", "guttu", "gudlu", "paalu", "arati", "tinnadu", "tinnadi", "thagadu", "taagindi", "maatalu", "rangulu",
                "chawal", "daal", "anda", "doodh", "kela", "khaya", "khayi", "khadha", "piya", "piyi",
                "saadam", "sadam", "paruppu", "muttai", "saapittan", "saapittal", "kudichan", "bhat", "dimba", "khaila", "peela", "khadhu", "pidhu",
                "colour", "color", "instruction", "spoke", "walked", "milestone", "observation",
                "బరువు", "కిలో", "కేజీ", "ఎత్తు", "అన్నం", "పప్పు", "గుడ్డు", "గుట్టు", "పాలు", "తిన్నాడు", "తిన్నది", "తాగాడు", "తాగింది", "మాటలు పలక", "పలికింది", "మాట్లాడింది", "సహాయం", "రంగులు",
                "वजन", "वज़न", "किलो", "चावल", "दाल", "अंडा", "दूध", "खाया", "खाई", "तिला", "खाल्ले", "प्यायली", "पिया",
                "ತೂಕ", "ಕೆಜಿ", "ಅನ್ನ", "ಬೇಳೆ", "ಮೊಟ್ಟೆ", "ಹಾಲು", "ತಿಂದ", "ಕುಡಿದ",
                "वजन", "किलो", "भात", "डाळ", "अंडे", "दूध", "खाल्ले",
                "எடை", "கிலோ", "சாதம்", "பருப்பு", "முட்டை", "பால்", "சாப்பிட்டான்", "குடித்தாள்",
                "ଓଜନ", "କିଲୋ", "ଭାତ", "ଡାଲି", "ଅଣ୍ଡା", "କ୍ଷୀର", "ଖାଇଲା", "ପିଇଲା",
                "વજન", "કિલો", "ભાત", "દાળ", "ઈંડું", "દૂધ", "ખાધું", "પીધું",
                "ਵਜ਼ਨ", "ਕਿਲੋ", "ਚੌਲ", "ਦਾਲ", "ਆਂਡਾ", "ਦੁੱਧ", "ਖਾਧਾ", "ਪੀਤਾ"
            )
        ) {
            return VoiceCommandResult.VoiceDataEntryDraft(
                clean,
                reply(lang, "Extracted data from your voice. Please confirm before saving.", "మీ మాటల నుండి వివరాలు సేకరించాము. దయచేసి నిర్ధారించండి.", "आपकी आवाज़ से विवरण निकाल लिया गया है। कृपया पुष्टि करें।", "ನಿಮ್ಮ ಧ್ವನಿಯಿಂದ ವಿವರಗಳನ್ನು ಪಡೆಯಲಾಗಿದೆ. ದಯವಿಟ್ಟು ಖಚಿತಪಡಿಸಿ.", "तुमच्या आवाजातून तपशील काढला आहे. कृपया खात्री करा.")
            )
        }

        // 5. Today / Home Work Query (check BEFORE section queries so "aaj ka karya kya hai" opens Today, not a child's dialog)
        if (containsAny(lower, "aaj ka karya", "aaj ka kaam", "ee roju pani", "today work", "today's work", "today task", "today", "home", "nedu", "నేడు", "ఈరోజు పని", "నేటి పని", "आज का कार्य", "आज का काम", "आजचे काम", "आज", "ಇಂದು", "ಇಂದಿನ ಕೆಲಸ", "ಇಂದಿನ ಕಾರ್ಯ", "இன்று", "இன்றைய வேலை", "இன்றைய பணி", "ଆଜି", "ଆଜିର କାମ", "આજ", "આજનું કામ", "ਅੱਜ", "ਅੱਜ ਦਾ ਕੰਮ") &&
            matchChild(lower, children) == null &&
            currentChild == null
        ) {
            return VoiceCommandResult.Navigate(
                "TODAY",
                reply(lang, "Opening Today's Priorities.", "నేటి ప్రాధాన్యతలను తెరుస్తున్నాను.", "आज की प्राथमिकताएं खोल रही हूँ।", "ಇಂದಿನ ಆದ್ಯತೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "आजचे प्राधान्य उघडत आहे.")
            )
        }
        if (containsAny(lower, "aaj ka karya", "aaj ka kaam", "ee roju pani", "today work", "today's work", "today task", "ಇಂದಿನ ಕೆಲಸ", "இன்றைய வேலை", "ఈరోజు పని", "आज का कार्य", "आजचे काम", "ଆଜିର କାମ", "આજનું કામ", "ਅੱਜ ਦਾ ਕੰਮ") &&
            matchChild(lower, children) == null
        ) {
            return VoiceCommandResult.Navigate(
                "TODAY",
                reply(lang, "Opening Today's Priorities.", "నేటి ప్రాధాన్యతలను తెరుస్తున్నాను.", "आज की प्राथमिकताएं खोल रही हूँ।", "ಇಂದಿನ ಆದ್ಯತೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "आजचे प्राधान्य उघडत आहे.")
            )
        }

        // 5b. Child Record Section Queries (Activity, Diet/Nutrition, Connect the Dots, What Changed, Why This, Parent, Speech, Timeline)
        val queryChild = matchChild(lower, children) ?: currentChild
        if (queryChild != null) {
            if (containsAny(lower, "connect the dots", "connect dots", "dots", "pattern", "chukkalani", "kadi jodo", "kadiyan jodo", "చుక్కలు", "కనెక్ట్", "డాట్స్", "कड़ी", "कड़ियां", "कड़ियाँ", "डॉट्स", "ಪ್ಯಾಟರ್ನ್", "ಕನೆಕ್ಟ್", "ಚುಕ್ಕೆ", "ಡಾಟ್ಸ್", "जोडा", "ठिपके", "இணை", "புள்ளி", "புள்ளிகளை", "ଯୋଡ଼", "ବିନ୍ଦୁ", "ଡଟ୍ସ", "જોડો", "ટપકાં", "ડોટ્સ", "ਜੋੜੋ", "ਕੜੀਆਂ", "ਡੌਟਸ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Opening Connect the Dots for ${queryChild.name}.", "${queryChild.name} కోసం కనెక్ట్ ది డాట్స్ తెరుస్తున్నాను.", "${queryChild.name} के लिए कड़ियाँ जोड़ें खोल रही हूँ।", "${queryChild.name} ಪ್ಯಾಟರ್ನ್ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "${queryChild.name} साठी कडी जोडा उघडत आहे."),
                    section = ChildSection.INTELLIGENCE,
                    action = ChildVoiceAction.CONNECT_DOTS
                )
            }
            if (containsAny(lower, "speech", "therapy", "disabled", "disability", "special need", "మాట", "మాటలు", "స్పీచ్", "థెరపీ", "थैरेपी", "थेरेपी", "स्पीच", "बोलना", "बोलने", "वाणी", "ಮಾತು", "ಸ್ಪೀಚ್", "बोलणे", "वाचा", "பேச", "பேச்சு", "କଥା", "କଥାବାର୍ତ୍ତା", "ସ୍ପୀଚ", "ବାଣୀ", "બોલવું", "બોલવાનું", "સ્પીચ", "વાણી", "ਬੋਲਣਾ", "ਬੋਲਣ", "ਬੋਲੀ", "ਸਪੀਚ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Scrolling to speech & developmental guidance for ${queryChild.name}.", "${queryChild.name} మాటల & అభివృద్ధి మార్గదర్శనం చూపుతున్నాను.", "${queryChild.name} का वाणी और विकास मार्गदर्शन दिखा रही हूँ।", "${queryChild.name} ಮಾತು ಮಾರ್ಗದರ್ಶನ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} वाचा मार्गदर्शन दाखवत आहे."),
                    section = ChildSection.SPEECH
                )
            }
            if (containsAny(lower, "what changed", "changed", "change", "growth", "trajectory", "ఎదుగుదల", "మార్పు", "మారింది", "बदला", "बदलाव", "वृद्धि", "ಬದಲಾವಣೆ", "ಬದಲಾಗಿದೆ", "ಬೆಳವಣಿಗೆ", "बदल", "वाढ", "மாற்றம்", "வளர்ச்சி", "ପରିବର୍ତ୍ତନ", "ଅଭିବୃଦ୍ଧି", "બદલાવ", "ફેરફાર", "વૃદ્ધિ", "ਤਬਦੀਲੀ", "ਬਦਲਾਅ", "ਵਾਧਾ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Showing what changed for ${queryChild.name}.", "${queryChild.name} ఎదుగుదల మార్పులు చూపుతున్నాను.", "${queryChild.name} में क्या बदला दिखा रही हूँ।", "${queryChild.name} ಬದಲಾವಣೆ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} मधील बदल दाखवत आहे."),
                    section = ChildSection.TOP,
                    action = ChildVoiceAction.WHAT_CHANGED
                )
            }
            if (containsAny(lower, "why this", "why ", "evidence", "reason", "ఎందుకు", "ఆధారం", "क्यों", "सबूत", "कारण", "ಏಕೆ", "ಸಾಕ್ಷ್ಯ", "कशासाठी", "शासाठी", "उपक्रम का", "का बरं", "हे का", "पुरावा", "ஏன்", "ஆதாரம்", "କାହିଁକି", "ପ୍ରମାଣ", "શા માટે", "કેમ", "પુરાવો", "ਕਿਉਂ", "ਸਬੂਤ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Showing evidence for ${queryChild.name}.", "${queryChild.name} ఆధారాలు చూపుతున్నాను.", "${queryChild.name} का प्रमाण दिखा रही हूँ।", "${queryChild.name} ಸಾಕ್ಷ್ಯ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} चा पुरावा दाखवत आहे."),
                    section = ChildSection.INTELLIGENCE,
                    action = ChildVoiceAction.WHY_THIS
                )
            }
            if (containsAny(lower, "parent", "explain", "తల్లిదండ్రు", "అమ్మానాన్న", "माता-पिता", "माता पिता", "अभिभावक", "समझाएं", "पालक", "समजावून", "ಪೋಷಕ", "ತಿಳಿಸಿ", "ವಿವರಿಸು", "பெற்றோ", "விளக்கு", "அம்மா அப்பா", "ଅଭିଭାବକ", "ବୁଝାନ୍ତୁ", "ବୁଝାଇବା", "માતા-પિતા", "માતા પિતા", "વાલી", "સમજાવો", "સમજાવવું", "ਮਾਪਿਆਂ", "ਸਮਝਾਓ", "ਸਮਝਾਈਏ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Opening parent explanation for ${queryChild.name}.", "${queryChild.name} తల్లిదండ్రుల వివరణ తెరుస్తున్నాను.", "${queryChild.name} के अभिभावक संदेश खोल रही हूँ।", "${queryChild.name} ಪೋಷಕರ ವಿವರಣೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "${queryChild.name} पालक संदेश उघडत आहे."),
                    section = ChildSection.ACTIVITY,
                    action = ChildVoiceAction.PARENT_EXPLAIN
                )
            }
            if (containsAny(lower, "activity", "perform", "play", "game", "task", "should do", "khel", "vilayattu", "యాక్టివిటీ", "కార్యాచరణ", "ఆట", "చేయాలి", "गतिविधि", "खेल", "करवाएं", "करें", "ಚಟುವಟಿಕೆ", "ಆಟ", "उपक्रम", "खेळ", "செயல்பாடு", "விளையாட்டு", "କାର୍ଯ୍ୟକଳାପ", "କାର୍ଯ୍ୟ", "ଖେଳ", "પ્રવૃત્તિ", "રમત", "ગતિવિધિ", "ਗਤੀਵਿਧੀ", "ਖੇਡ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Scrolling to recommended activity for ${queryChild.name}.", "${queryChild.name} కోసం సూచించిన కార్యాచరణను చూపుతున్నాను.", "${queryChild.name} की गतिविधि दिखा रही हूँ।", "${queryChild.name} ಚಟುವಟಿಕೆ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} चा उपक्रम दाखवत आहे."),
                    section = ChildSection.ACTIVITY
                )
            }
            if (containsAny(lower, "diet", "nutrition", "dds", "meal plan", "food plan", "khilaye", "tinipinchali", "డైట్", "ఆహారం", "పోషకాహారం", "భోజనం", "తినిపించాలి", "खाने में", "क्या दें", "पोषण", "आहार", "भोजन", "खिलाएं", "ಪೋಷಣೆ", "ಆಹಾರ", "खायला", "जेवण", "உணவு", "ஊட்டச்சத்து", "பரிமாற", "ପୋଷଣ", "ଖାଦ୍ୟ", "ଖୁଆଇବ", "પોષણ", "આહાર", "ખોરાક", "ખવડાવવું", "ਪੋਸ਼ਣ", "ਖੁਰਾਕ", "ਖੁਆਈਏ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Scrolling to nutrition & diet intelligence for ${queryChild.name}.", "${queryChild.name} పోషకాహార వివరాలు చూపుతున్నాను.", "${queryChild.name} का पोषण विवरण दिखा रही हूँ।", "${queryChild.name} ಪೋಷಣೆ ವಿವರ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} चे पोषण तपशील दाखवत आहे."),
                    section = ChildSection.DIET
                )
            }
            if (containsAny(lower, "timeline", "history", "past", "టైంలైన్", "టైమ్‌లైన్", "కాలక్రమం", "చరిత్ర", "समयरेखा", "टाइमलाइन", "इतिहास", "ಇತಿಹಾಸ", "ಟೈಮ್‌ಲೈನ್", "वेळरेषा", "காலவரிசை", "டைம்லைன்", "வரலாறு", "ଟାଇମଲାଇନ", "ଇତିହାସ", "ટાઈમલાઈન", "ઇતિહાસ", "ਟਾਈਮਲਾਈਨ", "ਇਤਿਹਾਸ")) {
                return VoiceCommandResult.OpenChild(
                    queryChild,
                    reply(lang, "Scrolling to event timeline for ${queryChild.name}.", "${queryChild.name} చరిత్ర కాలక్రమాన్ని చూపుతున్నాను.", "${queryChild.name} का इतिहास दिखा रही हूँ।", "${queryChild.name} ಇತಿಹಾಸ ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "${queryChild.name} चा इतिहास दाखवत आहे."),
                    section = ChildSection.TIMELINE
                )
            }
        }

        // 6. Match Beneficiary by Name & Open Record (e.g., "Sunitha record open cheyyandi")
        val pregMatch = matchPregnant(lower, pregnantWomen)
        if (pregMatch != null) {
            return VoiceCommandResult.OpenPregnant(
                pregMatch,
                reply(lang, "Opening maternal record for ${pregMatch.name}.", "${pregMatch.name} గారి గర్భిణి రికార్డు తెరుస్తున్నాను.", "${pregMatch.name} का मातृत्व रिकॉर्ड खोल रही हूँ।", "${pregMatch.name} ಅವರ ದಾಖಲೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "${pregMatch.name} यांचे रेकॉर्ड उघडत आहे.")
            )
        }
        val pncMatch = matchPostnatal(lower, postnatalWomen)
        if (pncMatch != null) {
            return VoiceCommandResult.OpenPostnatal(
                pncMatch,
                reply(lang, "Opening postnatal record for ${pncMatch.name}.", "${pncMatch.name} గారి ప్రసవానంతర రికార్డు తెరుస్తున్నాను.", "${pncMatch.name} का प्रसवोत्तर रिकॉर्ड खोल रही हूँ।", "${pncMatch.name} ಅವರ ದಾಖಲೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "${pncMatch.name} यांचे रेकॉर्ड उघडत आहे.")
            )
        }
        val childMatch = matchChild(lower, children)
        if (childMatch != null) {
            return VoiceCommandResult.OpenChild(
                childMatch,
                reply(lang, "Opening profile for ${childMatch.name}.", "${childMatch.name} ప్రొఫైల్ తెరుస్తున్నాను.", "${childMatch.name} की प्रोफ़ाइल खोल रही हूँ।", "${childMatch.name} ಪ್ರೊಫೈಲ್ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "${childMatch.name} ची प्रोफाइल उघडत आहे.")
            )
        }

        // 6b. Age Category Filter Commands (check BEFORE general Children navigation)
        val matchedAgeCategory = when {
            containsAny(lower, "0 to 6", "0-6", "0–6", "under 6 month") -> AgeCategory.INFANT_0_6M
            containsAny(lower, "6 to 12", "6-12", "6–12") -> AgeCategory.INFANT_6_12M
            containsAny(lower, "1 to 3", "1-3", "1–3", "toddler") -> AgeCategory.TODDLER_1_3Y
            containsAny(lower, "3 to 6", "3-6", "3–6", "preschool") -> AgeCategory.PRESCHOOL_3_6Y
            containsAny(lower, "above 6", "over 6 year") -> AgeCategory.ABOVE_6Y
            else -> null
        }
        if (matchedAgeCategory != null) {
            return VoiceCommandResult.FilterAge(
                matchedAgeCategory,
                reply(lang, "Filtering children by age group.", "వయస్సు వారీగా పిల్లలను చూపుతున్నాను.", "आयु वर्ग के अनुसार बच्चे दिखा रही हूँ।", "ವಯಸ್ಸಿನ ಆಧಾರದ ಮೇಲೆ ಮಕ್ಕಳನ್ನು ತೋರಿಸಲಾಗುತ್ತಿದೆ.", "वयोगटानुसार मुले दाखवत आहे.")
            )
        }

        // 7. Navigation Commands (includes Romanized regional words)
        if (Regex("(?<![a-z])(?:anc|pnc)(?![a-z])").containsMatchIn(lower) || containsAny(lower, "pregnant", "postnatal", "maternal", "garbhini", "garbhavati", "garodar", "balinta", "prasuta", "గర్భిణి", "గర్భవతి", "బాలింత", "मातृ", "गर्भवती", "ಗರ್ಭಿಣಿ", "गरोदर", "கர்ப்பிணி", "ଗର୍ଭବତୀ", "ગર્ભવતી", "ਗਰਭਵਤੀ")) {
            return VoiceCommandResult.Navigate(
                "MATERNAL",
                reply(lang, "Opening Maternal & Postnatal Care.", "మాతృ సంరక్షణ విభాగాన్ని తెరుస్తున్నాను.", "मातृ एवं शिशु देखभाल खोल रही हूँ।", "ತಾಯಿ ಆರೈಕೆ ವಿಭಾಗ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "मातृ सेवा विभाग उघडत आहे.")
            )
        }
        if (containsAny(lower, "classroom", "teacher", "face", "taragati", "kaksha", "తరగతి", "ముఖ", "कक्षा", "फेस", "ತರಗತಿ", "ವರ್ಗ", "ಮುಖ", "वर्ग", "चेहरा", "வகுப்பு", "வகுப்பறை", "ଶ୍ରେଣୀ", "વર્ગ", "ਕਲਾਸ", "ਜਮਾਤ")) {
            return VoiceCommandResult.Navigate(
                "CLASSROOM",
                reply(lang, "Opening Pre-Primary Classroom & Face Attendance.", "ప్రీ-ప్రైమరీ తరగతి విభాగాన్ని తెరుస్తున్నాను.", "प्री-प्राइमरी कक्षा खोल रही हूँ।", "ತರಗತಿ ವಿಭಾಗ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "पूर्व-प्राथमिक वर्ग उघडत आहे.")
            )
        }
        if (containsAny(lower, "children", "kids", "register", "pillalu", "bacche", "bachche", "makkalu", "mule", "పిల్లలు", "बच्चे", "ಮಕ್ಕಳು", "मुले", "குழந்தைகள்", "ପିଲାମାନେ", "બાળકો", "ਬੱਚੇ")) {
            return VoiceCommandResult.Navigate(
                "CHILDREN",
                reply(lang, "Opening Children Directory.", "పిల్లల జాబితాను తెరుస్తున్నాను.", "बच्चों की सूची खोल रही हूँ।", "ಮಕ್ಕಳ ನೋಂದಣಿ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "बाल नोंदणी उघडत आहे.")
            )
        }
        if (containsAny(lower, "insight", "dashboard", "analytics", "visleshana", "విశ్లేషణ", "विश्लेषण", "ವಿಶ್ಲೇಷಣೆ", "தகவல்கள்", "ତଥ୍ୟ", "વિશ્લેષણ", "ਵਿਸ਼ਲੇਸ਼ਣ")) {
            return VoiceCommandResult.Navigate(
                "INSIGHTS",
                reply(lang, "Opening Centre Insights.", "కేంద్రం విశ్లేషణ తెరుస్తున్నాను.", "केंद्र विश्लेषण खोल रही हूँ।", "ಕೇಂದ್ರ ವಿಶ್ಲೇಷಣೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "केंद्र विश्लेषण उघडत आहे.")
            )
        }
        if (containsAny(lower, "today", "home", "nedu", "aaj", "indru", "నేడు", "ఈరోజు పని", "నేటి పని", "आज", "आजचे काम", "ಇಂದು", "ಇಂದಿನ ಕೆಲಸ", "ಇಂದಿನ ಕಾರ್ಯ", "இன்று", "இன்றைய வேலை", "இன்றைய பணி", "ଆଜି", "ଆଜିର କାମ", "આજ", "આજનું કામ", "ਅੱਜ", "ਅੱਜ ਦਾ ਕੰਮ")) {
            return VoiceCommandResult.Navigate(
                "TODAY",
                reply(lang, "Opening Today's Priorities.", "నేటి ప్రాధాన్యతలను తెరుస్తున్నాను.", "आज की प्राथमिकताएं खोल रही हूँ।", "ಇಂದಿನ ಆದ್ಯತೆ ತೆರೆಯಲಾಗುತ್ತಿದೆ.", "आजचे प्राधान्य उघडत आहे.")
            )
        }

        // 8. Search Fallback
        val searchTerm = clean.replace(Regex("(?i)\\b(search|find|open|show|record|profile|చేయండి|చూపించు|खोलें|दिखाएं|ತೆರೆಯಿರಿ|उघडा)\\b"), "").trim()
        return VoiceCommandResult.SearchQuery(
            searchTerm.ifBlank { clean },
            reply(lang, "Searching for '$searchTerm'.", "'$searchTerm' కోసం వెతుకుతున్నాను.", "'$searchTerm' खोज रही हूँ।", "'$searchTerm' ಹುಡುಕಲಾಗುತ್ತಿದೆ.", "'$searchTerm' शोधत आहे.")
        )
    }

    private fun matchChild(lower: String, children: List<ChildEntity>): ChildEntity? {
        return children.firstOrNull { child ->
            val key = child.name.lowercase()
            val aliases = multilingualAliases[key] ?: listOf(key)
            aliases.any { nameIn(lower, it) }
        }
    }

    /**
     * Latin-script names must stand alone ("Shiva" must not match "Shivani").
     * Indic-script names may be followed by a case ending ("రాజుకు"), so they match as a prefix of a word.
     */
    private fun nameIn(lower: String, alias: String): Boolean =
        if (alias.all { it.code < 128 }) Regex("(?<![a-z])" + Regex.escape(alias) + "(?![a-z])").containsMatchIn(lower)
        else lower.contains(alias)

    private fun matchPregnant(lower: String, list: List<PregnantWomanEntity>): PregnantWomanEntity? {
        return list.firstOrNull { woman ->
            val key = woman.name.lowercase()
            val aliases = multilingualAliases[key] ?: listOf(key)
            aliases.any { nameIn(lower, it) }
        }
    }

    private fun matchPostnatal(lower: String, list: List<PostnatalWomanEntity>): PostnatalWomanEntity? {
        return list.firstOrNull { woman ->
            val key = woman.name.lowercase()
            val aliases = multilingualAliases[key] ?: listOf(key)
            aliases.any { nameIn(lower, it) }
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }

    private fun reply(lang: Language, en: String, te: String, hi: String, kn: String, mr: String): String =
        when (lang) {
            Language.ENGLISH -> en
            Language.TELUGU -> te
            Language.HINDI -> hi
            Language.KANNADA -> kn
            Language.MARATHI -> mr
            Language.TAMIL, Language.ODIA, Language.GUJARATI, Language.PUNJABI -> en
        }
}
