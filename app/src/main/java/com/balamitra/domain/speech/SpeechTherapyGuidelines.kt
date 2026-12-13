package com.balamitra.domain.speech

import com.balamitra.core.model.Language

data class SpeechMilestoneCheck(
    val ageMonthsRange: String,
    val expectedMilestone: String,
    val redFlagIndicator: String
)

data class SpeechTherapyReferralGuideline(
    val ageYears: Int,
    val whenToReferSummary: String,
    val keyIndicators: List<String>,
    val anganwadiAction: String,
    val parentGuidance: String
)

object SpeechTherapyGuidelines {

    val ageMilestones: List<SpeechMilestoneCheck> = getAgeMilestones(Language.ENGLISH)

    fun getAgeMilestones(language: Language): List<SpeechMilestoneCheck> = when (language) {
        Language.TELUGU -> listOf(
            SpeechMilestoneCheck("12 - 18 నెలలు", "'బా-బా', 'దా-దా' వంటి శబ్దాలు చేయడం, పేరు పిలిస్తే చూడటం, వేలితో చూపించడం.", "12 నెలలకు శబ్దాలు చేయకపోవడం, 14 నెలలకు చూపించకపోవడం, పేరు పిలిచినా పలకకపోవడం."),
            SpeechMilestoneCheck("18 - 24 నెలలు", "6 నుండి 20 అర్థవంతమైన పదాలు ('అమ్మ', 'పాలు'), జంతువుల శబ్దాలు అనుకరించడం.", "18 నెలలకు 6 పదాల కంటే తక్కువ మాట్లాడటం, ముందు మాట్లాడిన పదాలు మర్చిపోవడం."),
            SpeechMilestoneCheck("2 - 3 ఏళ్ళు", "2 పదాలు కలిపి మాట్లాడటం ('అమ్మా రా'), సరళమైన 2 సూచనలు పాటించడం.", "2.5 ఏళ్ళకు 2 పదాలు కలపలేకపోవడం, ఏడుపు/సైగలతోనే చెప్పడం."),
            SpeechMilestoneCheck("3 - 4 ఏళ్ళు", "3-4 పదాల వాక్యాలు, 'ఎందుకు/ఏమిటి' అడగడం, 75% స్పష్టమైన మాటలు.", "6 నెలలకు పైగా నత్తి ఉండటం, మాటలు అస్పష్టంగా ఉండటం, నమలడంలో కష్టం."),
            SpeechMilestoneCheck("4 - 6 ఏళ్ళు", "పూర్తి కథలు/రైమ్స్ చెప్పడం, స్నేహితులతో మాట్లాడటం.", "వాక్యాలు కట్టలేకపోవడం, అక్షరాల శబ్దాలు వదిలేయడం, 2 సూచనలు పాటించలేకపోవడం.")
        )
        Language.HINDI -> listOf(
            SpeechMilestoneCheck("12 - 18 माह", "'बा-बा', 'दा-दा' बोलना, नाम पुकारने पर देखना, इशारे से दिखाना।", "12 माह तक बड़बड़ाहट न होना, 14 माह तक इशारा न करना, नाम पर प्रतिक्रिया न देना।"),
            SpeechMilestoneCheck("18 - 24 माह", "6 से 20 सार्थक शब्द ('माँ', 'दूध'), जानवरों की आवाज़ की नकल।", "18 माह तक 6 शब्दों से कम बोलना, ध्वनि की नकल न करना, सीखे शब्द भूल जाना।"),
            SpeechMilestoneCheck("2 - 3 वर्ष", "2 शब्द जोड़ना ('माँ आओ'), सरल 2 निर्देश पूरा करना।", "24-30 माह तक 2 शब्द न जोड़ पाना, केवल रोकर या उंगली से मांगना।"),
            SpeechMilestoneCheck("3 - 4 वर्ष", "3-4 शब्दों के वाक्य, 'क्यों/क्या' पूछना, 75% स्पष्ट बोली।", "6 माह से अधिक हकलाहट, अस्पष्ट बोली, चबाने/निगलने में कठिनाई।"),
            SpeechMilestoneCheck("4 - 6 वर्ष", "पूरी कहानी व कविता सुनाना, साथियों के साथ संवाद करना।", "वाक्य बनाने में कठिनाई, अक्षर छोड़ना, सामान्य 2 निर्देश न समझ पाना।")
        )
        Language.KANNADA -> listOf(
            SpeechMilestoneCheck("12 - 18 ತಿಂಗಳು", "'ಬಾ-ಬಾ' ಶಬ್ದಗಳು, ಹೆಸರಿಗೆ ಪ್ರತಿಕ್ರಿಯೆ, ಬೇಕಾದ್ದನ್ನು ತೋರಿಸುವುದು.", "12 ತಿಂಗಳಿಗೆ ಶಬ್ದವಿಲ್ಲದಿರುವುದು, 14 ತಿಂಗಳಿಗೆ ಸನ್ನೆ ಇಲ್ಲದಿರುವುದು."),
            SpeechMilestoneCheck("18 - 24 ತಿಂಗಳು", "6-20 ಅರ್ಥಪೂರ್ಣ ಪದಗಳು ('ಅಮ್ಮ', 'ಹಾಲು'), ಪ್ರಾಣಿಗಳ ಶಬ್ದ ಅನುಕರಣೆ.", "18 ತಿಂಗಳಿಗೆ 6 ಪದಗಳಿಗಿಂತ ಕಡಿಮೆ, ಕಲಿತ ಪದಗಳನ್ನು ಮರೆಯುವುದು."),
            SpeechMilestoneCheck("2 - 3 ವರ್ಷ", "2 ಪದ ಜೋಡಣೆ, ಸರಳ 2 ಸೂಚನೆ ಪಾಲನೆ.", "24-30 ತಿಂಗಳಿಗೆ 2 ಪದ ಸೇರಿಸಲಾಗದಿರುವುದು, ಕೇವಲ ಅಳು/ಸನ್ನೆ ಬಳಕೆ."),
            SpeechMilestoneCheck("3 - 4 ವರ್ಷ", "3-4 ಪದಗಳ ವಾಕ್ಯ, 'ಏಕೆ' ಪ್ರಶ್ನೆ, 75% ಸ್ಪಷ್ಟ ಮಾತು.", "6 ತಿಂಗಳಿಗಿಂತ ಹೆಚ್ಚು ಉಗ್ಗುವಿಕೆ, ಅಸ್ಪಷ್ಟ ಮಾತು, ನುಂಗಲು ಕಷ್ಟ."),
            SpeechMilestoneCheck("4 - 6 ವರ್ಷ", "ಸಂಪೂರ್ಣ ಕಥೆ ಹೇಳುವುದು, ಗೆಳೆಯರೊಂದಿಗೆ ಸಂಭಾಷಣೆ.", "ವಾಕ್ಯ ರಚನೆ ಕಷ್ಟ, ಅಕ್ಷರ ಬಿಡುವುದು, 2-ಹಂತದ ಸೂಚನೆ ಗ್ರಹಿಸದಿರುವುದು.")
        )
        Language.MARATHI -> listOf(
            SpeechMilestoneCheck("12 - 18 महिने", "'बा-बा' आवाज, नावाला प्रतिसाद, बोटाने दाखवणे.", "12 महिन्यांत बडबड नसणे, 14 महिन्यांत हावभाव नसणे."),
            SpeechMilestoneCheck("18 - 24 महिने", "6 ते 20 अर्थपूर्ण शब्द ('आई', 'दूध'), प्राण्यांचे आवाज.", "18 महिन्यांत 6 पेक्षा कमी शब्द, शिकलेले शब्द विसरणे."),
            SpeechMilestoneCheck("2 - 3 वर्षे", "2 शब्द जोडणे, साध्या 2 सूचना पाळणे.", "24-30 महिन्यांत 2 शब्द न जोडणे, फक्त रडणे किंवा खुणा करणे."),
            SpeechMilestoneCheck("3 - 4 वर्षे", "3-4 शब्दांची वाक्ये, 'का/काय' विचारणे, 75% स्पष्ट बोलणे.", "6 महिन्यांपेक्षा जास्त तोतरेपणा, अस्पष्ट वाचा, गिळण्यास त्रास."),
            SpeechMilestoneCheck("4 - 6 वर्षे", "संपूर्ण गोष्टी सांगणे, मित्रांसोबत गप्पा मारणे.", "वाक्ये न जमता येणे, अक्षरे गाळणे, 2 सूचना न समजणे.")
        )
        Language.TAMIL -> listOf(
            SpeechMilestoneCheck("12 - 18 மாதம்", "'பா-பா' மழலை ஒலி, பெயர் அழைத்தால் திரும்புதல், சுட்டிக்காட்டுதல்.", "12 மாதத்தில் மழலை இல்லாமை, பெயர் அழைக்கப் பதிலளிக்காமை."),
            SpeechMilestoneCheck("18 - 24 மாதம்", "6-20 அர்த்தமுள்ள சொற்கள் ('அம்மா', 'பால்'), ஒலிப் பின்பற்றல்.", "18 மாதத்தில் 6 சொற்களுக்குக் குறைவு, கற்ற சொற்களை மறத்தல்."),
            SpeechMilestoneCheck("2 - 3 வயது", "2 சொற்களை இணைத்தல், 2-படி கட்டளைகளைப் பின்பற்றல்.", "2.5 வயதிலும் 2 சொற்கள் சேர்க்க முடியாமை, சைகை மட்டுமே பயன்படுத்துதல்."),
            SpeechMilestoneCheck("3 - 4 வயது", "3-4 சொல் வாக்கியங்கள், 'ஏன்/என்ன' கேட்டல்.", "6 மாதத்திற்கு மேல் திக்கிப் பேசுதல், தெளிவற்ற பேச்சு, விழுங்க சிரமம்."),
            SpeechMilestoneCheck("4 - 6 வயது", "முழுக் கதை சொல்லுதல், நண்பர்களுடன் இயல்பான உரையாடல்.", "வாக்கியம் அமைக்கத் தடுமாற்றம், எழுத்துகளைத் தவிர்த்தல்.")
        )
        Language.ODIA -> listOf(
            SpeechMilestoneCheck("12 - 18 ମାସ", "'ବା-ବା' ଶବ୍ଦ କରିବା, ନାମ ଡାକିଲେ ଚାହିଁବା, ଇସାରା ଦେଖାଇବା।", "୧୨ ମାସରେ ଶବ୍ଦ ନ କରିବା, ନାମ ଡାକିଲେ ପ୍ରତିକ୍ରିୟା ନ ଦେବା।"),
            SpeechMilestoneCheck("18 - 24 ମାସ", "୬ ରୁ ୨୦ ଅର୍ଥପୂର୍ଣ୍ଣ ଶବ୍ଦ ('ମା', 'କ୍ଷୀର'), ପଶୁ ସ୍ୱର ନକଲ।", "୧୮ ମାସରେ ୬ ରୁ କମ୍ ଶବ୍ଦ, ଶିଖିଥିବା ଶବ୍ଦ ଭୁଲିଯିବା।"),
            SpeechMilestoneCheck("2 - 3 ବର୍ଷ", "୨ଟି ଶବ୍ଦ ଯୋଡ଼ିବା, ସହଜ ୨ଟି ନିର୍ଦ୍ଦେଶ ମାନିବା।", "୨.୫ ବର୍ଷରେ ୨ଟି ଶବ୍ଦ ନ ଯୋଡ଼ିପାରିବା, କେବଳ କାନ୍ଦ ବା ଇସାରା କରିବା।"),
            SpeechMilestoneCheck("3 - 4 ବର୍ଷ", "୩-୪ ଶବ୍ଦର ବାକ୍ୟ, 'କାହିଁକି/କଣ' ପଚାରିବା, ୭୫% ସ୍ପଷ୍ଟ କଥା।", "୬ ମାସରୁ ଅଧିକ ଥତମତ, ଅସ୍ପଷ୍ଟ କଥା, ଗିଳିବାରେ କଷ୍ଟ।"),
            SpeechMilestoneCheck("4 - 6 ବର୍ଷ", "ସମ୍ପୂର୍ଣ୍ଣ ଗପ କହିବା, ସାଥୀଙ୍କ ସହ କଥାବାର୍ତ୍ତା କରିବା।", "ବାକ୍ୟ ଗଠନରେ କଷ୍ଟ, ଅକ୍ଷର ଛାଡ଼ିବା, ୨ ନିର୍ଦ୍ଦେଶ ନ ବୁଝିବା।")
        )
        Language.GUJARATI -> listOf(
            SpeechMilestoneCheck("12 - 18 મહિના", "'બા-બા' અવાજ, નામ પર પ્રતિસાદ, આંગળીથી બતાવવું.", "12 મહિને અવાજ ન કરવો, નામ બોલાવતા પ્રતિસાદ ન આપવો."),
            SpeechMilestoneCheck("18 - 24 મહિના", "6 થી 20 અર્થપૂર્ણ શબ્દો ('મમ્મી', 'દૂધ'), પ્રાણીઓના અવાજની નકલ.", "18 મહિને 6 થી ઓછા શબ્દો, શીખેલા શબ્દો ભૂલી જવા."),
            SpeechMilestoneCheck("2 - 3 વર્ષ", "2 શબ્દો જોડવા, સરળ 2 સૂચનાઓનું પાલન.", "2.5 વર્ષે પણ 2 શબ્દો ન જોડી શકવું, માત્ર રડીને કે ઈશારાથી કહેવું."),
            SpeechMilestoneCheck("3 - 4 વર્ષ", "3-4 શબ્દોના વાક્યો, 'કેમ/શું' પૂછવું, 75% સ્પષ્ટ વાણી.", "6 મહિનાથી વધુ તોતડાવું, અસ્પષ્ટ બોલી, ગળવામાં મુશ્કેલી."),
            SpeechMilestoneCheck("4 - 6 વર્ષ", "આખી વાર્તા કહેવી, મિત્રો સાથે વાતચીત કરવી.", "વાક્ય બનાવવામાં મુશ્કેલી, અક્ષરો છોડવા, 2 સૂચના ન સમજવી.")
        )
        Language.PUNJABI -> listOf(
            SpeechMilestoneCheck("12 - 18 ਮਹੀਨੇ", "'ਬਾ-ਬਾ' ਬੋਲਣਾ, ਨਾਮ 'ਤੇ ਦੇਖਣਾ, ਉਂਗਲ ਨਾਲ ਇਸ਼ਾਰਾ ਕਰਨਾ।", "12 ਮਹੀਨੇ ਤੱਕ ਆਵਾਜ਼ ਨਾ ਕੱਢਣਾ, ਨਾਮ ਪੁਕਾਰਨ 'ਤੇ ਹੁੰਗਾਰਾ ਨਾ ਦੇਣਾ।"),
            SpeechMilestoneCheck("18 - 24 ਮਹੀਨੇ", "6 ਤੋਂ 20 ਸਾਰਥਕ ਸ਼ਬਦ ('ਮਾਂ', 'ਦੁੱਧ'), ਜਾਨਵਰਾਂ ਦੀ ਆਵਾਜ਼।", "18 ਮਹੀਨੇ ਤੱਕ 6 ਤੋਂ ਘੱਟ ਸ਼ਬਦ ਬੋਲਣਾ, ਸਿੱਖੇ ਸ਼ਬਦ ਭੁੱਲ ਜਾਣਾ।"),
            SpeechMilestoneCheck("2 - 3 ਸਾਲ", "2 ਸ਼ਬਦ ਜੋੜਨਾ, ਸੌਖੀਆਂ 2 ਹਦਾਇਤਾਂ ਮੰਨਣਾ।", "2.5 ਸਾਲ ਤੱਕ 2 ਸ਼ਬਦ ਨਾ ਜੋੜ ਸਕਣਾ, ਸਿਰਫ਼ ਰੋ ਕੇ ਜਾਂ ਇਸ਼ਾਰੇ ਨਾਲ ਦੱਸਣਾ।"),
            SpeechMilestoneCheck("3 - 4 ਸਾਲ", "3-4 ਸ਼ਬਦਾਂ ਦੇ ਵਾਕ, 'ਕਿਉਂ/ਕੀ' ਪੁੱਛਣਾ, 75% ਸਾਫ਼ ਬੋਲੀ।", "6 ਮਹੀਨਿਆਂ ਤੋਂ ਵੱਧ ਹਕਲਾਉਣਾ, ਅਸਪਸ਼ਟ ਬੋਲੀ, ਨਿਗਲਣ ਵਿੱਚ ਔਖ।"),
            SpeechMilestoneCheck("4 - 6 ਸਾਲ", "ਪੂਰੀ ਕਹਾਣੀ ਸੁਣਾਉਣਾ, ਸਾਥੀਆਂ ਨਾਲ ਗੱਲਬਾਤ ਕਰਨੀ।", "ਵਾਕ ਬਣਾਉਣ ਵਿੱਚ ਮੁਸ਼ਕਲ, ਅੱਖਰ ਛੱਡਣਾ, 2 ਹਦਾਇਤਾਂ ਨਾ ਸਮਝਣਾ।")
        )
        Language.ENGLISH -> listOf(
            SpeechMilestoneCheck("12 - 18 Months", "Babbles with melody ('ba-ba', 'da-da'), responds to name, points to show what they want.", "No babbling by 12 months, does not point/gesture by 14 months, no response to sound or name."),
            SpeechMilestoneCheck("18 - 24 Months", "Uses 6 to 20 single meaningful words ('Amma', 'Paalu', 'Gau'), imitates familiar animal sounds.", "Fewer than 6 spoken words by 18 months, does not imitate sounds or gestures, lost previously used words."),
            SpeechMilestoneCheck("2 - 3 Years", "Combines 2 words ('Mummy come', 'Pappu kaavali'), follows simple 2-step requests, 50% intelligible to family.", "Cannot put 2 words together by 24-30 months, relies only on pointing or crying to communicate, speaks in monotone."),
            SpeechMilestoneCheck("3 - 4 Years", "Uses 3-4 word sentences, asks 'Why?' and 'What?', talks about daily activities, speech is 75% intelligible.", "Persistent stuttering/hesitation lasting >6 months, very unclear speech (unintelligible to strangers), difficulty chewing or swallowing."),
            SpeechMilestoneCheck("4 - 6 Years", "Speaks in full narrative sentences, recounts simple rhymes and stories, social conversation with peers.", "Struggles to formulate sentences, severe sound omissions (e.g. dropping start or end consonants), unable to follow routine 2-step verbal instructions.")
        )
    }

