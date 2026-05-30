# Keep Room entities
-keep class com.codedab.medsymptom.data.local.entity.** { *; }

# Keep domain models
-keep class com.codedab.medsymptom.domain.model.** { *; }

# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# WorkManager
-keep class androidx.work.** { *; }
