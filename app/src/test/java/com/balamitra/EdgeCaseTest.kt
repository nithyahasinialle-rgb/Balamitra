package com.balamitra

import com.balamitra.ai.OnDeviceIndicNluEngine
import com.balamitra.ai.UniversalVoiceRouter
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.model.Language
import com.balamitra.data.local.ChildEntity
import com.balamitra.domain.ChildEnrollmentVoiceParser
import com.balamitra.domain.growth.GrowthEngine
import com.balamitra.domain.safety.SafetyGuardrail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Edge cases found while reviewing the Final-Round branch (11 Dec 2026).
 * Each test states the behaviour a worker would expect.
 */
class EdgeCaseTest {

    private fun child(id: String, name: String, age: Int = 4) =
        ChildEntity(id = id, name = name, ageYears = age, gender = "M", preferredLanguage = "te", baselineNotes = "")

    private val kids = listOf(child("c1", "Raju"), child("c2", "Shiva"), child("c3", "Anji"), child("c4", "Chitti"), child("c5", "Aarav"), child("c6", "Anita"))

    private fun route(text: String) =
        UniversalVoiceRouter.route(text, Language.ENGLISH, kids, emptyList(), emptyList())

    // ---------- Voice router ----------

    @Test
    fun routerSanity_presentAndAbsent() {
        val p = route("Raju present")
        assertTrue(p is VoiceCommandResult.MarkAttendanceConfirm && p.isPresent && p.child.id == "c1")
        val a = route("Raju absent")
        assertTrue(a is VoiceCommandResult.MarkAttendanceConfirm && !a.isPresent)
    }

    @Test
    fun router_updateIsNotADataEntry() {
        // "update" contains "ate"; it must not open the weight/food data-entry draft
        assertFalse(route("update Raju details") is VoiceCommandResult.VoiceDataEntryDraft)
    }

    @Test
    fun router_dateIsNotADataEntry() {
        assertFalse(route("show Raju admission date") is VoiceCommandResult.VoiceDataEntryDraft)
    }

    @Test
    fun router_nameInsideALongerNameDoesNotOpenTheWrongChild() {
        val r = route("open Shivani profile")
        assertFalse("Shivani must not open Shiva", r is VoiceCommandResult.OpenChild && r.child.id == "c2")
    }

    @Test
    fun router_anjaliIsNotAnji() {
        val r = route("open Anjali profile")
        assertFalse(r is VoiceCommandResult.OpenChild && r.child.id == "c3")
    }

    @Test
    fun router_emptyUtteranceDoesNotCrash() {
        route("")
        route("   ")
    }

    // ---------- Enrolment parser ----------

    @Test
    fun parser_weightDigitIsNotTakenAsAge() {
        val p = ChildEnrollmentVoiceParser.parse("name is Ravi, weight 5 kg")
        assertNull("no age was spoken", p.ageYears)
        assertEquals(5.0, p.weightKg ?: 0.0, 0.01)
    }

    @Test
    fun parser_numberWordInsideANameIsNotAnAge() {
        // "Simone" contains "one"
        val p = ChildEnrollmentVoiceParser.parse("name is Simone, weight 14 kg")
        assertNull(p.ageYears)
    }

    @Test
    fun parser_ageOutsideAnganwadiRangeIsKept() {
        // the parser must not silently invent an age; 9 is reported as 9 so the form can reject it
        val p = ChildEnrollmentVoiceParser.parse("name is Ravi, age 9 years")
        assertEquals(9, p.ageYears)
    }

    // ---------- Weight extraction ----------

    @Test
    fun weight_commaBetweenSeparateNumbersIsNotADecimal() {
        // "weight 12, 5 children present" is 12 kg, not 12.5 kg
        assertEquals(12.0, OnDeviceIndicNluEngine.extractWeightKg("weight 12, 5 children present") ?: 0.0, 0.01)
    }

