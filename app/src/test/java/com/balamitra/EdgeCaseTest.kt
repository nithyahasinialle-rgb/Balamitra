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

    private val kids = listOf(child("c1", "Raju"), child("c2", "Shiva"), child("c3", "Anji"), child("c4", "Chitti"))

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
}
