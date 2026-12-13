package com.balamitra.core.model

import kotlinx.serialization.Serializable

enum class Language(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val localeTag: String
) {
    ENGLISH("en", "English", "English", "en-IN"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN"),
    TELUGU("te", "Telugu", "తెలుగు", "te-IN"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ", "kn-IN"),
    MARATHI("mr", "Marathi", "मराठी", "mr-IN"),
    TAMIL("ta", "Tamil", "தமிழ்", "ta-IN"),
    ODIA("or", "Odia", "ଓଡ଼ିଆ", "or-IN"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી", "gu-IN"),
    PUNJABI("pa", "Punjabi", "ਪੰਜਾਬੀ", "pa-IN")
}

enum class ChildSection {
    TOP,
    DIET,
    SPEECH,
    INTELLIGENCE,
    ACTIVITY,
    TIMELINE
}

enum class ChildVoiceAction {
    NONE,
    CONNECT_DOTS,
    WHAT_CHANGED,
    WHY_THIS,
    PARENT_EXPLAIN
}

enum class UserRole(val id: String) {
    ANGANWADI_WORKER("ANGANWADI_WORKER"),
    PRE_PRIMARY_TEACHER("PRE_PRIMARY_TEACHER"),
    COMBINED("COMBINED")
}

enum class AgeCategory(val minMonths: Int, val maxMonths: Int) {
    INFANT_0_6M(0, 6),
    INFANT_6_12M(6, 12),
    TODDLER_1_3Y(12, 36),
    PRESCHOOL_3_6Y(36, 72),
    ABOVE_6Y(72, 240);

    companion object {
        fun fromDob(dobEpochMs: Long, nowMs: Long = System.currentTimeMillis()): AgeCategory {
            val months = calculateAgeMonths(dobEpochMs, nowMs)
            return when {
                months < 6 -> INFANT_0_6M
                months < 12 -> INFANT_6_12M
                months < 36 -> TODDLER_1_3Y
                months < 72 -> PRESCHOOL_3_6Y
                else -> ABOVE_6Y
            }
        }

        fun calculateAgeMonths(dobEpochMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
            val diffDays = ((nowMs - dobEpochMs).coerceAtLeast(0L) / 86_400_000L).toInt()
            return (diffDays / 30.4375).toInt().coerceAtLeast(0)
        }
    }
}

enum class HealthScreeningOutcome {
    NO_CONCERN,
    FOLLOW_UP_RECOMMENDED,
    MEDICAL_EVALUATION_RECOMMENDED
}

enum class GrowthStatus {
    STABLE,
    INCREASING,
    DECREASING,
    NEEDS_REVIEW
}

enum class DevelopmentDomain(val label: String) {
    MOTOR("Motor Skills"),
    LANGUAGE_COGNITIVE("Language & Cognitive"),
    SOCIO_EMOTIONAL("Social & Emotional"),
    SELF_CARE("Daily Self-Care")
}

enum class ActivityOutcome(val label: String, val emoji: String) {
    INDEPENDENT("Did Independently", "😊"),
    NEEDED_HELP("Needed Help", "😐"),
    COULD_NOT_DO("Could Not Do", "😟")
}

enum class OverrideReason(val label: String) {
    NOT_SUITABLE_TODAY("Not suitable today"),
    CHILD_TIRED("Child is tired"),
    ALREADY_DID_THIS("Child already did this"),
    DIFFERENT_PREFERRED("Different activity preferred"),
    OTHER("Other reason")
}

enum class MaterialLocation {
    ANGANWADI,
    HOME,
    BOTH
}

@Serializable
data class StructuredObservationDraft(
    val childId: String? = null,
    val childName: String,
    val ageYears: Int,
    val weightKg: Double? = null,
    val heightCm: Double? = null,
    val foodsObserved: List<String> = emptyList(),
    val developmentObservations: List<String> = emptyList(),
    val targetDomain: String = "LANGUAGE_COGNITIVE",
    val rawUtterance: String = "",
    val detectedLanguage: String = "en",
    val confidence: Double = 0.94,
    val observationDateMillis: Long = System.currentTimeMillis(),
    val observationDateFormatted: String = ""
)

data class WhatChangedResult(
    val childName: String,
    val growthDelta: String,
    val growthTrajectory: GrowthStatus,
    val participationNotes: List<String>,
    val areasNeedingSupport: List<String>,
    val suggestedNextStep: String
)

data class ConnectTheDotsResult(
    val title: String,
    val patternIdentified: String,
    val historicalEvidence: List<String>,
    val recommendation: String,
    val domain: DevelopmentDomain
)

data class WhyEvidenceResult(
    val title: String,
    val evidencePoints: List<String>,
    val conclusion: String
)

data class ActivityRecommendation(
    val id: String,
    val title: String,
    val domain: DevelopmentDomain,
    val durationMinutes: Int,
    val requiredMaterials: List<String>,
    val steps: List<String>,
    val whatToObserve: String,
    val whyEvidence: WhyEvidenceResult,
    val parentExplanation: String
)

data class CentreInsightSummary(
    val activeChildrenCount: Int,
    val observationsLoggedThisWeek: Int,
    val activitiesCompletedThisWeek: Int,
    val followupsPendingCount: Int,
    val topFocusDomains: List<Pair<DevelopmentDomain, Int>>,
    val resourceHighlight: String
)

data class BenchmarkMetrics(
    val sttLatencyMs: Long = 0,
    val nluLatencyMs: Long = 0,
    val structuredJsonValid: Boolean = true,
    val memoryUsageMb: Double = 0.0,
    val isOfflineEngine: Boolean = true
)
