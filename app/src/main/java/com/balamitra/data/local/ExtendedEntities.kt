package com.balamitra.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.balamitra.core.model.HealthScreeningOutcome

@Entity(tableName = "family_profiles")
data class FamilyProfileEntity(
    @PrimaryKey val familyId: String,
    val headOfFamily: String,
    val familyType: String, // "JOINT" or "NUCLEAR"
    val totalMembers: Int,
    val siblingsCount: Int,
    val childrenCount: Int,
    val primaryCaregiver: String,
    val guardianPhone: String,
    val villageWard: String,
    val householdNotes: String,
    val hasDiabetes: Boolean = false,
    val hasHypertension: Boolean = false,
    val hasCardiovascular: Boolean = false,
    val hasHereditary: Boolean = false,
    val hasCongenital: Boolean = false,
    val otherChronicConditions: String = "",
    val requiresAttentionFlag: Boolean = false,
    val attentionReason: String = "",
    val syncStatus: String = "SYNCED",
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "pregnant_women")
data class PregnantWomanEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val name: String,
    val ageYears: Int,
    val husbandName: String,
    val phone: String,
    val villageWard: String,
    val registrationDateMs: Long,
    val lmpDateMs: Long,
    val expectedDeliveryDateMs: Long,
    val trimester: Int, // 1, 2, 3
    val previousPregnancies: Int,
    val previousComplications: String,
    val weightKg: Double,
    val hemoglobinGdL: Double,
    val bpSystolic: Int,
    val bpDiastolic: Int,
    val nutritionNotes: String,
    val ancVisitsCompleted: Int,
    val ifaTabletsCount: Int,
    val ttImmunizationStatus: String,
    val nextAppointmentMs: Long,
    val isHighRisk: Boolean = false,
    val highRiskReason: String = "",
    val referralStatus: String = "NONE", // NONE, REFERRED_PHC, FOLLOW_UP_DONE
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "postnatal_women")
data class PostnatalWomanEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val name: String,
    val husbandName: String,
    val phone: String,
    val villageWard: String,
    val deliveryDateMs: Long,
    val deliveryType: String, // "Normal Institutional", "C-Section"
    val maternalHealthNotes: String,
    val newbornName: String,
    val newbornGender: String,
    val newbornWeightKg: Double,
    val breastfeedingStatus: String,
    val nutritionNotes: String,
    val pncVisitsCompleted: Int,
    val supplementationStatus: String,
    val nextFollowUpMs: Long,
    val referralHistory: String = "No complications",
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "health_checklists")
data class HealthChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val childName: String,
    val timestampEpochMs: Long = System.currentTimeMillis(),
    val headSkullSigns: String = "",
    val eyeSigns: String = "",
    val tongueOralSigns: String = "",
    val syndromicFaceSigns: String = "",
    val adenoidFaciesSigns: String = "",
    val otherPhysicalSigns: String = "",
    val nailSigns: String = "",
    val boneLegSigns: String = "",
    val spinalPostureSigns: String = "",
    val customNotes: String = "",
    val photoPath: String? = null,
    val guardianConsent: Boolean = false,
    val outcome: HealthScreeningOutcome = HealthScreeningOutcome.NO_CONCERN,
    val referralStatus: String = "NONE", // NONE, PENDING_PHC, COMPLETED
    val followUpComments: String = "",
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "face_templates")
data class FaceTemplateEntity(
    @PrimaryKey val childId: String,
    val childName: String,
    val encryptedTemplate: String, // AES/Base64-encoded normalized facial feature vector
    val consentGranted: Boolean = true,
    val guardianName: String = "",
    val guardianPhotoBase64: String? = null, // Verification thumbnail captured alongside parental consent
    val guardianConsentVerifiedAtMs: Long = System.currentTimeMillis(),
    val enrolledAtEpochMs: Long = System.currentTimeMillis(),
    val syncStatus: String = "LOCAL_ONLY" // Biometrics stay encrypted on-device
)

@Entity(tableName = "attendance_records")
data class AttendanceRecordEntity(
    @PrimaryKey val id: String, // "${childId}_${dateKey}" prevents duplicates
    val childId: String,
    val childName: String,
    val dateKey: String, // yyyy-MM-dd
    val isPresent: Boolean,
    val method: String, // "FACIAL", "VOICE", or "MANUAL"
    val confidenceScore: Float = 1.0f,
    val markedByRole: String = "ANGANWADI_WORKER",
    val timestampEpochMs: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String, // CHILD, OBSERVATION, ACTIVITY_ATTEMPT, PREGNANT, POSTNATAL, HEALTH_CHECKLIST, ATTENDANCE, FAMILY
    val entityId: String,
    val action: String, // UPSERT, DELETE
    val payloadSummary: String,
    val payloadJson: String = "",
    val payloadBytes: Int = 0,
    val sha256Checksum: String = "",
    val idempotencyKey: String = "",
    val localVersion: Int = 1,
    val retryCount: Int = 0,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val syncedAtEpochMs: Long? = null,
    val status: String = "PENDING", // PENDING, SYNCED, CONFLICT
    val conflictNote: String = ""
)
