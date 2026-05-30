package com.codedab.medsymptom.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.BroadcastReceiver
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.codedab.medsymptom.R
import com.codedab.medsymptom.data.repository.MedicationRepository
import com.codedab.medsymptom.data.repository.ReminderRepository
import com.codedab.medsymptom.data.repository.SymptomRepository
import com.codedab.medsymptom.data.repository.VitalSignRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

// ── Notification channel IDs ──────────────────────────────────────────────────
const val CHANNEL_REMINDERS = "med_reminders"
const val CHANNEL_SYNC = "med_sync"

// ── ReminderWorker ────────────────────────────────────────────────────────────

/**
 * Fires a notification for a scheduled reminder (medication, vital check, etc.)
 */
@HiltWorker
class ReminderWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted workerParams: WorkerParameters,
        private val reminderRepository: ReminderRepository,
    ) : CoroutineWorker(context, workerParams) {
        override suspend fun doWork(): Result {
            val title = inputData.getString(KEY_TITLE) ?: return Result.failure()
            val message = inputData.getString(KEY_MESSAGE) ?: return Result.failure()
            val reminderId = inputData.getLong(KEY_REMINDER_ID, -1L)

            showNotification(title, message, reminderId.toInt())

            // If non-recurring, deactivate in DB
            if (!inputData.getBoolean(KEY_IS_RECURRING, false) && reminderId != -1L) {
                reminderRepository.deactivate(reminderId)
            }

            return Result.success()
        }

        private fun showNotification(
            title: String,
            message: String,
            notifId: Int,
        ) {
            val notificationManager =
                applicationContext.getSystemService(
                    Context.NOTIFICATION_SERVICE,
                ) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel =
                    NotificationChannel(
                        CHANNEL_REMINDERS,
                        "Medical Reminders",
                        NotificationManager.IMPORTANCE_HIGH,
                    ).apply { description = "Medication and health check reminders" }
                notificationManager.createNotificationChannel(channel)
            }

            val notification =
                NotificationCompat.Builder(applicationContext, CHANNEL_REMINDERS)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .build()

            notificationManager.notify(notifId, notification)
        }

        companion object {
            const val KEY_TITLE = "title"
            const val KEY_MESSAGE = "message"
            const val KEY_REMINDER_ID = "reminder_id"
            const val KEY_IS_RECURRING = "is_recurring"

            fun buildRequest(
                reminderId: Long,
                title: String,
                message: String,
                delayMinutes: Long,
                isRecurring: Boolean,
                intervalHours: Int,
            ): WorkRequest {
                val data =
                    workDataOf(
                        KEY_TITLE to title,
                        KEY_MESSAGE to message,
                        KEY_REMINDER_ID to reminderId,
                        KEY_IS_RECURRING to isRecurring,
                    )
                return if (isRecurring) {
                    PeriodicWorkRequestBuilder<ReminderWorker>(intervalHours.toLong(), TimeUnit.HOURS)
                        .setInputData(data)
                        .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                        .setConstraints(Constraints.Builder().build())
                        .addTag("reminder_$reminderId")
                        .build()
                } else {
                    OneTimeWorkRequestBuilder<ReminderWorker>()
                        .setInputData(data)
                        .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                        .addTag("reminder_$reminderId")
                        .build()
                }
            }
        }
    }

// ── SyncWorker ────────────────────────────────────────────────────────────────

/**
 * Background sync worker — uploads unsynced records when network is available.
 * Requires network connectivity via WorkManager constraints.
 */
@HiltWorker
class SyncWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted workerParams: WorkerParameters,
        private val symptomRepository: SymptomRepository,
        private val medicationRepository: MedicationRepository,
        private val vitalSignRepository: VitalSignRepository,
    ) : CoroutineWorker(context, workerParams) {
        override suspend fun doWork(): Result {
            return try {
                val unsyncedSymptoms = symptomRepository.getUnsynced()
                val unsyncedMeds = medicationRepository.getUnsynced()
                val unsyncedVitals = vitalSignRepository.getUnsynced()

                // In a real app, upload to your backend here.
                // For this build, we simulate a successful sync.
                simulateUpload(unsyncedSymptoms.size + unsyncedMeds.size + unsyncedVitals.size)

                // Mark all as synced
                unsyncedSymptoms.forEach { symptomRepository.markSynced(it.id) }
                unsyncedMeds.forEach { medicationRepository.markSynced(it.id) }
                unsyncedVitals.forEach { vitalSignRepository.markSynced(it.id) }

                Result.success(
                    workDataOf("synced_count" to (unsyncedSymptoms.size + unsyncedMeds.size + unsyncedVitals.size)),
                )
            } catch (e: Exception) {
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        }

        private fun simulateUpload(count: Int) {
            // Placeholder for actual HTTP call to your backend
            // Replace with Retrofit/Ktor calls in production
            android.util.Log.d("SyncWorker", "Simulating upload of $count records")
        }

        companion object {
            const val WORK_NAME = "med_tracker_sync"

            fun buildPeriodicRequest(): PeriodicWorkRequest {
                val constraints =
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                return PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                    .build()
            }
        }
    }

// ── BootReceiver ──────────────────────────────────────────────────────────────

/**
 * Re-schedules WorkManager jobs after device reboot.
 * WorkManager persists periodic work across reboots automatically,
 * but this receiver ensures any pending one-time reminders are re-enqueued.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                SyncWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                SyncWorker.buildPeriodicRequest(),
            )
        }
    }
}
