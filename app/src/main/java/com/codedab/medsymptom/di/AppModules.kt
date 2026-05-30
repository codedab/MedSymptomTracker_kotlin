package com.codedab.medsymptom.di

import android.content.Context
import androidx.work.WorkManager
import com.codedab.medsymptom.data.local.dao.*
import com.codedab.medsymptom.data.local.database.MedTrackerDatabase
import com.codedab.medsymptom.data.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MedTrackerDatabase =
        MedTrackerDatabase.getInstance(context)

    @Provides
    fun provideSymptomDao(db: MedTrackerDatabase): SymptomDao = db.symptomDao()

    @Provides
    fun provideMedicationDao(db: MedTrackerDatabase): MedicationDao = db.medicationDao()

    @Provides
    fun provideVitalSignDao(db: MedTrackerDatabase): VitalSignDao = db.vitalSignDao()

    @Provides
    fun provideReminderDao(db: MedTrackerDatabase): ReminderDao = db.reminderDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSymptomRepository(impl: SymptomRepositoryImpl): SymptomRepository

    @Binds
    @Singleton
    abstract fun bindMedicationRepository(impl: MedicationRepositoryImpl): MedicationRepository

    @Binds
    @Singleton
    abstract fun bindVitalSignRepository(impl: VitalSignRepositoryImpl): VitalSignRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository
}
