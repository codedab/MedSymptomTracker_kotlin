package com.codedab.medsymptom.data.local.entity

import com.codedab.medsymptom.domain.model.FrequencyUnit
import com.codedab.medsymptom.domain.model.Medication
import com.codedab.medsymptom.domain.model.Reminder
import com.codedab.medsymptom.domain.model.ReminderType
import com.codedab.medsymptom.domain.model.Severity
import com.codedab.medsymptom.domain.model.Symptom
import com.codedab.medsymptom.domain.model.VitalSign
import com.codedab.medsymptom.domain.model.VitalType
import kotlinx.datetime.toLocalDate
import kotlinx.datetime.toLocalDateTime

// ── SymptomEntity ────────────────────────────────────────────────────────────

@Entity(tableName = "symptoms")
data class SymptomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val severityOrdinal: Int,
    val notes: String,
    val recordedAt: String,
    val isSynced: Boolean = false,
) {
    fun toDomain() =
        Symptom(
            id = id,
            name = name,
            severity = Severity.values()[severityOrdinal],
            notes = notes,
            recordedAt = recordedAt.toLocalDateTime(),
            isSynced = isSynced,
        )
}

fun Symptom.toEntity() =
    SymptomEntity(
        id = id,
        name = name,
        severityOrdinal = severity.ordinal,
        notes = notes,
        recordedAt = recordedAt.toString(),
        isSynced = isSynced,
    )

// ── MedicationEntity ─────────────────────────────────────────────────────────

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val frequencyValue: Int,
    val frequencyUnitOrdinal: Int,
    val startDate: String,
    val endDate: String?,
    val notes: String,
    val isSynced: Boolean = false,
) {
    fun toDomain() =
        Medication(
            id = id,
            name = name,
            dosage = dosage,
            frequencyValue = frequencyValue,
            frequencyUnit = FrequencyUnit.values()[frequencyUnitOrdinal],
            startDate = startDate.toLocalDate(),
            endDate = endDate?.toLocalDate(),
            notes = notes,
            isSynced = isSynced,
        )
}

fun Medication.toEntity() =
    MedicationEntity(
        id = id,
        name = name,
        dosage = dosage,
        frequencyValue = frequencyValue,
        frequencyUnitOrdinal = frequencyUnit.ordinal,
        startDate = startDate.toString(),
        endDate = endDate?.toString(),
        notes = notes,
        isSynced = isSynced,
    )

// ── VitalSignEntity ──────────────────────────────────────────────────────────

@Entity(tableName = "vital_signs")
data class VitalSignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val typeOrdinal: Int,
    val value: String,
    val recordedAt: String,
    val notes: String,
    val isSynced: Boolean = false,
) {
    fun toDomain() =
        VitalSign(
            id = id,
            type = VitalType.values()[typeOrdinal],
            value = value,
            recordedAt = recordedAt.toLocalDateTime(),
            notes = notes,
            isSynced = isSynced,
        )
}

fun VitalSign.toEntity() =
    VitalSignEntity(
        id = id,
        typeOrdinal = type.ordinal,
        value = value,
        recordedAt = recordedAt.toString(),
        notes = notes,
        isSynced = isSynced,
    )

// ── ReminderEntity ───────────────────────────────────────────────────────────

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val typeOrdinal: Int,
    val title: String,
    val message: String,
    val scheduledAt: String,
    val isRecurring: Boolean,
    val intervalHours: Int,
    val isActive: Boolean,
    val workManagerId: String,
) {
    fun toDomain() =
        Reminder(
            id = id,
            type = ReminderType.values()[typeOrdinal],
            title = title,
            message = message,
            scheduledAt = scheduledAt.toLocalDateTime(),
            isRecurring = isRecurring,
            intervalHours = intervalHours,
            isActive = isActive,
            workManagerId = workManagerId,
        )
}

fun Reminder.toEntity() =
    ReminderEntity(
        id = id,
        typeOrdinal = type.ordinal,
        title = title,
        message = message,
        scheduledAt = scheduledAt.toString(),
        isRecurring = isRecurring,
        intervalHours = intervalHours,
        isActive = isActive,
        workManagerId = workManagerId,
    )
