package com.balamitra.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {
    @Query("SELECT * FROM family_profiles ORDER BY familyId ASC")
    fun getAllFamilies(): Flow<List<FamilyProfileEntity>>

    @Query("SELECT * FROM family_profiles WHERE familyId = :familyId LIMIT 1")
    suspend fun getFamilyById(familyId: String): FamilyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamily(family: FamilyProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilies(families: List<FamilyProfileEntity>)

    @Query("UPDATE family_profiles SET syncStatus = 'SYNCED' WHERE familyId = :familyId")
    suspend fun markFamilySynced(familyId: String)
}

@Dao
interface MaternalDao {
    @Query("SELECT * FROM pregnant_women ORDER BY isHighRisk DESC, expectedDeliveryDateMs ASC")
    fun getAllPregnantWomen(): Flow<List<PregnantWomanEntity>>

    @Query("SELECT * FROM pregnant_women WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' LIMIT 1")
    suspend fun findPregnantByName(query: String): PregnantWomanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPregnantWoman(woman: PregnantWomanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPregnantWomen(women: List<PregnantWomanEntity>)

    @Query("SELECT * FROM postnatal_women ORDER BY deliveryDateMs DESC")
    fun getAllPostnatalWomen(): Flow<List<PostnatalWomanEntity>>

    @Query("SELECT * FROM postnatal_women WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' LIMIT 1")
    suspend fun findPostnatalByName(query: String): PostnatalWomanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPostnatalWoman(woman: PostnatalWomanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostnatalWomen(women: List<PostnatalWomanEntity>)

    @Query("UPDATE pregnant_women SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markPregnantSynced(id: String)

    @Query("UPDATE postnatal_women SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markPostnatalSynced(id: String)
}

@Dao
interface HealthChecklistDao {
    @Query("SELECT * FROM health_checklists ORDER BY timestampEpochMs DESC")
    fun getAllChecklists(): Flow<List<HealthChecklistEntity>>

    @Query("SELECT * FROM health_checklists WHERE childId = :childId ORDER BY timestampEpochMs DESC")
    fun getChecklistsForChild(childId: String): Flow<List<HealthChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklist(checklist: HealthChecklistEntity): Long

    @Query("UPDATE health_checklists SET referralStatus = :status, followUpComments = :comments WHERE id = :id")
    suspend fun updateReferralStatus(id: Long, status: String, comments: String)

    @Query("UPDATE health_checklists SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markChecklistSynced(id: Long)
}

@Dao
interface BiometricAttendanceDao {
    @Query("SELECT * FROM face_templates ORDER BY childName ASC")
    fun getAllFaceTemplates(): Flow<List<FaceTemplateEntity>>

    @Query("SELECT * FROM face_templates")
    suspend fun getAllFaceTemplatesSync(): List<FaceTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaceTemplate(template: FaceTemplateEntity)

    @Query("DELETE FROM face_templates WHERE childId = :childId")
    suspend fun deleteFaceTemplate(childId: String)

    @Query("SELECT * FROM attendance_records WHERE dateKey = :dateKey ORDER BY timestampEpochMs DESC")
    fun getAttendanceForDate(dateKey: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateKey LIKE :monthPrefix || '%' ORDER BY dateKey DESC")
    fun getAttendanceForMonth(monthPrefix: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE id = :id LIMIT 1")
    suspend fun getAttendanceById(id: String): AttendanceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(records: List<AttendanceRecordEntity>)

    @Query("UPDATE attendance_records SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markAttendanceSynced(id: String)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue ORDER BY createdAtEpochMs DESC")
    fun getAllSyncItems(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAtEpochMs ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueEntity>

    @Query("SELECT * FROM sync_queue WHERE id = :id LIMIT 1")
    suspend fun getSyncItemById(id: Long): SyncQueueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(item: SyncQueueEntity): Long

    @Query("UPDATE sync_queue SET status = 'SYNCED', syncedAtEpochMs = :syncedAtMs, conflictNote = :note WHERE id = :id")
    suspend fun markSynced(id: Long, note: String, syncedAtMs: Long = System.currentTimeMillis())

    @Query("UPDATE sync_queue SET status = 'CONFLICT', retryCount = retryCount + 1, conflictNote = :note WHERE id = :id")
    suspend fun markConflict(id: Long, note: String)

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status IN ('PENDING', 'CONFLICT')")
    fun countPendingSync(): Flow<Int>

    @Query("SELECT COALESCE(SUM(payloadBytes), 0) FROM sync_queue WHERE status = 'PENDING'")
    fun getPendingPayloadBytes(): Flow<Long>
}
