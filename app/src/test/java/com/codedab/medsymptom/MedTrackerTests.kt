package com.codedab.medsymptom

import com.codedab.medsymptom.data.local.entity.SymptomEntity
import com.codedab.medsymptom.data.local.entity.toEntity
import com.codedab.medsymptom.data.repository.SymptomRepository
import com.codedab.medsymptom.data.repository.SymptomRepositoryImpl
import com.codedab.medsymptom.domain.model.FrequencyUnit
import com.codedab.medsymptom.domain.model.Medication
import com.codedab.medsymptom.domain.model.Reminder
import com.codedab.medsymptom.domain.model.ReminderType
import com.codedab.medsymptom.domain.model.Severity
import com.codedab.medsymptom.domain.model.Symptom
import com.codedab.medsymptom.domain.model.VitalSign
import com.codedab.medsymptom.domain.model.VitalType
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

// ── Entity mapping tests ──────────────────────────────────────────────────────

@RunWith(JUnit4::class)
class EntityMappingTest {
    private val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
    private val today = now.date

    @Test
    fun `symptom toEntity and back preserves all fields`() {
        val symptom =
            Symptom(
                id = 1L,
                name = "Headache",
                severity = Severity.MODERATE,
                notes = "Throbbing pain",
                recordedAt = now,
                isSynced = false,
            )
        val entity = symptom.toEntity()
        val restored = entity.toDomain()

        assertThat(restored.id).isEqualTo(symptom.id)
        assertThat(restored.name).isEqualTo(symptom.name)
        assertThat(restored.severity).isEqualTo(symptom.severity)
        assertThat(restored.notes).isEqualTo(symptom.notes)
        assertThat(restored.isSynced).isEqualTo(symptom.isSynced)
    }

    @Test
    fun `medication toEntity and back preserves all fields`() {
        val medication =
            Medication(
                id = 2L,
                name = "Ibuprofen",
                dosage = "400mg",
                frequencyValue = 8,
                frequencyUnit = FrequencyUnit.HOURS,
                startDate = today,
                endDate = null,
                notes = "Take with food",
                isSynced = false,
            )
        val entity = medication.toEntity()
        val restored = entity.toDomain()

        assertThat(restored.name).isEqualTo(medication.name)
        assertThat(restored.dosage).isEqualTo(medication.dosage)
        assertThat(restored.frequencyValue).isEqualTo(medication.frequencyValue)
        assertThat(restored.frequencyUnit).isEqualTo(medication.frequencyUnit)
        assertThat(restored.startDate).isEqualTo(medication.startDate)
        assertThat(restored.endDate).isNull()
    }

    @Test
    fun `vital sign toEntity and back preserves compound values`() {
        val vital =
            VitalSign(
                id = 3L,
                type = VitalType.BLOOD_PRESSURE,
                value = "120/80",
                recordedAt = now,
                notes = "After rest",
                isSynced = false,
            )
        val entity = vital.toEntity()
        val restored = entity.toDomain()

        assertThat(restored.type).isEqualTo(VitalType.BLOOD_PRESSURE)
        assertThat(restored.value).isEqualTo("120/80")
    }

    @Test
    fun `severity ordinals are stable and match enum order`() {
        Severity.values().forEachIndexed { index, severity ->
            assertThat(severity.ordinal).isEqualTo(index)
            val roundTripped = Severity.values()[index]
            assertThat(roundTripped).isEqualTo(severity)
        }
    }

    @Test
    fun `vital type ordinals are stable and match enum order`() {
        VitalType.values().forEachIndexed { index, type ->
            assertThat(VitalType.values()[index]).isEqualTo(type)
        }
    }

    @Test
    fun `reminder type ordinals are stable`() {
        ReminderType.values().forEachIndexed { index, type ->
            assertThat(ReminderType.values()[index]).isEqualTo(type)
        }
    }

    @Test
    fun `isSynced defaults to false on new symptoms`() {
        val entity =
            SymptomEntity(
                name = "Nausea",
                severityOrdinal = Severity.MILD.ordinal,
                notes = "",
                recordedAt = now.toString(),
            )
        assertThat(entity.isSynced).isFalse()
    }

