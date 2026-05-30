package com.codedab.medsymptom.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.codedab.medsymptom.data.local.dao.*
import com.codedab.medsymptom.data.local.entity.*
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import java.security.SecureRandom
import java.util.Base64

/**
 * Encrypted Room database using SQLCipher.
 *
 * Security design:
 *  - Database passphrase is generated once (SecureRandom) and stored in EncryptedSharedPreferences
 *    (backed by Android Keystore on API 23+). The passphrase never touches plaintext files.
 *  - All data fields are stored inside the SQLCipher-encrypted database; no plaintext .db exists.
 *  - backupAllowed = false prevents the encrypted database from being included in unencrypted backups.
 */
@Database(
    entities = [
        SymptomEntity::class,
        MedicationEntity::class,
        VitalSignEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MedTrackerDatabase : RoomDatabase() {
    abstract fun symptomDao(): SymptomDao
    abstract fun medicationDao(): MedicationDao
    abstract fun vitalSignDao(): VitalSignDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        private const val DB_NAME = "med_tracker.db"
        private const val PREFS_FILE = "med_tracker_prefs"
        private const val KEY_DB_PASSPHRASE = "db_passphrase"

        @Volatile
        private var INSTANCE: MedTrackerDatabase? = null

        fun getInstance(context: Context): MedTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MedTrackerDatabase {
            val passphrase = getOrCreatePassphrase(context)
            val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase.toCharArray()))

            return Room.databaseBuilder(
                context.applicationContext,
                MedTrackerDatabase::class.java,
                DB_NAME
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }

        /**
         * Retrieve or generate the database encryption passphrase.
         * The passphrase is stored in EncryptedSharedPreferences (Android Keystore-backed).
         */
        private fun getOrCreatePassphrase(context: Context): String {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            val encryptedPrefs = EncryptedSharedPreferences.create(
                context,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            return encryptedPrefs.getString(KEY_DB_PASSPHRASE, null)
                ?: run {
                    val random = SecureRandom()
                    val bytes = ByteArray(32)
                    random.nextBytes(bytes)
                    val passphrase = Base64.getEncoder().encodeToString(bytes)
                    encryptedPrefs.edit().putString(KEY_DB_PASSPHRASE, passphrase).apply()
                    passphrase
                }
        }
    }
}
