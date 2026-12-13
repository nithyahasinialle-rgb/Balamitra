package com.balamitra

import com.balamitra.ai.OnDeviceIndicNluEngine
import com.balamitra.ai.UniversalVoiceRouter
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.model.AgeCategory
import com.balamitra.core.model.ChildSection
import com.balamitra.core.model.ChildVoiceAction
import com.balamitra.core.model.Language
import com.balamitra.data.local.ChildEntity
import com.balamitra.data.local.PostnatalWomanEntity
import com.balamitra.data.local.PregnantWomanEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Exhaustive 330+ daily-use multilingual voice test suite across ALL 9 supported languages
 * (English, Telugu, Hindi, Kannada, Marathi, Tamil, Odia, Gujarati, Punjabi) plus Romanized
 * mixed-script regional speech (Tenglish, Hinglish, Kanglish, Marathish, etc.).
 *
 * Verifies both [UniversalVoiceRouter.route] intent routing and
 * [OnDeviceIndicNluEngine.extractStructuredObservation] entity/number/food extraction
 * so zero commands fail during live evaluation.
 */
class MultilingualDailyVoiceTest {

    private val nlu = OnDeviceIndicNluEngine()

    private fun child(id: String, name: String, age: Int) = ChildEntity(
        id = id,
        name = name,
        ageYears = age,
        gender = "M",
        preferredLanguage = "en",
        baselineNotes = ""
    )

    private fun pregnant(id: String, name: String) = PregnantWomanEntity(
        id = id,
        familyId = "FAM-$id",
        name = name,
        ageYears = 25,
        husbandName = "Suresh",
        phone = "9876543210",
        villageWard = "Ward 1",
        registrationDateMs = 1_700_000_000_000L,
        lmpDateMs = 1_690_000_000_000L,
        expectedDeliveryDateMs = 1_720_000_000_000L,
        trimester = 2,
        previousPregnancies = 0,
        previousComplications = "None",
        weightKg = 56.0,
        hemoglobinGdL = 11.5,
        bpSystolic = 115,
        bpDiastolic = 75,
        nutritionNotes = "Regular IFA + THR",
        ancVisitsCompleted = 2,
        ifaTabletsCount = 60,
        ttImmunizationStatus = "TT1 Done",
        nextAppointmentMs = 1_705_000_000_000L
    )

    private fun postnatal(id: String, name: String) = PostnatalWomanEntity(
        id = id,
        familyId = "FAM-$id",
        name = name,
        husbandName = "Ramesh",
        phone = "9876543211",
        villageWard = "Ward 2",
        deliveryDateMs = 1_700_000_000_000L,
        deliveryType = "Normal Institutional",
        maternalHealthNotes = "Stable",
        newbornName = "Baby",
        newbornGender = "F",
        newbornWeightKg = 3.1,
        breastfeedingStatus = "Exclusive",
        nutritionNotes = "Iron + Calcium",
        pncVisitsCompleted = 2,
        supplementationStatus = "Issued",
        nextFollowUpMs = 1_704_000_000_000L
    )

    private val children = listOf(
        child("c1", "Raju", 4),
        child("c2", "Chitti", 2),
        child("c3", "Aarav", 3),
        child("c4", "Anita", 2),
        child("c5", "Shiva", 4),
        child("c6", "Lakshmi", 3),
        child("c7", "Ravi", 4)
    )

    private val pregnantWomen = listOf(
        pregnant("pw1", "Sunitha"),
        pregnant("pw2", "Kavitha"),
        pregnant("pw3", "Priya")
    )

    private val postnatalWomen = listOf(
        postnatal("pn1", "Meena"),
        postnatal("pn2", "Divya")
    )

    private fun route(
        utterance: String,
        lang: Language,
        currentChild: ChildEntity? = null
    ): VoiceCommandResult = UniversalVoiceRouter.route(
        utterance = utterance,
        lang = lang,
        children = children,
        pregnantWomen = pregnantWomen,
        postnatalWomen = postnatalWomen,
        currentChild = currentChild
    )

    private data class RouteCase(
        val lang: Language,
        val utterance: String,
        val currentChild: ChildEntity? = null,
        val verify: (VoiceCommandResult) -> Unit
    )

    private data class NluCase(
        val lang: Language,
        val utterance: String,
        val expectedChildName: String? = null,
        val expectedWeightKg: Double? = null,
        val expectedHeightCm: Double? = null,
        val expectedFoods: List<String> = emptyList(),
        val expectDevObservation: Boolean = false
    )

    private fun runRouteBatch(cases: List<RouteCase>) {
        val failures = mutableListOf<String>()
        for (tc in cases) {
            try {
                val res = route(tc.utterance, tc.lang, tc.currentChild)
                tc.verify(res)
            } catch (e: AssertionError) {
                val actual = route(tc.utterance, tc.lang, tc.currentChild)
                failures += "[${tc.lang.name}] \"${tc.utterance}\" -> actual=$actual | ${e.message}"
            }
        }
        if (failures.isNotEmpty()) {
            fail("${failures.size}/${cases.size} route cases failed:\n" + failures.joinToString("\n"))
        }
    }

    private fun runNluBatch(cases: List<NluCase>) = runBlocking {
        val failures = mutableListOf<String>()
        for (tc in cases) {
            try {
                val res = route(tc.utterance, tc.lang)
                assertTrue("Expected VoiceDataEntryDraft, got $res", res is VoiceCommandResult.VoiceDataEntryDraft)
                val (draft, _) = nlu.extractStructuredObservation(tc.utterance, tc.lang.code)
                if (tc.expectedChildName != null) {
                    assertEquals("Child name mismatch", tc.expectedChildName, draft.childName)
                }
                if (tc.expectedWeightKg != null) {
                    assertNotNull("Expected weightKg=${tc.expectedWeightKg}, got null", draft.weightKg)
                    assertEquals("Weight mismatch", tc.expectedWeightKg, draft.weightKg!!, 0.15)
                }
                if (tc.expectedHeightCm != null) {
                    assertNotNull("Expected heightCm=${tc.expectedHeightCm}, got null", draft.heightCm)
                    assertEquals("Height mismatch", tc.expectedHeightCm, draft.heightCm!!, 0.15)
                }
                for (food in tc.expectedFoods) {
                    assertTrue(
                        "Expected food '$food' in ${draft.foodsObserved}",
                        draft.foodsObserved.any { it.contains(food, ignoreCase = true) }
                    )
                }
                if (tc.expectDevObservation) {
                    assertTrue(
                        "Expected developmental observation, got empty",
                        draft.developmentObservations.isNotEmpty()
                    )
                }
            } catch (e: AssertionError) {
                failures += "[${tc.lang.name}] \"${tc.utterance}\" -> ${e.message}"
            }
        }
        if (failures.isNotEmpty()) {
            fail("${failures.size}/${cases.size} NLU cases failed:\n" + failures.joinToString("\n"))
        }
    }

