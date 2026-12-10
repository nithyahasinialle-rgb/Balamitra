package com.balamitra

import com.balamitra.ai.UniversalVoiceRouter
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.model.AgeCategory
import com.balamitra.core.model.Language
import com.balamitra.data.local.ExtendedSeedData
import com.balamitra.data.local.SeedData
import com.balamitra.domain.biometric.FaceRecognitionEngine
import org.junit.Assert.assertEquals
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
}
