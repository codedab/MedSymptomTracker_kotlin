package com.codedab.medsymptom.data.repository

import com.codedab.medsymptom.data.local.dao.MedicationDao
import com.codedab.medsymptom.data.local.dao.ReminderDao
import com.codedab.medsymptom.data.local.dao.SymptomDao
import com.codedab.medsymptom.data.local.dao.VitalSignDao
import com.codedab.medsymptom.data.local.entity.toEntity
import com.codedab.medsymptom.domain.model.Medication
import com.codedab.medsymptom.domain.model.Reminder
import com.codedab.medsymptom.domain.model.Symptom
import com.codedab.medsymptom.domain.model.VitalSign
import com.codedab.medsymptom.domain.model.VitalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// ── Interfaces ────────────────────────────────────────────────────────────────

interface SymptomRepository {
    fun getAll(): Flow<List<Symptom>>

    suspend fun getById(id: Long): Symptom?

    suspend fun getUnsynced(): List<Symptom>

    suspend fun save(symptom: Symptom): Long

    suspend fun update(symptom: Symptom)

    suspend fun delete(symptom: Symptom)

    suspend fun markSynced(id: Long)

    suspend fun getCount(): Int
}

interface MedicationRepository {
    fun getAll(): Flow<List<Medication>>

    suspend fun getUnsynced(): List<Medication>

    suspend fun save(medication: Medication): Long

    suspend fun update(medication: Medication)

    suspend fun delete(medication: Medication)

    suspend fun markSynced(id: Long)
}

interface VitalSignRepository {
    fun getAll(): Flow<List<VitalSign>>

    fun getByType(
        type: VitalType,
        limit: Int = 30,
    ): Flow<List<VitalSign>>

    suspend fun getUnsynced(): List<VitalSign>

    suspend fun save(vitalSign: VitalSign): Long

    suspend fun update(vitalSign: VitalSign)

    suspend fun delete(vitalSign: VitalSign)

    suspend fun markSynced(id: Long)
}

interface ReminderRepository {
    fun getActive(): Flow<List<Reminder>>

    fun getAll(): Flow<List<Reminder>>

    suspend fun save(reminder: Reminder): Long

    suspend fun update(reminder: Reminder)

    suspend fun delete(reminder: Reminder)

    suspend fun deactivate(id: Long)
}

// ── Implementations ───────────────────────────────────────────────────────────

@Singleton
class SymptomRepositoryImpl
    @Inject
    constructor(
        private val dao: SymptomDao,
    ) : SymptomRepository {
        override fun getAll() = dao.getAllSymptoms().map { list -> list.map { it.toDomain() } }

        override suspend fun getById(id: Long) = dao.getSymptomById(id)?.toDomain()

        override suspend fun getUnsynced() = dao.getUnsyncedSymptoms().map { it.toDomain() }

        override suspend fun save(symptom: Symptom) = dao.insertSymptom(symptom.toEntity())

        override suspend fun update(symptom: Symptom) = dao.updateSymptom(symptom.toEntity())

        override suspend fun delete(symptom: Symptom) = dao.deleteSymptom(symptom.toEntity())

        override suspend fun markSynced(id: Long) = dao.markSynced(id)

        override suspend fun getCount() = dao.getCount()
    }

@Singleton
class MedicationRepositoryImpl
    @Inject
    constructor(
        private val dao: MedicationDao,
    ) : MedicationRepository {
        override fun getAll() = dao.getAllMedications().map { list -> list.map { it.toDomain() } }

        override suspend fun getUnsynced() = dao.getUnsyncedMedications().map { it.toDomain() }

        override suspend fun save(medication: Medication) = dao.insertMedication(medication.toEntity())

        override suspend fun update(medication: Medication) = dao.updateMedication(medication.toEntity())

        override suspend fun delete(medication: Medication) = dao.deleteMedication(medication.toEntity())

        override suspend fun markSynced(id: Long) = dao.markSynced(id)
    }

@Singleton
class VitalSignRepositoryImpl
    @Inject
    constructor(
        private val dao: VitalSignDao,
    ) : VitalSignRepository {
        override fun getAll() = dao.getAllVitalSigns().map { list -> list.map { it.toDomain() } }

        override fun getByType(
            type: VitalType,
            limit: Int,
        ) = dao.getVitalsByType(type.ordinal, limit).map { list -> list.map { it.toDomain() } }

        override suspend fun getUnsynced() = dao.getUnsyncedVitals().map { it.toDomain() }

        override suspend fun save(vitalSign: VitalSign) = dao.insertVitalSign(vitalSign.toEntity())

        override suspend fun update(vitalSign: VitalSign) = dao.updateVitalSign(vitalSign.toEntity())

        override suspend fun delete(vitalSign: VitalSign) = dao.deleteVitalSign(vitalSign.toEntity())

        override suspend fun markSynced(id: Long) = dao.markSynced(id)
    }

@Singleton
class ReminderRepositoryImpl
    @Inject
    constructor(
        private val dao: ReminderDao,
    ) : ReminderRepository {
        override fun getActive() = dao.getActiveReminders().map { list -> list.map { it.toDomain() } }

        override fun getAll() = dao.getAllReminders().map { list -> list.map { it.toDomain() } }

        override suspend fun save(reminder: Reminder) = dao.insertReminder(reminder.toEntity())

        override suspend fun update(reminder: Reminder) = dao.updateReminder(reminder.toEntity())

        override suspend fun delete(reminder: Reminder) = dao.deleteReminder(reminder.toEntity())

        override suspend fun deactivate(id: Long) = dao.deactivateReminder(id)
    }
