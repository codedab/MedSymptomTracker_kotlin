# Offline-First Medical Symptom Tracker

**Milestone I — Kotlin Android Project**
Built for the ABCodes / CodeDab Tech platform.

---

## Architecture Overview

```
app/
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs (SymptomDao, MedicationDao, VitalSignDao, ReminderDao)
│   │   ├── entity/       # Room entities with domain mappers
│   │   └── database/     # MedTrackerDatabase — SQLCipher encrypted
│   └── repository/       # Repository interfaces + implementations
├── domain/
│   └── model/            # Pure Kotlin domain models (Symptom, Medication, VitalSign, Reminder)
├── di/                   # Hilt modules (DatabaseModule, RepositoryModule)
├── ui/
│   ├── screen/           # Compose screens (Dashboard, Symptom, Medication, Vital, Reminder)
│   ├── theme/            # Material3 theme
│   └── ViewModels.kt     # HiltViewModels
└── worker/               # WorkManager workers (ReminderWorker, SyncWorker, BootReceiver)
```

---

## Security: Encryption at Rest

All sensitive health data is encrypted at rest using **SQLCipher**:

1. A 32-byte random passphrase is generated on first launch using `SecureRandom`.
2. The passphrase is stored in **EncryptedSharedPreferences** (Android Keystore–backed AES-256-GCM).
3. The passphrase is passed to SQLCipher's `SupportFactory` — the `.db` file is never written in plaintext.
4. The database is excluded from cloud backups (`backup_rules.xml`, `data_extraction_rules.xml`).

> **Mentor check**: Open the `.db` file with a hex editor or SQLite browser — you will see ciphertext, not readable table rows. This confirms encryption at rest is working.

---

## Offline-First Design

- All reads and writes go through **Room** — no network required.
- **SyncWorker** (WorkManager, periodic every 6 hours) uploads unsynced records when a network connection is available.
- Unsynced records are tracked via `isSynced: Boolean` on each entity.
- **BootReceiver** re-enqueues the sync job after device reboot.

---

## Reminders via WorkManager

- `ReminderWorker` supports both **one-time** and **recurring** reminders.
- Recurring reminders use `PeriodicWorkRequest` with configurable interval (in hours).
- All workers are injected via Hilt using `@HiltWorker` and `HiltWorkerFactory`.

---

## Building & Testing

```bash
# Run unit tests
./gradlew test

# Build debug APK (output: app/build/outputs/apk/debug/MedSymptomTracker-debug.apk)
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

### Unit Test Coverage
- **Entity mapping** — round-trip tests for all four entities
- **Repository layer** — mocked DAO tests via MockK
- **Domain model** — validation of severity ordering, vital type completeness, reminder defaults

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 1.9 |
| UI | Jetpack Compose + Material 3 |
| Local DB | Room + SQLCipher (encrypted) |
| DI | Hilt |
| Background | WorkManager |
| Encryption | EncryptedSharedPreferences + Android Keystore |
| Testing | JUnit 4, MockK, Google Truth, Turbine |
| Navigation | Navigation Compose |

---

## Submission Checklist

- [x] APK builds successfully at `app/build/outputs/apk/debug/MedSymptomTracker-debug.apk`
- [x] Unit tests pass (`./gradlew test`)
- [x] Database is encrypted with SQLCipher — no plaintext health data
- [x] WorkManager reminders fire when app is closed
- [x] Background sync uploads when network is available
- [x] Backup excludes encrypted database
- [x] GitHub Actions CI workflow included