    @Test
    fun weight_kilosAndGrams() {
        assertEquals(12.05, OnDeviceIndicNluEngine.extractWeightKg("12 kg 50 grams") ?: 0.0, 0.001)
        assertEquals(12.5, OnDeviceIndicNluEngine.extractWeightKg("12 kg 500 grams") ?: 0.0, 0.001)
    }

    @Test
    fun weight_impossibleValuesRejected() {
        assertNull(OnDeviceIndicNluEngine.extractWeightKg("weight 84 kg"))
        assertNull(OnDeviceIndicNluEngine.extractWeightKg("weight 0.5 kg"))
    }

    // ---------- Growth review flag ----------

    @Test
    fun growth_healthyOneYearOldIsNotFlagged() {
        // WHO median at 12 months is about 9-9.6 kg; 9.5 kg is normal
        assertFalse(GrowthEngine.isReviewRecommended(1, 9.5))
    }

    @Test
    fun growth_healthyInfantIsNotFlagged() {
        // a 3-month-old at 6 kg is normal
        assertFalse(GrowthEngine.isReviewRecommended(0, 6.0))
    }

    @Test
    fun growth_veryLowFiveYearOldIsFlagged() {
        assertTrue(GrowthEngine.isReviewRecommended(5, 11.0))
    }

    // ---------- Age groups ----------

    @Test
    fun age_sixthBirthdayLeavesThePreschoolGroup() {
        val now = 1_800_000_000_000L
        val dob = now - (72 * 30.4375 * 86_400_000L).toLong() - 86_400_000L // a day past 72 months
        assertEquals(72, com.balamitra.core.model.AgeCategory.calculateAgeMonths(dob, now))
        assertEquals(com.balamitra.core.model.AgeCategory.ABOVE_6Y, com.balamitra.core.model.AgeCategory.fromDob(dob, now))
    }

    // ---------- Safety guardrail ----------

    @Test
    fun guardrail_catchesEnglishLabels() {
        assertTrue(SafetyGuardrail.containsDiagnosticClaims("The child is autistic"))
    }

    @Test
    fun guardrail_catchesIndicLabels() {
        // the same labels in Hindi and Telugu
        assertTrue(SafetyGuardrail.containsDiagnosticClaims("बच्चे को ऑटिज़्म है"))
        assertTrue(SafetyGuardrail.containsDiagnosticClaims("పిల్లవాడికి పోషకాహార లోపం ఉంది"))
    }

    // ---------- Absent vs Present & Section Auto-Scroll ----------

    @Test
    fun voice_teluguAbsentGairhaajaruIsAbsent() {
        val r = UniversalVoiceRouter.route("ఇవాళ చిట్టి గైర్హాజరు", Language.TELUGU, kids, emptyList(), emptyList())
        assertTrue(r is VoiceCommandResult.MarkAttendanceConfirm && !r.isPresent)
    }

    @Test
    fun voice_englishAndRomanizedAbsentPhrases() {
        val r1 = UniversalVoiceRouter.route("raju didn't come today", Language.ENGLISH, kids, emptyList(), emptyList())
        assertTrue(r1 is VoiceCommandResult.MarkAttendanceConfirm && !r1.isPresent)
        val r2 = UniversalVoiceRouter.route("raju ivalla raledu", Language.TELUGU, kids, emptyList(), emptyList())
        assertTrue(r2 is VoiceCommandResult.MarkAttendanceConfirm && !r2.isPresent)
    }

    @Test
    fun voice_sectionScrollAndDialogQueries() {
        val r1 = UniversalVoiceRouter.route("what activity should chitti perform", Language.ENGLISH, kids, emptyList(), emptyList())
        assertTrue(r1 is VoiceCommandResult.OpenChild && r1.section == com.balamitra.core.model.ChildSection.ACTIVITY)

        val r2 = UniversalVoiceRouter.route("chitti diet", Language.ENGLISH, kids, emptyList(), emptyList())
        assertTrue(r2 is VoiceCommandResult.OpenChild && r2.section == com.balamitra.core.model.ChildSection.DIET)

        val r3 = UniversalVoiceRouter.route("connect the dots for chitti", Language.ENGLISH, kids, emptyList(), emptyList())
        assertTrue(r3 is VoiceCommandResult.OpenChild && r3.action == com.balamitra.core.model.ChildVoiceAction.CONNECT_DOTS)
    }

