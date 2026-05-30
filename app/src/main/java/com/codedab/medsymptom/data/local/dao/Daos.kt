package com.codedab.medsymptom.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.codedab.medsymptom.data.local.entity.MedicationEntity
import com.codedab.medsymptom.data.local.entity.ReminderEntity
import com.codedab.medsymptom.data.local.entity.SymptomEntity
import com.codedab.medsymptom.data.local.entity.VitalSignEntity
import kotlinx.coroutines.flow.Flow

// ── SymptomDao ───────────────────────────────────────────────────────────────

@Dao
interface SymptomDao {
    @Query("SELECT * FROM symptoms ORDER BY recordedAt DESC")
    fun getAllSymptoms(): Flow<List<SymptomEntity>>

    @Query("SELECT * FROM symptoms WHERE id = :id")
    suspend fun getSymptomById(id: Long): SymptomEntity?

    @Query("SELECT * FROM symptoms WHERE isSynced = 0")
    suspend fun getUnsyncedSymptoms(): List<SymptomEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(symptom: SymptomEntity): Long

    @Update
    suspend fun updateSymptom(symptom: SymptomEntity)

    @Delete
    suspend fun deleteSymptom(symptom: SymptomEntity)

    @Query("UPDATE symptoms SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("SELECT COUNT(*) FROM symptoms")
    suspend fun getCount(): Int
}

// ── MedicationDao ────────────────────────────────────────────────────────────

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun getAllMedications(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE isSynced = 0")
    suspend fun getUnsyncedMedications(): List<MedicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity): Long

    @Update
    suspend fun updateMedication(medication: MedicationEntity)

    @Delete
    suspend fun deleteMedication(medication: MedicationEntity)

    @Query("UPDATE medications SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)
}

// ── VitalSignDao ─────────────────────────────────────────────────────────────

@Dao
interface VitalSignDao {
    @Query("SELECT * FROM vital_signs ORDER BY recordedAt DESC")
    fun getAllVitalSigns(): Flow<List<VitalSignEntity>>

    @Query("SELECT * FROM vital_signs WHERE typeOrdinal = :typeOrdinal ORDER BY recordedAt DESC LIMIT :limit")
    fun getVitalsByType(
        typeOrdinal: Int,
        limit: Int = 30,
    ): Flow<List<VitalSignEntity>>

    @Query("SELECT * FROM vital_signs WHERE isSynced = 0")
    suspend fun getUnsyncedVitals(): List<VitalSignEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitalSign(vitalSign: VitalSignEntity): Long

    @Update
    suspend fun updateVitalSign(vitalSign: VitalSignEntity)

    @Delete
    suspend fun deleteVitalSign(vitalSign: VitalSignEntity)

    @Query("UPDATE vital_signs SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)
}

// ── ReminderDao ───────────────────────────────────────────────────────────────

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE isActive = 1 ORDER BY scheduledAt ASC")
    fun getActiveReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY scheduledAt ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isActive = 0 WHERE id = :id")
    suspend fun deactivateReminder(id: Long)
}