    fun getReferralGuidance(ageYears: Int, language: Language): SpeechTherapyReferralGuideline {
        return when (language) {
            Language.TELUGU -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 నెలల లోపు 6 అర్థవంతమైన పదాలు పలకలేకపోయినా, పేరు పిలిచినా స్పందించకపోయినా స్పీచ్ థెరపీ / వినికిడి పరీక్ష అవసరం.",
                    listOf("పేరు పిలిచినా తల తిప్పకపోవడం (వినికిడి పరీక్ష అవసరం)", "18 నెలలు దాటినా సైగలు/ఏడుపుతోనే చెప్పడం", "జంతువుల శబ్దాలు అనుకరించలేకపోవడం", "నమలడం లేదా మింగడంలో కష్టం"),
                    "కేంద్రంలో రోజువారీ రైమ్స్ మరియు కంటి పరిచయంతో ఆటలు ఆడించండి. ANM / RBSK బృందానికి నివేదించండి.",
                    "ఇంట్లో మొబైల్ స్క్రీన్ తగ్గించి రోజూ కనీసం 20 నిమిషాలు స్పష్టంగా మాట్లాడించండి."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 ఏళ్ళకు రెండు పదాలు కలిపి మాట్లాడలేకపోయినా లేదా 6 నెలలకు పైగా నత్తి ఉన్నా నిపుణులను సంప్రదించాలి.",
                    listOf("సరళమైన 2 సూచనలను అర్థం చేసుకోలేకపోవడం", "బయటి వారికి మాటలు 50% కంటే తక్కువ అర్థం కావడం", "మాటలలో తీవ్రమైన తడబాటు", "తోటి పిల్లలతో కలవకపోవడం"),
                    "చిత్రపటాలతో ప్రశ్న-జవాబుల ఆటలు ఆడించండి. PHC / DEIC స్పీచ్ థెరపిస్ట్‌కు రిఫర్ చేయండి.",
                    "బిడ్డ తడబడినప్పుడు తొందరపడకుండా ఓపికగా విని చిన్న వాక్యాలలో మాట్లాడండి."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 ఏళ్ళ పిల్లలు చిన్న కథలు చెప్పలేకపోయినా లేదా అక్షర శబ్దాలు సరిగా పలకకపోయినా స్పీచ్ సపోర్ట్ అవసరం.",
                    listOf("పూర్తి వాక్యాలలో భావాలు చెప్పలేకపోవడం", "మొదటి/చివరి అక్షర శబ్దాలు వదిలేయడం", "తోటి పిల్లలతో సంభాషణలో ఇబ్బంది"),
                    "పలకపై బొమ్మలతో కథలు చెప్పించండి. బడిలో చేరే ముందు DEIC వద్ద పరీక్ష చేయించండి.",
                    "రాత్రి పడుకునే ముందు కథలు చెప్పి బిడ్డను సొంత మాటల్లో ముగింపు చెప్పమనండి."
                )
            }
            Language.HINDI -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "यदि 18-24 महीने तक बच्चा 6 से कम शब्द बोलता है या नाम पुकारने पर मुड़ता नहीं है, तो स्पीच थेरेपी व श्रवण जांच जरूरी है।",
                    listOf("नाम पुकारने पर प्रतिक्रिया न देना (श्रवण जांच जरूरी)", "18 माह बाद भी केवल रोने या इशारों से संवाद", "सरल ध्वनियों की नकल न करना", "चबाने या निगलने में कठिनाई"),
                    "आंखों से संपर्क बनाकर बालगीत सुनाएं। RBSK टीम को सूचित करें।",
                    "मोबाइल स्क्रीन बिल्कुल बंद करें और दिन में 20 मिनट आमने-सामने बातचीत करें।"
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 वर्ष में यदि बच्चा दो शब्द जोड़कर न बोले या 6 माह से अधिक हकलाहट रहे, तो विशेषज्ञ से सलाह लें।",
                    listOf("2-चरणीय निर्देश समझने में असमर्थता", "बाहरी लोगों को 50% से कम बात समझ आना", "बोलने में लगातार झिझक या हकलाहट", "साथियों से संवाद में संकोच"),
                    "चित्र-कार्ड से संवाद कराएं। PHC या DEIC स्पीच थेरेपिस्ट के पास रेफर करें।",
                    "बच्चे के बोलते समय बीच में न टोकें, स्वयं शांत व छोटे वाक्यों में बोलें।"
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 वर्ष के बच्चे यदि वाक्यों में अपनी बात न कह पाएं तो स्कूल से पूर्व स्पीच सपोर्ट आवश्यक है।",
                    listOf("सरल कहानी वाक्यों में न सुना पाना", "अक्षरों का अधूरा उच्चारण", "साथियों से संवाद शुरू करने में हिचकिचाहट"),
                    "चित्रों से कहानी बनवाएं और विद्यालय प्रवेश पूर्व DEIC जांच कराएं।",
                    "रात में छोटी कहानियां सुनाकर बच्चे से अपने शब्दों में दोहराने को कहें।"
                )
            }
            Language.KANNADA -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 ತಿಂಗಳಲ್ಲಿ 6 ಪದಗಳಿಗಿಂತ ಕಡಿಮೆ ಮಾತನಾಡಿದರೆ ಅಥವಾ ಹೆಸರಿಗೆ ಪ್ರತಿಕ್ರಿಯಿಸದಿದ್ದರೆ ಸ್ಪೀಚ್/ಶ್ರವಣ ತಪಾಸಣೆ ಅಗತ್ಯ.",
                    listOf("ಹೆಸರು ಕರೆದಾಗ ತಿರುಗಿ ನೋಡದಿರುವುದು", "18 ತಿಂಗಳ ನಂತರವೂ ಸನ್ನೆ/ಅಳುವಿನ ಮೂಲಕ ಮಾತ್ರ ಸಂವಹನ", "ಪ್ರಾಣಿಗಳ ಶಬ್ದ ಅನುಕರಿಸದಿರುವುದು", "ಅಗಿಯಲು ಅಥವಾ ನುಂಗಲು ತೊಂದರೆ"),
                    "ಕಣ್ಣಿನ ಸಂಪರ್ಕದೊಂದಿಗೆ ಹಾಡುಗಳನ್ನು ಹೇಳಿಕೊಡಿ. RBSK ವೈದ್ಯಕೀಯ ತಂಡಕ್ಕೆ ತಿಳಿಸಿ.",
                    "ಮೊಬೈಲ್ ಪರದೆಯನ್ನು ನಿಲ್ಲಿಸಿ ದಿನಕ್ಕೆ 20 ನಿಮಿಷ ಮಗುವಿನೊಂದಿಗೆ ನೇರವಾಗಿ ಮಾತನಾಡಿ."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 ವರ್ಷದಲ್ಲಿ 2 ಪದ ಸೇರಿಸದಿದ್ದರೆ ಅಥವಾ 6 ತಿಂಗಳಿಗಿಂತ ಹೆಚ್ಚು ಉಗ್ಗಿದರೆ ತಜ್ಞರ ಸಲಹೆ ಪಡೆಯಿರಿ.",
                    listOf("2-ಹಂತದ ಸೂಚನೆ ಅರ್ಥವಾಗದಿರುವುದು", "ಹೊರಗಿನವರಿಗೆ ಮಾತು ಅಸ್ಪಷ್ಟವಾಗಿರುವುದು", "ಮಾತಿನಲ್ಲಿ ತೀವ್ರ ಹಿಂಜರಿಕೆ/ಉಗ್ಗುವಿಕೆ", "ಗೆಳೆಯರೊಂದಿಗೆ ಬೆರೆಯದಿರುವುದು"),
                    "ಚಿತ್ರ ಕಾರ್ಡ್‌ಗಳೊಂದಿಗೆ ಆಟ ಆಡಿಸಿ. PHC / DEIC ಸ್ಪೀಚ್ ಥೆರಪಿಸ್ಟ್‌ಗೆ ರೆಫರ್ ಮಾಡಿ.",
                    "ಮಗು ಮಾತನಾಡುವಾಗ ಮಧ್ಯೆ ತಡೆಯಬೇಡಿ; ನಿಧಾನವಾಗಿ ಸಣ್ಣ ವಾಕ್ಯಗಳಲ್ಲಿ ಮಾತನಾಡಿ."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 ವರ್ಷದ ಮಕ್ಕಳು ಕಥೆ ಹೇಳಲು ತೊಂದರೆ ಪಟ್ಟರೆ ಶಾಲಾಪೂರ್ವ ಸ್ಪೀಚ್ ಬೆಂಬಲ ಅಗತ್ಯ.",
                    listOf("ಸಣ್ಣ ಕಥೆಯನ್ನು ವಾಕ್ಯಗಳಲ್ಲಿ ಹೇಳಲಾಗದಿರುವುದು", "ಅಕ್ಷರದ ಶಬ್ದಗಳನ್ನು ಬಿಡುವುದು", "ಗೆಳೆಯರೊಂದಿಗೆ ಸಂಭಾಷಿಸಲು ಸಂಕೋಚ"),
                    "ಚಿತ್ರಗಳೊಂದಿಗೆ ಕಥೆ ರಚಿಸಿ ಮತ್ತು ಶಾಲೆಗೆ ಸೇರುವ ಮುನ್ನ DEIC ತಪಾಸಣೆ ಮಾಡಿಸಿ.",
                    "ಪ್ರತಿ ರಾತ್ರಿ ಕಥೆ ಹೇಳಿ ಮಗುವಿನ ಮಾತುಗಳಲ್ಲಿ ಮುಂದೇನಾಗುತ್ತದೆ ಎಂದು ಕೇಳಿ."
                )
            }
            Language.MARATHI -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 महिन्यांत 6 पेक्षा कमी शब्द बोलल्यास किंवा नावाला प्रतिसाद न दिल्यास स्पीच व श्रवण तपासणी आवश्यक आहे.",
                    listOf("नाव हाक मारल्यावर वळून न पाहणे", "18 महिन्यांनंतरही फक्त खुणा किंवा रडणे", "ओळखीचे आवाज अनुकरण न करणे", "चावण्यास किंवा गिळण्यास त्रास"),
                    "डोळ्यांत पाहून बडबडगीते घ्या. RBSK टीमकडे पाठवा.",
                    "मोबाईल स्क्रीन पूर्ण बंद करा आणि दररोज 20 मिनिटे समोरासमोर संवाद साधा."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 वर्षांत 2 शब्द जोडता न आल्यास किंवा 6 महिन्यांपेक्षा जास्त तोतरेपणा राहिल्यास तज्ज्ञांना दाखवा.",
                    listOf("दोन सूचना न समजणे", "इतरांना 50% पेक्षा कमी बोलणे समजणे", "बोलताना ताण किंवा अडखळणे", "मित्रांपासून दूर राहणे"),
                    "चित्र कार्ड वापरून संवाद खेळा. PHC / DEIC स्पीच थेरपिस्टकडे संदर्भ द्या.",
                    "मूल बोलत असताना मध्येच तोडू नका; शांतपणे लहान वाक्यांत बोला."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 वर्षांच्या मुलाला गोष्ट सांगण्यात किंवा उच्चारात अडचण असल्यास शाळेपूर्वी स्पीच मदत आवश्यक आहे.",
                    listOf("क्रमवार घटना सांगता न येणे", "सुरुवातीचे/शेवटचे अक्षर गाळणे", "मित्रांशी बोलण्यास संकोच"),
                    "चित्रांवरून गोष्टी बनवा आणि शाळा प्रवेशापूर्वी DEIC तपासणी करा.",
                    "दररोज रात्री गोष्टी सांगून पुढचे मूल स्वतःच्या शब्दांत सांगायला सांगा."
                )
            }
            Language.TAMIL -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 மாதத்தில் 6 சொற்களுக்குக் குறைவாகப் பேசினாலோ பெயருக்குப் பதிலளிக்காவிட்டாலோ பேச்சு & செவித்திறன் பரிசோதனை அவசியம்.",
                    listOf("பெயர் அழைத்தால் திரும்பிப் பார்க்காமை", "18 மாதத்திற்குப் பிறகும் சைகை/அழுகை மட்டுமே", "பழக்கமான ஒலிகளைப் பின்பற்றாமை", "மென்று விழுங்குவதில் சிரமம்"),
                    "கண் தொடர்புடன் பாடல்கள் பாடுங்கள். RBSK மருத்துவக் குழுவிற்குத் தெரிவிக்கவும்.",
                    "மொபைல் திரையைத் தவிர்த்து தினமும் 20 நிமிடம் நேருக்கு நேர் பேசவும்."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 வயதில் 2 சொற்கள் சேர்க்க முடியாவிட்டாலோ 6 மாதத்திற்கு மேல் திக்கினால் பேச்சுப் பயிற்சி நிபுணரை அணுகவும்.",
                    listOf("2-படி கட்டளைகளைப் புரிந்துகொள்ளத் தடுமாற்றம்", "பிறருக்குப் பேச்சு 50% கூட புரியாமை", "பேசும்போது அதிக சிரமம் அல்லது திக்கல்", "நண்பர்களுடன் பழகத் தயக்கம்"),
                    "பட அட்டைகள் மூலம் பேசும் விளையாட்டு நடத்தவும். PHC / DEIC க்கு பரிந்துரைக்கவும்.",
                    "குழந்தை பேசும்போது இடைமறிக்காமல் பொறுமையாகக் கேட்டு மெதுவாகப் பேசுங்கள்."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 வயதுக் குழந்தை கதை சொல்லவோ எழுத்து ஒலிகளைத் தெளிவாகப் பேசவோ முடியாவிட்டால் பேச்சு உதவி தேவை.",
                    listOf("சிறு நிகழ்வை வரிசையாகக் கூற முடியாமை", "சொற்களின் ஒலிகளைத் தவிர்த்தல்", "சக மாணவர்களுடன் உரையாடத் தயக்கம்"),
                    "படங்களைக் கொண்டு கதை உருவாக்கவும்; பள்ளி சேர்க்கைக்கு முன் DEIC சோதனை செய்க.",
                    "இரவில் கதைகள் சொல்லி 'அடுத்து என்ன நடக்கும்?' எனக் கேளுங்கள்."
                )
            }
            Language.ODIA -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "୧୮-୨୪ ମାସରେ ୬ରୁ କମ୍ ଶବ୍ଦ କହିଲେ ବା ନାମ ଡାକିଲେ ନ ଚାହିଁଲେ ସ୍ପିଚ୍ ଓ ଶ୍ରବଣ ଯାଞ୍ଚ ଆବଶ୍ୟକ।",
                    listOf("ନାମ ଡାକିଲେ ମୁଣ୍ଡ ନ ବୁଲାଇବା", "୧୮ ମାସ ପରେ ବି କେବଳ କାନ୍ଦ ବା ଇସାରା", "ଶବ୍ଦ ନକଲ ନ କରିପାରିବା", "ଚୋବାଇବା ବା ଗିଳିବାରେ କଷ୍ଟ"),
                    "ଆଖି ସହ ଆଖି ମିଳାଇ ଗୀତ ଶୁଣାନ୍ତୁ। RBSK ଟିମ୍‌କୁ ଜଣାନ୍ତୁ।",
                    "ମୋବାଇଲ୍ ସ୍କ୍ରିନ୍ ବନ୍ଦ କରି ଦିନକୁ ୨୦ ମିନିଟ୍ ସିଧାସଳଖ କଥା ହୁଅନ୍ତୁ।"
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "୩-୪ ବର୍ଷରେ ୨ଟି ଶବ୍ଦ ଯୋଡ଼ି ନ ପାରିଲେ ବା ୬ ମାସରୁ ଅଧିକ ଥତମତ ରହିଲେ ବିଶେଷଜ୍ଞଙ୍କୁ ଦେଖାନ୍ତୁ।",
                    listOf("୨-ପର୍ଯ୍ୟାୟ ନିର୍ଦ୍ଦେଶ ନ ବୁଝିବା", "ବାହାର ଲୋକଙ୍କୁ ୫୦% କଥା ନ ବୁଝାପଡ଼ିବା", "କଥା କହିବାରେ ଅସୁବିଧା ବା ଥତମତ", "ସାଥୀମାନଙ୍କ ସହ ମିଶି ନ ପାରିବା"),
                    "ଚିତ୍ର କାର୍ଡ ଖେଳ କରାନ୍ତୁ। PHC / DEIC ସ୍ପିଚ୍ ଥେରାପିଷ୍ଟଙ୍କୁ ରେଫର୍ କରନ୍ତୁ।",
                    "ଶିଶୁ କହିବାବେଳେ ମଝିରେ ଅଟକାନ୍ତୁ ନାହିଁ, ଧୀରେ ଓ ସ୍ପଷ୍ଟ କଥା କୁହନ୍ତୁ।"
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "୫-୬ ବର୍ଷର ଶିଶୁ ଗପ କହି ନ ପାରିଲେ ବା ଉଚ୍ଚାରଣ ଅସ୍ପଷ୍ଟ ହେଲେ ସ୍ପିଚ୍ ସହାୟତା ଦରକାର।",
                    listOf("ସହଜ ଘଟଣା କ୍ରମରେ ନ କହିପାରିବା", "ଅକ୍ଷରର ଧ୍ୱନି ଛାଡ଼ିଦେବା", "ସାଥୀଙ୍କ ସହ କଥାବାର୍ତ୍ତାରେ ସଙ୍କୋଚ"),
                    "ଚିତ୍ର ସାହାଯ୍ୟରେ ଗପ ତିଆରି କରାନ୍ତୁ ଓ ସ୍କୁଲ ପୂର୍ବରୁ DEIC ଯାଞ୍ଚ କରାନ୍ତୁ।",
                    "ରାତିରେ ଗପ ଶୁଣାଇ ଶିଶୁକୁ ନିଜ ଶବ୍ଦରେ କହିବାକୁ ଉତ୍ସାହିତ କରନ୍ତୁ।"
                )
            }
            Language.GUJARATI -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 મહિનામાં 6 થી ઓછા શબ્દો બોલે કે નામ બોલાવતા ન જુએ તો સ્પીચ અને શ્રવણ તપાસ જરૂરી છે.",
                    listOf("નામ બોલાવતા પ્રતિસાદ ન આપવો", "18 મહિના પછી પણ ફક્ત રડવું કે ઈશારા", "પ્રાણીઓના અવાજની નકલ ન કરવી", "ચાવવા કે ગળવામાં તકલીફ"),
                    "આંખમાં આંખ મિલાવીને બાળગીત ગવડાવો. RBSK ટીમને જાણ કરો.",
                    "મોબાઇલ સ્ક્રીન બંધ કરી દરરોજ 20 મિનિટ સામસામે વાતચીત કરો."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 વર્ષે 2 શબ્દો ન જોડે કે 6 મહિનાથી વધુ તોતડાય તો નિષ્ણાતની સલાહ લો.",
                    listOf("2 સૂચનાઓ ન સમજવી", "બહારના લોકોને 50% થી ઓછું સમજાવું", "બોલતી વખતે તાણ કે તોતડાવું", "મિત્રો સાથે ન ભળવું"),
                    "ચિત્ર કાર્ડ વડે વાતચીત કરાવો. PHC / DEIC સ્પીચ થેરાપિસ્ટ પાસે મોકલો.",
                    "બાળક બોલે ત્યારે વચ્ચે ન અટકાવો; શાંતિથી નાના વાક્યોમાં બોલો."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 વર્ષનું બાળક વાર્તા ન કહી શકે કે અક્ષરો સ્પષ્ટ ન બોલે તો શાળા પહેલા સ્પીચ મદદ જરૂરી છે.",
                    listOf("ક્રમબદ્ધ ઘટના ન કહી શકવી", "શબ્દોના અક્ષરો છોડી દેવા", "મિત્રો સાથે વાતચીતમાં ખચકાટ"),
                    "ચિત્રો પરથી વાર્તા બનાવડાવો અને શાળા પહેલા DEIC તપાસ કરાવો.",
                    "રાત્રે વાર્તા સંભળાવી બાળકને પૂછો 'પછી શું થશે?'."
                )
            }
            Language.PUNJABI -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "18-24 ਮਹੀਨਿਆਂ ਵਿੱਚ 6 ਤੋਂ ਘੱਟ ਸ਼ਬਦ ਬੋਲਣ ਜਾਂ ਨਾਮ ਪੁਕਾਰਨ 'ਤੇ ਨਾ ਮੁੜਨ 'ਤੇ ਸਪੀਚ ਤੇ ਸੁਣਨ ਦੀ ਜਾਂਚ ਜ਼ਰੂਰੀ ਹੈ।",
                    listOf("ਨਾਮ ਲੈਣ 'ਤੇ ਹੁੰਗਾਰਾ ਨਾ ਦੇਣਾ", "18 ਮਹੀਨਿਆਂ ਬਾਅਦ ਵੀ ਸਿਰਫ਼ ਇਸ਼ਾਰੇ ਜਾਂ ਰੋਣਾ", "ਆਵਾਜ਼ਾਂ ਦੀ ਨਕਲ ਨਾ ਕਰਨੀ", "ਚਬਾਉਣ ਜਾਂ ਨਿਗਲਣ ਵਿੱਚ ਔਖ"),
                    "ਅੱਖਾਂ ਮਿਲਾ ਕੇ ਲੋਰੀਆਂ ਤੇ ਗੀਤ ਸੁਣਾਓ। RBSK ਟੀਮ ਨੂੰ ਸੂਚਿਤ ਕਰੋ।",
                    "ਮੋਬਾਈਲ ਸਕ੍ਰੀਨ ਬੰਦ ਕਰਕੇ ਰੋਜ਼ 20 ਮਿੰਟ ਆਹਮੋ-ਸਾਹਮਣੇ ਗੱਲ ਕਰੋ।"
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "3-4 ਸਾਲ ਵਿੱਚ 2 ਸ਼ਬਦ ਨਾ ਜੋੜਨ ਜਾਂ 6 ਮਹੀਨਿਆਂ ਤੋਂ ਵੱਧ ਹਕਲਾਉਣ 'ਤੇ ਮਾਹਿਰ ਨੂੰ ਦਿਖਾਓ।",
                    listOf("2-ਪੜਾਵੀ ਹਦਾਇਤਾਂ ਨਾ ਸਮਝਣੀਆਂ", "ਬਾਹਰਲੇ ਲੋਕਾਂ ਨੂੰ 50% ਤੋਂ ਘੱਟ ਸਮਝ ਆਉਣਾ", "ਬੋਲਣ ਵਿੱਚ ਰੁਕਾਵਟ ਜਾਂ ਹਕਲਾਹਟ", "ਸਾਥੀਆਂ ਨਾਲ ਨਾ ਰਲਣਾ"),
                    "ਤਸਵੀਰ ਕਾਰਡਾਂ ਨਾਲ ਗੱਲਬਾਤ ਕਰਵਾਓ। PHC / DEIC ਸਪੀਚ ਥੈਰੇਪਿਸਟ ਕੋਲ ਭੇਜੋ।",
                    "ਬੱਚੇ ਦੇ ਬੋਲਦੇ ਸਮੇਂ ਵਿੱਚ ਨਾ ਟੋਕੋ; ਹੌਲੀ ਤੇ ਛੋਟੇ ਵਾਕਾਂ ਵਿੱਚ ਬੋਲੋ।"
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears,
                    "5-6 ਸਾਲ ਦੇ ਬੱਚੇ ਜੇ ਕਹਾਣੀ ਨਾ ਸੁਣਾ ਸਕਣ ਜਾਂ ਅੱਖਰ ਛੱਡਣ ਤਾਂ ਸਕੂਲ ਤੋਂ ਪਹਿਲਾਂ ਸਪੀਚ ਮਦਦ ਜ਼ਰੂਰੀ ਹੈ।",
                    listOf("ਸਿੱਧੀ ਘਟਨਾ ਨੂੰ ਕ੍ਰਮ ਵਿੱਚ ਨਾ ਦੱਸ ਸਕਣਾ", "ਅੱਖਰਾਂ ਦੀਆਂ ਆਵਾਜ਼ਾਂ ਛੱਡਣੀਆਂ", "ਸਾਥੀਆਂ ਨਾਲ ਗੱਲਬਾਤ ਸ਼ੁਰੂ ਕਰਨ ਵਿੱਚ ਝਿਜਕ"),
                    "ਤਸਵੀਰਾਂ ਰਾਹੀਂ ਕਹਾਣੀ ਬਣਾਉਣ ਦਾ ਅਭਿਆਸ ਕਰਵਾਓ ਤੇ DEIC ਜਾਂਚ ਕਰਵਾਓ।",
                    "ਰਾਤ ਨੂੰ ਕਹਾਣੀ ਸੁਣਾ ਕੇ ਪੁੱਛੋ 'ਤੁਹਾਡੇ ਖ਼ਿਆਲ ਵਿੱਚ ਅੱਗੇ ਕੀ ਹੋਵੇਗਾ?'"
                )
            }
            Language.ENGLISH -> when {
                ageYears <= 2 -> SpeechTherapyReferralGuideline(
                    ageYears = ageYears,
                    whenToReferSummary = "Speech-Language Pathology (SLP) screening is recommended if an 18-24 month child uses fewer than 6 words or does not orient to their name.",
                    keyIndicators = listOf(
                        "Does not turn head when name is called (requires hearing screening first)",
                        "Relies solely on gestures or crying to communicate needs past 18 months",
                        "Does not imitate familiar animal sounds or speech inflections",
                        "Noticeable difficulty with oral motor tasks (chewing or swallowing soft foods)"
                    ),
                    anganwadiAction = "Conduct daily face-to-face nursery rhymes with direct eye contact. Escalate to the RBSK (Rashtriya Bal Swasthya Karyakram) mobile medical team if unaddressed.",
                    parentGuidance = "Eliminate passive mobile screen exposure completely; engage in at least 20 minutes of responsive, interactive talk every day."
                )
                ageYears in 3..4 -> SpeechTherapyReferralGuideline(
                    ageYears = ageYears,
                    whenToReferSummary = "Refer for speech therapy evaluation if a 3-4 year old cannot combine 2-3 words into phrases, or if dysfluency (stuttering) persists beyond 6 months.",
                    keyIndicators = listOf(
                        "Struggles to process routine 2-step verbal instructions without visual cues",
                        "Speech is less than 50-75% intelligible to unfamiliar listeners",
                        "Noticeable struggle, facial tension, or repetitions during speech production",
                        "Withdraws from peer interactions due to communication frustration"
                    ),
                    anganwadiAction = "Use concrete visual picture prompts during circle time. Formulate an observational referral for the District Early Intervention Centre (DEIC) speech therapist.",
                    parentGuidance = "Never interrupt or complete sentences for the child. Speak slowly, model unhurried speech, and maintain positive emotional warmth."
                )
                else -> SpeechTherapyReferralGuideline(
                    ageYears = ageYears,
                    whenToReferSummary = "Children aged 5-6 requiring speech therapy typically show significant phonological sound omissions or difficulty organizing thoughts into basic narratives.",
                    keyIndicators = listOf(
                        "Unable to tell a simple sequential 3-part event (what happened first, next)",
                        "Consistent sound substitutions or omissions (e.g. dropping initial or final consonants)",
                        "Difficulty sustaining conversational turns with classroom peers"
                    ),
                    anganwadiAction = "Engage in story card sequencing with physical objects. Ensure multidisciplinary school-readiness screening at the local PHC/DEIC.",
                    parentGuidance = "Read picture storybooks together nightly; prompt open-ended questions like 'What do you think will happen next?'"
                )
            }
        }
    }
}
