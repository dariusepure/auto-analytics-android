package com.dariusepure.caractivitylog

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dariusepure.caractivitylog.core.util.ExpiryWorker
import com.dariusepure.caractivitylog.core.util.NotificationHelper
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class AutoAnalyticsApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var preferenceRepository: com.dariusepure.caractivitylog.core.data.prefs.PreferenceRepository

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        
        FirebaseApp.initializeApp(this)
        AppCheckHelper.init(this)

        // Force user preferred language (default "en" - English), ignoring system locale
        val savedLanguage = preferenceRepository.appLanguage.value
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(savedLanguage))

        CoroutineScope(Dispatchers.IO).launch {
            com.dariusepure.caractivitylog.features.add_edit_car.CarEngines.clearCache(applicationContext)
            NotificationHelper.createNotificationChannel(applicationContext)
            scheduleExpiryChecks()
            scheduleCarSync()
        }
    }

    private fun scheduleExpiryChecks() {
        val expiryWorkRequest = PeriodicWorkRequestBuilder<ExpiryWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(0, TimeUnit.SECONDS) // Run immediately on startup for testing/verification
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "expiry_checks",
            ExistingPeriodicWorkPolicy.KEEP,
            expiryWorkRequest
        )
    }

    private fun scheduleCarSync() {
        val constraints = androidx.work.Constraints.Builder()
            .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
            .build()

        val syncWorkRequest = androidx.work.OneTimeWorkRequestBuilder<com.dariusepure.caractivitylog.core.util.CarSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniqueWork(
            "car_specs_sync",
            androidx.work.ExistingWorkPolicy.KEEP,
            syncWorkRequest
        )
    }
}