    // ---------- Natural Spoken Sentences Across All 9 Languages ----------

    @Test
    fun voice_hindiVazandAndAajKaKaryaWithOpenChild() {
        val openAnita = kids.first { it.name == "Anita" }
        val rWeight = UniversalVoiceRouter.route("aarav ka vazand 7 kgs hai", Language.HINDI, kids, emptyList(), emptyList(), currentChild = openAnita)
        assertTrue(rWeight is VoiceCommandResult.VoiceDataEntryDraft)
        assertEquals(7.0, OnDeviceIndicNluEngine.extractWeightKg("aarav ka vazand 7 kgs hai") ?: -1.0, 0.01)

        val rDev = UniversalVoiceRouter.route("अनिता वेट 20 किलो आहे", Language.HINDI, kids, emptyList(), emptyList(), currentChild = openAnita)
        assertTrue(rDev is VoiceCommandResult.VoiceDataEntryDraft)
        assertEquals(20.0, OnDeviceIndicNluEngine.extractWeightKg("अनिता वेट 20 किलो आहे") ?: -1.0, 0.01)

        val rToday = UniversalVoiceRouter.route("aaj ka karya kya hai", Language.HINDI, kids, emptyList(), emptyList(), currentChild = openAnita)
        assertTrue(rToday is VoiceCommandResult.Navigate && rToday.destination == "TODAY")
    }

    @Test
    fun voice_naturalAbsentAndWeightAcrossAll9Languages() {
        val absentCases = listOf(
            Language.ENGLISH to "raju didn't come today",
            Language.TELUGU to "రాజు ఇవాళ రాలేదు",
            Language.HINDI to "राजू आज नहीं आया",
            Language.KANNADA to "ರಾಜು ಇಂದು ಬಂದಿಲ್ಲ",
            Language.MARATHI to "राजू आज आला नाही",
            Language.TAMIL to "ராஜு இன்று வரவில்லை",
            Language.ODIA to "ରାଜୁ ଆଜି ଆସିନାହିଁ",
            Language.GUJARATI to "રાજુ આજે આવ્યો નથી",
            Language.PUNJABI to "ਰਾਜੂ ਅੱਜ ਨਹੀਂ ਆਇਆ"
        )
        for ((lang, text) in absentCases) {
            val res = UniversalVoiceRouter.route(text, lang, kids, emptyList(), emptyList())
            assertTrue("Expected ABSENT for [$lang]: $text", res is VoiceCommandResult.MarkAttendanceConfirm && !res.isPresent)
        }

        val weightCases = listOf(
            Language.TELUGU to "రాజు బరువు 12.8 కిలోలు గుట్టు తిన్నాడు",
            Language.HINDI to "राजू का वजन 11.5 किलो है दाल खाया",
            Language.KANNADA to "ರಾಜು ತೂಕ 11.5 ಕೆಜಿ ಹಾಲು ಕುಡಿದನು",
            Language.MARATHI to "राजूचे वजन 10.5 किलो आहे",
            Language.TAMIL to "ராஜு எடை 11 கிலோ முட்டை சாப்பிட்டான்",
            Language.ODIA to "ରାଜୁ ଓଜନ 10 କିଲୋ ଅଣ୍ଡା ଖାଇଲା",
            Language.GUJARATI to "રાજુનું વજન 10.5 કિલો છે",
            Language.PUNJABI to "ਰਾਜੂ ਦਾ ਵਜ਼ਨ 11 ਕਿਲੋ ਹੈ"
        )
        for ((lang, text) in weightCases) {
            val res = UniversalVoiceRouter.route(text, lang, kids, emptyList(), emptyList())
            assertTrue("Expected VoiceDataEntryDraft for [$lang]: $text", res is VoiceCommandResult.VoiceDataEntryDraft)
            assertTrue("Expected valid weight for [$lang]: $text", (OnDeviceIndicNluEngine.extractWeightKg(text) ?: 0.0) >= 7.0)
        }
    }

