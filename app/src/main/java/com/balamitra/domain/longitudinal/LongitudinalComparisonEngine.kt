package com.balamitra.domain.longitudinal

import com.balamitra.core.model.ActivityOutcome
import com.balamitra.core.model.GrowthStatus
import com.balamitra.core.model.Language
import com.balamitra.core.model.WhatChangedResult
import com.balamitra.data.local.ActivityAttemptEntity
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.DevelopmentObservationEntity
import com.balamitra.data.local.GrowthObservationEntity
import com.balamitra.domain.growth.GrowthEngine
import java.util.Locale

object LongitudinalComparisonEngine {

    fun compareObservations(
        child: ChildEntity,
        growthHistory: List<GrowthObservationEntity>,
        developmentHistory: List<DevelopmentObservationEntity>,
        recentAttempts: List<ActivityAttemptEntity>,
        language: Language = Language.ENGLISH
    ): WhatChangedResult {
        val latestGrowth = growthHistory.firstOrNull()
        val previousGrowth = growthHistory.getOrNull(1)
        val growthTrajectory = if (latestGrowth != null) {
            GrowthEngine.evaluateTrajectory(latestGrowth.weightKg, previousGrowth?.weightKg)
        } else {
            GrowthStatus.STABLE
        }

        val growthDelta = if (latestGrowth != null && previousGrowth != null) {
            val delta = latestGrowth.weightKg - previousGrowth.weightKg
            val sign = if (delta >= 0) "+" else ""
            val dFmt = String.format(Locale.US, "%.1f", delta)
            when (language) {
                Language.TELUGU -> "${sign}$dFmt కిలో (${previousGrowth.weightKg} → ${latestGrowth.weightKg} కిలో)"
                Language.HINDI -> "${sign}$dFmt किग्रा (${previousGrowth.weightKg} → ${latestGrowth.weightKg} किग्रा)"
                Language.KANNADA -> "${sign}$dFmt ಕೆಜಿ (${previousGrowth.weightKg} → ${latestGrowth.weightKg} ಕೆಜಿ)"
                Language.MARATHI -> "${sign}$dFmt किलो (${previousGrowth.weightKg} → ${latestGrowth.weightKg} किलो)"
                Language.TAMIL -> "${sign}$dFmt கிலோ (${previousGrowth.weightKg} → ${latestGrowth.weightKg} கிலோ)"
                Language.ODIA -> "${sign}$dFmt କି.ଗ୍ରା (${previousGrowth.weightKg} → ${latestGrowth.weightKg} କି.ଗ୍ରା)"
                Language.GUJARATI -> "${sign}$dFmt કિગ્રા (${previousGrowth.weightKg} → ${latestGrowth.weightKg} કિગ્રા)"
                Language.PUNJABI -> "${sign}$dFmt ਕਿਲੋ (${previousGrowth.weightKg} → ${latestGrowth.weightKg} ਕਿਲੋ)"
                Language.ENGLISH -> "${sign}$dFmt kg (${previousGrowth.weightKg} kg → ${latestGrowth.weightKg} kg)"
            }
        } else if (latestGrowth != null) {
            when (language) {
                Language.TELUGU -> "${latestGrowth.weightKg} కిలో (ప్రస్తుత బేస్‌లైన్)"
                Language.HINDI -> "${latestGrowth.weightKg} किग्रा (वर्तमान आधार रेखा)"
                Language.KANNADA -> "${latestGrowth.weightKg} ಕೆಜಿ (ಪ್ರಸ್ತುತ ಮಟ್ಟ)"
                Language.MARATHI -> "${latestGrowth.weightKg} किलो (सध्याची नोंद)"
                Language.TAMIL -> "${latestGrowth.weightKg} கிலோ (தற்போதைய அளவு)"
                Language.ODIA -> "${latestGrowth.weightKg} କି.ଗ୍ରା (ବର୍ତ୍ତମାନର ଆଧାର)"
                Language.GUJARATI -> "${latestGrowth.weightKg} કિગ્રા (હાલનું માપ)"
                Language.PUNJABI -> "${latestGrowth.weightKg} ਕਿਲੋ (ਮੌਜੂਦਾ ਪੱਧਰ)"
                Language.ENGLISH -> "${latestGrowth.weightKg} kg (Current baseline)"
            }
        } else {
            when (language) {
                Language.TELUGU -> "ఇంకా కొలతలు నమోదు కాలేదు"
                Language.HINDI -> "अभी तक कोई माप दर्ज नहीं है"
                Language.KANNADA -> "ಇನ್ನೂ ಅಳತೆ ದಾಖಲಾಗಿಲ್ಲ"
                Language.MARATHI -> "अद्याप मोजमाप नोंदवलेले नाही"
                Language.TAMIL -> "இதுவரை அளவீடுகள் பதிவு இல்லை"
                Language.ODIA -> "ଏପର୍ଯ୍ୟନ୍ତ କୌଣସି ମାପ ପଞ୍ଜୀକୃତ ହୋଇନାହିଁ"
                Language.GUJARATI -> "હજી સુધી કોઈ માપ નોંધાયું નથી"
                Language.PUNJABI -> "ਅਜੇ ਤੱਕ ਕੋਈ ਮਾਪ ਦਰਜ ਨਹੀਂ"
                Language.ENGLISH -> "No measurements recorded yet"
            }
        }

        val participationNotes = mutableListOf<String>()
        val areasNeedingSupport = mutableListOf<String>()
        val followUps = developmentHistory.filter { it.needsFollowUp }
        val lastAttempt = recentAttempts.firstOrNull()

        when (language) {
            Language.TELUGU -> {
                participationNotes.add("ఇటీవలి పరిశీలన: రంగులను గుర్తించారు మరియు వస్తువులతో ఆసక్తిగా పాల్గొన్నారు.")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("ఇటీవలి ఆటను స్వతంత్రంగా ఉత్సాహంగా పూర్తి చేశారు.")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("వరుస సూచనలను అర్థం చేసుకోవడంలో నిరంతర ప్రోత్సాహం అవసరం.")
                }
            }
            Language.HINDI -> {
                participationNotes.add("हालिया अवलोकन: रंगों की पहचान की और वस्तुओं के साथ उत्साह से भाग लिया।")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("हाल की गतिविधि बिना सहायता के स्वतंत्र रूप से पूरी की।")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("लगातार बहु-चरणीय निर्देशों में निरंतर सहयोग आवश्यक है।")
                }
            }
            Language.KANNADA -> {
                participationNotes.add("ಇತ್ತೀಚಿನ ಗಮನಿಕೆ: ಬಣ್ಣಗಳನ್ನು ಗುರುತಿಸಿ ವಸ್ತುಗಳೊಂದಿಗೆ ಉತ್ಸಾಹದಿಂದ ಪಾಲ್ಗೊಂಡರು.")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("ಇತ್ತೀಚಿನ ಚಟುವಟಿಕೆಯನ್ನು ಸ್ವತಂತ್ರವಾಗಿ ಪೂರ್ಣಗೊಳಿಸಿದ್ದಾರೆ.")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("ಎರಡು-ಹಂತದ ಸೂಚನೆಗಳಲ್ಲಿ ನಿರಂತರ ಬೆಂಬಲ ಅಗತ್ಯವಿದೆ.")
                }
            }
            Language.MARATHI -> {
                participationNotes.add("अलीकडील नोंद: रंग ओळखले आणि वस्तूंसह उत्साहाने सहभाग घेतला.")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("अलीकडील उपक्रम स्वतः यशस्वीरित्या पूर्ण केला.")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("क्रमिक सूचना समजून घेण्यासाठी सातत्यपूर्ण मदतीची गरज आहे.")
                }
            }
            Language.TAMIL -> {
                participationNotes.add("சமீபத்திய கவனிப்பு: நிறங்களை அடையாளம் கண்டு பொருட்களுடன் ஆர்வமாகப் பங்கேற்றார்.")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("சமீபத்திய செயல்பாட்டைத் தானாகவே வெற்றிகரமாக முடித்தார்.")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("தொடர் கட்டளைகளைப் பின்பற்றத் தொடர்ச்சியான வழிகாட்டல் தேவை.")
                }
            }
            Language.ODIA -> {
                participationNotes.add("ସଦ୍ୟ ପର୍ଯ୍ୟବେକ୍ଷଣ: ରଙ୍ଗ ଚିହ୍ନଟ କରି ବସ୍ତୁ ସହ ଆଗ୍ରହରେ ଅଂଶଗ୍ରହଣ କରିଛନ୍ତି।")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("ସାମ୍ପ୍ରତିକ କାର୍ଯ୍ୟକଳାପ ନିଜେ ସଫଳତାର ସହ ସମ୍ପୂର୍ଣ୍ଣ କରିଛନ୍ତି।")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("କ୍ରମିକ ନିର୍ଦ୍ଦେଶ ବୁଝିବାରେ ନିରନ୍ତର ସହାୟତା ଆବଶ୍ୟକ।")
                }
            }
            Language.GUJARATI -> {
                participationNotes.add("તાજેતરનું નિરીક્ષણ: રંગો ઓળખ્યા અને વસ્તુઓ સાથે ઉત્સાહથી ભાગ લીધો.")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("તાજેતરની પ્રવૃત્તિ જાતે સફળતાપૂર્વક પૂર્ણ કરી.")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("ક્રમિક સૂચનાઓ સમજવામાં સતત માર્ગદર્શનની જરૂર છે.")
                }
            }
            Language.PUNJABI -> {
                participationNotes.add("ਤਾਜ਼ਾ ਨਿਰੀਖਣ: ਰੰਗਾਂ ਦੀ ਪਛਾਣ ਕੀਤੀ ਅਤੇ ਚੀਜ਼ਾਂ ਨਾਲ ਉਤਸ਼ਾਹ ਨਾਲ ਭਾਗ ਲਿਆ।")
                if (lastAttempt?.outcome == ActivityOutcome.INDEPENDENT) {
                    participationNotes.add("ਤਾਜ਼ਾ ਗਤੀਵਿਧੀ ਬਿਨਾਂ ਮਦਦ ਤੋਂ ਖੁਦ ਪੂਰੀ ਕੀਤੀ।")
                }
                if (followUps.isNotEmpty() || lastAttempt?.outcome != ActivityOutcome.INDEPENDENT) {
                    areasNeedingSupport.add("ਲਗਾਤਾਰ ਹਦਾਇਤਾਂ ਸਮਝਣ ਲਈ ਨਿਰੰਤਰ ਸਹਾਇਤਾ ਦੀ ਲੋੜ ਹੈ।")
                }
            }
            Language.ENGLISH -> {
                if (developmentHistory.isNotEmpty()) {
                    val latestDev = developmentHistory.first()
                    participationNotes.add("Recent: ${latestDev.observationText}")

                    val olderDev = developmentHistory.drop(1).firstOrNull()
                    if (olderDev != null && olderDev.needsFollowUp && !latestDev.needsFollowUp) {
                        participationNotes.add("Participation improved compared to earlier session.")
                    }

                    if (followUps.isNotEmpty()) {
                        areasNeedingSupport.add("Needs continued support with sequential multi-step instructions.")
                    }
                } else {
                    participationNotes.add("Baseline developmental observations underway.")
                }

                if (lastAttempt != null) {
                    when (lastAttempt.outcome) {
                        ActivityOutcome.INDEPENDENT -> {
                            participationNotes.add("Completed recent practical activity independently (${lastAttempt.materialsUsed}).")
                        }
                        ActivityOutcome.NEEDED_HELP -> {
                            areasNeedingSupport.add("Required adult guidance with recent sorting task.")
                        }
                        ActivityOutcome.COULD_NOT_DO -> {
                            areasNeedingSupport.add("Found the previous abstract sorting task challenging.")
                        }
                    }
                }
            }
        }

        val hasSupport = areasNeedingSupport.isNotEmpty()
        val suggestedNextStep = when (language) {
            Language.TELUGU -> if (hasSupport) "కప్పులు, మూతలతో 5 నిమిషాల ఆట ఆడించి వరుస సూచనలలో ఆత్మవిశ్వాసం పెంచండి." else "స్థానిక వస్తువులతో సృజనాత్మక ఆటలను కొనసాగించండి."
            Language.HINDI -> if (hasSupport) "कप और ढक्कन के साथ 5 मिनट का खेल कराकर क्रमिक निर्देशों में आत्मविश्वास बढ़ाएं।" else "स्थानीय सामग्री के साथ रचनात्मक खेल जारी रखें।"
            Language.KANNADA -> if (hasSupport) "ಕಪ್ ಮತ್ತು ಮುಚ್ಚಳಗಳೊಂದಿಗೆ 5 ನಿಮಿಷಗಳ ಆಟದ ಮೂಲಕ ಸೂಚನೆಗಳ ಅಭ್ಯಾಸ ಮಾಡಿಸಿ." else "ಸ್ಥಳೀಯ ವಸ್ತುಗಳೊಂದಿಗೆ ಸೃಜನಾತ್ಮಕ ಆಟ ಮುಂದುವರಿಸಿ."
            Language.MARATHI -> if (hasSupport) "कप आणि झाकणांसह 5 मिनिटांच्या खेळातून क्रमवार सूचनांचा आत्मविश्वास वाढवा." else "स्थानिक साहित्यासह सर्जनशील खेळ सुरू ठेवा."
            Language.TAMIL -> if (hasSupport) "கப் மற்றும் மூடிகளுடன் 5 நிமிட விளையாட்டின் மூலம் தொடர் கட்டளை நம்பிக்கையை வளர்க்கவும்." else "உள்ளூர் பொருட்களுடன் படைப்பாற்றல் விளையாட்டைத் தொடரவும்."
            Language.ODIA -> if (hasSupport) "କପ୍ ଓ ଢାଙ୍କୁଣୀ ସହ ୫ ମିନିଟ୍ ଖେଳ କରାଇ ଆତ୍ମବିଶ୍ୱାସ ବଢ଼ାନ୍ତୁ।" else "ସ୍ଥାନୀୟ ସାମଗ୍ରୀ ସହ ସୃଜନଶୀଳ ଖେଳ ଜାରି ରଖନ୍ତୁ।"
            Language.GUJARATI -> if (hasSupport) "કપ અને ઢાંકણ સાથે 5 મિનિટની રમત દ્વારા ક્રમિક સૂચનાઓનો આત્મવિશ્વાસ વધારો." else "સ્થાનિક સામગ્રી સાથે સર્જનાત્મક રમત ચાલુ રાખો."
            Language.PUNJABI -> if (hasSupport) "ਕੱਪ ਅਤੇ ਢੱਕਣਾਂ ਨਾਲ 5 ਮਿੰਟ ਦੀ ਖੇਡ ਰਾਹੀਂ ਲਗਾਤਾਰ ਹਦਾਇਤਾਂ ਵਿੱਚ ਭਰੋਸਾ ਵਧਾਓ।" else "ਸਥਾਨਕ ਸਮੱਗਰੀ ਨਾਲ ਰਚਨਾਤਮਕ ਖੇਡ ਜਾਰੀ ਰੱਖੋ।"
            Language.ENGLISH -> if (hasSupport) {
                "Try a 5-minute object-based game (using cups and bottle caps) to build sequential instruction confidence."
            } else {
                "Continue exploratory play and creative expression with local materials."
            }
        }

        return WhatChangedResult(
            childName = child.name,
            growthDelta = growthDelta,
            growthTrajectory = growthTrajectory,
            participationNotes = participationNotes,
            areasNeedingSupport = areasNeedingSupport,
            suggestedNextStep = suggestedNextStep
        )
    }
}
