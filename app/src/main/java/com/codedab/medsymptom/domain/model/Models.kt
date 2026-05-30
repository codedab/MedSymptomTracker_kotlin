package com.codedab.medsymptom.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

// ── Symptom ─────────────────────────────────────────────────────────────────

enum class Severity(val label: String, val value: Int) {
    MILD("Mild", 1),
    MODERATE("Moderate", 2),
    SEVERE("Severe", 3),
    CRITICAL("Critical", 4)
}

data class Symptom(
    val id: Long = 0,
    val name: String,
    val severity: Severity,
    val notes: String = "",
    val recordedAt: LocalDateTime,
    val isSynced: Boolean = false
)

// ── Medication ───────────────────────────────────────────────────────────────

enum class FrequencyUnit { HOURS, DAYS }

data class Medication(
    val id: Long = 0,
    val name: String,
    val dosage: String,          // e.g. "500mg"
    val frequencyValue: Int,     // e.g. 8
    val frequencyUnit: FrequencyUnit, // every 8 HOURS
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val notes: String = "",
    val isSynced: Boolean = false
)

// ── VitalSign ────────────────────────────────────────────────────────────────

enum class VitalType(val displayName: String, val unit: String) {
    BLOOD_PRESSURE("Blood Pressure", "mmHg"),
    HEART_RATE("Heart Rate", "bpm"),
    TEMPERATURE("Temperature", "°C"),
    OXYGEN_SATURATION("O₂ Saturation", "%"),
    BLOOD_GLUCOSE("Blood Glucose", "mg/dL"),
    WEIGHT("Weight", "kg")
}

data class VitalSign(
    val id: Long = 0,
    val type: VitalType,
    val value: String,          // stored as string to support compound values like "120/80"
    val recordedAt: LocalDateTime,
    val notes: String = "",
    val isSynced: Boolean = false
)

// ── Reminder ─────────────────────────────────────────────────────────────────

enum class ReminderType { MEDICATION, VITAL_CHECK, SYMPTOM_LOG }

data class Reminder(
    val id: Long = 0,
    val type: ReminderType,
    val title: String,
    val message: String,
    val scheduledAt: LocalDateTime,
    val isRecurring: Boolean = false,
    val intervalHours: Int = 24,
    val isActive: Boolean = true,
    val workManagerId: String = ""
)