    @Test
    fun nlu_extractsChildNameAndWeightAcrossAll9Languages() = kotlinx.coroutines.runBlocking {
        val engine = OnDeviceIndicNluEngine()
        val cases = listOf(
            "en" to "Raju weight is 10.5 kg ate egg",
            "te" to "రాజు బరువు 12.8 కిలోలు గుడ్డు తిన్నాడు",
            "hi" to "राजू का वजन 11.5 किलो है दाल खाया",
            "kn" to "ರಾಜು ತೂಕ 11.5 ಕೆಜಿ ಹಾಲು ಕುಡಿದನು",
            "mr" to "राजूचे वजन 10.5 किलो आहे",
            "ta" to "ராஜு எடை 11 கிலோ முட்டை சாப்பிட்டான்",
            "or" to "ରାଜୁ ଓଜନ 10 କିଲୋ ଅଣ୍ଡା ଖାଇଲା",
            "gu" to "રાજુનું વજન 10.5 કિલો છે",
            "pa" to "ਰਾਜੂ ਦਾ ਵਜ਼ਨ 11 ਕਿਲੋ ਹੈ"
        )
        for ((code, text) in cases) {
            val (draft, _) = engine.extractStructuredObservation(text, code)
            assertEquals("Failed childName for [$code]", "Raju", draft.childName)
            assertTrue("Failed weightKg for [$code]", (draft.weightKg ?: 0.0) >= 10.0)
        }
    }

    @Test
    fun nlu_spokenNumberWordsInTamilGujaratiPunjabiTelugu() {
        assertEquals(10.0, OnDeviceIndicNluEngine.extractWeightKg("ராஜு எடை பத்து கிலோ") ?: -1.0, 0.01)
        assertEquals(10.0, OnDeviceIndicNluEngine.extractWeightKg("રાજુ વજન દસ કિલો") ?: -1.0, 0.01)
        assertEquals(10.0, OnDeviceIndicNluEngine.extractWeightKg("ਰਾਜੂ ਵਜ਼ਨ ਦਸ ਕਿਲੋ") ?: -1.0, 0.01)
        assertEquals(12.5, OnDeviceIndicNluEngine.extractWeightKg("రాజు బరువు పన్నెండున్నర కిలోలు") ?: -1.0, 0.01)
    }

    @Test
    fun voice_allSectionQueriesAndWordBoundaries() {
        val shivaniKids = listOf(child("c_shiva", "Shiva"), child("c_chitti", "Chitti"))
        val noFalseShiva = UniversalVoiceRouter.route("Shivani record", Language.ENGLISH, shivaniKids, emptyList(), emptyList())
        assertTrue(noFalseShiva is VoiceCommandResult.SearchQuery)

        val speech = UniversalVoiceRouter.route("chitti speech therapy", Language.ENGLISH, shivaniKids, emptyList(), emptyList())
        assertTrue(speech is VoiceCommandResult.OpenChild && speech.section == com.balamitra.core.model.ChildSection.SPEECH)

        val timeline = UniversalVoiceRouter.route("chitti timeline", Language.ENGLISH, shivaniKids, emptyList(), emptyList())
        assertTrue(timeline is VoiceCommandResult.OpenChild && timeline.section == com.balamitra.core.model.ChildSection.TIMELINE)

        val parent = UniversalVoiceRouter.route("explain to chitti parent", Language.ENGLISH, shivaniKids, emptyList(), emptyList())
        assertTrue(parent is VoiceCommandResult.OpenChild && parent.action == com.balamitra.core.model.ChildVoiceAction.PARENT_EXPLAIN)
    }
}