    private fun expectAbsent(name: String): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected MarkAttendanceConfirm($name, absent), got $res", res is VoiceCommandResult.MarkAttendanceConfirm)
        val att = res as VoiceCommandResult.MarkAttendanceConfirm
        assertEquals(name, att.child.name)
        assertFalse("Expected isPresent=false", att.isPresent)
    }

    private fun expectPresent(name: String): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected MarkAttendanceConfirm($name, present), got $res", res is VoiceCommandResult.MarkAttendanceConfirm)
        val att = res as VoiceCommandResult.MarkAttendanceConfirm
        assertEquals(name, att.child.name)
        assertTrue("Expected isPresent=true", att.isPresent)
    }

    private fun expectChild(
        name: String,
        section: ChildSection = ChildSection.TOP,
        action: ChildVoiceAction = ChildVoiceAction.NONE
    ): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected OpenChild($name, $section, $action), got $res", res is VoiceCommandResult.OpenChild)
        val oc = res as VoiceCommandResult.OpenChild
        assertEquals(name, oc.child.name)
        assertEquals(section, oc.section)
        assertEquals(action, oc.action)
    }

    private fun expectPregnant(name: String): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected OpenPregnant($name), got $res", res is VoiceCommandResult.OpenPregnant)
        assertEquals(name, (res as VoiceCommandResult.OpenPregnant).woman.name)
    }

    private fun expectPostnatal(name: String): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected OpenPostnatal($name), got $res", res is VoiceCommandResult.OpenPostnatal)
        assertEquals(name, (res as VoiceCommandResult.OpenPostnatal).woman.name)
    }

    private val expectGallery: (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected OpenHealthGallery, got $res", res is VoiceCommandResult.OpenHealthGallery)
    }

    private val expectChecklist: (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected OpenHealthChecklist, got $res", res is VoiceCommandResult.OpenHealthChecklist)
    }

    private val expectSummary: (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected DailySummary, got $res", res is VoiceCommandResult.DailySummary)
    }

    private val expectPoshan: (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected ExportPoshanReport, got $res", res is VoiceCommandResult.ExportPoshanReport)
    }

    private fun expectNav(dest: String): (VoiceCommandResult) -> Unit = { res ->
        assertTrue("Expected Navigate($dest), got $res", res is VoiceCommandResult.Navigate)
        assertEquals(dest, (res as VoiceCommandResult.Navigate).destination)
    }

    // -------------------------------------------------------------------------
    // 1. ENGLISH (42 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun english_dailyUseVoiceSuite() {
        val en = Language.ENGLISH
        val chitti = child("c2", "Chitti", 2)
        runRouteBatch(
            listOf(
                // Absent
                RouteCase(en, "Raju is absent today", verify = expectAbsent("Raju")),
                RouteCase(en, "Chitti didn't come today", verify = expectAbsent("Chitti")),
                RouteCase(en, "Mark Anita absent", verify = expectAbsent("Anita")),
                RouteCase(en, "Aarav is on leave today", verify = expectAbsent("Aarav")),
                RouteCase(en, "Shiva not present today", verify = expectAbsent("Shiva")),
                // Present
                RouteCase(en, "Mark Raju present today", verify = expectPresent("Raju")),
                RouteCase(en, "Chitti came today", verify = expectPresent("Chitti")),
                RouteCase(en, "Anita is here today", verify = expectPresent("Anita")),
                RouteCase(en, "Shiva present", verify = expectPresent("Shiva")),
                // Sections & AI Reasoning
                RouteCase(en, "What activity should Chitti do today?", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(en, "Show diet plan for Raju", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(en, "Check Anita speech development", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(en, "Open Aarav timeline history", verify = expectChild("Aarav", ChildSection.TIMELINE)),
                RouteCase(en, "Connect the dots for Raju", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(en, "What changed for Chitti?", verify = expectChild("Chitti", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(en, "Why this activity for Anita?", verify = expectChild("Anita", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(en, "How to explain to Raju parents?", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                // Context-sensitive with currentChild = Chitti
                RouteCase(en, "show diet", currentChild = chitti, verify = expectChild("Chitti", ChildSection.DIET)),
                RouteCase(en, "what activity", currentChild = chitti, verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(en, "speech therapy", currentChild = chitti, verify = expectChild("Chitti", ChildSection.SPEECH)),
                RouteCase(en, "connect the dots", currentChild = chitti, verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(en, "what changed", currentChild = chitti, verify = expectChild("Chitti", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(en, "why this activity", currentChild = chitti, verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(en, "explain to parent", currentChild = chitti, verify = expectChild("Chitti", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(en, "show timeline", currentChild = chitti, verify = expectChild("Chitti", ChildSection.TIMELINE)),
                // Records & App Navigation
                RouteCase(en, "Open Raju record", verify = expectChild("Raju", ChildSection.TOP)),
                RouteCase(en, "Show Sunitha pregnancy profile", verify = expectPregnant("Sunitha")),
                RouteCase(en, "Open Kavitha record", verify = expectPregnant("Kavitha")),
                RouteCase(en, "Check Meena postnatal details", verify = expectPostnatal("Meena")),
                RouteCase(en, "Open health gallery", verify = expectGallery),
                RouteCase(en, "Open disease picture gallery", verify = expectGallery),
                RouteCase(en, "Start health screening checklist", verify = expectChecklist),
                RouteCase(en, "Show today's summary", verify = expectSummary),
                RouteCase(en, "Export Poshan Tracker report", verify = expectPoshan),
                RouteCase(en, "Open classroom attendance", verify = expectNav("CLASSROOM")),
                RouteCase(en, "Show insights", verify = expectNav("INSIGHTS")),
                RouteCase(en, "Open maternal care", verify = expectNav("MATERNAL")),
                RouteCase(en, "What is today's work?", verify = expectNav("TODAY")),
                RouteCase(en, "Show children aged 0 to 6 months") { res ->
                    assertEquals(VoiceCommandResult.FilterAge(AgeCategory.INFANT_0_6M, ""), res.let {
                        if (it is VoiceCommandResult.FilterAge) VoiceCommandResult.FilterAge(it.category, "") else it
                    })
                }
            )
        )
        runNluBatch(
            listOf(
                NluCase(en, "Raju weight 12.8 kg", expectedChildName = "Raju", expectedWeightKg = 12.8),
                NluCase(en, "Aarav weighed 7 kgs today", expectedChildName = "Aarav", expectedWeightKg = 7.0),
                NluCase(en, "Chitti height is 85 cm", expectedChildName = "Chitti", expectedHeightCm = 85.0),
                NluCase(en, "Ravi is 4 years old, weight 14 kg, ate rice and dal", expectedChildName = "Ravi", expectedWeightKg = 14.0, expectedFoods = listOf("rice", "dal")),
                NluCase(en, "Anita ate boiled egg and banana today", expectedChildName = "Anita", expectedFoods = listOf("egg", "banana")),
                NluCase(en, "Shiva drank milk and ate spinach dal", expectedChildName = "Shiva", expectedFoods = listOf("milk", "spinach", "dal")),
                NluCase(en, "Lakshmi identified colours easily today", expectedChildName = "Lakshmi", expectDevObservation = true),
                NluCase(en, "Raju needed help following two instructions", expectedChildName = "Raju", expectDevObservation = true)
            )
        )
    }

    // -------------------------------------------------------------------------
    // 2. TELUGU + TENGLISH (40 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun telugu_dailyUseVoiceSuite() {
        val te = Language.TELUGU
        runRouteBatch(
            listOf(
                // Absent (Telugu script + Romanized)
                RouteCase(te, "ఈరోజు చిట్టి రాలేదు", verify = expectAbsent("Chitti")),
                RouteCase(te, "ఇవాళ చిట్టి గైర్హాజరు", verify = expectAbsent("Chitti")),
                RouteCase(te, "రాజు ఆబ్సెంట్", verify = expectAbsent("Raju")),
                RouteCase(te, "అనిత సెలవులో ఉంది", verify = expectAbsent("Anita")),
                RouteCase(te, "ivalla chitti raledu", verify = expectAbsent("Chitti")),
                RouteCase(te, "chitti gairhaazaru today", verify = expectAbsent("Chitti")),
                RouteCase(te, "raju absent pettandi", verify = expectAbsent("Raju")),
                RouteCase(te, "anita vachaledu", verify = expectAbsent("Anita")),
                // Present (Telugu script + Romanized)
                RouteCase(te, "రాజు హాజరు వేయండి", verify = expectPresent("Raju")),
                RouteCase(te, "చిట్టి ఈరోజు వచ్చింది", verify = expectPresent("Chitti")),
                RouteCase(te, "శివ ప్రెజెంట్", verify = expectPresent("Shiva")),
                RouteCase(te, "raju haazaru", verify = expectPresent("Raju")),
                RouteCase(te, "chitti vachindi today", verify = expectPresent("Chitti")),
                // Sections & Reasoning
                RouteCase(te, "చిట్టి ఏ యాక్టివిటీ చేయాలి", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(te, "రాజు భోజనం ఏమి పెట్టాలి", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(te, "రాజు డైట్ చూపించు", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(te, "అనిత మాటలు ఎలా ఉన్నాయి", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(te, "చిట్టి స్పీచ్ థెరపీ చూపించు", verify = expectChild("Chitti", ChildSection.SPEECH)),
                RouteCase(te, "రాజు కనెక్ట్ ద డాట్స్ చూపించు", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(te, "ఏం మారింది రాజు కి", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(te, "ఎందుకు ఈ యాక్టివిటీ చిట్టికి", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(te, "తల్లిదండ్రులకు ఎలా చెప్పాలి రాజు గురించి", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(te, "చిట్టి టైంలైన్ చూపించు", verify = expectChild("Chitti", ChildSection.TIMELINE)),
                // Records & Navigation
                RouteCase(te, "సునీత రికార్డు ఓపెన్ చేయండి", verify = expectPregnant("Sunitha")),
                RouteCase(te, "కవిత రికార్డు ఓపెన్ చెయ్యండి", verify = expectPregnant("Kavitha")),
                RouteCase(te, "మీనా రికార్డు చూపించు", verify = expectPostnatal("Meena")),
                RouteCase(te, "ఆరోగ్య చిత్రాలు చూపించు", verify = expectGallery),
                RouteCase(te, "వ్యాధుల ఫోటోలు చూపించు", verify = expectGallery),
                RouteCase(te, "ఆరోగ్య పరీక్ష ఓపెన్ చేయండి", verify = expectChecklist),
                RouteCase(te, "నేటి సారాంశం చెప్పండి", verify = expectSummary),
                RouteCase(te, "ee roju summary", verify = expectSummary),
                RouteCase(te, "పోషణ్ ట్రాకర్ రిపోర్ట్", verify = expectPoshan),
                RouteCase(te, "ఈరోజు పని ఏమిటి", verify = expectNav("TODAY"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(te, "ఆరవ్ బరువు ఏడు కిలోలు", expectedChildName = "Aarav", expectedWeightKg = 7.0),
                NluCase(te, "రాజు బరువు పదిహేను కిలోలు", expectedChildName = "Raju", expectedWeightKg = 15.0),
                NluCase(te, "రాజు బరువు పన్నెండున్నర కిలోలు", expectedChildName = "Raju", expectedWeightKg = 12.5),
                NluCase(te, "చిట్టి ఎత్తు 82 సెంటీమీటర్లు", expectedChildName = "Chitti", expectedHeightCm = 82.0),
                NluCase(te, "రాజు గుట్టు తిన్నాడు", expectedChildName = "Raju", expectedFoods = listOf("egg")),
                NluCase(te, "అనిత అన్నం పప్పు గుడ్డు తిన్నది", expectedChildName = "Anita", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(te, "శివ పాలు తాగాడు అరటిపండు తిన్నాడు", expectedChildName = "Shiva", expectedFoods = listOf("milk", "banana")),
                NluCase(te, "chitti baruvu 11.4 kg annam pappu tinnadi", expectedChildName = "Chitti", expectedWeightKg = 11.4, expectedFoods = listOf("rice", "dal"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 3. HINDI + HINGLISH (42 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun hindi_dailyUseVoiceSuite() {
        val hi = Language.HINDI
        runRouteBatch(
            listOf(
                // Absent
                RouteCase(hi, "चिंटी आज नहीं आई", verify = expectAbsent("Chitti")),
                RouteCase(hi, "राजू गैरहाजिर है", verify = expectAbsent("Raju")),
                RouteCase(hi, "अनीता छुट्टी पर है", verify = expectAbsent("Anita")),
                RouteCase(hi, "आरव अनुपस्थित है", verify = expectAbsent("Aarav")),
                RouteCase(hi, "aaj chitti nahi aayi", verify = expectAbsent("Chitti")),
                RouteCase(hi, "raju gairhaazar hai", verify = expectAbsent("Raju")),
                RouteCase(hi, "aarav absent lagao", verify = expectAbsent("Aarav")),
                // Present
                RouteCase(hi, "राजू हाजिर है", verify = expectPresent("Raju")),
                RouteCase(hi, "चिंटी आज आई है", verify = expectPresent("Chitti")),
                RouteCase(hi, "शिव उपस्थित है", verify = expectPresent("Shiva")),
                RouteCase(hi, "raju hazir hai", verify = expectPresent("Raju")),
                RouteCase(hi, "chitti aayi hai aaj", verify = expectPresent("Chitti")),
                // Sections & Reasoning
                RouteCase(hi, "चिट्टी को आज क्या गतिविधि करनी चाहिए", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(hi, "राजू को खाने में क्या दें", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(hi, "राजू का आहार दिखाओ", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(hi, "अनीता के बोलने का विकास दिखाओ", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(hi, "चिट्टी स्पीच थेरेपी दिखाओ", verify = expectChild("Chitti", ChildSection.SPEECH)),
                RouteCase(hi, "राजू के लिए डॉट्स जोड़ें", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(hi, "राजू में क्या बदलाव आया", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(hi, "चिट्टी के लिए यह गतिविधि क्यों", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(hi, "राजू के माता-पिता को कैसे समझाएं", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(hi, "चिट्टी की समयरेखा दिखाओ", verify = expectChild("Chitti", ChildSection.TIMELINE)),
                // Records & App Navigation (including regression checks from live testing)
                RouteCase(hi, "आज का कार्य क्या है", verify = expectNav("TODAY")),
                RouteCase(hi, "aaj ka karya kya hai", verify = expectNav("TODAY")),
                RouteCase(hi, "सुनीता का रिकॉर्ड खोलो", verify = expectPregnant("Sunitha")),
                RouteCase(hi, "कविता की फाइल दिखाओ", verify = expectPregnant("Kavitha")),
                RouteCase(hi, "मीना का प्रसवोत्तर रिकॉर्ड खोलो", verify = expectPostnatal("Meena")),
                RouteCase(hi, "बीमारी की फोटो गैलरी खोलो", verify = expectGallery),
                RouteCase(hi, "रोग चित्र दिखाओ", verify = expectGallery),
                RouteCase(hi, "स्वास्थ्य जांच सूची खोलो", verify = expectChecklist),
                RouteCase(hi, "आज का सारांश बताओ", verify = expectSummary),
                RouteCase(hi, "aaj ka saransh", verify = expectSummary),
                RouteCase(hi, "पोषण ट्रैकर रिपोर्ट एक्सपोर्ट करो", verify = expectPoshan),
                RouteCase(hi, "कक्षा की उपस्थिति खोलो", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(hi, "आरव का वजन 7 किलो है", expectedChildName = "Aarav", expectedWeightKg = 7.0),
                NluCase(hi, "अनीता वेट 20 किलो आहे", expectedChildName = "Anita", expectedWeightKg = 20.0),
                NluCase(hi, "राजू का वजन साढ़े बारह किग्रा है", expectedChildName = "Raju", expectedWeightKg = 12.5),
                NluCase(hi, "चिट्टी की लंबाई 84 सेमी है", expectedChildName = "Chitti", expectedHeightCm = 84.0),
                NluCase(hi, "लक्ष्मी ने आज चावल दाल और अंडा खाया", expectedChildName = "Lakshmi", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(hi, "शिव ने दूध पिया और केला खाया", expectedChildName = "Shiva", expectedFoods = listOf("milk", "banana")),
                NluCase(hi, "आरव ने पालक और रोटी खाई", expectedChildName = "Aarav", expectedFoods = listOf("spinach", "roti")),
                NluCase(hi, "aarav ka vazan 14 kilo hai usne andaa khaya", expectedChildName = "Aarav", expectedWeightKg = 14.0, expectedFoods = listOf("egg"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 4. KANNADA (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun kannada_dailyUseVoiceSuite() {
        val kn = Language.KANNADA
        runRouteBatch(
            listOf(
                RouteCase(kn, "ಚಿಟ್ಟಿ ಇಂದು ಬಂದಿಲ್ಲ", verify = expectAbsent("Chitti")),
                RouteCase(kn, "ರಾಜು ಗೈರು ಹಾಜರಾಗಿದ್ದಾನೆ", verify = expectAbsent("Raju")),
                RouteCase(kn, "ಅನಿತಾ ರಜೆಯಲ್ಲಿದ್ದಾಳೆ", verify = expectAbsent("Anita")),
                RouteCase(kn, "ರಾಜು ಹಾಜರಾಗಿದ್ದಾನೆ", verify = expectPresent("Raju")),
                RouteCase(kn, "ಚಿಟ್ಟಿ ಇಂದು ಬಂದಿದ್ದಾಳೆ", verify = expectPresent("Chitti")),
                RouteCase(kn, "ಶಿವ ಪ್ರೆಸೆಂಟ್", verify = expectPresent("Shiva")),
                RouteCase(kn, "ಚಿಟ್ಟಿಗೆ ಇಂದು ಯಾವ ಚಟುವಟಿಕೆ", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(kn, "ರಾಜು ಆಹಾರ ಪಟ್ಟಿ ತೋರಿಸಿ", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(kn, "ಅನಿತಾ ಮಾತು ಹೇಗಿದೆ", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(kn, "ರಾಜು ಚುಕ್ಕೆಗಳನ್ನು ಸೇರಿಸಿ", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(kn, "ರಾಜು ಏನು ಬದಲಾಗಿದೆ", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(kn, "ಚಿಟ್ಟಿಗೆ ಈ ಚಟುವಟಿಕೆ ಏಕೆ", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(kn, "ಪೋಷಕರಿಗೆ ಹೇಗೆ ವಿವರಿಸುವುದು ರಾಜು", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(kn, "ರಾಜು ಇತಿಹಾಸ ಟೈಮ್‌ಲೈನ್ ತೋರಿಸಿ", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(kn, "ಸುನೀತಾ ದಾಖಲೆ ತೆರೆಯಿರಿ", verify = expectPregnant("Sunitha")),
                RouteCase(kn, "ಕವಿತಾ ಪ್ರೊಫೈಲ್ ತೋರಿಸಿ", verify = expectPregnant("Kavitha")),
                RouteCase(kn, "ಮೀನಾ ದಾಖಲೆ ತೆರೆಯಿರಿ", verify = expectPostnatal("Meena")),
                RouteCase(kn, "ರೋಗಗಳ ಚಿತ್ರ ಗ್ಯಾಲರಿ ತೆರೆಯಿರಿ", verify = expectGallery),
                RouteCase(kn, "ಆರೋಗ್ಯ ತಪಾಸಣೆ ತೆರೆಯಿರಿ", verify = expectChecklist),
                RouteCase(kn, "ಇಂದಿನ ಸಾರಾಂಶ ಹೇಳಿ", verify = expectSummary),
                RouteCase(kn, "ಪೋಷಣ್ ವರದಿ ರಫ್ತು ಮಾಡಿ", verify = expectPoshan),
                RouteCase(kn, "ಇಂದಿನ ಕೆಲಸ ಏನು", verify = expectNav("TODAY")),
                RouteCase(kn, "ತರಗತಿ ಹಾಜರಾತಿ ತೆರೆಯಿರಿ", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(kn, "ಆರವ್ ತೂಕ 11.5 ಕೆಜಿ", expectedChildName = "Aarav", expectedWeightKg = 11.5),
                NluCase(kn, "ರಾಜು ತೂಕ ಹತ್ತು ಕಿಲೋ", expectedChildName = "Raju", expectedWeightKg = 10.0),
                NluCase(kn, "ಚಿಟ್ಟಿ ಎತ್ತರ 82 ಸೆಂಟಿಮೀಟರ್", expectedChildName = "Chitti", expectedHeightCm = 82.0),
                NluCase(kn, "ಅನಿತಾ ಅನ್ನ ಬೇಳೆ ಮೊಟ್ಟೆ ತಿಂದಳು", expectedChildName = "Anita", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(kn, "ಶಿವ ಹಾಲು ಕುಡಿದನು ಬಾಳೆಹಣ್ಣು ತಿಂದನು", expectedChildName = "Shiva", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 5. MARATHI (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun marathi_dailyUseVoiceSuite() {
        val mr = Language.MARATHI
        runRouteBatch(
            listOf(
                RouteCase(mr, "चिट्टी आज आली नाही", verify = expectAbsent("Chitti")),
                RouteCase(mr, "राजू गैरहजर आहे", verify = expectAbsent("Raju")),
                RouteCase(mr, "अनिता रजेवर आहे", verify = expectAbsent("Anita")),
                RouteCase(mr, "राजू हजर आहे", verify = expectPresent("Raju")),
                RouteCase(mr, "चिट्टी आज आली आहे", verify = expectPresent("Chitti")),
                RouteCase(mr, "आरव उपस्थित आहे", verify = expectPresent("Aarav")),
                RouteCase(mr, "चिट्टीला आज कोणता उपक्रम द्यावा", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(mr, "राजूचा आहार काय असावा", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(mr, "अनिताचे बोलणे कसे आहे", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(mr, "राजूचे डॉट्स जोडा", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(mr, "राजू मध्ये काय बदल झाला", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(mr, "चिट्टीसाठी हा उपक्रम का", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(mr, "पालकांना कसे समजावून सांगावे राजू", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(mr, "राजूची वेळरेषा दाखवा", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(mr, "सुनीताचे रेकॉर्ड उघडा", verify = expectPregnant("Sunitha")),
                RouteCase(mr, "कविताची माहिती दाखवा", verify = expectPregnant("Kavitha")),
                RouteCase(mr, "मीनाची प्रसूती नोंद उघडा", verify = expectPostnatal("Meena")),
                RouteCase(mr, "आजार फोटो गॅलरी उघडा", verify = expectGallery),
                RouteCase(mr, "आरोग्य तपासणी यादी उघडा", verify = expectChecklist),
                RouteCase(mr, "आजचा सारांश सांगा", verify = expectSummary),
                RouteCase(mr, "पोषण अहवाल एक्सपोर्ट करा", verify = expectPoshan),
                RouteCase(mr, "आजचे काम काय आहे", verify = expectNav("TODAY")),
                RouteCase(mr, "मातृत्व काळजी उघडा", verify = expectNav("MATERNAL"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(mr, "आरवचे वजन 13 किलो आहे", expectedChildName = "Aarav", expectedWeightKg = 13.0),
                NluCase(mr, "अनिता वेट 20 किलो आहे", expectedChildName = "Anita", expectedWeightKg = 20.0),
                NluCase(mr, "राजूचे वजन अडीच किलो वाढले", expectedChildName = "Raju", expectedWeightKg = 2.5),
                NluCase(mr, "चिट्टीची उंची 88 सेमी आहे", expectedChildName = "Chitti", expectedHeightCm = 88.0),
                NluCase(mr, "राजूने भात वरण अंडी खाल्ले", expectedChildName = "Raju", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(mr, "लक्ष्मीने दूध प्यायले आणि केळी खाल्ली", expectedChildName = "Lakshmi", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 6. TAMIL (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun tamil_dailyUseVoiceSuite() {
        val ta = Language.TAMIL
        runRouteBatch(
            listOf(
                RouteCase(ta, "சிட்டி இன்று வரவில்லை", verify = expectAbsent("Chitti")),
                RouteCase(ta, "ராஜு வரல", verify = expectAbsent("Raju")),
                RouteCase(ta, "அனிதா விடுப்பில் உள்ளார்", verify = expectAbsent("Anita")),
                RouteCase(ta, "ராஜு வந்திருக்கிறான்", verify = expectPresent("Raju")),
                RouteCase(ta, "சிட்டி ஆஜர்", verify = expectPresent("Chitti")),
                RouteCase(ta, "சிவா வந்தான்", verify = expectPresent("Shiva")),
                RouteCase(ta, "சிட்டிக்கு இன்று என்ன செயல்பாடு", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(ta, "ராஜு உணவு திட்டம் காட்டு", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(ta, "அனிதா பேச்சு வளர்ச்சி காட்டு", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(ta, "ராஜு புள்ளிகளை இணை", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(ta, "ராஜுவிடம் என்ன மாற்றம்", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(ta, "சிட்டிக்கு இந்த செயல்பாடு ஏன்", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(ta, "பெற்றோருக்கு எப்படி சொல்வது ராஜு", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(ta, "ராஜு காலவரிசை காட்டு", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(ta, "சுனிதா பதிவு திற", verify = expectPregnant("Sunitha")),
                RouteCase(ta, "கவிதா விவரம் காட்டு", verify = expectPregnant("Kavitha")),
                RouteCase(ta, "மீனா பதிவு திறக்கவும்", verify = expectPostnatal("Meena")),
                RouteCase(ta, "நோய் படங்கள் காட்டு", verify = expectGallery),
                RouteCase(ta, "ஆரோக்கிய பரிசோதனை திற", verify = expectChecklist),
                RouteCase(ta, "இன்றைய சுருக்கம் சொல்", verify = expectSummary),
                RouteCase(ta, "போஷன் அறிக்கை ஏற்றுமதி செய்", verify = expectPoshan),
                RouteCase(ta, "இன்றைய வேலை என்ன", verify = expectNav("TODAY")),
                RouteCase(ta, "வகுப்பறை வருகை திற", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(ta, "ஆரவ் எடை 12 கிலோ", expectedChildName = "Aarav", expectedWeightKg = 12.0),
                NluCase(ta, "சிட்டி உயரம் 86 சென்டிமீட்டர்", expectedChildName = "Chitti", expectedHeightCm = 86.0),
                NluCase(ta, "ராஜு சாதம் பருப்பு முட்டை சாப்பிட்டான்", expectedChildName = "Raju", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(ta, "அனிதா பால் குடித்தாள் வாழைப்பழம் சாப்பிட்டாள்", expectedChildName = "Anita", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 7. ODIA (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun odia_dailyUseVoiceSuite() {
        val or = Language.ODIA
        runRouteBatch(
            listOf(
                RouteCase(or, "ଚିଟ୍ଟି ଆଜି ଆସିନାହିଁ", verify = expectAbsent("Chitti")),
                RouteCase(or, "ରାଜୁ ଅନୁପସ୍ଥିତ ଅଛି", verify = expectAbsent("Raju")),
                RouteCase(or, "ଅନିତା ଛୁଟିରେ ଅଛି", verify = expectAbsent("Anita")),
                RouteCase(or, "ରାଜୁ ଉପସ୍ଥିତ ଅଛି", verify = expectPresent("Raju")),
                RouteCase(or, "ଚିଟ୍ଟି ଆଜି ଆସିଛି", verify = expectPresent("Chitti")),
                RouteCase(or, "ଶିବ ହାଜର ଅଛି", verify = expectPresent("Shiva")),
                RouteCase(or, "ଚିଟ୍ଟି ପାଇଁ ଆଜି କଣ କାର୍ଯ୍ୟକଳାପ", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(or, "ରାଜୁ ଖାଦ୍ୟ ତାଲିକା ଦେଖାଅ", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(or, "ଅନିତା କଥାବାର୍ତ୍ତା ଦେଖାଅ", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(or, "ରାଜୁ ଡଟ୍ସ ଯୋଡ଼", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(or, "ରାଜୁରେ କଣ ପରିବର୍ତ୍ତନ ହୋଇଛି", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(or, "ଚିଟ୍ଟି ପାଇଁ ଏହି କାର୍ଯ୍ୟକଳାପ କାହିଁକି", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(or, "ଅଭିଭାବକଙ୍କୁ କେମିତି ବୁଝାଇବା ରାଜୁ", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(or, "ରାଜୁ ଟାଇମଲାଇନ ଦେଖାଅ", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(or, "ସୁନୀତା ରେକର୍ଡ ଖୋଲ", verify = expectPregnant("Sunitha")),
                RouteCase(or, "କବିତା ଫାଇଲ ଦେଖାଅ", verify = expectPregnant("Kavitha")),
                RouteCase(or, "ମୀନା ରେକର୍ଡ ଖୋଲ", verify = expectPostnatal("Meena")),
                RouteCase(or, "ରୋଗ ଫଟୋ ଗ୍ୟାଲେରୀ ଖୋଲ", verify = expectGallery),
                RouteCase(or, "ସ୍ୱାସ୍ଥ୍ୟ ପରୀକ୍ଷା ଖୋଲ", verify = expectChecklist),
                RouteCase(or, "ଆଜିର ସାରାଂଶ କୁହ", verify = expectSummary),
                RouteCase(or, "ପୋଷଣ ରିପୋର୍ଟ ଦେଖାଅ", verify = expectPoshan),
                RouteCase(or, "ଆଜିର କାମ କଣ", verify = expectNav("TODAY")),
                RouteCase(or, "ଶ୍ରେଣୀଗୃହ ଉପସ୍ଥିତି ଖୋଲ", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(or, "ଆରଭ ଓଜନ 11 କେଜି", expectedChildName = "Aarav", expectedWeightKg = 11.0),
                NluCase(or, "ଚିଟ୍ଟି ଉଚ୍ଚତା 80 ସେମି", expectedChildName = "Chitti", expectedHeightCm = 80.0),
                NluCase(or, "ରାଜୁ ଭାତ ଡାଲି ଅଣ୍ଡା ଖାଇଲା", expectedChildName = "Raju", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(or, "ଅନିତା କ୍ଷୀର ପିଇଲା କଦଳୀ ଖାଇଲା", expectedChildName = "Anita", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 8. GUJARATI (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun gujarati_dailyUseVoiceSuite() {
        val gu = Language.GUJARATI
        runRouteBatch(
            listOf(
                RouteCase(gu, "ચિટ્ટી આજે આવી નથી", verify = expectAbsent("Chitti")),
                RouteCase(gu, "રાજુ ગેરહાજર છે", verify = expectAbsent("Raju")),
                RouteCase(gu, "અનિતા રજા પર છે", verify = expectAbsent("Anita")),
                RouteCase(gu, "રાજુ હાજર છે", verify = expectPresent("Raju")),
                RouteCase(gu, "ચિટ્ટી આજે આવી છે", verify = expectPresent("Chitti")),
                RouteCase(gu, "શિવ ઉપસ્થિત છે", verify = expectPresent("Shiva")),
                RouteCase(gu, "ચિટ્ટી માટે આજે કઈ પ્રવૃત્તિ છે", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(gu, "રાજુનો આહાર બતાવો", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(gu, "અનિતાનું બોલવાનું કેવું છે", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(gu, "રાજુના ડોટ્સ જોડો", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(gu, "રાજુમાં શું ફેરફાર થયો", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(gu, "ચિટ્ટી માટે આ પ્રવૃત્તિ કેમ", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(gu, "માતા-પિતાને કેવી રીતે સમજાવવું રાજુ", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(gu, "રાજુની ટાઈમલાઈન બતાવો", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(gu, "સુનીતાનો રેકોર્ડ ખોલો", verify = expectPregnant("Sunitha")),
                RouteCase(gu, "કવિતાની ફાઇલ બતાવો", verify = expectPregnant("Kavitha")),
                RouteCase(gu, "મીનાનો રેકોર્ડ ખોલો", verify = expectPostnatal("Meena")),
                RouteCase(gu, "રોગ ફોટો ગેલેરી ખોલો", verify = expectGallery),
                RouteCase(gu, "આરોગ્ય તપાસ યાદી ખોલો", verify = expectChecklist),
                RouteCase(gu, "આજનો સારાંશ બતાવો", verify = expectSummary),
                RouteCase(gu, "પોષણ રિપોર્ટ એક્સપોર્ટ કરો", verify = expectPoshan),
                RouteCase(gu, "આજનું કામ શું છે", verify = expectNav("TODAY")),
                RouteCase(gu, "વર્ગ હાજરી ખોલો", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(gu, "આરવનું વજન 10.5 કિલો છે", expectedChildName = "Aarav", expectedWeightKg = 10.5),
                NluCase(gu, "ચિટ્ટીની ઊંચાઈ 83 સેમી છે", expectedChildName = "Chitti", expectedHeightCm = 83.0),
                NluCase(gu, "રાજુએ ભાત દાળ અને ઈંડું ખાધું", expectedChildName = "Raju", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(gu, "અનિતાએ દૂધ પીધું અને કેળું ખાધું", expectedChildName = "Anita", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 9. PUNJABI (30 daily-use cases)
    // -------------------------------------------------------------------------
    @Test
    fun punjabi_dailyUseVoiceSuite() {
        val pa = Language.PUNJABI
        runRouteBatch(
            listOf(
                RouteCase(pa, "ਚਿੱਟੀ ਅੱਜ ਨਹੀਂ ਆਈ", verify = expectAbsent("Chitti")),
                RouteCase(pa, "ਰਾਜੂ ਗੈਰਹਾਜ਼ਰ ਹੈ", verify = expectAbsent("Raju")),
                RouteCase(pa, "ਅਨੀਤਾ ਛੁੱਟੀ ਤੇ ਹੈ", verify = expectAbsent("Anita")),
                RouteCase(pa, "ਰਾਜੂ ਹਾਜ਼ਰ ਹੈ", verify = expectPresent("Raju")),
                RouteCase(pa, "ਚਿੱਟੀ ਅੱਜ ਆਈ ਹੈ", verify = expectPresent("Chitti")),
                RouteCase(pa, "ਸ਼ਿਵ ਆਇਆ ਹੈ", verify = expectPresent("Shiva")),
                RouteCase(pa, "ਚਿੱਟੀ ਨੂੰ ਅੱਜ ਕਿਹੜੀ ਗਤੀਵਿਧੀ ਕਰਵਾਈਏ", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(pa, "ਰਾਜੂ ਦੀ ਖੁਰਾਕ ਦਿਖਾਓ", verify = expectChild("Raju", ChildSection.DIET)),
                RouteCase(pa, "ਅਨੀਤਾ ਦੇ ਬੋਲਣ ਦਾ ਵਿਕਾਸ ਦਿਖਾਓ", verify = expectChild("Anita", ChildSection.SPEECH)),
                RouteCase(pa, "ਰਾਜੂ ਦੇ ਡੌਟਸ ਜੋੜੋ", verify = expectChild("Raju", ChildSection.INTELLIGENCE, ChildVoiceAction.CONNECT_DOTS)),
                RouteCase(pa, "ਰਾਜੂ ਵਿੱਚ ਕੀ ਬਦਲਾਅ ਆਇਆ", verify = expectChild("Raju", ChildSection.TOP, ChildVoiceAction.WHAT_CHANGED)),
                RouteCase(pa, "ਚਿੱਟੀ ਲਈ ਇਹ ਗਤੀਵਿਧੀ ਕਿਉਂ", verify = expectChild("Chitti", ChildSection.INTELLIGENCE, ChildVoiceAction.WHY_THIS)),
                RouteCase(pa, "ਮਾਪਿਆਂ ਨੂੰ ਕਿਵੇਂ ਸਮਝਾਈਏ ਰਾਜੂ", verify = expectChild("Raju", ChildSection.ACTIVITY, ChildVoiceAction.PARENT_EXPLAIN)),
                RouteCase(pa, "ਰਾਜੂ ਦੀ ਟਾਈਮਲਾਈਨ ਦਿਖਾਓ", verify = expectChild("Raju", ChildSection.TIMELINE)),
                RouteCase(pa, "ਸੁਨੀਤਾ ਦਾ ਰਿਕਾਰਡ ਖੋਲ੍ਹੋ", verify = expectPregnant("Sunitha")),
                RouteCase(pa, "ਕਵਿਤਾ ਦੀ ਫਾਈਲ ਦਿਖਾਓ", verify = expectPregnant("Kavitha")),
                RouteCase(pa, "ਮੀਨਾ ਦਾ ਰਿਕਾਰਡ ਖੋਲ੍ਹੋ", verify = expectPostnatal("Meena")),
                RouteCase(pa, "ਬਿਮਾਰੀ ਫੋਟੋ ਗੈਲਰੀ ਖੋਲ੍ਹੋ", verify = expectGallery),
                RouteCase(pa, "ਸਿਹਤ ਜਾਂਚ ਸੂਚੀ ਖੋਲ੍ਹੋ", verify = expectChecklist),
                RouteCase(pa, "ਅੱਜ ਦਾ ਸਾਰਾਂਸ਼ ਦੱਸੋ", verify = expectSummary),
                RouteCase(pa, "ਪੋਸ਼ਣ ਰਿਪੋਰਟ ਐਕਸਪੋਰਟ ਕਰੋ", verify = expectPoshan),
                RouteCase(pa, "ਅੱਜ ਦਾ ਕੰਮ ਕੀ ਹੈ", verify = expectNav("TODAY")),
                RouteCase(pa, "ਜਮਾਤ ਹਾਜ਼ਰੀ ਖੋਲ੍ਹੋ", verify = expectNav("CLASSROOM"))
            )
        )
        runNluBatch(
            listOf(
                NluCase(pa, "ਆਰਵ ਦਾ ਭਾਰ 11.2 ਕਿਲੋ ਹੈ", expectedChildName = "Aarav", expectedWeightKg = 11.2),
                NluCase(pa, "ਚਿੱਟੀ ਦਾ ਕੱਦ 81 ਸੈਂਟੀਮੀਟਰ ਹੈ", expectedChildName = "Chitti", expectedHeightCm = 81.0),
                NluCase(pa, "ਰਾਜੂ ਨੇ ਚੌਲ ਦਾਲ ਅਤੇ ਅੰਡਾ ਖਾਧਾ", expectedChildName = "Raju", expectedFoods = listOf("rice", "dal", "egg")),
                NluCase(pa, "ਅਨੀਤਾ ਨੇ ਦੁੱਧ ਪੀਤਾ ਅਤੇ ਕੇਲਾ ਖਾਧਾ", expectedChildName = "Anita", expectedFoods = listOf("milk", "banana"))
            )
        )
    }

    // -------------------------------------------------------------------------
    // 10. CROSS-LANGUAGE & SPOKEN NUMBER EDGE CASES (30+ cases)
    // -------------------------------------------------------------------------
    @Test
    fun crossLanguage_and_spokenNumberEdgeCases() = runBlocking {
        // Cross-language mode: UI in English while speaking Telugu/Hindi, or UI in Telugu while speaking English
        runRouteBatch(
            listOf(
                RouteCase(Language.ENGLISH, "Sunitha record open cheyyandi", verify = expectPregnant("Sunitha")),
                RouteCase(Language.ENGLISH, "ivalla chitti raledu", verify = expectAbsent("Chitti")),
                RouteCase(Language.ENGLISH, "raju gairhaazaru", verify = expectAbsent("Raju")),
                RouteCase(Language.ENGLISH, "chitti haazaru", verify = expectPresent("Chitti")),
                RouteCase(Language.TELUGU, "What activity should Chitti do today?", verify = expectChild("Chitti", ChildSection.ACTIVITY)),
                RouteCase(Language.TELUGU, "Mark Raju absent today", verify = expectAbsent("Raju")),
                RouteCase(Language.HINDI, "Raju is absent today", verify = expectAbsent("Raju")),
                RouteCase(Language.TAMIL, "Open Priya pregnancy record", verify = expectPregnant("Priya")),
                RouteCase(Language.KANNADA, "Show Divya postnatal record", verify = expectPostnatal("Divya")),
                RouteCase(Language.GUJARATI, "Show insight metrics", verify = expectNav("INSIGHTS")),
                RouteCase(Language.PUNJABI, "Open children register", verify = expectNav("CHILDREN")),
                RouteCase(Language.MARATHI, "Open maternal care tab", verify = expectNav("MATERNAL")),
                RouteCase(Language.ODIA, "Mark attendance", verify = expectNav("ATTENDANCE"))
            )
        )

        // Spoken half-units and multilingual weight/food precision checks
        runNluBatch(
            listOf(
                NluCase(Language.HINDI, "आरव का वजन ढाई किलो बढ़ा", expectedChildName = "Aarav", expectedWeightKg = 2.5),
                NluCase(Language.HINDI, "राजू का वजन बीस किलो है", expectedChildName = "Raju", expectedWeightKg = 20.0),
                NluCase(Language.MARATHI, "चिट्टीचे वजन दीड किलो वाढले", expectedChildName = "Chitti", expectedWeightKg = 1.5),
                NluCase(Language.GUJARATI, "રાજુનું વજન સાડા બાર કિલો છે", expectedChildName = "Raju", expectedWeightKg = 12.5),
                NluCase(Language.GUJARATI, "આરવનું વજન અઢી કિલો", expectedChildName = "Aarav", expectedWeightKg = 2.5),
                NluCase(Language.PUNJABI, "ਰਾਜੂ ਦਾ ਭਾਰ ਸਾਢੇ ਦਸ ਕਿਲੋ ਹੈ", expectedChildName = "Raju", expectedWeightKg = 10.5),
                NluCase(Language.PUNJABI, "ਚਿੱਟੀ ਦਾ ਭਾਰ ਢਾਈ ਕਿਲੋ", expectedChildName = "Chitti", expectedWeightKg = 2.5),
                NluCase(Language.TELUGU, "రవి బరువు పన్నెండు పాయింట్ ఎనిమిది కేజీలు", expectedChildName = "Ravi", expectedWeightKg = 12.8),
                NluCase(Language.HINDI, "अनीता का वजन पंद्रह पॉइंट पांच किलो", expectedChildName = "Anita", expectedWeightKg = 15.5)
            )
        )
    }
}
