package com.balamitra.data.local

import com.balamitra.core.model.HealthScreeningOutcome
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExtendedSeedData {
    private val now = System.currentTimeMillis()
    private val oneDay = 86_400_000L

    // Additional children to ensure all 5 age categories (0-6m, 6-12m, 1-3y, 3-6y, >6y) are populated
    val extraAgeCategoryChildren = listOf(
        ChildEntity(
            id = "child_aarav_infant",
            name = "Aarav",
            ageYears = 0,
            gender = "M",
            preferredLanguage = "te",
            baselineNotes = "3 months old newborn. Exclusive breastfeeding, steady head control emerging.",
            fatherName = "Sri R. Kiran",
            motherName = "Smt. Anitha",
            enrollmentId = "ICDS-TG-HYD-2026-016",
            villageWard = "Bachupally Ward-1",
            aadhaarLast4 = "4401",
            isDemoChild = true,
            familyId = "FAM-BCH-002",
            dobEpochMs = now - (95L * oneDay),
            immunizationSummary = "BCG, OPV-0, Hep-B0, Pentavalent-1"
        ),
        ChildEntity(
            id = "child_diya_infant",
            name = "Diya",
            ageYears = 0,
            gender = "F",
            preferredLanguage = "hi",
            baselineNotes = "9 months old. Sits without support, started mashed complementary feeding.",
            fatherName = "Sri P. Ramesh",
            motherName = "Smt. Deepa",
            enrollmentId = "ICDS-TG-HYD-2026-017",
            villageWard = "Bachupally Ward-2",
            aadhaarLast4 = "5512",
            isDemoChild = true,
            familyId = "FAM-BCH-003",
            dobEpochMs = now - (275L * oneDay),
            immunizationSummary = "BCG, OPV 1-3, Pentavalent 1-3, MR-1 due"
        ),
        ChildEntity(
            id = "child_karthik_7y",
            name = "Karthik",
            ageYears = 7,
            gender = "M",
            preferredLanguage = "te",
            baselineNotes = "7 years old (84 months). Primary school bridge follow-up & nutrition monitoring.",
            fatherName = "Sri K. Mohan",
            motherName = "Smt. Sunitha",
            enrollmentId = "ICDS-TG-HYD-2019-018",
            villageWard = "Bachupally Ward-1",
            aadhaarLast4 = "6623",
            isDemoChild = true,
            familyId = "FAM-BCH-001",
            dobEpochMs = now - (2560L * oneDay),
            immunizationSummary = "DPT Booster-2 Complete"
        )
    )

    val families = listOf(
        FamilyProfileEntity(
            familyId = "FAM-BCH-001",
            headOfFamily = "Sri K. Mohan",
            familyType = "JOINT",
            totalMembers = 6,
            siblingsCount = 2,
            childrenCount = 2,
            primaryCaregiver = "Smt. Sunitha (Mother)",
            guardianPhone = "9848011223",
            villageWard = "Bachupally Ward-1",
            householdNotes = "Safe drinking water tap; BPL Ration card active.",
            hasDiabetes = true,
            hasHypertension = false,
            hasCardiovascular = false,
            hasHereditary = false,
            hasCongenital = false,
            otherChronicConditions = "Paternal grandmother has Type-2 Diabetes",
            requiresAttentionFlag = true,
            attentionReason = "Family history of diabetes — monitor maternal gestational glucose & child BMI."
        ),
        FamilyProfileEntity(
            familyId = "FAM-BCH-002",
            headOfFamily = "Sri R. Kiran",
            familyType = "NUCLEAR",
            totalMembers = 4,
            siblingsCount = 1,
            childrenCount = 2,
            primaryCaregiver = "Smt. Anitha (Mother)",
            guardianPhone = "9848022334",
            villageWard = "Bachupally Ward-1",
            householdNotes = "Postnatal home; clean kitchen & iron-rich kitchen garden.",
            hasDiabetes = false,
            hasHypertension = true,
            hasCardiovascular = false,
            hasHereditary = false,
            hasCongenital = false,
            otherChronicConditions = "Mother had mild gestational hypertension",
            requiresAttentionFlag = true,
            attentionReason = "Monitor maternal BP during postnatal checkups."
        ),
        FamilyProfileEntity(
            familyId = "FAM-BCH-003",
            headOfFamily = "Sri P. Ramesh",
            familyType = "NUCLEAR",
            totalMembers = 3,
            siblingsCount = 0,
            childrenCount = 1,
            primaryCaregiver = "Smt. Deepa (Mother)",
            guardianPhone = "9848033445",
            villageWard = "Bachupally Ward-2",
            householdNotes = "Daily wage household; eligible for THR.",
            hasDiabetes = false,
            hasHypertension = false,
            hasCardiovascular = false,
            hasHereditary = false,
            hasCongenital = false
        ),
        FamilyProfileEntity(
            familyId = "FAM-BCH-004",
            headOfFamily = "Sri P. Satyam",
            familyType = "JOINT",
            totalMembers = 5,
            siblingsCount = 1,
            childrenCount = 2,
            primaryCaregiver = "Smt. P. Anasuya (Mother)",
            guardianPhone = "9848044556",
            villageWard = "Bachupally Ward-4",
            householdNotes = "Supportive family; Shiva enrolled in RBSK speech follow-up.",
            hasHereditary = true,
            hasCongenital = false,
            otherChronicConditions = "Mild speech delay history in uncle during childhood",
            requiresAttentionFlag = true,
            attentionReason = "Prioritize early speech & hearing screening (DEIC)."
        )
    )

    val pregnantWomen = listOf(
        PregnantWomanEntity(
            id = "preg_sunitha",
            familyId = "FAM-BCH-001",
            name = "Sunitha",
            ageYears = 26,
            husbandName = "Sri K. Mohan",
            phone = "9848011223",
            villageWard = "Bachupally Ward-1",
            registrationDateMs = now - (140L * oneDay),
            lmpDateMs = now - (195L * oneDay),
            expectedDeliveryDateMs = now + (85L * oneDay),
            trimester = 3,
            previousPregnancies = 1,
            previousComplications = "None",
            weightKg = 56.4,
            hemoglobinGdL = 10.6,
            bpSystolic = 118,
            bpDiastolic = 76,
            nutritionNotes = "Taking hot cooked meal, boiled egg & iron-folic acid daily.",
            ancVisitsCompleted = 3,
            ifaTabletsCount = 90,
            ttImmunizationStatus = "TT-1 & TT-2 Complete",
            nextAppointmentMs = now + (5L * oneDay),
            isHighRisk = false,
            highRiskReason = "",
            referralStatus = "NONE"
        ),
        PregnantWomanEntity(
            id = "preg_kavitha",
            familyId = "FAM-BCH-005",
            name = "Kavitha",
            ageYears = 29,
            husbandName = "Sri S. Venkatesh",
            phone = "9848055667",
            villageWard = "Bachupally Ward-3",
            registrationDateMs = now - (160L * oneDay),
            lmpDateMs = now - (210L * oneDay),
            expectedDeliveryDateMs = now + (70L * oneDay),
            trimester = 3,
            previousPregnancies = 2,
            previousComplications = "Previous low birth weight",
            weightKg = 51.0,
            hemoglobinGdL = 8.4,
            bpSystolic = 142,
            bpDiastolic = 92,
            nutritionNotes = "Needs high-iron greens, ragi malt & rest.",
            ancVisitsCompleted = 3,
            ifaTabletsCount = 60,
            ttImmunizationStatus = "TT-1 Complete, Booster due",
            nextAppointmentMs = now + (1L * oneDay),
            isHighRisk = true,
            highRiskReason = "Moderate-Severe Anemia (Hb 8.4) & Elevated BP (142/92)",
            referralStatus = "REFERRED_PHC"
        ),
        PregnantWomanEntity(
            id = "preg_priya",
            familyId = "FAM-BCH-006",
            name = "Priya",
            ageYears = 23,
            husbandName = "Sri N. Suresh",
            phone = "9848066778",
            villageWard = "Bachupally Ward-2",
            registrationDateMs = now - (30L * oneDay),
            lmpDateMs = now - (75L * oneDay),
            expectedDeliveryDateMs = now + (205L * oneDay),
            trimester = 1,
            previousPregnancies = 0,
            previousComplications = "First pregnancy",
            weightKg = 49.5,
            hemoglobinGdL = 11.4,
            bpSystolic = 112,
            bpDiastolic = 72,
            nutritionNotes = "Started folic acid supplementation; mild morning nausea.",
            ancVisitsCompleted = 1,
            ifaTabletsCount = 30,
            ttImmunizationStatus = "TT-1 Scheduled",
            nextAppointmentMs = now + (14L * oneDay),
            isHighRisk = false
        )
    )

    val postnatalWomen = listOf(
        PostnatalWomanEntity(
            id = "pnc_anitha",
            familyId = "FAM-BCH-002",
            name = "Anitha",
            husbandName = "Sri R. Kiran",
            phone = "9848022334",
            villageWard = "Bachupally Ward-1",
            deliveryDateMs = now - (95L * oneDay),
            deliveryType = "Normal Institutional (PHC)",
            maternalHealthNotes = "Recovering well; BP 126/82 monitored.",
            newbornName = "Aarav",
            newbornGender = "M",
            newbornWeightKg = 2.9,
            breastfeedingStatus = "Exclusive Breastfeeding (Good latch)",
            nutritionNotes = "Receiving THR, protein laddu & calcium tablets.",
            pncVisitsCompleted = 4,
            supplementationStatus = "IFA & Calcium active",
            nextFollowUpMs = now + (7L * oneDay),
            referralHistory = "No complications"
        ),
        PostnatalWomanEntity(
            id = "pnc_deepa",
            familyId = "FAM-BCH-003",
            name = "Deepa",
            husbandName = "Sri P. Ramesh",
            phone = "9848033445",
            villageWard = "Bachupally Ward-2",
            deliveryDateMs = now - (275L * oneDay),
            deliveryType = "C-Section (District Hospital)",
            maternalHealthNotes = "Surgical scar healed; hemoglobin 11.2 g/dL.",
            newbornName = "Diya",
            newbornGender = "F",
            newbornWeightKg = 2.6,
            breastfeedingStatus = "Continued Breastfeeding + Mashed Complementary Foods",
            nutritionNotes = "Encouraged iron-rich greens and mashed dal.",
            pncVisitsCompleted = 6,
            supplementationStatus = "Completed 180-day PNC IFA",
            nextFollowUpMs = now + (12L * oneDay),
            referralHistory = "Routine postnatal discharge"
        )
    )

    val healthChecklists = listOf(
        HealthChecklistEntity(
            id = 1L,
            childId = "child_shiva",
            childName = "Shiva",
            timestampEpochMs = now - (7L * oneDay),
            tongueOralSigns = "Reduced tongue elevation during speech sounds",
            customNotes = "Visual flashcards help engagement; hearing & speech check suggested.",
            guardianConsent = true,
            outcome = HealthScreeningOutcome.FOLLOW_UP_RECOMMENDED,
            referralStatus = "PENDING_PHC",
            followUpComments = "Scheduled RBSK mobile team review next Tuesday."
        ),
        HealthChecklistEntity(
            id = 2L,
            childId = "child_radha",
            childName = "Radha",
            timestampEpochMs = now - (10L * oneDay),
            boneLegSigns = "Mild inward knee alignment noted during standing",
            spinalPostureSigns = "Prefers seated support during longer activities",
            customNotes = "High-calcium ragi diet and seated play active.",
            guardianConsent = true,
            outcome = HealthScreeningOutcome.MEDICAL_EVALUATION_RECOMMENDED,
            referralStatus = "PENDING_PHC",
            followUpComments = "Referred to DEIC physiotherapy specialist."
        )
    )

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
