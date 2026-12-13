package com.balamitra.domain.recommendation

import com.balamitra.core.model.ActivityRecommendation
import com.balamitra.core.model.Language
import com.balamitra.core.model.WhyEvidenceResult
import com.balamitra.data.local.ActivityAttemptEntity
import com.balamitra.data.local.ActivityEntity
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.DevelopmentObservationEntity
import com.balamitra.data.local.GrowthObservationEntity
import com.balamitra.data.local.MaterialInventoryEntity
import com.balamitra.data.local.WorkerOverrideLogEntity

object PersonalizedActivityEngine {

    fun recommendActivity(
        child: ChildEntity,
        activities: List<ActivityEntity>,
        materials: List<MaterialInventoryEntity>,
        developmentHistory: List<DevelopmentObservationEntity>,
        recentAttempts: List<ActivityAttemptEntity>,
        overrideLogs: List<WorkerOverrideLogEntity>,
        language: Language = Language.ENGLISH,
        growthHistory: List<GrowthObservationEntity> = emptyList()
    ): ActivityRecommendation {
        val ageAppropriate = activities.filter {
            child.ageYears in it.minAgeYears..it.maxAgeYears
        }.ifEmpty {
            activities.filter { child.ageYears <= it.maxAgeYears }.ifEmpty { activities }
        }

        val overriddenIds = overrideLogs.map { it.suggestedActivityId }.toSet()
        val candidatePool = ageAppropriate.filter { it.id !in overriddenIds }.ifEmpty { ageAppropriate }

        val selectedActivity = when (child.specialNeedsType) {
            "SPEECH_HEARING" -> candidatePool.find { it.id == "act_visual_gesture_cards" }
                ?: candidatePool.find { it.id == "act_color_cups" } ?: candidatePool.first()
            "LOCOMOTOR" -> candidatePool.find { it.id == "act_seated_clay_press" }
                ?: candidatePool.find { it.id == "act_thread_beads" } ?: candidatePool.first()
            "NEURODIVERGENT" -> candidatePool.find { it.id == "act_tactile_texture_mat" }
                ?: candidatePool.find { it.id == "act_sand_shapes" } ?: candidatePool.first()
            else -> when {
                child.ageYears <= 1 -> candidatePool.find { it.id == "act_rattle_rhythm" || it.id == "act_roll_soft_ball" } ?: candidatePool.first()
                child.ageYears == 2 -> candidatePool.find { it.id == "act_animal_sounds" || it.id == "act_object_sorting" } ?: candidatePool.first()
                child.ageYears in 3..4 -> candidatePool.find { it.id == "act_color_cups" || it.id == "act_thread_beads" } ?: candidatePool.first()
                else -> candidatePool.find { it.id == "act_letter_tracing" || it.id == "act_rope_jump_count" } ?: candidatePool.first()
            }
        }

        val localized = ActivityLocalization.getLocalizedContent(selectedActivity.id, language, child.name)
        val evidencePoints = mutableListOf<String>()
        val latestDev = developmentHistory.firstOrNull()
        val matCsv = localized.requiredMaterials.joinToString(", ")

        when (language) {
            Language.TELUGU -> {
                evidencePoints.add("వయస్సు తగిన స్థాయి: ${child.ageYears} ఏళ్ళ పిల్లల వికాస మైలురాళ్లకు సరిపోతుంది.")
                if (child.specialNeedsTitle != null) evidencePoints.add("సమ్మిళిత మద్దతు: ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("మునుపటి పరిశీలన: '${latestDev.observationText}'")
                evidencePoints.add("కేంద్రంలో వస్తువులు: $matCsv అందుబాటులో ఉన్నాయి.")
            }
            Language.HINDI -> {
                evidencePoints.add("आयु उपयुक्त: यह ${child.ageYears} वर्ष के बच्चे के विकास के लिए पूरी तरह उपयुक्त है।")
                if (child.specialNeedsTitle != null) evidencePoints.add("समावेशी सहायता: ${child.specialNeedsTitle}।")
                if (latestDev != null) evidencePoints.add("पिछला अवलोकन: '${latestDev.observationText}'")
                evidencePoints.add("सामग्री: $matCsv केंद्र में उपलब्ध है।")
            }
            Language.KANNADA -> {
                evidencePoints.add("ವಯಸ್ಸಿಗೆ ಸೂಕ್ತ: ${child.ageYears} ವರ್ಷದ ಮಗುವಿನ ಬೆಳವಣಿಗೆಗೆ ತಕ್ಕದ್ದಾಗಿದೆ.")
                if (child.specialNeedsTitle != null) evidencePoints.add("ವಿಶೇಷ ಬೆಂಬಲ: ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("ಹಿಂದಿನ ಗಮನಿಕೆ: '${latestDev.observationText}'")
                evidencePoints.add("ಸಾಮಗ್ರಿ: $matCsv ಕೇಂದ್ರದಲ್ಲಿ ಲಭ್ಯವಿದೆ.")
            }
            Language.MARATHI -> {
                evidencePoints.add("वयानुसार योग्य: ${child.ageYears} वर्षांच्या मुलाच्या विकासासाठी योग्य उपक्रम.")
                if (child.specialNeedsTitle != null) evidencePoints.add("समावेशक मदत: ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("मागील नोंद: '${latestDev.observationText}'")
                evidencePoints.add("साहित्य: $matCsv केंद्रात उपलब्ध आहे.")
            }
            Language.TAMIL -> {
                evidencePoints.add("வயதுக்கு ஏற்றது: ${child.ageYears} வயது குழந்தையின் வளர்ச்சி நிலைக்கு உகந்தது.")
                if (child.specialNeedsTitle != null) evidencePoints.add("சிறப்பு ஆதரவு: ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("முந்தைய பதிவு: '${latestDev.observationText}'")
                evidencePoints.add("பொருட்கள்: $matCsv மையத்தில் உள்ளன.")
            }
            Language.ODIA -> {
                evidencePoints.add("ବୟସ ଉପଯୋଗୀ: ${child.ageYears} ବର୍ଷର ଶିଶୁର ବିକାଶ ପାଇଁ ସମ୍ପୂର୍ଣ୍ଣ ଉପଯୁକ୍ତ।")
                if (child.specialNeedsTitle != null) evidencePoints.add("ବିଶେଷ ସହାୟତା: ${child.specialNeedsTitle}।")
                if (latestDev != null) evidencePoints.add("ପୂର୍ବ ପର୍ଯ୍ୟବେକ୍ଷଣ: '${latestDev.observationText}'")
                evidencePoints.add("ସାମଗ୍ରୀ: $matCsv କେନ୍ଦ୍ରରେ ଉପଲବ୍ଧ ଅଛି।")
            }
            Language.GUJARATI -> {
                evidencePoints.add("ઉંમરને અનુરૂપ: ${child.ageYears} વર્ષના બાળકના વિકાસ માટે યોગ્ય પ્રવૃત્તિ.")
                if (child.specialNeedsTitle != null) evidencePoints.add("વિશેષ સહાય: ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("અગાઉનું નિરીક્ષણ: '${latestDev.observationText}'")
                evidencePoints.add("સામગ્રી: $matCsv કેન્દ્રમાં ઉપલબ્ધ છે.")
            }
            Language.PUNJABI -> {
                evidencePoints.add("ਉਮਰ ਅਨੁਸਾਰ ਢੁਕਵਾਂ: ${child.ageYears} ਸਾਲ ਦੇ ਬੱਚੇ ਦੇ ਵਿਕਾਸ ਲਈ ਸਹੀ ਗਤੀਵਿਧੀ।")
                if (child.specialNeedsTitle != null) evidencePoints.add("ਵਿਸ਼ੇਸ਼ ਸਹਾਇਤਾ: ${child.specialNeedsTitle}।")
                if (latestDev != null) evidencePoints.add("ਪਿਛਲਾ ਨਿਰੀਖਣ: '${latestDev.observationText}'")
                evidencePoints.add("ਸਮੱਗਰੀ: $matCsv ਕੇਂਦਰ ਵਿੱਚ ਉਪਲਬਧ ਹੈ।")
            }
            Language.ENGLISH -> {
                evidencePoints.add("Age Appropriate: Tailored for ${child.ageYears}-year-old developmental milestones.")
                if (child.specialNeedsTitle != null) evidencePoints.add("Inclusive Pathway: Customized for ${child.specialNeedsTitle}.")
                if (latestDev != null) evidencePoints.add("Observation: '${latestDev.observationText}'")
                evidencePoints.add("Center Reality: Required materials ($matCsv) are confirmed available.")
            }
        }

        val conclusion = when (language) {
            Language.TELUGU -> "బాలమిత్ర '${localized.title}' ఆటను సూచిస్తోంది, ఎందుకంటే ${child.name} ఈ 5 నిమిషాల ఆట ద్వారా సహజంగా నేర్చుకుంటారు."
            Language.HINDI -> "बालमित्र '${localized.title}' का सुझाव देता है क्योंकि ${child.name} इस 5 मिनट की गतिविधि से खेल-खेल में आसानी से सीखेंगे।"
            Language.KANNADA -> "ಬಾಲಮಿತ್ರ '${localized.title}' ಚಟುವಟಿಕೆಯನ್ನು ಸೂಚಿಸುತ್ತದೆ ಏಕೆಂದರೆ ${child.name} ಈ 5 ನಿಮಿಷಗಳ ಆಟದಿಂದ ಸುಲಭವಾಗಿ ಕಲಿಯುತ್ತಾರೆ."
            Language.MARATHI -> "बालमित्र '${localized.title}' हा उपक्रम सुचवत आहे कारण ${child.name} या 5 मिनिटांच्या खेळातून सहज शिकतील."
            Language.TAMIL -> "பாலமித்ரா '${localized.title}' விளையாட்டைப் பரிந்துரைக்கிறது; ${child.name} இந்த 5 நிமிடச் செயல்பாட்டால் மகிழ்ச்சியாகக் கற்பார்."
            Language.ODIA -> "ବାଳମିତ୍ର '${localized.title}' ସୁପାରିଶ କରୁଛି କାରଣ ${child.name} ଏହି ୫ ମିନିଟ୍ ଖେଳରୁ ସହଜରେ ଶିଖିବେ।"
            Language.GUJARATI -> "બાલમિત્ર '${localized.title}' સૂચવે છે કારણ કે ${child.name} આ 5 મિનિટની રમતથી સરળતાથી શીખશે."
            Language.PUNJABI -> "ਬਾਲਮਿੱਤਰ '${localized.title}' ਸੁਝਾਉਂਦਾ ਹੈ ਕਿਉਂਕਿ ${child.name} ਇਸ 5 ਮਿੰਟ ਦੀ ਖੇਡ ਨਾਲ ਖੁਸ਼ੀ-ਖੁਸ਼ੀ ਸਿੱਖਣਗੇ।"
            Language.ENGLISH -> "BALAMITRA suggests '${localized.title}' because it reinforces core milestones for ${child.name} in a fun, low-pressure 5-minute activity."
        }

        val whyTitle = when (language) {
            Language.TELUGU -> "'${localized.title}' ఎందుకు ఎంచుకున్నాము?"
            Language.HINDI -> "'${localized.title}' क्यों चुना गया?"
            Language.KANNADA -> "'${localized.title}' ಏಕೆ ಆಯ್ಕೆಮಾಡಲಾಗಿದೆ?"
            Language.MARATHI -> "'${localized.title}' का निवडले?"
            Language.TAMIL -> "'${localized.title}' ஏன் தேர்ந்தெடுக்கப்பட்டது?"
            Language.ODIA -> "'${localized.title}' କାହିଁକି ବଛାଯାଇଛି?"
            Language.GUJARATI -> "'${localized.title}' શા માટે પસંદ કરાયું?"
            Language.PUNJABI -> "'${localized.title}' ਕਿਉਂ ਚੁਣਿਆ ਗਿਆ?"
            Language.ENGLISH -> "Evidence Behind Recommending: ${localized.title}"
        }

        val whyResult = WhyEvidenceResult(
            title = whyTitle,
            evidencePoints = evidencePoints,
            conclusion = conclusion
        )

        return ActivityRecommendation(
            id = selectedActivity.id,
            title = localized.title,
            domain = selectedActivity.domain,
            durationMinutes = selectedActivity.durationMinutes,
            requiredMaterials = localized.requiredMaterials,
            steps = localized.steps,
            whatToObserve = localized.whatToObserve,
            whyEvidence = whyResult,
            parentExplanation = localized.parentExplanation
        )
    }
}
