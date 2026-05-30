package com.codedab.medsymptom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codedab.medsymptom.data.repository.MedicationRepository
import com.codedab.medsymptom.data.repository.ReminderRepository
import com.codedab.medsymptom.data.repository.SymptomRepository
import com.codedab.medsymptom.data.repository.VitalSignRepository
import com.codedab.medsymptom.domain.model.FrequencyUnit
import com.codedab.medsymptom.domain.model.Medication
import com.codedab.medsymptom.domain.model.Reminder
import com.codedab.medsymptom.domain.model.Severity
import com.codedab.medsymptom.domain.model.Symptom
import com.codedab.medsymptom.domain.model.VitalSign
import com.codedab.medsymptom.domain.model.VitalType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

// ── DashboardViewModel ────────────────────────────────────────────────────────

data class DashboardUiState(
    val symptomCount: Int = 0,
    val medicationCount: Int = 0,
    val recentSymptoms: List<Symptom> = emptyList(),
    val recentVitals: List<VitalSign> = emptyList(),
    val activeReminders: List<Reminder> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class DashboardViewModel
    @Inject
    constructor(
        private val symptomRepo: SymptomRepository,
        private val medicationRepo: MedicationRepository,
        private val vitalRepo: VitalSignRepository,
        private val reminderRepo: ReminderRepository,
    ) : ViewModel() {
        val uiState: StateFlow<DashboardUiState> =
            combine(
                symptomRepo.getAll(),
                medicationRepo.getAll(),
                vitalRepo.getAll(),
                reminderRepo.getActive(),
            ) { symptoms, meds, vitals, reminders ->
                DashboardUiState(
                    symptomCount = symptoms.size,
                    medicationCount = meds.size,
                    recentSymptoms = symptoms.take(3),
                    recentVitals = vitals.take(3),
                    activeReminders = reminders,
                    isLoading = false,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
    }

// ── SymptomViewModel ──────────────────────────────────────────────────────────

data class SymptomUiState(
    val symptoms: List<Symptom> = emptyList(),
    val isLoading: Boolean = true,
    val message: String? = null,
)

@HiltViewModel
class SymptomViewModel
    @Inject
    constructor(
        private val repo: SymptomRepository,
    ) : ViewModel() {
        val uiState: StateFlow<SymptomUiState> =
            repo.getAll()
                .map { SymptomUiState(symptoms = it, isLoading = false) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SymptomUiState())

        fun addSymptom(
            name: String,
            severity: Severity,
            notes: String,
        ) {
            viewModelScope.launch {
                val symptom =
                    Symptom(
                        name = name,
                        severity = severity,
                        notes = notes,
                        recordedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                    )
                repo.save(symptom)
            }
        }

        fun deleteSymptom(symptom: Symptom) {
            viewModelScope.launch { repo.delete(symptom) }
        }
    }

// ── MedicationViewModel ───────────────────────────────────────────────────────

data class MedicationUiState(
    val medications: List<Medication> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class MedicationViewModel
    @Inject
    constructor(
        private val repo: MedicationRepository,
    ) : ViewModel() {
        val uiState: StateFlow<MedicationUiState> =
            repo.getAll()
                .map { MedicationUiState(medications = it, isLoading = false) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MedicationUiState())

        fun addMedication(
            name: String,
            dosage: String,
            frequencyValue: Int,
            frequencyUnit: FrequencyUnit,
            notes: String,
        ) {
            viewModelScope.launch {
                val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                val medication =
                    Medication(
                        name = name,
                        dosage = dosage,
                        frequencyValue = frequencyValue,
                        frequencyUnit = frequencyUnit,
                        startDate = today,
                        endDate = null,
                        notes = notes,
                    )
                repo.save(medication)
            }
        }

        fun deleteMedication(medication: Medication) {
            viewModelScope.launch { repo.delete(medication) }
        }
    }

// ── VitalViewModel ────────────────────────────────────────────────────────────

data class VitalUiState(
    val vitals: List<VitalSign> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class VitalViewModel
    @Inject
    constructor(
        private val repo: VitalSignRepository,
    ) : ViewModel() {
        val uiState: StateFlow<VitalUiState> =
            repo.getAll()
                .map { VitalUiState(vitals = it, isLoading = false) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VitalUiState())

        fun addVital(
            type: VitalType,
            value: String,
            notes: String,
        ) {
            viewModelScope.launch {
                val vital =
                    VitalSign(
                        type = type,
                        value = value,
                        notes = notes,
                        recordedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                    )
                repo.save(vital)
            }
        }

        fun deleteVital(vital: VitalSign) {
            viewModelScope.launch { repo.delete(vital) }
        }
    }