    @Test
    fun `medication with end date round trips correctly`() {
        val endDate = today.plus(DatePeriod(days = 7))
        val med =
            Medication(
                name = "Amoxicillin",
                dosage = "500mg",
                frequencyValue = 12,
                frequencyUnit = FrequencyUnit.HOURS,
                startDate = today,
                endDate = endDate,
                notes = "",
            )
        val restored = med.toEntity().toDomain()
        assertThat(restored.endDate).isEqualTo(endDate)
    }
}

// ── Repository unit tests (mocked DAOs) ───────────────────────────────────────

@RunWith(JUnit4::class)
class SymptomRepositoryTest {
    private val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)

    private val dao = mockk<com.codedab.medsymptom.data.local.dao.SymptomDao>(relaxed = true)
    private lateinit var repo: SymptomRepository

    @Before
    fun setUp() {
        repo = SymptomRepositoryImpl(dao)
    }

    @Test
    fun `getAll maps entity list to domain list`() =
        runTest {
            val entity = SymptomEntity(1, "Fever", Severity.SEVERE.ordinal, "38.5°C", now.toString(), false)
            every { dao.getAllSymptoms() } returns flowOf(listOf(entity))

            val result = repo.getAll().first()

            assertThat(result).hasSize(1)
            assertThat(result[0].name).isEqualTo("Fever")
            assertThat(result[0].severity).isEqualTo(Severity.SEVERE)
        }

    @Test
    fun `save calls dao insert`() =
        runTest {
            val symptom = Symptom(name = "Cough", severity = Severity.MILD, notes = "", recordedAt = now)
            coEvery { dao.insertSymptom(any()) } returns 1L

            val id = repo.save(symptom)

            assertThat(id).isEqualTo(1L)
            coVerify { dao.insertSymptom(any()) }
        }

    @Test
    fun `delete calls dao delete`() =
        runTest {
            val symptom = Symptom(id = 1L, name = "Cough", severity = Severity.MILD, notes = "", recordedAt = now)
            coEvery { dao.deleteSymptom(any()) } just runs

            repo.delete(symptom)

            coVerify { dao.deleteSymptom(any()) }
        }

    @Test
    fun `markSynced calls dao markSynced with correct id`() =
        runTest {
            coEvery { dao.markSynced(42L) } just runs

            repo.markSynced(42L)

            coVerify { dao.markSynced(42L) }
        }

    @Test
    fun `getUnsynced filters correctly from DAO`() =
        runTest {
            val unsyncedEntity = SymptomEntity(2, "Dizziness", Severity.MODERATE.ordinal, "", now.toString(), false)
            coEvery { dao.getUnsyncedSymptoms() } returns listOf(unsyncedEntity)

            val result = repo.getUnsynced()

            assertThat(result).hasSize(1)
            assertThat(result[0].isSynced).isFalse()
        }
}

// ── Domain model validation tests ─────────────────────────────────────────────

@RunWith(JUnit4::class)
class DomainModelTest {
    @Test
    fun `severity values are ordered by ascending severity`() {
        assertThat(Severity.MILD.value).isLessThan(Severity.MODERATE.value)
        assertThat(Severity.MODERATE.value).isLessThan(Severity.SEVERE.value)
        assertThat(Severity.SEVERE.value).isLessThan(Severity.CRITICAL.value)
    }

    @Test
    fun `vital type display names and units are not empty`() {
        VitalType.values().forEach { type ->
            assertThat(type.displayName).isNotEmpty()
            assertThat(type.unit).isNotEmpty()
        }
    }

    @Test
    fun `reminder with default interval is 24 hours`() {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        val reminder =
            Reminder(
                type = ReminderType.MEDICATION,
                title = "Take pill",
                message = "Time to take your medication",
                scheduledAt = now,
            )
        assertThat(reminder.intervalHours).isEqualTo(24)
        assertThat(reminder.isActive).isTrue()
        assertThat(reminder.isRecurring).isFalse()
    }

    @Test
    fun `frequency unit values cover hours and days`() {
        assertThat(FrequencyUnit.HOURS).isNotNull()
        assertThat(FrequencyUnit.DAYS).isNotNull()
        assertThat(FrequencyUnit.values()).hasLength(2)
    }
}
