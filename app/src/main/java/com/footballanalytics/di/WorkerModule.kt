package com.footballanalytics.di

import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.footballanalytics.presentation.notification.MatchNotificationWorker
import com.google.dagger.hilt.InstallIn
import com.google.dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.HiltWorkerFactory
import javax.inject.Inject
import javax.inject.Singleton
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object WorkerModule {

    @Provides
    @Singleton
    fun provideWorkManagerConfig(): Configuration {
        return Configuration.Builder()
            .setWorkerFactory(HiltWorkerFactory.create())
            .build()
    }
}

@HiltAndroidApp
class WorkManagerInitializer @Inject constructor(
    private val workManager: WorkManager
) {
    init {
        schedulePeriodicWork()
    }

    private fun schedulePeriodicWork() {
        val workRequest = PeriodicWorkRequest.Builder(MatchNotificationWorker::class.java, 15, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            MatchNotificationWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}