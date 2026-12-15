package com.balamitra

import com.balamitra.ai.ParentExplanationGenerator
import com.balamitra.ai.UniversalVoiceRouter
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.localization.HealthGalleryStrings
import com.balamitra.core.localization.getStrings
import com.balamitra.core.model.Language
import com.balamitra.data.local.ExtendedSeedData
import com.balamitra.data.local.SeedData
import com.balamitra.data.sync.NetworkTrafficMonitor
import com.balamitra.domain.nutrition.MultiDayNutritionEngine
import com.balamitra.domain.speech.SpeechTherapyGuidelines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultilingualAndSyncUpgradeTest {

    @Test
    fun allNineLanguagesHaveValidLocaleTagsAndDistinctUiStrings() {
        val enStrings = getStrings(Language.ENGLISH)
        val galleryEn = HealthGalleryStrings.galleryTitle(Language.ENGLISH)
        val extEn = ExtendedStrings.healthGalleryTitle(Language.ENGLISH)

        Language.entries.forEach { lang ->
            assertTrue("Missing BCP-47 localeTag for $lang", lang.localeTag.isNotBlank())
            val strings = getStrings(lang)
            assertTrue(strings.appName.isNotBlank())
            assertTrue(strings.navToday.isNotBlank())
            assertTrue(HealthGalleryStrings.galleryTitle(lang).isNotBlank())
            assertTrue(ExtendedStrings.needsAttentionTitle(lang).isNotBlank())
            if (lang != Language.ENGLISH) {
                assertNotEquals("appStrings navToday must translate for $lang", enStrings.navToday, strings.navToday)
                assertNotEquals("HealthGalleryStrings must translate for $lang", galleryEn, HealthGalleryStrings.galleryTitle(lang))
                assertNotEquals("ExtendedStrings must translate for $lang", extEn, ExtendedStrings.healthGalleryTitle(lang))
            }
        }
    }

    @Test
    fun healthGalleryCategoriesAreLocalizedAcrossAllNineLanguages() {
        val categoryIds = listOf(
            "head_skull", "eye", "tongue_oral", "syndromic_face",
            "adenoid_facies", "other_physical", "nails", "bone_legs", "spine"
        )
        Language.entries.forEach { lang ->
            categoryIds.forEach { id ->
                val cat = HealthGalleryStrings.category(id, lang)
                assertTrue("Title blank for $id in $lang", cat.title.isNotBlank())
                assertTrue("Normal guide blank for $id in $lang", cat.normalGuide.isNotBlank())
                assertTrue("Signs empty for $id in $lang", cat.signs.isNotEmpty())
                assertTrue("Doctor advice blank for $id in $lang", cat.doctorAdvice.isNotBlank())
                if (lang != Language.ENGLISH) {
                    val enCat = HealthGalleryStrings.category(id, Language.ENGLISH)
                    assertNotEquals("Title fell back to English for $id in $lang", enCat.title, cat.title)
                }
            }
        }
    }

    @Test
    fun parentExplanationGeneratorIncludesChildStatsAndSpeechTipInAllLanguages() {
        val enPair = ParentExplanationGenerator.generateExplanation(
            childName = "Raju",
            targetLanguage = Language.ENGLISH,
            hasInstructionNeed = true,
            latestWeightKg = 9.8,
            latestMealSummary = "Rice, Dal",
            needsSpeechSupport = true
        )
        assertTrue(enPair.first.contains("Raju"))
        assertTrue(enPair.first.contains("9.8 kg"))
        assertTrue(enPair.first.contains("Rice, Dal"))
        assertTrue(enPair.second.isNotBlank())

        Language.entries.forEach { lang ->
            val (msg, tip) = ParentExplanationGenerator.generateExplanation(
                childName = "Chitti",
                targetLanguage = lang,
                hasInstructionNeed = false,
                latestWeightKg = 11.4,
                latestMealSummary = "Egg, Khichdi",
                needsSpeechSupport = true
            )
            assertTrue("Message blank for $lang", msg.contains("Chitti") && msg.contains("11.4 kg"))
            assertTrue("Home tip blank for $lang", tip.isNotBlank())
            if (lang != Language.ENGLISH) {
                assertNotEquals("Parent message fell back to English for $lang", enPair.first, msg)
            }
        }
    }

    @Test
    fun speechMilestonesAndMultiDayNutritionTranslateCleanlyAcrossNineLanguages() {
        Language.entries.forEach { lang ->
            val milestones = SpeechTherapyGuidelines.getAgeMilestones(lang)
            assertEquals("Expected 5 milestone age brackets for $lang", 5, milestones.size)
            milestones.forEach { m ->
                assertTrue(m.ageMonthsRange.isNotBlank())
                assertTrue(m.expectedMilestone.isNotBlank())
                assertTrue(m.redFlagIndicator.isNotBlank())
                if (lang == Language.KANNADA) {
                    assertFalse("Kannada text leaked Telugu script", m.redFlagIndicator.contains("ించ"))
                }
            }

            val nutrition = MultiDayNutritionEngine.analyzeMultiDayNutrition("Ananya", emptyList(), lang)
            assertTrue(nutrition.daysStrip.isNotEmpty())
            assertTrue(nutrition.diversityRating.isNotBlank())
            assertTrue(nutrition.mainObservation.isNotBlank())
            assertTrue(nutrition.actionableSuggestion.isNotBlank())
            assertTrue(nutrition.recommendedFoodsToAdd.isNotEmpty())
        }
    }

    @Test
    fun networkTelemetrySha256AndByteFormattingAreDeterministic() {
        val sampleJson = """{"type":"ATTENDANCE","id":"child_raju_2026-12-13","action":"UPSERT"}"""
        val hash1 = NetworkTrafficMonitor.sha256Hex(sampleJson)
        val hash2 = NetworkTrafficMonitor.sha256Hex(sampleJson)
        val differentHash = NetworkTrafficMonitor.sha256Hex("""{"type":"ATTENDANCE","id":"child_ravi_2026-12-13"}""")

        assertEquals(16, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(hash1, differentHash)
        assertEquals("0.00 KB", NetworkTrafficMonitor.formatBytes(0L))
        assertEquals("2.00 KB", NetworkTrafficMonitor.formatBytes(2048L))
        assertEquals("1.50 MB", NetworkTrafficMonitor.formatBytes(1_572_864L))
    }

    @Test
    fun universalVoiceAttendanceAndGalleryRoutesWorkDirectlyWithoutPhotos() {
        val allChildren = SeedData.children + ExtendedSeedData.extraAgeCategoryChildren

        val absentCmd = UniversalVoiceRouter.route(
            utterance = "Chitti ivalla raledu",
            lang = Language.TELUGU,
            children = allChildren,
            pregnantWomen = ExtendedSeedData.pregnantWomen,
            postnatalWomen = ExtendedSeedData.postnatalWomen
        )
        assertTrue(absentCmd is VoiceCommandResult.MarkAttendanceConfirm)
        val confirm = absentCmd as VoiceCommandResult.MarkAttendanceConfirm
        assertEquals("Chitti", confirm.child.name)
        assertFalse(confirm.isPresent)

        val galleryCmd = UniversalVoiceRouter.route(
            utterance = "Open health gallery",
            lang = Language.TAMIL,
            children = allChildren,
            pregnantWomen = ExtendedSeedData.pregnantWomen,
            postnatalWomen = ExtendedSeedData.postnatalWomen
        )
        assertTrue(galleryCmd is VoiceCommandResult.OpenHealthGallery)
        assertTrue((galleryCmd as VoiceCommandResult.OpenHealthGallery).spokenReply.isNotBlank())
    }

    @Test
    fun allFiveTabsOpenIndependentlyAcrossIndicAndRomanizedSpeech() {
        val allChildren = SeedData.children + ExtendedSeedData.extraAgeCategoryChildren
        val cases = listOf(
            Triple(Language.HINDI, "bacche ka records open keejiye", "CHILDREN"),
            Triple(Language.HINDI, "mathru evam shishyu records open keejiye", "MATERNAL"),
            Triple(Language.HINDI, "aaj mujhe kya karna hai?", "TODAY"),
            Triple(Language.TELUGU, "eeroju nenem cheyyali", "TODAY"),
            Triple(Language.TELUGU, "వివరాలు చూపించు", "INSIGHTS"),
            Triple(Language.TAMIL, "வகுப்பறை திற", "CLASSROOM"),
            Triple(Language.KANNADA, "ತಾಯಿ ಆರೈಕೆ ತೆರೆಯಿರಿ", "MATERNAL"),
            Triple(Language.MARATHI, "मुले नोंदणी उघडा", "CHILDREN"),
            Triple(Language.ODIA, "ଆଜିର କାମ", "TODAY"),
            Triple(Language.GUJARATI, "વિશ્લેષણ બતાવો", "INSIGHTS"),
            Triple(Language.PUNJABI, "ਬੱਚੇ ਦਿਖਾਓ", "CHILDREN")
        )
        cases.forEach { (lang, text, expectedDest) ->
            val res = UniversalVoiceRouter.route(
                utterance = text,
                lang = lang,
                children = allChildren,
                pregnantWomen = ExtendedSeedData.pregnantWomen,
                postnatalWomen = ExtendedSeedData.postnatalWomen
            )
            assertTrue("Expected Navigate($expectedDest) for [$lang] '$text', got $res", res is VoiceCommandResult.Navigate)
            assertEquals(expectedDest, (res as VoiceCommandResult.Navigate).destination)
        }
    }
}
