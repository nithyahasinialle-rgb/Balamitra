package com.balamitra

import com.balamitra.ai.OnDeviceIndicNluEngine
import com.balamitra.ai.UniversalVoiceRouter
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.model.AgeCategory
import com.balamitra.core.model.Language
import com.balamitra.data.local.ExtendedSeedData
import com.balamitra.data.local.SeedData
import com.balamitra.domain.ChildEnrollmentVoiceParser
import com.balamitra.domain.biometric.FaceRecognitionEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BalamitraUpgradeTest {

    @Test
    fun ageCategoryComputesAllFiveBucketsFromDob() {
        val now = 1_796_000_000_000L
        val day = 86_400_000L

        assertEquals(AgeCategory.INFANT_0_6M, AgeCategory.fromDob(now - (90L * day), now))
        assertEquals(AgeCategory.INFANT_6_12M, AgeCategory.fromDob(now - (270L * day), now))
        assertEquals(AgeCategory.TODDLER_1_3Y, AgeCategory.fromDob(now - (600L * day), now))
        assertEquals(AgeCategory.PRESCHOOL_3_6Y, AgeCategory.fromDob(now - (1500L * day), now))
        assertEquals(AgeCategory.ABOVE_6Y, AgeCategory.fromDob(now - (2600L * day), now))
    }

    @Test
    fun universalVoiceRouterOpensSunithaAndHandlesCommands() {
        val allChildren = SeedData.children + ExtendedSeedData.extraAgeCategoryChildren
        val res1 = UniversalVoiceRouter.route(
            utterance = "Sunitha record open cheyyandi",
            lang = Language.TELUGU,
            children = allChildren,
            pregnantWomen = ExtendedSeedData.pregnantWomen,
            postnatalWomen = ExtendedSeedData.postnatalWomen
        )
        assertTrue(res1 is VoiceCommandResult.OpenPregnant)
        assertEquals("Sunitha", (res1 as VoiceCommandResult.OpenPregnant).woman.name)

        val res2 = UniversalVoiceRouter.route(
            utterance = "Today summary",
            lang = Language.ENGLISH,
            children = allChildren,
            pregnantWomen = ExtendedSeedData.pregnantWomen,
            postnatalWomen = ExtendedSeedData.postnatalWomen
        )
        assertTrue(res2 is VoiceCommandResult.DailySummary)

        val res3 = UniversalVoiceRouter.route(
            utterance = "Mark Raju present",
            lang = Language.ENGLISH,
            children = allChildren,
            pregnantWomen = ExtendedSeedData.pregnantWomen,
            postnatalWomen = ExtendedSeedData.postnatalWomen
        )
        assertTrue(res3 is VoiceCommandResult.MarkAttendanceConfirm)
        assertEquals("Raju", (res3 as VoiceCommandResult.MarkAttendanceConfirm).child.name)
    }

    @Test
    fun faceTemplateEncryptionRoundTripMatches() {
        val sample = FloatArray(64) { i -> (i - 32) / 64f }
        val encrypted = FaceRecognitionEngine.encryptTemplate(sample)
        val decrypted = FaceRecognitionEngine.decryptTemplate(encrypted)
        assertEquals(64, decrypted.size)
        for (i in sample.indices) {
            assertEquals(sample[i], decrypted[i], 1e-6f)
        }
    }

    @Test
    fun teluguAndIndicWeightExtractionHandlesAllEdgeCases() = runBlocking {
        // 1. Spoken Telugu number words + "పాయింట్"
        assertEquals(12.8, OnDeviceIndicNluEngine.extractWeightKg("అతని బరువు పన్నెండు పాయింట్ ఎనిమిది కిలోలు")!!, 0.01)
        // 2. Spoken Telugu "న్నర" (half kilo) + "కేజీలు"
        assertEquals(12.5, OnDeviceIndicNluEngine.extractWeightKg("రవి బరువు పన్నెండున్నర కేజీలు")!!, 0.01)
        // 3. Spoken Telugu kilos + grams ("15 కిలోల 800 గ్రాములు")
        assertEquals(15.8, OnDeviceIndicNluEngine.extractWeightKg("శివ బరువు 15 కిలోల 800 గ్రాములు")!!, 0.01)
        // 4. Telugu filler word ("సుమారు") between బరువు and number
        assertEquals(9.6, OnDeviceIndicNluEngine.extractWeightKg("రాజు బరువు సుమారు 9.6 కేజీలు")!!, 0.01)
        // 5. Comma decimal & abbreviated కే.జీ
        assertEquals(12.8, OnDeviceIndicNluEngine.extractWeightKg("12,8 కే.జీ")!!, 0.01)
        // 6. Spoken integer word ("పదకొండు కిలోలు")
        assertEquals(11.0, OnDeviceIndicNluEngine.extractWeightKg("పదకొండు కిలోలు")!!, 0.01)
        // 7. Hindi, Kannada, Marathi
        assertEquals(12.6, OnDeviceIndicNluEngine.extractWeightKg("राधा का वजन 12.6 किलो है")!!, 0.01)
        assertEquals(15.8, OnDeviceIndicNluEngine.extractWeightKg("ಶಿವ ತೂಕ 15.8 ಕೆಜಿ")!!, 0.01)
        assertEquals(9.8, OnDeviceIndicNluEngine.extractWeightKg("राजूचे वजन 9.8 किलो")!!, 0.01)
        // 8. Boundary & invalid inputs must return null safely
        assertNull(OnDeviceIndicNluEngine.extractWeightKg(""))
        assertNull(OnDeviceIndicNluEngine.extractWeightKg("95 cm"))
        assertNull(OnDeviceIndicNluEngine.extractWeightKg("బరువు 2026"))

        // 9. Full NLU + Enrollment parser integration in Telugu (including ASR "గుట్టు" -> Egg)
        val engine = OnDeviceIndicNluEngine()
        val (draft, _) = engine.extractStructuredObservation("శివ బరువు పదిహేను పాయింట్ ఎనిమిది కిలోలు, అన్నం పప్పు గుట్టు తిన్నాడు", "te")
        assertEquals("Shiva", draft.childName)
        assertEquals(15.8, draft.weightKg!!, 0.01)
        assertTrue(draft.foodsObserved.contains("Rice"))
        assertTrue(draft.foodsObserved.contains("Dal"))
        assertTrue(draft.foodsObserved.contains("Egg"))

        val enrolled = ChildEnrollmentVoiceParser.parse("రాజు వయస్సు 2 సంవత్సరాలు బరువు పదిన్నర కిలోలు")
        assertEquals(10.5, enrolled.weightKg!!, 0.01)
    }
}
